package com.robot4.rms.file.repository;

import com.robot4.rms.file.entity.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {

    @Query("""
            select f
            from StoredFile f
            where f.fileId = :fileId
              and f.deletedYn = 'N'
              and f.activeYn = 'Y'
            """)
    Optional<StoredFile> findActiveById(@Param("fileId") Long fileId);
}