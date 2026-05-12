package com.robot4.rms.rental.service;

import com.robot4.rms.center.repository.CenterRepository;
import com.robot4.rms.device.repository.DeviceRepository;
import com.robot4.rms.rental.dto.RentalCenterCountResponse;
import com.robot4.rms.rental.dto.RentalCommandResponse;
import com.robot4.rms.rental.dto.RentalCreateRequest;
import com.robot4.rms.rental.dto.RentalHistoryResponse;
import com.robot4.rms.rental.dto.RentalListResponse;
import com.robot4.rms.rental.dto.RentalSearchCondition;
import com.robot4.rms.rental.dto.RentalUpdateRequest;
import com.robot4.rms.rental.entity.DeviceRental;
import com.robot4.rms.rental.repository.DeviceRentalRepository;
import com.robot4.rms.rental.repository.RentalCenterCountRow;
import com.robot4.rms.rental.repository.RentalHistoryRow;
import com.robot4.rms.rental.repository.RentalListRow;
import com.robot4.rms.user.repository.AppUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import com.robot4.rms.rental.dto.RentalDetailResponse;
import com.robot4.rms.rental.repository.RentalDetailRow;
import com.robot4.rms.device.entity.Device;
import com.robot4.rms.rental.dto.UserRentalStatusResponse;
import com.robot4.rms.rental.repository.UserRentalStatusRow;
@Service
@Transactional(readOnly = true)
public class RentalService {

    private final DeviceRentalRepository deviceRentalRepository;
    private final DeviceRepository deviceRepository;
    private final CenterRepository centerRepository;
    private final AppUserRepository appUserRepository;

    public RentalService(
            DeviceRentalRepository deviceRentalRepository,
            DeviceRepository deviceRepository,
            CenterRepository centerRepository,
            AppUserRepository appUserRepository
    ) {
        this.deviceRentalRepository = deviceRentalRepository;
        this.deviceRepository = deviceRepository;
        this.centerRepository = centerRepository;
        this.appUserRepository = appUserRepository;
    }

    /**
     * 디바이스 임대 현황 왼쪽 패널: 지점별 총수량 / 임대중 수량
     */
    public List<RentalCenterCountResponse> getRentalCountByCenter(String searchKeyword) {
        String keyword = normalize(searchKeyword);

        List<RentalCenterCountRow> rows = deviceRentalRepository.countByCenter(keyword);

        long totalDeviceCount = rows.stream()
                .mapToLong(row -> safeLong(row.getTotalDeviceCount()))
                .sum();

        long rentedDeviceCount = rows.stream()
                .mapToLong(row -> safeLong(row.getRentedDeviceCount()))
                .sum();

        List<RentalCenterCountResponse> result = new ArrayList<>();
        result.add(new RentalCenterCountResponse(null, "전체", totalDeviceCount, rentedDeviceCount));

        rows.stream()
                .map(this::toCenterCountResponse)
                .forEach(result::add);

        return result;
    }

    /**
     * 디바이스 임대 현황 오른쪽 그리드 목록 조회
     */
    public Page<RentalListResponse> searchRentals(RentalSearchCondition condition, Pageable pageable) {
        return deviceRentalRepository.searchRentals(
                condition.centerId(),
                normalize(condition.rentalStatusCd()),
                normalize(condition.approvalStatusCd()),
                normalize(condition.searchKeyword()),
                pageable
        ).map(this::toRentalListResponse);
    }

    /**
     * 신청자 클릭 시 임대 이력 Draw 조회
     */
    public List<RentalHistoryResponse> getUserRentalHistory(Integer userId) {
        return deviceRentalRepository.findUserRentalHistory(userId)
                .stream()
                .map(this::toRentalHistoryResponse)
                .toList();
    }

    /**
     * 임대 등록
     */
    @Transactional
    public RentalCommandResponse createRental(RentalCreateRequest request) {
        validateDeviceExists(request.deviceId());
        validateCenterExists(request.centerId());
        validateUserExists(request.userId());

        DeviceRental rental = DeviceRental.create(
                request.deviceId(),
                request.userId(),
                request.centerId(),
                request.requestManagerId(),
                normalize(request.requestManagerNameSnapshot()),
                request.approvalManagerId(),
                normalize(request.approvalManagerNameSnapshot()),
                request.plannedStartAt(),
                request.returnDueAt(),
                request.receivedAt(),
                request.returnedAt(),
                requireText(request.wearingYn(), "착용 여부는 필수입니다."),
                requireText(request.rentalStatusCd(), "임대 상태 코드는 필수입니다."),
                normalize(request.approvalStatusCd()),
                normalize(request.remark())
        );

        DeviceRental savedRental = deviceRentalRepository.save(rental);

        syncDeviceByRentalStatus(savedRental);

        return new RentalCommandResponse(savedRental.getRentalId());
    }

    /**
     * 임대 수정
     */
    @Transactional
    public RentalCommandResponse updateRental(Long rentalId, RentalUpdateRequest request) {
        DeviceRental rental = deviceRentalRepository.findActiveById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 임대 정보입니다. rentalId=" + rentalId));

        if (request.deviceId() != null) {
            validateDeviceExists(request.deviceId());
        }

        if (request.centerId() != null) {
            validateCenterExists(request.centerId());
        }

        if (request.userId() != null) {
            validateUserExists(request.userId());
        }

        rental.update(
                request.deviceId(),
                request.userId(),
                request.centerId(),
                request.requestManagerId(),
                normalize(request.requestManagerNameSnapshot()),
                request.approvalManagerId(),
                normalize(request.approvalManagerNameSnapshot()),
                request.plannedStartAt(),
                request.returnDueAt(),
                request.receivedAt(),
                request.returnedAt(),
                normalize(request.wearingYn()),
                normalize(request.rentalStatusCd()),
                normalize(request.approvalStatusCd()),
                normalize(request.remark())
        );

        syncDeviceByRentalStatus(rental);

        return new RentalCommandResponse(rental.getRentalId());
    }

    /**
     * 임대 삭제
     */
    @Transactional
    public void deleteRental(Long rentalId) {
        DeviceRental rental = deviceRentalRepository.findActiveById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 임대 정보입니다. rentalId=" + rentalId));

        Integer deviceId = rental.getDeviceId();

        rental.delete();

        restoreDeviceAvailabilityIfNoOngoingRental(deviceId, rentalId);
    }

    private void validateDeviceExists(Integer deviceId) {
        deviceRepository.findActiveById(deviceId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 디바이스입니다. deviceId=" + deviceId));
    }

    private void validateCenterExists(Integer centerId) {
        centerRepository.findActiveById(centerId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 지점입니다. centerId=" + centerId));
    }

    private void validateUserExists(Integer userId) {
        appUserRepository.findActiveById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다. userId=" + userId));
    }

    private RentalCenterCountResponse toCenterCountResponse(RentalCenterCountRow row) {
        return new RentalCenterCountResponse(
                row.getCenterId(),
                row.getCenterName(),
                safeLong(row.getTotalDeviceCount()),
                safeLong(row.getRentedDeviceCount())
        );
    }

    private RentalListResponse toRentalListResponse(RentalListRow row) {
        return new RentalListResponse(
                row.getRentalId(),
                row.getRentalStatusCd(),
                row.getApprovalStatusCd(),
                row.getCenterId(),
                row.getCenterName(),
                row.getUserId(),
                row.getUserName(),
                row.getRequestedAt(),
                row.getPlannedStartAt(),
                row.getReturnDueAt(),
                row.getReceivedAt(),
                row.getWearingYn(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getBatteryLevel(),
                row.getReturnedAt()
        );
    }

    private RentalHistoryResponse toRentalHistoryResponse(RentalHistoryRow row) {
        return new RentalHistoryResponse(
                row.getRentalId(),
                row.getRentalStatusCd(),
                row.getApprovalStatusCd(),
                row.getCenterId(),
                row.getCenterName(),
                row.getUserId(),
                row.getUserName(),
                row.getPlannedStartAt(),
                row.getReturnDueAt(),
                row.getReceivedAt(),
                row.getWearingYn(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getModelId(),
                row.getModelName(),
                row.getBatteryLevel(),
                row.getReturnedAt()
        );
    }

    private String requireText(String value, String message) {
        String normalized = normalize(value);

        if (normalized == null) {
            throw new IllegalArgumentException(message);
        }

        return normalized;
    }

    private long safeLong(Long value) {
        return value == null ? 0L : value;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
    public RentalDetailResponse getRentalDetail(Long rentalId) {
        RentalDetailRow row = deviceRentalRepository.findRentalDetailById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 임대 정보입니다. rentalId=" + rentalId));

        return toRentalDetailResponse(row);
    }

    private RentalDetailResponse toRentalDetailResponse(RentalDetailRow row) {
        return new RentalDetailResponse(
                row.getRentalId(),

                row.getRentalStatusCd(),
                row.getRentalStatusName(),

                row.getApprovalStatusCd(),
                row.getApprovalStatusName(),

                row.getCenterId(),
                row.getCenterName(),

                row.getUserId(),
                row.getUserName(),
                row.getUserPhone(),

                row.getDeviceId(),
                row.getDeviceNo(),

                row.getModelId(),
                row.getModelName(),

                row.getModelVersionId(),
                row.getModelVersion(),

                row.getBatteryLevel(),

                row.getRequestedAt(),
                row.getPlannedStartAt(),
                row.getReturnDueAt(),
                row.getReceivedAt(),
                row.getReturnedAt(),

                row.getWearingYn(),

                row.getRequestManagerId(),
                row.getRequestManagerNameSnapshot(),

                row.getApprovalManagerId(),
                row.getApprovalManagerNameSnapshot(),

                row.getRemark(),

                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
    private void syncDeviceByRentalStatus(DeviceRental rental) {
        Device device = deviceRepository.findActiveById(rental.getDeviceId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 디바이스입니다. deviceId=" + rental.getDeviceId()));

        String rentalStatusCd = normalize(rental.getRentalStatusCd());

        if (isClosedRentalStatus(rentalStatusCd)) {
            boolean hasOtherOngoingRental = deviceRentalRepository.existsActiveOngoingRentalByDeviceId(
                    rental.getDeviceId(),
                    rental.getRentalId()
            );

            if (!hasOtherOngoingRental) {
                device.markRentalAvailable();
            }

            return;
        }

        device.applyRentalStatus(rentalStatusCd, rental.getReceivedAt());
    }

    private void restoreDeviceAvailabilityIfNoOngoingRental(Integer deviceId, Long deletedRentalId) {
        Device device = deviceRepository.findActiveById(deviceId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 디바이스입니다. deviceId=" + deviceId));

        boolean hasOtherOngoingRental = deviceRentalRepository.existsActiveOngoingRentalByDeviceId(
                deviceId,
                deletedRentalId
        );

        if (!hasOtherOngoingRental) {
            device.markRentalAvailable();
        }
    }

    private boolean isClosedRentalStatus(String rentalStatusCd) {
        return "RETURNED".equals(rentalStatusCd)
                || "CANCELLED".equals(rentalStatusCd);
    }
    /**
     * 사용자 렌탈 현재 상태 모니터링
     * GET /api/device/rentals/status/userid/{userId}
     */
    public Page<UserRentalStatusResponse> getUserRentalStatuses(
            Integer userId,
            String searchKeyword,
            Pageable pageable
    ) {
        if (userId == null) {
            throw new IllegalArgumentException("사용자 ID는 필수입니다.");
        }

        return deviceRentalRepository.findUserRentalStatuses(
                userId,
                normalize(searchKeyword),
                pageable
        ).map(this::toUserRentalStatusResponse);
    }

    private UserRentalStatusResponse toUserRentalStatusResponse(UserRentalStatusRow row) {
        return new UserRentalStatusResponse(
                row.getRentalId(),

                row.getUserId(),
                row.getUserName(),
                row.getUserPhone(),

                row.getDeviceId(),
                row.getDeviceNo(),

                row.getCenterId(),
                row.getCenterName(),

                row.getModelId(),
                row.getModelName(),

                row.getModelVersionId(),
                row.getModelVersion(),

                row.getRentalStatusCd(),
                row.getRentalStatusName(),

                row.getApprovalStatusCd(),
                row.getApprovalStatusName(),

                row.getRequestedAt(),
                row.getPlannedStartAt(),
                row.getReturnDueAt(),
                row.getReceivedAt(),
                row.getReturnedAt(),

                row.getRentalWearingYn(),

                row.getBatteryLevel(),
                row.getCurrentWearingYn(),

                row.getRespRate(),
                row.getHeartRate(),
                row.getStepCount(),

                row.getLatitude(),
                row.getLongitude(),
                row.getLocationAddress(),
                row.getLastReceivedAt()
        );
    }
}