package com.robot4.rms.managementcompany.service;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.managementcompany.dto.*;
import com.robot4.rms.managementcompany.entity.ManagementCompany;
import com.robot4.rms.managementcompany.repository.ManagementCompanyRepository;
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
public class ManagementCompanyService {

    private final ManagementCompanyRepository companyRepository;

    public Page<ManagementCompanyListResponse> getList(ManagementCompanySearchRequest request, Pageable pageable) {
        return companyRepository.search(request, pageable)
                .map(c -> new ManagementCompanyListResponse(
                        c.getManagementCompanyId(), c.getCompanyName(),
                        c.getBusinessRegistrationNo(), c.getActiveYn(), c.getCreatedAt()));
    }

    public ManagementCompanyDetailDto getDetail(Integer id) {
        ManagementCompany c = companyRepository.findByManagementCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGEMENT_COMPANY_NOT_FOUND, "managementCompanyId=" + id));

        return new ManagementCompanyDetailDto(
                c.getManagementCompanyId(), c.getCompanyName(), c.getBusinessRegistrationNo(),
                c.getRepresentativePhone(), c.getAddress(), c.getAddressDetail(),
                c.getZipCode(), c.getRemark(), c.getActiveYn(), c.getCreatedAt(), c.getUpdatedAt()
        );
    }

    @Transactional
    public ApiResponse<Integer> create(ManagementCompanyCreateRequest request) {
        ManagementCompany saved = companyRepository.save(ManagementCompany.builder()
                .companyName(request.companyName())
                .businessRegistrationNo(request.businessRegistrationNo())
                .representativePhone(request.representativePhone())
                .address(request.address())
                .addressDetail(request.addressDetail())
                .zipCode(request.zipCode())
                .remark(request.remark())
                .build());
        return ApiResponse.ok("관리업체가 등록되었습니다.", saved.getManagementCompanyId());
    }

    @Transactional
    public ApiResponse<Void> update(Integer id, ManagementCompanyUpdateRequest request) {
        ManagementCompany c = companyRepository.findByManagementCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGEMENT_COMPANY_NOT_FOUND, "managementCompanyId=" + id));

        c.updateInfo(request.companyName(), request.businessRegistrationNo(), request.representativePhone(),
                request.address(), request.addressDetail(), request.zipCode(), request.remark());

        return ApiResponse.ok("관리업체 정보가 수정되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> delete(Integer id) {
        companyRepository.findByManagementCompanyIdAndDeletedYn(id, "N")
                .ifPresent(ManagementCompany::markAsDeleted);
        return ApiResponse.ok("관리업체가 삭제되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> updateActivation(Integer id, String activeYn) {
        ManagementCompany c = companyRepository.findByManagementCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.MANAGEMENT_COMPANY_NOT_FOUND, "managementCompanyId=" + id));

        c.updateActivation(activeYn);
        return ApiResponse.ok("사용 여부가 변경되었습니다.", null);
    }
}