package com.robot4.rms.global.validator;

import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReferenceValidator {

    private final JdbcTemplate jdbcTemplate;

    public void validateDeviceExists(Integer deviceId) {
        if (deviceId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "deviceId는 필수입니다.");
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
            throw new BusinessException(ErrorCode.DEVICE_NOT_FOUND, "deviceId=" + deviceId);
        }
    }

    public void validateUserExists(Integer userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "userId는 필수입니다.");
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
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "userId=" + userId);
        }
    }

    public void validateCenterExists(Integer centerId) {
        if (centerId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "centerId는 필수입니다.");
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
            throw new BusinessException(ErrorCode.CENTER_NOT_FOUND, "centerId=" + centerId);
        }
    }

    public void validateRentalExists(Long rentalId) {
        if (rentalId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "rentalId는 필수입니다.");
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
            throw new BusinessException(ErrorCode.RENTAL_NOT_FOUND, "rentalId=" + rentalId);
        }
    }

    public void validateRentalMapping(
            Long rentalId,
            Integer deviceId,
            Integer userId
    ) {
        if (rentalId == null || deviceId == null || userId == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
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
            throw new BusinessException(
                    ErrorCode.RENTAL_MAPPING_MISMATCH,
                    "rentalId=" + rentalId + ", deviceId=" + deviceId + ", userId=" + userId
            );
        }
    }
}