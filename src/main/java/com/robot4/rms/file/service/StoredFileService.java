package com.robot4.rms.file.service;

import com.robot4.rms.file.config.FileStorageProperties;
import com.robot4.rms.file.dto.ManualFileCommandResponse;
import com.robot4.rms.file.dto.ManualFileResponse;
import com.robot4.rms.file.dto.ManualFileUpdateRequest;
import com.robot4.rms.file.entity.StoredFile;
import com.robot4.rms.file.repository.StoredFileRepository;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
import java.util.UUID;

import static com.robot4.rms.global.util.TextUtils.*;
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class StoredFileService {

    private static final String FILE_CATEGORY_MANUAL = "MANUAL";
    private static final String FILE_PATH_KEY_MANUAL = "MANUAL";

    private final StoredFileRepository storedFileRepository;
    private final FileStorageProperties fileStorageProperties;

    public Page<ManualFileResponse> searchManualFiles(
            String activeYn,
            String searchKeyword,
            Pageable pageable
    ) {
        return storedFileRepository.searchFiles(
                FILE_CATEGORY_MANUAL,
                normalizeYnNullable(activeYn),
                normalize(searchKeyword),
                pageable
        ).map(this::toManualFileResponse);
    }

    public ManualFileResponse getManualFileDetail(Long manualFileId) {
        StoredFile file = findManualFile(manualFileId);
        return toManualFileResponse(file);
    }

    @Transactional
    public ManualFileCommandResponse uploadManualFile(
            MultipartFile multipartFile,
            String activeYn
    ) {
        StoredFile savedFile = storeFile(
                multipartFile,
                FILE_CATEGORY_MANUAL,
                FILE_PATH_KEY_MANUAL,
                activeYn
        );

        return new ManualFileCommandResponse(savedFile.getFileId());
    }

    @Transactional
    public ManualFileCommandResponse updateManualFile(
            Long manualFileId,
            ManualFileUpdateRequest request
    ) {
        StoredFile file = findManualFile(manualFileId);

        file.updateMetadata(
                normalize(request.originalFileName()),
                normalizeYnNullable(request.activeYn())
        );

        return new ManualFileCommandResponse(file.getFileId());
    }

    @Transactional
    public void deleteManualFile(Long manualFileId) {
        StoredFile file = findManualFile(manualFileId);
        file.delete();
    }

    public DownloadFile getManualFile(Long manualFileId) {
        StoredFile file = storedFileRepository.findActiveById(manualFileId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FILE_NOT_FOUND, "manualFileId=" + manualFileId));

        if (!FILE_CATEGORY_MANUAL.equals(file.getFileCategoryCd())) {
            throw new BusinessException(ErrorCode.NOT_MANUAL_FILE, "manualFileId=" + manualFileId);
        }

        Path realFilePath = resolveRealFilePath(file);

        if (!Files.exists(realFilePath) || !Files.isRegularFile(realFilePath)) {
            throw new BusinessException(ErrorCode.FILE_NOT_EXISTS, "path=" + realFilePath);
        }

        try {
            Resource resource = new UrlResource(realFilePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new BusinessException(ErrorCode.FILE_NOT_READABLE, "manualFileId=" + manualFileId);
            }

            return new DownloadFile(
                    resource,
                    file.getOriginalFileName(),
                    resolveMimeType(file, realFilePath),
                    file.getFileSizeBytes()
            );
        } catch (MalformedURLException e) {
            throw new BusinessException(ErrorCode.INVALID_FILE_PATH, "manualFileId=" + manualFileId);
        }
    }

    /**
     * 실제 파일 저장 공통 메서드입니다.
     *
     * 현재는 매뉴얼 파일 업로드에서만 사용하지만,
     * 나중에 이미지, 센터 직인, AS 첨부파일 등이 필요해지면
     * fileCategoryCd와 filePathKey만 바꿔서 재사용할 수 있습니다.
     */
    private StoredFile storeFile(
            MultipartFile multipartFile,
            String fileCategoryCd,
            String filePathKey,
            String activeYn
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

        return storedFileRepository.save(
                StoredFile.create(
                        fileCategoryCd,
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
    }

    private StoredFile findManualFile(Long manualFileId) {
        return storedFileRepository.findFileByIdAndCategory(
                manualFileId,
                FILE_CATEGORY_MANUAL
        ).orElseThrow(() -> new BusinessException(ErrorCode.MANUAL_FILE_NOT_FOUND, "manualFileId=" + manualFileId));
    }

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

        return originalFileName.substring(lastDotIndex + 1).toLowerCase();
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

    public record DownloadFile(
            Resource resource,
            String originalFileName,
            String mimeType,
            Long fileSizeBytes
    ) {
    }
}