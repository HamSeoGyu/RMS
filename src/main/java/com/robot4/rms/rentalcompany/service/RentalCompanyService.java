package com.robot4.rms.rentalcompany.service;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.rentalcompany.dto.*;
import com.robot4.rms.rentalcompany.entity.RentalCompany;
import com.robot4.rms.rentalcompany.repository.RentalCompanyRepository;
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
public class RentalCompanyService {

    private final RentalCompanyRepository rentalCompanyRepository;

    public Page<RentalCompanyListResponse> getList(RentalCompanySearchRequest request, Pageable pageable) {
        return rentalCompanyRepository.search(request, pageable)
                .map(r -> new RentalCompanyListResponse(
                        r.getRentalCompanyId(), r.getManagementCompanyId(),
                        r.getCompanyName(), r.getBusinessRegistrationNo(),
                        r.getActiveYn(), r.getCreatedAt()));
    }

    public RentalCompanyDetailDto getDetail(Integer id) {
        RentalCompany r = rentalCompanyRepository.findByRentalCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_COMPANY_NOT_FOUND, "rentalCompanyId=" + id));

        return new RentalCompanyDetailDto(
                r.getRentalCompanyId(), r.getManagementCompanyId(), r.getCompanyName(),
                r.getBusinessRegistrationNo(), r.getRepresentativePhone(), r.getAddress(),
                r.getAddressDetail(), r.getZipCode(), r.getRemark(), r.getActiveYn(),
                r.getCreatedAt(), r.getUpdatedAt()
        );
    }

    @Transactional
    public ApiResponse<Integer> create(RentalCompanyCreateRequest request) {
        String companyName = requireText(request.companyName(), "업체명은 필수입니다.");
        String activeYn = normalizeYn(request.activeYn(), "Y");

        RentalCompany saved = rentalCompanyRepository.save(RentalCompany.builder()
                .managementCompanyId(request.managementCompanyId())
                .companyName(companyName)
                .businessRegistrationNo(normalize(request.businessRegistrationNo()))
                .representativePhone(normalize(request.representativePhone()))
                .address(normalize(request.address()))
                .addressDetail(normalize(request.addressDetail()))
                .zipCode(normalize(request.zipCode()))
                .remark(normalize(request.remark()))
                .build());
        return ApiResponse.ok("임대업체가 등록되었습니다.", saved.getRentalCompanyId());
    }

    @Transactional
    public ApiResponse<Void> update(Integer id, RentalCompanyUpdateRequest request) {
        RentalCompany r = rentalCompanyRepository.findByRentalCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_COMPANY_NOT_FOUND, "rentalCompanyId=" + id));

        if (request.companyName() != null) r.setCompanyName(normalize(request.companyName()));
        if (request.businessRegistrationNo() != null) r.setBusinessRegistrationNo(normalize(request.businessRegistrationNo()));
        if (request.representativePhone() != null) r.setRepresentativePhone(normalize(request.representativePhone()));
        if (request.address() != null) r.setAddress(normalize(request.address()));
        if (request.addressDetail() != null) r.setAddressDetail(normalize(request.addressDetail()));
        if (request.zipCode() != null) r.setZipCode(normalize(request.zipCode()));
        if (request.activeYn() != null) r.setActiveYn(normalizeYnNullable(request.activeYn()));
        if (request.remark() != null) r.setRemark(normalize(request.remark()));

        return ApiResponse.ok("임대업체 정보가 수정되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> delete(Integer id) {
        RentalCompany r = rentalCompanyRepository.findByRentalCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_COMPANY_NOT_FOUND, "rentalCompanyId=" + id));

        r.setDeletedYn("Y");
        r.setActiveYn("N");
        r.setDeletedAt(LocalDateTime.now());

        return ApiResponse.ok("임대업체가 삭제되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> updateActivation(Integer id, String activeYn) {
        RentalCompany r = rentalCompanyRepository.findByRentalCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_COMPANY_NOT_FOUND, "rentalCompanyId=" + id));

        r.setActiveYn(normalizeYnNullable(activeYn));
        return ApiResponse.ok("사용 여부가 변경되었습니다.", null);
    }
}