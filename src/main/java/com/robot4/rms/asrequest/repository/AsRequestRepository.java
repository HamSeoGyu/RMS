package com.robot4.rms.asrequest.repository;

import com.robot4.rms.asrequest.entity.AsRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

public interface AsRequestRepository extends JpaRepository<AsRequest, Long> {

    @Query(value = """
            select
                ar.as_id as asId,
                ar.device_id as deviceId,
                d.device_no as deviceNo,
                u.user_id as userId,
                u.user_name as userName,
                (
                    select max(dr.received_at)
                    from device_rental dr
                    where dr.device_id = ar.device_id
                      and dr.user_id = ar.user_id
                      and dr.deleted_yn = 'N'
                      and dr.active_yn = 'Y'
                ) as rentalReceivedAt,
                ar.request_status_cd as requestStatusCd,
                ar.request_type_cd as requestTypeCd,
                ar.received_at as receivedAt,
                ar.request_detail as requestDetail,
                ar.check_manager_name_snapshot as checkManagerNameSnapshot,
                ar.checked_at as checkedAt,
                ar.process_result_detail as processResultDetail,
                ar.repair_manager_name_snapshot as repairManagerNameSnapshot,
                ar.completed_at as completedAt,
                ar.symptom as symptom
            from as_request ar
            join device d on d.device_id = ar.device_id
            join app_user u on u.user_id = ar.user_id
            where ar.device_id = :deviceId
              and ar.deleted_yn = 'N'
              and ar.active_yn = 'Y'
            order by ar.received_at desc, ar.as_id desc
            """, nativeQuery = true)
    List<AsHistoryRow> findAsHistoryByDeviceId(@Param("deviceId") Integer deviceId);

    @Query(value = """
        select
            ar.as_id as asId,
            ar.device_id as deviceId,
            d.device_no as deviceNo,
            d.sent_to_center_at as sentToCenterAt,
            m.model_id as modelId,
            m.model_name as modelName,
            mv.model_version_id as modelVersionId,
            mv.model_version as modelVersion,
            ar.user_id as userId,
            u.user_name as userName,
            ar.center_id as centerId,
            c.center_name as centerName,
            ar.check_manager_id as checkManagerId,
            ar.check_manager_name_snapshot as checkManagerNameSnapshot,
            ar.repair_manager_id as repairManagerId,
            ar.repair_manager_name_snapshot as repairManagerNameSnapshot,
            ar.request_type_cd as requestTypeCd,
            ar.request_status_cd as requestStatusCd,
            ar.received_at as receivedAt,
            ar.checked_at as checkedAt,
            ar.picked_up_at as pickedUpAt,
            ar.completed_at as completedAt,
            ar.sent_to_management_company_at as sentToManagementCompanyAt,
            ar.reshipped_at as reshippedAt,
            ar.symptom as symptom,
            ar.request_detail as requestDetail,
            ar.process_result_detail as processResultDetail,
            ar.remark as remark,
            ar.active_yn as activeYn,
            ar.created_at as createdAt,
            ar.updated_at as updatedAt
        from as_request ar
        join device d on d.device_id = ar.device_id
        join device_model_version mv on mv.model_version_id = d.model_version_id
        join device_model m on m.model_id = mv.model_id
        join app_user u on u.user_id = ar.user_id
        join center c on c.center_id = ar.center_id
        where ar.deleted_yn = 'N'
          and (:deviceId is null or ar.device_id = :deviceId)
          and (:userId is null or ar.user_id = :userId)
          and (:centerId is null or ar.center_id = :centerId)
          and (:requestTypeCd is null or ar.request_type_cd = :requestTypeCd)
          and (:requestStatusCd is null or ar.request_status_cd = :requestStatusCd)
          and (:receivedFrom is null or ar.received_at >= :receivedFrom)
          and (:receivedTo is null or ar.received_at <= :receivedTo)
          and (
                :searchKeyword is null
                or d.device_no like concat('%', :searchKeyword, '%')
                or u.user_name like concat('%', :searchKeyword, '%')
                or c.center_name like concat('%', :searchKeyword, '%')
                or m.model_name like concat('%', :searchKeyword, '%')
                or ar.symptom like concat('%', :searchKeyword, '%')
                or ar.request_detail like concat('%', :searchKeyword, '%')
              )
        order by ar.received_at desc, ar.as_id desc
        """,
            countQuery = """
        select count(*)
        from as_request ar
        join device d on d.device_id = ar.device_id
        join device_model_version mv on mv.model_version_id = d.model_version_id
        join device_model m on m.model_id = mv.model_id
        join app_user u on u.user_id = ar.user_id
        join center c on c.center_id = ar.center_id
        where ar.deleted_yn = 'N'
          and (:deviceId is null or ar.device_id = :deviceId)
          and (:userId is null or ar.user_id = :userId)
          and (:centerId is null or ar.center_id = :centerId)
          and (:requestTypeCd is null or ar.request_type_cd = :requestTypeCd)
          and (:requestStatusCd is null or ar.request_status_cd = :requestStatusCd)
          and (:receivedFrom is null or ar.received_at >= :receivedFrom)
          and (:receivedTo is null or ar.received_at <= :receivedTo)
          and (
                :searchKeyword is null
                or d.device_no like concat('%', :searchKeyword, '%')
                or u.user_name like concat('%', :searchKeyword, '%')
                or c.center_name like concat('%', :searchKeyword, '%')
                or m.model_name like concat('%', :searchKeyword, '%')
                or ar.symptom like concat('%', :searchKeyword, '%')
                or ar.request_detail like concat('%', :searchKeyword, '%')
              )
        """,
            nativeQuery = true)
    Page<AsRequestRow> searchAsRequests(
            @Param("deviceId") Integer deviceId,
            @Param("userId") Integer userId,
            @Param("centerId") Integer centerId,
            @Param("requestTypeCd") String requestTypeCd,
            @Param("requestStatusCd") String requestStatusCd,
            @Param("searchKeyword") String searchKeyword,
            @Param("receivedFrom") LocalDateTime receivedFrom,
            @Param("receivedTo") LocalDateTime receivedTo,
            Pageable pageable
    );

    @Query(value = """
        select
            ar.as_id as asId,
            ar.device_id as deviceId,
            d.device_no as deviceNo,
            d.sent_to_center_at as sentToCenterAt,
            m.model_id as modelId,
            m.model_name as modelName,
            mv.model_version_id as modelVersionId,
            mv.model_version as modelVersion,
            ar.user_id as userId,
            u.user_name as userName,
            ar.center_id as centerId,
            c.center_name as centerName,
            ar.check_manager_id as checkManagerId,
            ar.check_manager_name_snapshot as checkManagerNameSnapshot,
            ar.repair_manager_id as repairManagerId,
            ar.repair_manager_name_snapshot as repairManagerNameSnapshot,
            ar.request_type_cd as requestTypeCd,
            ar.request_status_cd as requestStatusCd,
            ar.received_at as receivedAt,
            ar.checked_at as checkedAt,
            ar.picked_up_at as pickedUpAt,
            ar.completed_at as completedAt,
            ar.sent_to_management_company_at as sentToManagementCompanyAt,
            ar.reshipped_at as reshippedAt,
            ar.symptom as symptom,
            ar.request_detail as requestDetail,
            ar.process_result_detail as processResultDetail,
            ar.remark as remark,
            ar.active_yn as activeYn,
            ar.created_at as createdAt,
            ar.updated_at as updatedAt
        from as_request ar
        join device d on d.device_id = ar.device_id
        join device_model_version mv on mv.model_version_id = d.model_version_id
        join device_model m on m.model_id = mv.model_id
        join app_user u on u.user_id = ar.user_id
        join center c on c.center_id = ar.center_id
        where ar.as_id = :asId
          and ar.deleted_yn = 'N'
        """, nativeQuery = true)
    Optional<AsRequestRow> findAsRequestDetailById(@Param("asId") Long asId);

    @Query("""
        select ar
        from AsRequest ar
        where ar.asId = :asId
          and ar.deletedYn = 'N'
        """)
    Optional<AsRequest> findActiveById(@Param("asId") Long asId);

    @Query(value = """
        select
            c.center_id as centerId,
            c.center_name as centerName,
            (
                select count(*)
                from device d
                where d.center_id = c.center_id
                  and d.deleted_yn = 'N'
                  and d.active_yn = 'Y'
            ) as deviceCount,
            (
                select count(*)
                from as_request ar
                where ar.center_id = c.center_id
                  and ar.deleted_yn = 'N'
                  and ar.active_yn = 'Y'
            ) as asTotalCount,
            (
                select count(*)
                from as_request ar
                where ar.center_id = c.center_id
                  and ar.request_status_cd = 'RECEIVED'
                  and ar.deleted_yn = 'N'
                  and ar.active_yn = 'Y'
            ) as asReceivedCount,
            (
                select count(*)
                from as_request ar
                where ar.center_id = c.center_id
                  and ar.request_status_cd in ('CHECKED', 'PICKED_UP', 'SENT_MC', 'REPAIRING', 'HOLD')
                  and ar.deleted_yn = 'N'
                  and ar.active_yn = 'Y'
            ) as asInProgressCount
        from center c
        where c.deleted_yn = 'N'
          and c.active_yn = 'Y'
          and (:searchKeyword is null or c.center_name like concat('%', :searchKeyword, '%'))
        order by c.center_name asc
        """, nativeQuery = true)
    List<AsCountByCenterRow> countAsByCenter(@Param("searchKeyword") String searchKeyword);
}