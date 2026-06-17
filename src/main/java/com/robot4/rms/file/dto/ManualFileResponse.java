package com.robot4.rms.file.dto;

import com.robot4.rms.file.entity.StoredFile;
import java.time.LocalDateTime;

public record ManualFileResponse(
        Long manualFileId,
        String fileCategoryCd,
        String originalFileName,
        String storedFileName,
        String fileUuid,
        String fileExtension,
        String filePathKey,
        String fileRelativePath,
        Long fileSizeBytes,
        String mimeType,
        String activeYn,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ManualFileResponse from(StoredFile file) {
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
}