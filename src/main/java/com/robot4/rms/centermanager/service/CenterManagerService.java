package com.robot4.rms.centermanager.service;

import com.robot4.rms.centermanager.dto.*;
import com.robot4.rms.centermanager.entity.CenterManager;
import com.robot4.rms.centermanager.repository.CenterManagerListRow;
import com.robot4.rms.centermanager.repository.CenterManagerRepository;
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
public class CenterManagerService {

    private final CenterManagerRepository centerManagerRepository;

    @Transactional(readOnly = true)
    public Page<CenterManagerListResponse> getList(CenterManagerSearchRequest request, Pageable pageable) {
        Page<CenterManagerListRow> rows = centerManagerRepository.searchManagers(
                request.centerId(),
                normalize(request.activeYn()),
                normalize(request.managerTypeCd()),
                normalize(request.searchKeyword()),
                pageable
        );
        return rows.map(this::toListResponse);
    }

    private CenterManagerListResponse toListResponse(CenterManagerListRow r) {
        return new CenterManagerListResponse(
                r.getManagerId(),
                r.getCenterId(),
                r.getCenterName(),
                r.getManagerName(),
                r.getManagerRole(),
                r.getManagerTypeCd(),
                r.getManagerPhone(),
                r.getManagerEmail(),
                r.getActiveYn(),
                r.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public CenterManagerDetailDto getDetail(Integer managerId) {
        CenterManager m = centerManagerRepository.findByManagerIdAndDeletedYn(managerId, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_MANAGER_NOT_FOUND, "managerId=" + managerId));

        return new CenterManagerDetailDto(
                m.getManagerId(),
                m.getCenterId(),
                m.getManagerName(),
                m.getManagerRole(),
                m.getManagerTypeCd(),
                m.getManagerPhone(),
                m.getManagerEmail(),
                m.getSortOrder(),
                m.getRemark(),
                m.getActiveYn(),
                m.getCreatedAt(),
                m.getUpdatedAt()
        );
    }

    @Transactional
    public ApiResponse<Integer> create(CenterManagerCreateRequest request) {
        String managerTypeCd = normalize(request.managerTypeCd());

        validatePrimaryNotDuplicated(request.centerId(), managerTypeCd, null);

        CenterManager manager = CenterManager.builder()
                .centerId(request.centerId())
                .managerName(request.managerName())
                .managerRole(request.managerRole())
                .managerTypeCd(managerTypeCd)
                .managerPhone(request.managerPhone())
                .managerEmail(request.managerEmail())
                .sortOrder(request.sortOrder())
                .remark(request.remark())
                .build();

        CenterManager saved = centerManagerRepository.save(manager);
        return ApiResponse.ok("등록되었습니다.", saved.getManagerId());
    }

    @Transactional
    public ApiResponse<Void> update(Integer managerId, CenterManagerUpdateRequest request) {
        CenterManager m = centerManagerRepository.findByManagerIdAndDeletedYn(managerId, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_MANAGER_NOT_FOUND, "managerId=" + managerId));

        String newManagerTypeCd = normalize(request.managerTypeCd());

        // 부담당자 → 주담당자로 승격하려는 경우 중복 검증
        if (newManagerTypeCd != null
                && !"PRIMARY".equals(m.getManagerTypeCd())
                && "PRIMARY".equals(newManagerTypeCd)) {
            validatePrimaryNotDuplicated(m.getCenterId(), newManagerTypeCd, managerId);
        }

        m.updateInfo(
                request.managerName(),
                request.managerRole(),
                newManagerTypeCd,
                request.managerPhone(),
                request.managerEmail(),
                request.sortOrder(),
                request.remark()
        );

        return ApiResponse.ok("수정되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> delete(Integer managerId) {
        CenterManager m = centerManagerRepository.findByManagerIdAndDeletedYn(managerId, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_MANAGER_NOT_FOUND, "managerId=" + managerId));
        m.markAsDeleted();
        return ApiResponse.ok("삭제되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> updateActivation(Integer managerId, String activeYn) {
        CenterManager m = centerManagerRepository.findByManagerIdAndDeletedYn(managerId, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_MANAGER_NOT_FOUND, "managerId=" + managerId));
        m.updateActivation(activeYn);
        return ApiResponse.ok("상태가 변경되었습니다.", null);
    }

    /**
     * 같은 센터에 활성 PRIMARY 담당자가 1명만 존재하도록 검증.
     * managerTypeCd가 PRIMARY가 아니면 검증하지 않음.
     */
    private void validatePrimaryNotDuplicated(Integer centerId, String managerTypeCd, Integer excludeManagerId) {
        if (!"PRIMARY".equals(managerTypeCd) || centerId == null) {
            return;
        }
        centerManagerRepository.findActivePrimaryByCenterId(centerId, excludeManagerId)
                .ifPresent(existing -> {
                    throw new BusinessException(
                            ErrorCode.CENTER_PRIMARY_MANAGER_DUPLICATED,
                            "centerId=" + centerId + ", existingManagerId=" + existing.getManagerId()
                    );
                });
    }
}