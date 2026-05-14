package com.robot4.rms.file.repository;

import com.robot4.rms.file.entity.StoredFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    @Query("""
            select f
            from StoredFile f
            where f.fileCategoryCd = :fileCategoryCd
              and f.deletedYn = 'N'
              and (:activeYn is null or f.activeYn = :activeYn)
              and (
                    :searchKeyword is null
                    or f.originalFileName like concat('%', :searchKeyword, '%')
                    or f.storedFileName like concat('%', :searchKeyword, '%')
                    or f.fileExtension like concat('%', :searchKeyword, '%')
                    or f.mimeType like concat('%', :searchKeyword, '%')
                  )
            order by f.fileId desc
            """)
    Page<StoredFile> searchFiles(
            @Param("fileCategoryCd") String fileCategoryCd,
            @Param("activeYn") String activeYn,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );

    @Query("""
            select f
            from StoredFile f
            where f.fileId = :fileId
              and f.fileCategoryCd = :fileCategoryCd
              and f.deletedYn = 'N'
            """)
    Optional<StoredFile> findFileByIdAndCategory(
            @Param("fileId") Long fileId,
            @Param("fileCategoryCd") String fileCategoryCd
    );
}