package com.robot4.rms.centermanager.service;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.centermanager.dto.*;
import com.robot4.rms.centermanager.entity.CenterManager;
import com.robot4.rms.centermanager.repository.CenterManagerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static com.robot4.rms.global.util.TextUtils.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CenterManagerService {

    private final CenterManagerRepository centerManagerRepository;

    public Page<CenterManagerListResponse> getList(CenterManagerSearchRequest request, Pageable pageable) {
        return centerManagerRepository.search(request, pageable)
                .map(m -> new CenterManagerListResponse(
                        m.getManagerId(), m.getCenterId(), m.getManagerName(),
                        m.getManagerRole(), m.getManagerPhone(), m.getActiveYn(), m.getCreatedAt()));
    }

    public CenterManagerDetailDto getDetail(Integer id) {
        CenterManager m = centerManagerRepository.findByManagerIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_MANAGER_NOT_FOUND));

        return new CenterManagerDetailDto(
                m.getManagerId(), m.getCenterId(), m.getManagerName(), m.getManagerRole(),
                m.getManagerPhone(), m.getManagerEmail(), m.getSortOrder(), m.getRemark(),
                m.getActiveYn(), m.getCreatedAt(), m.getUpdatedAt()
        );
    }

    @Transactional
    public ApiResponse<Integer> create(CenterManagerSaveRequest request) {
        String managerName = requireText(request.managerName(), "담당자명은 필수입니다.");
        String activeYn = normalizeYn(request.activeYn(), "Y");

        CenterManager saved = centerManagerRepository.save(CenterManager.builder()
                .centerId(request.centerId())
                .managerName(managerName)
                .managerRole(normalize(request.managerRole()))
                .managerPhone(normalize(request.managerPhone()))
                .managerEmail(normalize(request.managerEmail()))
                .sortOrder(request.sortOrder())
                .remark(normalize(request.remark()))
                .build());
        return ApiResponse.ok("등록 성공", saved.getManagerId());
    }

    @Transactional
    public ApiResponse<Void> update(Integer id, CenterManagerUpdateRequest request) {
        CenterManager m = centerManagerRepository.findByManagerIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_MANAGER_NOT_FOUND));

        if (request.managerName() != null) m.setManagerName(normalize(request.managerName()));
        if (request.managerRole() != null) m.setManagerRole(normalize(request.managerRole()));
        if (request.managerPhone() != null) m.setManagerPhone(normalize(request.managerPhone()));
        if (request.managerEmail() != null) m.setManagerEmail(normalize(request.managerEmail()));
        if (request.sortOrder() != null) m.setSortOrder(request.sortOrder());
        if (request.activeYn() != null) m.setActiveYn(normalizeYnNullable(request.activeYn()));
        if (request.remark() != null) m.setRemark(normalize(request.remark()));

        return ApiResponse.ok("수정 성공", null);
    }

    @Transactional
    public ApiResponse<Void> delete(Integer id) {
        CenterManager m = centerManagerRepository.findByManagerIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_MANAGER_NOT_FOUND));

        m.setDeletedYn("Y");
        m.setActiveYn("N");
        m.setDeletedAt(LocalDateTime.now());

        return ApiResponse.ok("삭제 성공", null);
    }

    @Transactional
    public ApiResponse<Void> updateActivation(Integer id, String activeYn) {
        CenterManager m = centerManagerRepository.findByManagerIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_MANAGER_NOT_FOUND));

        m.setActiveYn(normalizeYnNullable(activeYn));

        return ApiResponse.ok("상태가 변경되었습니다.", null);
    }
}