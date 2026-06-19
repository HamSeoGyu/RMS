package com.robot4.rms.file.storage;

import com.robot4.rms.file.config.FileStorageProperties;
import com.robot4.rms.file.entity.StoredFile;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class LocalFileStorage implements FileStorage {

    private final FileStorageProperties fileStorageProperties;

    @Override
    public FileStoreResult store(
            MultipartFile multipartFile,
            String filePathKey
    ) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_REQUIRED);
        }

        String originalFileName = cleanOriginalFileName(multipartFile.getOriginalFilename());
        String extension = extractExtension(originalFileName);
        String fileUuid = UUID.randomUUID().toString();
        String storedFileName = extension == null
                ? fileUuid
                : fileUuid + "." + extension;

        String fileRelativePath = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));

        Path basePath = resolveBasePath(filePathKey);
        Path saveDirectory = basePath.resolve(fileRelativePath).normalize();

        if (!saveDirectory.startsWith(basePath)) {
            throw new BusinessException(ErrorCode.INVALID_FILE_PATH);
        }

        try {
            Files.createDirectories(saveDirectory);

            Path targetPath = saveDirectory.resolve(storedFileName).normalize();

            if (!targetPath.startsWith(saveDirectory)) {
                throw new BusinessException(ErrorCode.INVALID_FILE_NAME);
            }

            try (InputStream inputStream = multipartFile.getInputStream()) {
                Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.FILE_SAVE_FAILED);
        }

        return new FileStoreResult(
                originalFileName,
                storedFileName,
                fileUuid,
                extension,
                filePathKey,
                fileRelativePath,
                multipartFile.getSize(),
                resolveUploadMimeType(multipartFile)
        );
    }

    @Override
    public FileLoadResult load(StoredFile file) {
        Path realFilePath = resolveRealFilePath(file);

        if (!Files.exists(realFilePath) || !Files.isRegularFile(realFilePath)) {
            throw new BusinessException(ErrorCode.FILE_NOT_EXISTS, "path=" + realFilePath);
        }

        try {
            Resource resource = new UrlResource(realFilePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new BusinessException(ErrorCode.FILE_NOT_READABLE, "fileId=" + file.getFileId());
            }

            return new FileLoadResult(
                    resource,
                    resolveMimeType(file, realFilePath)
            );
        } catch (MalformedURLException e) {
            throw new BusinessException(ErrorCode.INVALID_FILE_PATH, "fileId=" + file.getFileId());
        }
    }

    @Override
    public void delete(FileStoreResult storeResult) {
        if (storeResult == null) {
            return;
        }

        try {
            Path basePath = resolveBasePath(storeResult.filePathKey());
            String relativePath = cleanRelativePath(storeResult.fileRelativePath());
            String storedFileName = requireStoredFileName(storeResult.storedFileName());

            Path targetPath = basePath
                    .resolve(relativePath)
                    .resolve(storedFileName)
                    .normalize();

            if (!targetPath.startsWith(basePath)) {
                // CRLF_INJECTION_LOGS: Path.toString()은 안전하지만 일관성을 위해 s() 적용
                log.warn("[파일 정리 실패] basePath 밖의 경로입니다. targetPath={}", s(targetPath.toString()));
                return;
            }

            boolean deleted = Files.deleteIfExists(targetPath);

            if (deleted) {
                log.info("[파일 정리 완료] path={}", s(targetPath.toString()));
            } else {
                log.warn("[파일 정리 생략] 실제 파일이 존재하지 않습니다. path={}", s(targetPath.toString()));
            }
        } catch (Exception e) {
            // CRLF_INJECTION_LOGS: storedFileName과 e.getMessage()를 s()로 sanitize
            log.warn("[파일 정리 실패] storedFileName={}, message={}",
                    s(storeResult.storedFileName()),
                    s(e.getMessage())
            );
        }
    }

    private String cleanOriginalFileName(String originalFileName) {
        String cleaned = StringUtils.cleanPath(originalFileName == null ? "" : originalFileName);

        if (!StringUtils.hasText(cleaned)) {
            throw new BusinessException(ErrorCode.ORIGINAL_FILE_NAME_REQUIRED);
        }

        if (cleaned.contains("..") || cleaned.contains("/") || cleaned.contains("\\")) {
            throw new BusinessException(ErrorCode.INVALID_ORIGINAL_FILE_NAME);
        }

        return cleaned;
    }

    private String extractExtension(String originalFileName) {
        int lastDotIndex = originalFileName.lastIndexOf(".");

        if (lastDotIndex < 0 || lastDotIndex == originalFileName.length() - 1) {
            return null;
        }

        // DM_CONVERT_CASE: Locale.ROOT 지정
        return originalFileName.substring(lastDotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String resolveUploadMimeType(MultipartFile multipartFile) {
        if (StringUtils.hasText(multipartFile.getContentType())) {
            return multipartFile.getContentType();
        }

        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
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
            throw new BusinessException(ErrorCode.INVALID_FILE_PATH);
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
            throw new BusinessException(ErrorCode.FILE_BASE_PATH_NOT_CONFIGURED);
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
            throw new BusinessException(ErrorCode.STORED_FILE_NAME_REQUIRED);
        }

        String normalized = storedFileName.trim();

        if (normalized.contains("..") || normalized.contains("/") || normalized.contains("\\")) {
            throw new BusinessException(ErrorCode.INVALID_STORED_FILE_NAME);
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

    /**
     * CRLF_INJECTION_LOGS 방어 — 외부 수신 문자열을 로그에 출력하기 전에 개행/탭 문자를 '_'로 치환.
     */
    private String s(String input) {
        if (input == null) return "";
        return input.replaceAll("[\r\n\t]", "_");
    }
}