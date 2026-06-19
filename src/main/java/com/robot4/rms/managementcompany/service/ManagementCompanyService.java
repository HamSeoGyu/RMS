package com.robot4.rms.managementcompany.service;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.managementcompany.dto.*;
import com.robot4.rms.managementcompany.entity.ManagementCompany;
import com.robot4.rms.managementcompany.repository.ManagementCompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.robot4.rms.global.util.TextUtils.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ManagementCompanyService {

    private final ManagementCompanyRepository managementCompanyRepository;

    public Page<ManagementCompanyListResponse> getList(ManagementCompanySearchRequest request, Pageable pageable) {
        return managementCompanyRepository.search(request, pageable)
                .map(m -> new ManagementCompanyListResponse(
                        m.getManagementCompanyId(), m.getCompanyName(),
                        m.getBusinessRegistrationNo(), m.getActiveYn(), m.getCreatedAt()));
    }

    public ManagementCompanyDetailDto getDetail(Integer id) {
        ManagementCompany m = managementCompanyRepository.findByManagementCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGEMENT_COMPANY_NOT_FOUND));

        return new ManagementCompanyDetailDto(
                m.getManagementCompanyId(), m.getCompanyName(), m.getBusinessRegistrationNo(),
                m.getRepresentativePhone(), m.getAddress(), m.getAddressDetail(),
                m.getZipCode(), m.getRemark(), m.getActiveYn(), m.getCreatedAt(), m.getUpdatedAt()
        );
    }

    @Transactional
    public ApiResponse<Integer> create(ManagementCompanyCreateRequest request) {
        String companyName = requireText(request.companyName(), "업체명은 필수입니다.");

        ManagementCompany saved = managementCompanyRepository.save(ManagementCompany.builder()
                .companyName(companyName)
                .businessRegistrationNo(normalize(request.businessRegistrationNo()))
                .representativePhone(normalize(request.representativePhone()))
                .address(normalize(request.address()))
                .addressDetail(normalize(request.addressDetail()))
                .zipCode(normalize(request.zipCode()))
                .remark(normalize(request.remark()))
                .build());
        return ApiResponse.ok("관리업체가 등록되었습니다.", saved.getManagementCompanyId());
    }

    @Transactional
    public ApiResponse<Void> update(Integer id, ManagementCompanyUpdateRequest request) {
        ManagementCompany m = managementCompanyRepository.findByManagementCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGEMENT_COMPANY_NOT_FOUND));

        m.updateInfo(request, normalizeYnNullable(request.activeYn()));
        return ApiResponse.ok("관리업체 정보가 수정되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> delete(Integer id) {
        ManagementCompany m = managementCompanyRepository.findByManagementCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGEMENT_COMPANY_NOT_FOUND));

        m.deleteEntity();
        return ApiResponse.ok("관리업체가 삭제되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> updateActivation(Integer id, String activeYn) {
        ManagementCompany m = managementCompanyRepository.findByManagementCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGEMENT_COMPANY_NOT_FOUND));

        m.changeActivation(normalizeYnNullable(activeYn));
        return ApiResponse.ok("사용 여부가 변경되었습니다.", null);
    }
}