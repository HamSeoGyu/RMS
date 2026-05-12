package com.robot4.rms.asrequest.repository;

import com.robot4.rms.asrequest.entity.AsRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}