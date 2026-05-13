package com.robot4.rms.biometric.repository;

import com.robot4.rms.biometric.entity.BiometricLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BiometricRepository extends JpaRepository<BiometricLog, Long> {

    /**
     * 디바이스 사용 생체 정보 왼쪽 패널:
     * 모델별 총수량 / 사용중 수량 조회
     */
    @Query(value = """
            select
                m.model_id as modelId,
                m.model_name as modelName,
                count(d.device_id) as totalDeviceCount,
                sum(case when bcs.wearing_yn = 'Y' then 1 else 0 end) as usingDeviceCount
            from device_model m
            join device_model_version mv
              on mv.model_id = m.model_id
             and mv.deleted_yn = 'N'
             and mv.active_yn = 'Y'
            join device d
              on d.model_version_id = mv.model_version_id
             and d.deleted_yn = 'N'
             and d.active_yn = 'Y'
            left join biometric_current_status bcs
              on bcs.device_id = d.device_id
             and bcs.deleted_yn = 'N'
             and bcs.active_yn = 'Y'
            where m.deleted_yn = 'N'
              and m.active_yn = 'Y'
              and (
                    :searchKeyword is null
                    or m.model_name like concat('%', :searchKeyword, '%')
                  )
            group by m.model_id, m.model_name
            order by m.model_name asc
            """, nativeQuery = true)
    List<BiometricModelCountRow> countByModel(@Param("searchKeyword") String searchKeyword);

    /**
     * 디바이스 사용 생체 정보 오른쪽 그리드 목록 조회
     */
    @Query(
            value = """
                    select
                        d.device_id as deviceId,
                        d.device_no as deviceNo,
                        c.center_id as centerId,
                        c.center_name as centerName,
                        m.model_id as modelId,
                        m.model_name as modelName,
                        coalesce(bcs.battery_level, d.battery_level) as batteryLevel,
                        u.user_id as userId,
                        u.user_name as userName,
                    
                        date_format(bcs.last_received_at, '%Y-%m-%d') as recentUseDate,
                        date_format(bcs.last_received_at, '%H:%i:%s') as recentUseTime,
                    
                        today_log.daily_usage_mins as dailyUsageMins,
                        today_log.avg_resp_rate as avgRespRate,
                        today_log.daily_steps as dailySteps,
                    
                        total_log.total_usage_mins as totalUsageMins,
                        total_log.total_steps as totalSteps,
                    
                        el.emergency_type_cd as emergencyTypeCd,
                        el.occurred_at as emergencyOccurredAt,
                    
                        bcs.last_received_at as lastReceivedAt,
                        bcs.location_address as locationAddress,
                        bcs.latitude as latitude,
                        bcs.longitude as longitude
                    
                    from device d
                    join center c
                      on c.center_id = d.center_id
                     and c.deleted_yn = 'N'
                     and c.active_yn = 'Y'
                    join device_model_version mv
                      on mv.model_version_id = d.model_version_id
                     and mv.deleted_yn = 'N'
                     and mv.active_yn = 'Y'
                    join device_model m
                      on m.model_id = mv.model_id
                     and m.deleted_yn = 'N'
                     and m.active_yn = 'Y'
                    left join biometric_current_status bcs
                      on bcs.device_id = d.device_id
                     and bcs.deleted_yn = 'N'
                     and bcs.active_yn = 'Y'
                    left join app_user u
                      on u.user_id = bcs.user_id
                     and u.deleted_yn = 'N'
                     and u.active_yn = 'Y'
                    left join biometric_log today_log
                      on today_log.device_id = d.device_id
                     and today_log.user_id = bcs.user_id
                     and today_log.log_date = current_date()
                     and today_log.deleted_yn = 'N'
                     and today_log.active_yn = 'Y'
                    left join (
                        select
                            bl.device_id,
                            bl.user_id,
                            sum(bl.daily_usage_mins) as total_usage_mins,
                            sum(bl.daily_steps) as total_steps
                        from biometric_log bl
                        where bl.deleted_yn = 'N'
                          and bl.active_yn = 'Y'
                        group by bl.device_id, bl.user_id
                    ) total_log
                      on total_log.device_id = d.device_id
                     and total_log.user_id = bcs.user_id
                    left join emergency_log el
                      on el.emergency_log_id = (
                            select el2.emergency_log_id
                            from emergency_log el2
                            where el2.device_id = d.device_id
                              and el2.deleted_yn = 'N'
                              and el2.active_yn = 'Y'
                            order by el2.occurred_at desc, el2.emergency_log_id desc
                            limit 1
                         )
                    where d.deleted_yn = 'N'
                      and d.active_yn = 'Y'
                      and (:modelId is null or m.model_id = :modelId)
                      and (:centerId is null or c.center_id = :centerId)
                      and (:wearingYn is null or bcs.wearing_yn = :wearingYn)
                      and (
                            :searchKeyword is null
                            or c.center_name like concat('%', :searchKeyword, '%')
                            or d.device_no like concat('%', :searchKeyword, '%')
                            or m.model_name like concat('%', :searchKeyword, '%')
                            or u.user_name like concat('%', :searchKeyword, '%')
                          )
                    """,
            countQuery = """
                    select count(*)
                    from device d
                    join center c
                      on c.center_id = d.center_id
                     and c.deleted_yn = 'N'
                     and c.active_yn = 'Y'
                    join device_model_version mv
                      on mv.model_version_id = d.model_version_id
                     and mv.deleted_yn = 'N'
                     and mv.active_yn = 'Y'
                    join device_model m
                      on m.model_id = mv.model_id
                     and m.deleted_yn = 'N'
                     and m.active_yn = 'Y'
                    left join biometric_current_status bcs
                      on bcs.device_id = d.device_id
                     and bcs.deleted_yn = 'N'
                     and bcs.active_yn = 'Y'
                    left join app_user u
                      on u.user_id = bcs.user_id
                     and u.deleted_yn = 'N'
                     and u.active_yn = 'Y'
                    where d.deleted_yn = 'N'
                      and d.active_yn = 'Y'
                      and (:modelId is null or m.model_id = :modelId)
                      and (:centerId is null or c.center_id = :centerId)
                      and (:wearingYn is null or bcs.wearing_yn = :wearingYn)
                      and (
                            :searchKeyword is null
                            or c.center_name like concat('%', :searchKeyword, '%')
                            or d.device_no like concat('%', :searchKeyword, '%')
                            or m.model_name like concat('%', :searchKeyword, '%')
                            or u.user_name like concat('%', :searchKeyword, '%')
                          )
                    """,
            nativeQuery = true
    )
    Page<BiometricDashboardRow> searchBiometrics(
            @Param("modelId") Integer modelId,
            @Param("centerId") Integer centerId,
            @Param("wearingYn") String wearingYn,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );
    @Query(
            value = """
                select
                    c.center_id as centerId,
                    c.center_name as centerName,

                    d.device_id as deviceId,
                    d.device_no as deviceNo,

                    m.model_id as modelId,
                    m.model_name as modelName,

                    mv.model_version_id as modelVersionId,
                    mv.model_version as modelVersion,

                    coalesce(bcs.battery_level, d.battery_level) as batteryLevel,

                    u.user_id as userId,
                    u.user_name as userName,

                    date_format(bcs.last_received_at, '%Y-%m-%d') as recentUseDate,
                    date_format(bcs.last_received_at, '%H:%i:%s') as recentUseTime,

                    today_log.daily_usage_mins as dailyUsageMins,
                    today_log.avg_resp_rate as avgRespRate,
                    today_log.daily_steps as dailySteps,

                    total_log.total_usage_mins as totalUsageMins,
                    total_log.total_steps as totalSteps,

                    el.emergency_type_cd as emergencyTypeCd,
                    coalesce(ecd.code_name, el.emergency_type_cd) as emergencyTypeName,
                    el.occurred_at as emergencyOccurredAt,

                    bcs.last_received_at as lastReceivedAt,

                    bcs.location_address as locationAddress,
                    bcs.latitude as latitude,
                    bcs.longitude as longitude

                from device d
                join center c
                  on c.center_id = d.center_id
                 and c.deleted_yn = 'N'
                 and c.active_yn = 'Y'
                join device_model_version mv
                  on mv.model_version_id = d.model_version_id
                 and mv.deleted_yn = 'N'
                 and mv.active_yn = 'Y'
                join device_model m
                  on m.model_id = mv.model_id
                 and m.deleted_yn = 'N'
                 and m.active_yn = 'Y'

                left join biometric_current_status bcs
                  on bcs.device_id = d.device_id
                 and bcs.deleted_yn = 'N'
                 and bcs.active_yn = 'Y'

                left join app_user u
                  on u.user_id = bcs.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'

                left join biometric_log today_log
                  on today_log.device_id = d.device_id
                 and today_log.user_id = bcs.user_id
                 and today_log.log_date = current_date()
                 and today_log.deleted_yn = 'N'
                 and today_log.active_yn = 'Y'

                left join (
                    select
                        bl.device_id,
                        bl.user_id,
                        sum(bl.daily_usage_mins) as total_usage_mins,
                        sum(bl.daily_steps) as total_steps
                    from biometric_log bl
                    where bl.deleted_yn = 'N'
                      and bl.active_yn = 'Y'
                    group by bl.device_id, bl.user_id
                ) total_log
                  on total_log.device_id = d.device_id
                 and total_log.user_id = bcs.user_id

                left join emergency_log el
                  on el.emergency_log_id = (
                        select el2.emergency_log_id
                        from emergency_log el2
                        where el2.device_id = d.device_id
                          and (
                                bcs.user_id is null
                                or el2.user_id = bcs.user_id
                              )
                          and el2.deleted_yn = 'N'
                          and el2.active_yn = 'Y'
                        order by el2.occurred_at desc, el2.emergency_log_id desc
                        limit 1
                     )

                left join tb_code ec
                  on ec.code_group_cd = 'EMERGENCY_TYPE'
                 and ec.deleted_yn = 'N'
                 and ec.active_yn = 'Y'

                left join tb_code_dtl ecd
                  on ecd.code_id = ec.code_id
                 and ecd.code_value_cd = el.emergency_type_cd
                 and ecd.deleted_yn = 'N'
                 and ecd.active_yn = 'Y'

                where d.deleted_yn = 'N'
                  and d.active_yn = 'Y'
                  and (:modelId is null or m.model_id = :modelId)
                  and (:centerId is null or c.center_id = :centerId)
                  and (:wearingYn is null or bcs.wearing_yn = :wearingYn)
                  and (
                        :searchKeyword is null
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                        or u.user_name like concat('%', :searchKeyword, '%')
                      )
                order by bcs.last_received_at desc, d.device_id desc
                """,
            countQuery = """
                select count(*)
                from device d
                join center c
                  on c.center_id = d.center_id
                 and c.deleted_yn = 'N'
                 and c.active_yn = 'Y'
                join device_model_version mv
                  on mv.model_version_id = d.model_version_id
                 and mv.deleted_yn = 'N'
                 and mv.active_yn = 'Y'
                join device_model m
                  on m.model_id = mv.model_id
                 and m.deleted_yn = 'N'
                 and m.active_yn = 'Y'
                left join biometric_current_status bcs
                  on bcs.device_id = d.device_id
                 and bcs.deleted_yn = 'N'
                 and bcs.active_yn = 'Y'
                left join app_user u
                  on u.user_id = bcs.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'
                where d.deleted_yn = 'N'
                  and d.active_yn = 'Y'
                  and (:modelId is null or m.model_id = :modelId)
                  and (:centerId is null or c.center_id = :centerId)
                  and (:wearingYn is null or bcs.wearing_yn = :wearingYn)
                  and (
                        :searchKeyword is null
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                        or u.user_name like concat('%', :searchKeyword, '%')
                      )
                """,
            nativeQuery = true
    )
    Page<BiometricDashboardRow> searchBiometricDashboard(
            @Param("modelId") Integer modelId,
            @Param("centerId") Integer centerId,
            @Param("wearingYn") String wearingYn,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );
    @Query(
            value = """
                select
                    c.center_id as centerId,
                    c.center_name as centerName,

                    d.device_id as deviceId,
                    d.device_no as deviceNo,

                    m.model_id as modelId,
                    m.model_name as modelName,

                    mv.model_version_id as modelVersionId,
                    mv.model_version as modelVersion,

                    bcs.rental_id as rentalId,

                    u.user_id as userId,
                    u.user_name as userName,

                    bcs.battery_level as batteryLevel,
                    bcs.wearing_yn as wearingYn,

                    bcs.resp_rate as respRate,
                    bcs.heart_rate as heartRate,
                    bcs.step_count as stepCount,

                    bcs.latitude as latitude,
                    bcs.longitude as longitude,
                    bcs.location_address as locationAddress,

                    bcs.last_received_at as lastReceivedAt,
                    bcs.created_at as createdAt,
                    bcs.updated_at as updatedAt

                from biometric_current_status bcs

                join device d
                  on d.device_id = bcs.device_id
                 and d.deleted_yn = 'N'
                 and d.active_yn = 'Y'

                join center c
                  on c.center_id = d.center_id
                 and c.deleted_yn = 'N'
                 and c.active_yn = 'Y'

                join device_model_version mv
                  on mv.model_version_id = d.model_version_id
                 and mv.deleted_yn = 'N'
                 and mv.active_yn = 'Y'

                join device_model m
                  on m.model_id = mv.model_id
                 and m.deleted_yn = 'N'
                 and m.active_yn = 'Y'

                left join app_user u
                  on u.user_id = bcs.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'

                where bcs.deleted_yn = 'N'
                  and bcs.active_yn = 'Y'
                  and (:centerId is null or c.center_id = :centerId)
                  and (:modelId is null or m.model_id = :modelId)
                  and (:userId is null or u.user_id = :userId)
                  and (:wearingYn is null or bcs.wearing_yn = :wearingYn)
                  and (
                        :searchKeyword is null
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                        or u.user_name like concat('%', :searchKeyword, '%')
                        or cast(u.user_id as char) like concat('%', :searchKeyword, '%')
                      )
                order by bcs.last_received_at desc, bcs.device_id desc
                """,
            countQuery = """
                select count(*)
                from biometric_current_status bcs

                join device d
                  on d.device_id = bcs.device_id
                 and d.deleted_yn = 'N'
                 and d.active_yn = 'Y'

                join center c
                  on c.center_id = d.center_id
                 and c.deleted_yn = 'N'
                 and c.active_yn = 'Y'

                join device_model_version mv
                  on mv.model_version_id = d.model_version_id
                 and mv.deleted_yn = 'N'
                 and mv.active_yn = 'Y'

                join device_model m
                  on m.model_id = mv.model_id
                 and m.deleted_yn = 'N'
                 and m.active_yn = 'Y'

                left join app_user u
                  on u.user_id = bcs.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'

                where bcs.deleted_yn = 'N'
                  and bcs.active_yn = 'Y'
                  and (:centerId is null or c.center_id = :centerId)
                  and (:modelId is null or m.model_id = :modelId)
                  and (:userId is null or u.user_id = :userId)
                  and (:wearingYn is null or bcs.wearing_yn = :wearingYn)
                  and (
                        :searchKeyword is null
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                        or u.user_name like concat('%', :searchKeyword, '%')
                        or cast(u.user_id as char) like concat('%', :searchKeyword, '%')
                      )
                """,
            nativeQuery = true
    )
    Page<BiometricCurrentStatusRow> searchCurrentStatuses(
            @Param("centerId") Integer centerId,
            @Param("modelId") Integer modelId,
            @Param("userId") Integer userId,
            @Param("wearingYn") String wearingYn,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );
    @Query(
            value = """
                select
                    bl.log_id as logId,

                    u.user_id as userId,
                    u.user_name as userName,

                    d.device_id as deviceId,
                    d.device_no as deviceNo,

                    bl.rental_id as rentalId,

                    c.center_id as centerId,
                    c.center_name as centerName,

                    m.model_id as modelId,
                    m.model_name as modelName,

                    mv.model_version_id as modelVersionId,
                    mv.model_version as modelVersion,

                    bl.log_date as logDate,

                    bl.daily_usage_mins as dailyUsageMins,
                    bl.avg_resp_rate as avgRespRate,
                    bl.daily_steps as dailySteps,

                    bl.remark as remark,

                    bl.created_at as createdAt,
                    bl.updated_at as updatedAt

                from biometric_log bl

                join app_user u
                  on u.user_id = bl.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'

                join device d
                  on d.device_id = bl.device_id
                 and d.deleted_yn = 'N'
                 and d.active_yn = 'Y'

                join center c
                  on c.center_id = d.center_id
                 and c.deleted_yn = 'N'
                 and c.active_yn = 'Y'

                join device_model_version mv
                  on mv.model_version_id = d.model_version_id
                 and mv.deleted_yn = 'N'
                 and mv.active_yn = 'Y'

                join device_model m
                  on m.model_id = mv.model_id
                 and m.deleted_yn = 'N'
                 and m.active_yn = 'Y'

                where bl.user_id = :userId
                  and bl.deleted_yn = 'N'
                  and bl.active_yn = 'Y'
                  and (
                        :searchKeyword is null
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                      )
                order by bl.log_date desc, bl.log_id desc
                """,
            countQuery = """
                select count(*)
                from biometric_log bl

                join app_user u
                  on u.user_id = bl.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'

                join device d
                  on d.device_id = bl.device_id
                 and d.deleted_yn = 'N'
                 and d.active_yn = 'Y'

                join center c
                  on c.center_id = d.center_id
                 and c.deleted_yn = 'N'
                 and c.active_yn = 'Y'

                join device_model_version mv
                  on mv.model_version_id = d.model_version_id
                 and mv.deleted_yn = 'N'
                 and mv.active_yn = 'Y'

                join device_model m
                  on m.model_id = mv.model_id
                 and m.deleted_yn = 'N'
                 and m.active_yn = 'Y'

                where bl.user_id = :userId
                  and bl.deleted_yn = 'N'
                  and bl.active_yn = 'Y'
                  and (
                        :searchKeyword is null
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                      )
                """,
            nativeQuery = true
    )
    Page<BiometricUserLogRow> findUserBiometricLogs(
            @Param("userId") Integer userId,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );
    @Query(value = """
        select
            bl.log_id as logId,

            d.device_id as deviceId,
            d.device_no as deviceNo,

            bl.rental_id as rentalId,

            c.center_id as centerId,
            c.center_name as centerName,

            m.model_id as modelId,
            m.model_name as modelName,

            mv.model_version_id as modelVersionId,
            mv.model_version as modelVersion,

            u.user_id as userId,
            u.user_name as userName,
            u.user_phone as userPhone,

            bl.log_date as logDate,

            bl.daily_usage_mins as dailyUsageMins,
            bl.avg_resp_rate as avgRespRate,
            bl.daily_steps as dailySteps,

            bl.remark as remark,

            bl.created_at as createdAt,
            bl.updated_at as updatedAt

        from biometric_log bl

        join device d
          on d.device_id = bl.device_id
         and d.deleted_yn = 'N'
         and d.active_yn = 'Y'

        join center c
          on c.center_id = d.center_id
         and c.deleted_yn = 'N'
         and c.active_yn = 'Y'

        join device_model_version mv
          on mv.model_version_id = d.model_version_id
         and mv.deleted_yn = 'N'
         and mv.active_yn = 'Y'

        join device_model m
          on m.model_id = mv.model_id
         and m.deleted_yn = 'N'
         and m.active_yn = 'Y'

        left join app_user u
          on u.user_id = bl.user_id
         and u.deleted_yn = 'N'
         and u.active_yn = 'Y'

        where bl.log_id = :logId
          and bl.deleted_yn = 'N'
          and bl.active_yn = 'Y'
        """, nativeQuery = true)
    Optional<BiometricLogDetailRow> findBiometricLogDetailById(
            @Param("logId") Long logId
    );
    @Query(value = """
        select
            count(bl.log_id) as totalLogCount,

            sum(case
                when bl.log_date = current_date()
                then 1 else 0
            end) as todayLogCount,

            count(distinct bl.user_id) as userCount,

            count(distinct bl.device_id) as deviceCount,

            coalesce(sum(bl.daily_usage_mins), 0) as totalUsageMins,

            avg(bl.avg_resp_rate) as avgRespRate,

            coalesce(sum(bl.daily_steps), 0) as totalSteps

        from biometric_log bl

        join device d
          on d.device_id = bl.device_id
         and d.deleted_yn = 'N'
         and d.active_yn = 'Y'

        join center c
          on c.center_id = d.center_id
         and c.deleted_yn = 'N'
         and c.active_yn = 'Y'

        join device_model_version mv
          on mv.model_version_id = d.model_version_id
         and mv.deleted_yn = 'N'
         and mv.active_yn = 'Y'

        join device_model m
          on m.model_id = mv.model_id
         and m.deleted_yn = 'N'
         and m.active_yn = 'Y'

        left join app_user u
          on u.user_id = bl.user_id
         and u.deleted_yn = 'N'
         and u.active_yn = 'Y'

        where bl.deleted_yn = 'N'
          and bl.active_yn = 'Y'
          and (:centerId is null or c.center_id = :centerId)
          and (:modelId is null or m.model_id = :modelId)
          and (:userId is null or bl.user_id = :userId)
          and (:deviceId is null or bl.device_id = :deviceId)
          and (:fromDate is null or bl.log_date >= :fromDate)
          and (:toDate is null or bl.log_date <= :toDate)
          and (
                :searchKeyword is null
                or c.center_name like concat('%', :searchKeyword, '%')
                or d.device_no like concat('%', :searchKeyword, '%')
                or m.model_name like concat('%', :searchKeyword, '%')
                or u.user_name like concat('%', :searchKeyword, '%')
                or cast(u.user_id as char) like concat('%', :searchKeyword, '%')
              )
        """, nativeQuery = true)
    BiometricLogCountRow countBiometricLogs(
            @Param("centerId") Integer centerId,
            @Param("modelId") Integer modelId,
            @Param("userId") Integer userId,
            @Param("deviceId") Integer deviceId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("searchKeyword") String searchKeyword
    );
    @Query("""
        select b
        from BiometricLog b
        where b.logId = :logId
          and b.deletedYn = 'N'
          and b.activeYn = 'Y'
        """)
    Optional<BiometricLog> findActiveLogById(@Param("logId") Long logId);

    @Query(value = """
        select count(*)
        from device
        where device_id = :deviceId
          and deleted_yn = 'N'
          and active_yn = 'Y'
        """, nativeQuery = true)
    long countActiveDeviceById(@Param("deviceId") Integer deviceId);

    @Query(value = """
        select count(*)
        from device_rental
        where rental_id = :rentalId
          and deleted_yn = 'N'
          and active_yn = 'Y'
        """, nativeQuery = true)
    long countActiveRentalById(@Param("rentalId") Long rentalId);

    @Query(value = """
        select count(*)
        from app_user
        where user_id = :userId
          and deleted_yn = 'N'
          and active_yn = 'Y'
        """, nativeQuery = true)
    long countActiveUserById(@Param("userId") Integer userId);

    @Query("""
        select b
        from BiometricLog b
        where b.deviceId = :deviceId
          and b.userId = :userId
          and b.logDate = :logDate
          and b.deletedYn = 'N'
          and b.activeYn = 'Y'
        """)
    Optional<BiometricLog> findTodayLogForReceive(
            @Param("deviceId") Integer deviceId,
            @Param("userId") Integer userId,
            @Param("logDate") LocalDate logDate
    );
    @Query("""
        select count(b)
        from BiometricLog b
        where b.deviceId = :deviceId
          and b.userId = :userId
          and b.logDate = :logDate
          and b.deletedYn = 'N'
          and b.activeYn = 'Y'
        """)
    long countActiveDailyLog(
            @Param("deviceId") Integer deviceId,
            @Param("userId") Integer userId,
            @Param("logDate") LocalDate logDate
    );
    @Query(value = """
        select count(*)
        from device_rental
        where rental_id = :rentalId
          and device_id = :deviceId
          and user_id = :userId
          and deleted_yn = 'N'
          and active_yn = 'Y'
        """, nativeQuery = true)
    long countActiveRentalMapping(
            @Param("rentalId") Long rentalId,
            @Param("deviceId") Integer deviceId,
            @Param("userId") Integer userId
    );

}