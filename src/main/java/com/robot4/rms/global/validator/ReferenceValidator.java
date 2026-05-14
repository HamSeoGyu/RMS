package com.robot4.rms.global.validator;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ReferenceValidator {

    private final JdbcTemplate jdbcTemplate;

    public ReferenceValidator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void validateDeviceExists(Integer deviceId) {
        if (deviceId == null) {
            throw new IllegalArgumentException("디바이스 ID는 필수입니다.");
        }

        Long count = jdbcTemplate.queryForObject(
                """
                select count(*)
                from device
                where device_id = ?
                  and deleted_yn = 'N'
                  and active_yn = 'Y'
                """,
                Long.class,
                deviceId
        );

        if (count == null || count == 0) {
            throw new IllegalArgumentException("존재하지 않는 디바이스입니다. deviceId=" + deviceId);
        }
    }

    public void validateUserExists(Integer userId) {
        if (userId == null) {
            throw new IllegalArgumentException("사용자 ID는 필수입니다.");
        }

        Long count = jdbcTemplate.queryForObject(
                """
                select count(*)
                from app_user
                where user_id = ?
                  and deleted_yn = 'N'
                  and active_yn = 'Y'
                """,
                Long.class,
                userId
        );

        if (count == null || count == 0) {
            throw new IllegalArgumentException("존재하지 않는 사용자입니다. userId=" + userId);
        }
    }

    public void validateCenterExists(Integer centerId) {
        if (centerId == null) {
            throw new IllegalArgumentException("센터 ID는 필수입니다.");
        }

        Long count = jdbcTemplate.queryForObject(
                """
                select count(*)
                from center
                where center_id = ?
                  and deleted_yn = 'N'
                  and active_yn = 'Y'
                """,
                Long.class,
                centerId
        );

        if (count == null || count == 0) {
            throw new IllegalArgumentException("존재하지 않는 센터입니다. centerId=" + centerId);
        }
    }

    public void validateRentalExists(Long rentalId) {
        if (rentalId == null) {
            throw new IllegalArgumentException("임대 ID는 필수입니다.");
        }

        Long count = jdbcTemplate.queryForObject(
                """
                select count(*)
                from device_rental
                where rental_id = ?
                  and deleted_yn = 'N'
                  and active_yn = 'Y'
                """,
                Long.class,
                rentalId
        );

        if (count == null || count == 0) {
            throw new IllegalArgumentException("존재하지 않는 임대 정보입니다. rentalId=" + rentalId);
        }
    }

    public void validateRentalMapping(
            Long rentalId,
            Integer deviceId,
            Integer userId
    ) {
        if (rentalId == null || deviceId == null || userId == null) {
            throw new IllegalArgumentException(
                    "임대 정보 검증에 필요한 값이 부족합니다. rentalId="
                            + rentalId + ", deviceId=" + deviceId + ", userId=" + userId
            );
        }

        Long count = jdbcTemplate.queryForObject(
                """
                select count(*)
                from device_rental
                where rental_id = ?
                  and device_id = ?
                  and user_id = ?
                  and deleted_yn = 'N'
                  and active_yn = 'Y'
                """,
                Long.class,
                rentalId,
                deviceId,
                userId
        );

        if (count == null || count == 0) {
            throw new IllegalArgumentException(
                    "임대 정보와 디바이스/사용자 정보가 일치하지 않습니다. rentalId="
                            + rentalId + ", deviceId=" + deviceId + ", userId=" + userId
            );
        }
    }
}