package com.robot4.rms.file.storage;

import com.robot4.rms.file.entity.StoredFile;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorage {

    FileStoreResult store(
            MultipartFile multipartFile,
            String filePathKey
    );

    FileLoadResult load(
            StoredFile file
    );

    void delete(
            FileStoreResult storeResult
    );
}