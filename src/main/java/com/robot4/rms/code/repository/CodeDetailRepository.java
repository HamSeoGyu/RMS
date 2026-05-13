package com.robot4.rms.code.repository;

import com.robot4.rms.code.entity.TbCodeDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CodeDetailRepository extends JpaRepository<TbCodeDtl, Integer> {

    /**
     * 특정 공통코드 그룹의 상세 코드 목록 조회
     *
     * 예:
     * /api/codes/DEVICE_STATUS
     * /api/codes/RENTAL_STATUS
     */
    @Query(value = """
            select
                d.code_dtl_id as codeDtlId,
                c.code_id as codeId,
                c.code_group_cd as codeGroupCd,
                c.code_group_name as codeGroupName,
                d.code_value_cd as codeValueCd,
                d.code_name as codeName,
                d.sort_order as sortOrder,
                d.remark as remark
            from tb_code c
            join tb_code_dtl d
              on d.code_id = c.code_id
             and d.deleted_yn = 'N'
             and d.active_yn = 'Y'
            where c.code_group_cd = :codeGroupCd
              and c.deleted_yn = 'N'
              and c.active_yn = 'Y'
            order by d.sort_order asc, d.code_dtl_id asc
            """, nativeQuery = true)
    List<CodeDetailRow> findCodeDetailsByCodeGroupCd(
            @Param("codeGroupCd") String codeGroupCd
    );
    boolean existsByCodeIdAndCodeValueCdAndDeletedYn(
            Integer codeId,
            String codeValueCd,
            String deletedYn
    );

    Optional<TbCodeDtl> findByCodeDtlIdAndDeletedYn(
            Integer codeDtlId,
            String deletedYn
    );

    List<TbCodeDtl> findByCodeIdAndDeletedYn(
            Integer codeId,
            String deletedYn
    );
}