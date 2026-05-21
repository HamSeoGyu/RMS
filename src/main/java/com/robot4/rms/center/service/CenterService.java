package com.robot4.rms.center.service;

import com.robot4.rms.center.dto.*;
import com.robot4.rms.center.entity.Center;
import com.robot4.rms.center.repository.CenterListRow;
import com.robot4.rms.center.repository.CenterRepository;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.robot4.rms.global.util.TextUtils.normalize;

@Service
@RequiredArgsConstructor
public class CenterService {

    private final CenterRepository centerRepository;

    // 목록 조회 (PDF 5페이지 그리드용)
    @Transactional(readOnly = true)
    public Page<CenterListResponse> getCenterList(CenterSearchRequest request, Pageable pageable) {
        Page<CenterListRow> rows = centerRepository.searchCenters(
                request.rentalCompanyId(),
                normalize(request.centerTypeCd()),
                normalize(request.headquartersYn()),
                normalize(request.activeYn()),
                normalize(request.centerName()),
                normalize(request.searchKeyword()),
                pageable
        );
        return rows.map(this::toListResponse);
    }

    private CenterListResponse toListResponse(CenterListRow r) {
        return new CenterListResponse(
                r.getCenterId(),
                r.getCenterName(),
                r.getCenterTypeCd(),
                r.getActiveYn(),
                r.getPrimaryManagerId(),
                r.getPrimaryManagerName(),
                r.getPrimaryManagerPhone(),
                r.getAddress(),
                r.getAddressDetail(),
                r.getZipCode(),
                r.getCenterHeadName(),
                r.getRepresentativePhone(),
                r.getRepresentativeFax(),
                r.getCreatedAt()
        );
    }

    // 단건 상세 조회
    @Transactional(readOnly = true)
    public CenterDetailResponse getCenterDetail(Integer centerId) {
        Center center = centerRepository.findByCenterIdAndDeletedYn(centerId, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_NOT_FOUND, "centerId=" + centerId));

        return new CenterDetailResponse(
                center.getCenterId(),
                center.getRentalCompanyId(),
                center.getCenterName(),
                center.getCenterTypeCd(),
                center.getHeadquartersYn(),
                center.getRepresentativePhone(),
                center.getRepresentativeFax(),
                center.getCenterHeadName(),
                center.getAddress(),
                center.getAddressDetail(),
                center.getZipCode(),
                center.getRemark(),
                center.getActiveYn(),
                center.getCreatedAt(),
                center.getUpdatedAt()
        );
    }

    // 신규 등록
    @Transactional
    public ApiResponse<Integer> createCenter(CenterSaveRequest request) {
        Center center = Center.builder()
                .rentalCompanyId(request.rentalCompanyId())
                .centerName(request.centerName())
                .centerTypeCd(request.centerTypeCd())
                .headquartersYn(request.headquartersYn() != null ? request.headquartersYn() : "N")
                .representativePhone(request.representativePhone())
                .representativeFax(request.representativeFax())
                .centerHeadName(request.centerHeadName())
                .address(request.address())
                .addressDetail(request.addressDetail())
                .zipCode(request.zipCode())
                .remark(request.remark())
                .build();
        Center saved = centerRepository.save(center);

        return ApiResponse.ok("센터가 정상적으로 등록되었습니다.", saved.getCenterId());
    }

    // 정보 수정
    @Transactional
    public ApiResponse<Void> updateCenter(Integer centerId, CenterUpdateRequest request) {
        Center center = centerRepository.findByCenterIdAndDeletedYn(centerId, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_NOT_FOUND, "centerId=" + centerId));

        center.updateInfo(
                request.centerName(),
                request.centerTypeCd(),
                request.headquartersYn(),
                request.representativePhone(),
                request.representativeFax(),
                request.centerHeadName(),
                request.address(),
                request.addressDetail(),
                request.zipCode(),
                request.remark()
        );

        return ApiResponse.ok("센터 정보가 수정되었습니다.", null);
    }

    // 논리 삭제
    @Transactional
    public ApiResponse<Void> deleteCenter(Integer centerId) {
        Center center = centerRepository.findByCenterIdAndDeletedYn(centerId, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_NOT_FOUND, "centerId=" + centerId));
        center.markAsDeleted();

        return ApiResponse.ok("센터가 성공적으로 삭제되었습니다.", null);
    }

    // 활성/비활성 변경
    @Transactional
    public ApiResponse<Void> updateActivation(Integer centerId, ActivationUpdateRequest request) {
        Center center = centerRepository.findByCenterIdAndDeletedYn(centerId, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_NOT_FOUND, "centerId=" + centerId));
        center.updateActivation(request.activeYn());

        return ApiResponse.ok("센터 활성화 상태가 변경되었습니다.", null);
    }
}