package com.robot4.rms.file.service;

import com.robot4.rms.file.dto.ManualFileCommandResponse;
import com.robot4.rms.file.dto.ManualFileResponse;
import com.robot4.rms.file.dto.ManualFileUpdateRequest;
import com.robot4.rms.file.entity.StoredFile;
import com.robot4.rms.file.repository.StoredFileRepository;
import com.robot4.rms.file.storage.FileLoadResult;
import com.robot4.rms.file.storage.FileStorage;
import com.robot4.rms.file.storage.FileStoreResult;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import static com.robot4.rms.global.util.TextUtils.*;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class StoredFileService {

    private static final String FILE_CATEGORY_MANUAL = "MANUAL";
    private static final String FILE_PATH_KEY_MANUAL = "MANUAL";

    private final StoredFileRepository storedFileRepository;
    private final FileStorage fileStorage;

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

        FileLoadResult fileLoadResult = fileStorage.load(file);

        return new DownloadFile(
                fileLoadResult.resource(),
                file.getOriginalFileName(),
                fileLoadResult.mimeType(),
                file.getFileSizeBytes()
        );
    }

    private StoredFile storeFile(
            MultipartFile multipartFile,
            String fileCategoryCd,
            String filePathKey,
            String activeYn
    ) {
        FileStoreResult storeResult = fileStorage.store(
                multipartFile,
                filePathKey
        );

        registerFileCleanupAfterRollback(storeResult);

        return storedFileRepository.save(
                StoredFile.create(
                        fileCategoryCd,
                        storeResult.originalFileName(),
                        storeResult.storedFileName(),
                        storeResult.fileUuid(),
                        storeResult.fileExtension(),
                        storeResult.filePathKey(),
                        storeResult.fileRelativePath(),
                        storeResult.fileSizeBytes(),
                        storeResult.mimeType(),
                        normalizeYn(activeYn, "Y")
                )
        );
    }

    private void registerFileCleanupAfterRollback(FileStoreResult storeResult) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    fileStorage.delete(storeResult);
                }
            }
        });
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

    public record DownloadFile(
            Resource resource,
            String originalFileName,
            String mimeType,
            Long fileSizeBytes
    ) {
    }
}