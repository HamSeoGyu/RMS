package com.robot4.rms.rentalcompany.service;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.rentalcompany.dto.*;
import com.robot4.rms.rentalcompany.entity.RentalCompany;
import com.robot4.rms.rentalcompany.repository.RentalCompanyRepository;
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
        RentalCompany saved = rentalCompanyRepository.save(RentalCompany.builder()
                .managementCompanyId(request.managementCompanyId())
                .companyName(request.companyName())
                .businessRegistrationNo(request.businessRegistrationNo())
                .representativePhone(request.representativePhone())
                .address(request.address())
                .addressDetail(request.addressDetail())
                .zipCode(request.zipCode())
                .remark(request.remark())
                .build());
        return ApiResponse.ok("임대업체가 등록되었습니다.", saved.getRentalCompanyId());
    }

    @Transactional
    public ApiResponse<Void> update(Integer id, RentalCompanyUpdateRequest request) {
        RentalCompany r = rentalCompanyRepository.findByRentalCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_COMPANY_NOT_FOUND, "rentalCompanyId=" + id));

        r.updateInfo(request.companyName(), request.businessRegistrationNo(), request.representativePhone(),
                request.address(), request.addressDetail(), request.zipCode(), request.remark());

        return ApiResponse.ok("임대업체 정보가 수정되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> delete(Integer id) {
        rentalCompanyRepository.findByRentalCompanyIdAndDeletedYn(id, "N")
                .ifPresent(RentalCompany::markAsDeleted);
        return ApiResponse.ok("임대업체가 삭제되었습니다.", null);
    }

    @Transactional
    public ApiResponse<Void> updateActivation(Integer id, String activeYn) {
        RentalCompany r = rentalCompanyRepository.findByRentalCompanyIdAndDeletedYn(id, "N")
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_COMPANY_NOT_FOUND, "rentalCompanyId=" + id));

        r.updateActivation(activeYn);
        return ApiResponse.ok("사용 여부가 변경되었습니다.", null);
    }
}