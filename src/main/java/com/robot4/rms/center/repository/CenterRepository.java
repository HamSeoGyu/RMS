package com.robot4.rms.center.repository;

import com.robot4.rms.center.entity.Center;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CenterRepository extends JpaRepository<Center, Integer> {

    Optional<Center> findByCenterIdAndDeletedYn(Integer centerId, String deletedYn);

    @Query(value = """
        select
            c.center_id          as centerId,
            c.center_name        as centerName,
            c.center_type_cd     as centerTypeCd,
            c.active_yn          as activeYn,
            pm.manager_id        as primaryManagerId,
            pm.manager_name      as primaryManagerName,
            pm.manager_phone     as primaryManagerPhone,
            c.address            as address,
            c.address_detail     as addressDetail,
            c.zip_code           as zipCode,
            c.center_head_name   as centerHeadName,
            c.representative_phone as representativePhone,
            c.representative_fax as representativeFax,
            c.created_at         as createdAt
        from center c
        left join center_manager pm
               on pm.center_id = c.center_id
              and pm.manager_type_cd = 'PRIMARY'
              and pm.deleted_yn = 'N'
              and pm.active_yn = 'Y'
        where c.deleted_yn = 'N'
          and (:rentalCompanyId is null or c.rental_company_id = :rentalCompanyId)
          and (:centerTypeCd is null or c.center_type_cd = :centerTypeCd)
          and (:headquartersYn is null or c.headquarters_yn = :headquartersYn)
          and (:activeYn is null or c.active_yn = :activeYn)
          and (:centerName is null or c.center_name like concat('%', :centerName, '%'))
          and (
                :searchKeyword is null
                or c.center_name like concat('%', :searchKeyword, '%')
                or c.address like concat('%', :searchKeyword, '%')
                or pm.manager_name like concat('%', :searchKeyword, '%')
              )
        order by c.center_id desc
        """,
            countQuery = """
        select count(*)
        from center c
        left join center_manager pm
               on pm.center_id = c.center_id
              and pm.manager_type_cd = 'PRIMARY'
              and pm.deleted_yn = 'N'
              and pm.active_yn = 'Y'
        where c.deleted_yn = 'N'
          and (:rentalCompanyId is null or c.rental_company_id = :rentalCompanyId)
          and (:centerTypeCd is null or c.center_type_cd = :centerTypeCd)
          and (:headquartersYn is null or c.headquarters_yn = :headquartersYn)
          and (:activeYn is null or c.active_yn = :activeYn)
          and (:centerName is null or c.center_name like concat('%', :centerName, '%'))
          and (
                :searchKeyword is null
                or c.center_name like concat('%', :searchKeyword, '%')
                or c.address like concat('%', :searchKeyword, '%')
                or pm.manager_name like concat('%', :searchKeyword, '%')
              )
        """,
            nativeQuery = true)
    Page<CenterListRow> searchCenters(
            @Param("rentalCompanyId") Integer rentalCompanyId,
            @Param("centerTypeCd") String centerTypeCd,
            @Param("headquartersYn") String headquartersYn,
            @Param("activeYn") String activeYn,
            @Param("centerName") String centerName,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );

    @Query("SELECT c FROM Center c WHERE c.centerId = :centerId AND c.deletedYn = 'N' AND c.activeYn = 'Y'")
    Optional<Center> findActiveById(@Param("centerId") Integer centerId);
}