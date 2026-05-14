package com.robot4.rms.managementcompanymanager.service;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.managementcompanymanager.dto.*;
import com.robot4.rms.managementcompanymanager.entity.ManagementCompanyManager;
import com.robot4.rms.managementcompanymanager.repository.ManagementCompanyManagerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ManagementCompanyManagerService {

    private final ManagementCompanyManagerRepository managerRepository;

    public Page<ManagementCompanyManagerDto> getList(ManagementCompanyManagerSearchRequest request, Pageable pageable) {
        return managerRepository.search(request, pageable)
                .map(m -> new ManagementCompanyManagerDto(
                        m.getManagerId(), m.getManagementCompanyId(), m.getManagerName(),
                        m.getManagerRole(), m.getManagerPhone(), m.getActiveYn(), m.getCreatedAt()));
    }

    public ManagementCompanyManagerDetailDto getDetail(Integer id) {
        ManagementCompanyManager m = managerRepository.findByManagerIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGEMENT_COMPANY_MANAGER_NOT_FOUND, "managerId=" + id));

        return new ManagementCompanyManagerDetailDto(
                m.getManagerId(), m.getManagementCompanyId(), m.getManagerName(), m.getManagerRole(),
                m.getManagerPhone(), m.getManagerEmail(), m.getSortOrder(), m.getRemark(),
                m.getActiveYn(), m.getCreatedAt(), m.getUpdatedAt()
        );
    }

    @Transactional
    public ApiResponse<Integer> create(ManagementCompanyManagerCreateRequest request) {
        ManagementCompanyManager saved = managerRepository.save(ManagementCompanyManager.builder()
                .managementCompanyId(request.managementCompanyId())
                .managerName(request.managerName())
                .managerRole(request.managerRole())
                .managerPhone(request.managerPhone())
                .managerEmail(request.managerEmail())
                .sortOrder(request.sortOrder())
                .remark(request.remark())
                .build());
        return ApiResponse.ok("관리업체 담당자가 등록되었습니다.", saved.getManagerId());
    }

    @Transactional
    public ApiResponse<Void> update(Integer id, ManagementCompanyManagerUpdateRequest request) {
        ManagementCompanyManager m = managerRepository.findByManagerIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGEMENT_COMPANY_MANAGER_NOT_FOUND, "managerId=" + id));

        m.updateInfo(request.managerName(), request.managerRole(), request.managerPhone(),
                request.managerEmail(), request.sortOrder(), request.remark());

        return ApiResponse.ok("담당자 정보가 수정되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> delete(Integer id) {
        managerRepository.findByManagerIdAndDeletedYn(id, "N")
                .ifPresent(ManagementCompanyManager::markAsDeleted);
        return ApiResponse.ok("담당자가 삭제되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> updateActivation(Integer id, String activeYn) {
        ManagementCompanyManager m = managerRepository.findByManagerIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGEMENT_COMPANY_MANAGER_NOT_FOUND, "managerId=" + id));

        m.updateActivation(activeYn);
        return ApiResponse.ok("사용 여부가 변경되었습니다.", null);
    }
}