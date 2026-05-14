package com.robot4.rms.centermanager.service;

import com.robot4.rms.centermanager.dto.*;
import com.robot4.rms.centermanager.entity.CenterManager;
import com.robot4.rms.centermanager.repository.CenterManagerRepository;
import com.robot4.rms.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
@Service
@RequiredArgsConstructor
public class CenterManagerService {

    private final CenterManagerRepository centerManagerRepository;

    @Transactional(readOnly = true)
    public Page<CenterManagerListResponse> getList(CenterManagerSearchRequest request, Pageable pageable) {
        return centerManagerRepository.findManagersByCondition(request, pageable)
                .map(m -> new CenterManagerListResponse(m.getManagerId(), m.getCenterId(), m.getManagerName(),
                        m.getManagerRole(), m.getManagerPhone(), m.getActiveYn(), m.getCreatedAt()));
    }

    @Transactional(readOnly = true)
    public CenterManagerDetailDto getDetail(Integer managerId) {
        CenterManager m = centerManagerRepository.findByManagerIdAndDeletedYn(managerId, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_MANAGER_NOT_FOUND, "managerId=" + managerId));

        return new CenterManagerDetailDto(
                m.getManagerId(), m.getCenterId(), m.getManagerName(), m.getManagerRole(),
                m.getManagerPhone(), m.getManagerEmail(), m.getSortOrder(), m.getRemark(),
                m.getActiveYn(), m.getCreatedAt(), m.getUpdatedAt()
        );
    }

    @Transactional
    public ApiResponse<Integer> create(CenterManagerCreateRequest request) {
        CenterManager manager = CenterManager.builder()
                .centerId(request.centerId())
                .managerName(request.managerName())
                .managerRole(request.managerRole())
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

        m.updateInfo(request.managerName(), request.managerRole(), request.managerPhone(),
                request.managerEmail(), request.sortOrder(), request.remark());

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
}