package com.robot4.rms.file.dto;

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
}