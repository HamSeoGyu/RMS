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
import com.robot4.rms.file.dto.ManualFileCommandResponse;
import com.robot4.rms.file.dto.ManualFileResponse;
import com.robot4.rms.file.dto.ManualFileUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.StandardCopyOption;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@Transactional(readOnly = true)
public class StoredFileService {

    private final StoredFileRepository storedFileRepository;
    private final FileStorageProperties fileStorageProperties;

    private ManualFileResponse toManualFileResponse(StoredFile file) {
        return new ManualFileResponse(
                file.getFileId(),
                file.getFileCategoryCd(),
                file.getOriginalFileName(),
                file.getStoredFileName(),
                file.getFileUuid(),
                file.getFileExtension(),
                file.getFilePathKey(),
                file.getFileRelativePath(),
                file.getFileSizeBytes(),
                file.getMimeType(),
                file.getActiveYn(),
                file.getCreatedAt(),
                file.getUpdatedAt()
        );
    }

    private String cleanOriginalFileName(String originalFileName) {
        String cleaned = StringUtils.cleanPath(originalFileName == null ? "" : originalFileName);

        if (!StringUtils.hasText(cleaned)) {
            throw new IllegalArgumentException("원본 파일명이 없습니다.");
        }

        if (cleaned.contains("..") || cleaned.contains("/") || cleaned.contains("\\")) {
            throw new IllegalArgumentException("원본 파일명이 올바르지 않습니다.");
        }

        return cleaned;
    }

    private String extractExtension(String originalFileName) {
        int lastDotIndex = originalFileName.lastIndexOf(".");

        if (lastDotIndex < 0 || lastDotIndex == originalFileName.length() - 1) {
            return null;
        }

        return originalFileName.substring(lastDotIndex + 1).toLowerCase();
    }

    private String resolveUploadMimeType(MultipartFile multipartFile) {
        if (StringUtils.hasText(multipartFile.getContentType())) {
            return multipartFile.getContentType();
        }

        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private String normalizeYn(String value, String defaultValue) {
        String normalized = normalize(value);

        if (normalized == null) {
            return defaultValue;
        }

        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new IllegalArgumentException("activeYn은 Y 또는 N만 사용할 수 있습니다.");
        }

        return normalized;
    }

    private String normalizeYnNullable(String value) {
        String normalized = normalize(value);

        if (normalized == null) {
            return null;
        }

        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new IllegalArgumentException("activeYn은 Y 또는 N만 사용할 수 있습니다.");
        }

        return normalized;
    }

    public StoredFileService(
            StoredFileRepository storedFileRepository,
            FileStorageProperties fileStorageProperties
    ) {
        this.storedFileRepository = storedFileRepository;
        this.fileStorageProperties = fileStorageProperties;
    }

    public Page<ManualFileResponse> searchManualFiles(
            String activeYn,
            String searchKeyword,
            Pageable pageable
    ) {
        return storedFileRepository.searchManualFiles(
                normalizeYnNullable(activeYn),
                normalize(searchKeyword),
                pageable
        ).map(this::toManualFileResponse);
    }

    public ManualFileResponse getManualFileDetail(Long manualFileId) {
        StoredFile file = storedFileRepository.findManualFileById(manualFileId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 매뉴얼 파일입니다. manualFileId=" + manualFileId));

        return toManualFileResponse(file);
    }

    @Transactional
    public ManualFileCommandResponse uploadManualFile(
            MultipartFile multipartFile,
            String activeYn
    ) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new IllegalArgumentException("업로드할 파일은 필수입니다.");
        }

        String originalFileName = cleanOriginalFileName(multipartFile.getOriginalFilename());
        String extension = extractExtension(originalFileName);
        String fileUuid = UUID.randomUUID().toString();
        String storedFileName = extension == null
                ? fileUuid
                : fileUuid + "." + extension;

        String filePathKey = "MANUAL";
        String fileRelativePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));

        Path basePath = resolveBasePath(filePathKey);
        Path saveDirectory = basePath.resolve(fileRelativePath).normalize();

        if (!saveDirectory.startsWith(basePath)) {
            throw new IllegalArgumentException("허용되지 않은 파일 경로입니다.");
        }

        try {
            Files.createDirectories(saveDirectory);

            Path targetPath = saveDirectory.resolve(storedFileName).normalize();

            if (!targetPath.startsWith(saveDirectory)) {
                throw new IllegalArgumentException("허용되지 않은 파일명입니다.");
            }

            try (InputStream inputStream = multipartFile.getInputStream()) {
                Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException e) {
            throw new IllegalArgumentException("파일 저장 중 오류가 발생했습니다.");
        }

        StoredFile savedFile = storedFileRepository.save(
                StoredFile.createManualFile(
                        originalFileName,
                        storedFileName,
                        fileUuid,
                        extension,
                        filePathKey,
                        fileRelativePath,
                        multipartFile.getSize(),
                        resolveUploadMimeType(multipartFile),
                        normalizeYn(activeYn, "Y")
                )
        );

        return new ManualFileCommandResponse(savedFile.getFileId());
    }

    @Transactional
    public ManualFileCommandResponse updateManualFile(
            Long manualFileId,
            ManualFileUpdateRequest request
    ) {
        StoredFile file = storedFileRepository.findManualFileById(manualFileId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 매뉴얼 파일입니다. manualFileId=" + manualFileId));

        file.updateManualFile(
                normalize(request.originalFileName()),
                normalizeYnNullable(request.activeYn())
        );

        return new ManualFileCommandResponse(file.getFileId());
    }

    @Transactional
    public void deleteManualFile(Long manualFileId) {
        StoredFile file = storedFileRepository.findManualFileById(manualFileId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 매뉴얼 파일입니다. manualFileId=" + manualFileId));

        file.delete();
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