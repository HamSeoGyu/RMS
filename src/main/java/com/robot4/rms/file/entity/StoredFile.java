package com.robot4.rms.file.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "file")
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

    protected StoredFile() {
    }

    public Long getFileId() {
        return fileId;
    }

    public String getFileCategoryCd() {
        return fileCategoryCd;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getStoredFileName() {
        return storedFileName;
    }

    public String getFileUuid() {
        return fileUuid;
    }

    public String getFileExtension() {
        return fileExtension;
    }

    public String getFilePathKey() {
        return filePathKey;
    }

    public String getFileRelativePath() {
        return fileRelativePath;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public String getMimeType() {
        return mimeType;
    }
}