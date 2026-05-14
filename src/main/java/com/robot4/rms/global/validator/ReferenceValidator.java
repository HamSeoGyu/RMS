package com.robot4.rms.global.validator;

import com.robot4.rms.center.repository.CenterRepository;
import com.robot4.rms.device.repository.DeviceRepository;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.rental.repository.DeviceRentalRepository;
import com.robot4.rms.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReferenceValidator {

    private final DeviceRepository deviceRepository;
    private final AppUserRepository appUserRepository;
    private final CenterRepository centerRepository;
    private final DeviceRentalRepository deviceRentalRepository;

    public void validateDeviceExists(Integer deviceId) {
        if (deviceId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "deviceId는 필수입니다.");
        }

        deviceRepository.findActiveById(deviceId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.DEVICE_NOT_FOUND,
                        "deviceId=" + deviceId
                ));
    }

    public void validateUserExists(Integer userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "userId는 필수입니다.");
        }

        appUserRepository.findActiveById(userId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.USER_NOT_FOUND,
                        "userId=" + userId
                ));
    }

    public void validateCenterExists(Integer centerId) {
        if (centerId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "centerId는 필수입니다.");
        }

        centerRepository.findActiveById(centerId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.CENTER_NOT_FOUND,
                        "centerId=" + centerId
                ));
    }

    public void validateRentalExists(Long rentalId) {
        if (rentalId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "rentalId는 필수입니다.");
        }

        deviceRentalRepository.findActiveById(rentalId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RENTAL_NOT_FOUND,
                        "rentalId=" + rentalId
                ));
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

        boolean exists = deviceRentalRepository.existsActiveRentalMapping(
                rentalId,
                deviceId,
                userId
        );

        if (!exists) {
            throw new BusinessException(
                    ErrorCode.RENTAL_MAPPING_MISMATCH,
                    "rentalId=" + rentalId + ", deviceId=" + deviceId + ", userId=" + userId
            );
        }
    }
}