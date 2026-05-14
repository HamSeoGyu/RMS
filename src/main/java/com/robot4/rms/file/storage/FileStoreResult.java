package com.robot4.rms.file.storage;

public record FileStoreResult(
        String originalFileName,
        String storedFileName,
        String fileUuid,
        String fileExtension,
        String filePathKey,
        String fileRelativePath,
        Long fileSizeBytes,
        String mimeType
) {
}