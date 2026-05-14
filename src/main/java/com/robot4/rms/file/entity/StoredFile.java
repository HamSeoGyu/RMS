package com.robot4.rms.file.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "file")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StoredFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "file_id")
    private Long fileId;

    @Column(name = "file_category_cd", nullable = false, length = 30)
    private String fileCategoryCd;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "stored_file_name", nullable = false, length = 255)
    private String storedFileName;

    @Column(name = "file_uuid", nullable = false, length = 100)
    private String fileUuid;

    @Column(name = "file_extension", length = 20)
    private String fileExtension;

    @Column(name = "file_path_key", nullable = false, length = 50)
    private String filePathKey;

    @Column(name = "file_relative_path", length = 500)
    private String fileRelativePath;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "mime_type", length = 100)
    private String mimeType;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    public static StoredFile create(
            String fileCategoryCd,
            String originalFileName,
            String storedFileName,
            String fileUuid,
            String fileExtension,
            String filePathKey,
            String fileRelativePath,
            Long fileSizeBytes,
            String mimeType,
            String activeYn
    ) {
        StoredFile file = new StoredFile();

        LocalDateTime now = LocalDateTime.now();

        file.fileCategoryCd = fileCategoryCd;
        file.originalFileName = originalFileName;
        file.storedFileName = storedFileName;
        file.fileUuid = fileUuid;
        file.fileExtension = fileExtension;
        file.filePathKey = filePathKey;
        file.fileRelativePath = fileRelativePath;
        file.fileSizeBytes = fileSizeBytes;
        file.mimeType = mimeType;
        file.createdAt = now;
        file.updatedAt = now;
        file.deletedYn = "N";
        file.activeYn = activeYn == null ? "Y" : activeYn;

        return file;
    }

    public void updateMetadata(
            String originalFileName,
            String activeYn
    ) {
        if (originalFileName != null) {
            this.originalFileName = originalFileName;
        }

        if (activeYn != null) {
            this.activeYn = activeYn;
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}