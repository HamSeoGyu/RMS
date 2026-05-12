package com.robot4.rms.file.service;

import com.robot4.rms.file.config.FileStorageProperties;
import com.robot4.rms.file.entity.StoredFile;
import com.robot4.rms.file.repository.StoredFileRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@Transactional(readOnly = true)
public class StoredFileService {

    private final StoredFileRepository storedFileRepository;
    private final FileStorageProperties fileStorageProperties;

    public StoredFileService(
            StoredFileRepository storedFileRepository,
            FileStorageProperties fileStorageProperties
    ) {
        this.storedFileRepository = storedFileRepository;
        this.fileStorageProperties = fileStorageProperties;
    }

    public DownloadFile getManualFile(Long manualFileId) {
        StoredFile file = storedFileRepository.findActiveById(manualFileId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 파일입니다. manualFileId=" + manualFileId));

        if (!"MANUAL".equals(file.getFileCategoryCd())) {
            throw new IllegalArgumentException("메뉴얼 파일이 아닙니다. manualFileId=" + manualFileId);
        }

        Path realFilePath = resolveRealFilePath(file);

        if (!Files.exists(realFilePath) || !Files.isRegularFile(realFilePath)) {
            throw new IllegalArgumentException("실제 파일이 존재하지 않습니다. path=" + realFilePath);
        }

        try {
            Resource resource = new UrlResource(realFilePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalArgumentException("파일을 읽을 수 없습니다. manualFileId=" + manualFileId);
            }

            return new DownloadFile(
                    resource,
                    file.getOriginalFileName(),
                    resolveMimeType(file, realFilePath),
                    file.getFileSizeBytes()
            );
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("파일 경로가 올바르지 않습니다. manualFileId=" + manualFileId);
        }
    }

    private Path resolveRealFilePath(StoredFile file) {
        Path basePath = resolveBasePath(file.getFilePathKey());
        String relativePath = cleanRelativePath(file.getFileRelativePath());
        String storedFileName = requireStoredFileName(file.getStoredFileName());

        Path realPath = basePath
                .resolve(relativePath)
                .resolve(storedFileName)
                .normalize();

        if (!realPath.startsWith(basePath)) {
            throw new IllegalArgumentException("허용되지 않은 파일 경로입니다.");
        }

        return realPath;
    }

    private Path resolveBasePath(String filePathKey) {
        String path = null;

        if (StringUtils.hasText(filePathKey)) {
            path = fileStorageProperties.getBasePaths().get(filePathKey.trim());
        }

        if (!StringUtils.hasText(path)) {
            path = fileStorageProperties.getDefaultBasePath();
        }

        if (!StringUtils.hasText(path)) {
            throw new IllegalArgumentException("파일 기본 경로 설정이 없습니다.");
        }

        return Paths.get(path).toAbsolutePath().normalize();
    }

    private String cleanRelativePath(String fileRelativePath) {
        if (!StringUtils.hasText(fileRelativePath)) {
            return "";
        }

        String cleaned = fileRelativePath.trim().replace("\\", "/");

        while (cleaned.startsWith("/")) {
            cleaned = cleaned.substring(1);
        }

        return cleaned;
    }

    private String requireStoredFileName(String storedFileName) {
        if (!StringUtils.hasText(storedFileName)) {
            throw new IllegalArgumentException("저장 파일명이 없습니다.");
        }

        String normalized = storedFileName.trim();

        if (normalized.contains("..") || normalized.contains("/") || normalized.contains("\\")) {
            throw new IllegalArgumentException("저장 파일명이 올바르지 않습니다.");
        }

        return normalized;
    }

    private String resolveMimeType(StoredFile file, Path realFilePath) {
        if (StringUtils.hasText(file.getMimeType())) {
            return file.getMimeType();
        }

        try {
            String probedMimeType = Files.probeContentType(realFilePath);

            if (StringUtils.hasText(probedMimeType)) {
                return probedMimeType;
            }
        } catch (Exception ignored) {
        }

        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }

    public record DownloadFile(
            Resource resource,
            String originalFileName,
            String mimeType,
            Long fileSizeBytes
    ) {
    }
}