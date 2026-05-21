package com.robot4.rms.centermanager.repository;

import com.robot4.rms.centermanager.entity.CenterManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CenterManagerRepository extends JpaRepository<CenterManager, Integer> {

    Optional<CenterManager> findByManagerIdAndDeletedYn(Integer managerId, String deletedYn);

    @Query(value = """
        select
            m.manager_id        as managerId,
            m.center_id         as centerId,
            c.center_name       as centerName,
            m.manager_name      as managerName,
            m.manager_role      as managerRole,
            m.manager_type_cd   as managerTypeCd,
            m.manager_phone     as managerPhone,
            m.manager_email     as managerEmail,
            m.active_yn         as activeYn,
            m.created_at        as createdAt
        from center_manager m
        left join center c on c.center_id = m.center_id
        where m.deleted_yn = 'N'
          and (:centerId is null or m.center_id = :centerId)
          and (:activeYn is null or m.active_yn = :activeYn)
          and (:managerTypeCd is null or m.manager_type_cd = :managerTypeCd)
          and (
                :searchKeyword is null
                or m.manager_name like concat('%', :searchKeyword, '%')
                or m.manager_phone like concat('%', :searchKeyword, '%')
                or m.manager_email like concat('%', :searchKeyword, '%')
                or c.center_name like concat('%', :searchKeyword, '%')
              )
        order by m.sort_order asc, m.created_at desc
        """,
            countQuery = """
        select count(*)
        from center_manager m
        left join center c on c.center_id = m.center_id
        where m.deleted_yn = 'N'
          and (:centerId is null or m.center_id = :centerId)
          and (:activeYn is null or m.active_yn = :activeYn)
          and (:managerTypeCd is null or m.manager_type_cd = :managerTypeCd)
          and (
                :searchKeyword is null
                or m.manager_name like concat('%', :searchKeyword, '%')
                or m.manager_phone like concat('%', :searchKeyword, '%')
                or m.manager_email like concat('%', :searchKeyword, '%')
                or c.center_name like concat('%', :searchKeyword, '%')
              )
        """,
            nativeQuery = true)
    Page<CenterManagerListRow> searchManagers(
            @Param("centerId") Integer centerId,
            @Param("activeYn") String activeYn,
            @Param("managerTypeCd") String managerTypeCd,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );

    @Query("""
        select m
        from CenterManager m
        where m.centerId = :centerId
          and m.managerTypeCd = 'PRIMARY'
          and m.deletedYn = 'N'
          and m.activeYn = 'Y'
          and (:excludeManagerId is null or m.managerId <> :excludeManagerId)
        """)
    Optional<CenterManager> findActivePrimaryByCenterId(
            @Param("centerId") Integer centerId,
            @Param("excludeManagerId") Integer excludeManagerId
    );
}