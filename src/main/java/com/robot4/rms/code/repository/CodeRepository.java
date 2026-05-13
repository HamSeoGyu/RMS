package com.robot4.rms.code.repository;

import com.robot4.rms.code.entity.TbCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CodeRepository extends JpaRepository<TbCode, Integer> {

    /**
     * 공통코드 그룹 목록 조회
     *
     * 예:
     * DEVICE_STATUS
     * RENTAL_STATUS
     * APPROVAL_STATUS
     * EMERGENCY_TYPE
     */
    @Query(value = """
            select
                c.code_id as codeId,
                c.code_group_cd as codeGroupCd,
                c.code_group_name as codeGroupName,
                c.remark as remark
            from tb_code c
            where c.deleted_yn = 'N'
              and c.active_yn = 'Y'
            order by c.code_group_cd asc, c.code_id asc
            """, nativeQuery = true)
    List<CodeGroupRow> findCodeGroups();

    boolean existsByCodeGroupCdAndDeletedYn(
            String codeGroupCd,
            String deletedYn
    );

    Optional<TbCode> findByCodeIdAndDeletedYn(
            Integer codeId,
            String deletedYn
    );

    Optional<TbCode> findByCodeIdAndDeletedYnAndActiveYn(
            Integer codeId,
            String deletedYn,
            String activeYn
    );
}