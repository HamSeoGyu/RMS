package com.robot4.rms.code.service;

import com.robot4.rms.code.dto.CodeDetailResponse;
import com.robot4.rms.code.dto.CodeGroupResponse;
import com.robot4.rms.code.repository.CodeDetailRepository;
import com.robot4.rms.code.repository.CodeDetailRow;
import com.robot4.rms.code.repository.CodeGroupRow;
import com.robot4.rms.code.repository.CodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.robot4.rms.code.dto.CodeDetailCommandResponse;
import com.robot4.rms.code.dto.CodeDetailCreateRequest;
import com.robot4.rms.code.dto.CodeDetailUpdateRequest;
import com.robot4.rms.code.dto.CodeGroupCommandResponse;
import com.robot4.rms.code.dto.CodeGroupCreateRequest;
import com.robot4.rms.code.dto.CodeGroupUpdateRequest;
import com.robot4.rms.code.entity.TbCode;
import com.robot4.rms.code.entity.TbCodeDtl;
@Service
@Transactional(readOnly = true)
public class CodeService {

    private final CodeRepository codeRepository;
    private final CodeDetailRepository codeDetailRepository;

    public CodeService(
            CodeRepository codeRepository,
            CodeDetailRepository codeDetailRepository
    ) {
        this.codeRepository = codeRepository;
        this.codeDetailRepository = codeDetailRepository;
    }

    /**
     * 공통코드 그룹 목록 조회
     */
    public List<CodeGroupResponse> getCodeGroups() {
        return codeRepository.findCodeGroups()
                .stream()
                .map(this::toCodeGroupResponse)
                .toList();
    }

    /**
     * 특정 공통코드 그룹의 상세 코드 조회
     */
    public List<CodeDetailResponse> getCodeDetails(String codeGroupCd) {
        String normalizedCodeGroupCd = requireText(codeGroupCd, "코드 그룹은 필수입니다.");

        return codeDetailRepository.findCodeDetailsByCodeGroupCd(normalizedCodeGroupCd)
                .stream()
                .map(this::toCodeDetailResponse)
                .toList();
    }

    @Transactional
    public CodeGroupCommandResponse createCodeGroup(CodeGroupCreateRequest request) {
        String codeGroupCd = requireText(request.codeGroupCd(), "코드 그룹 코드는 필수입니다.");
        String codeGroupName = requireText(request.codeGroupName(), "코드 그룹명은 필수입니다.");
        String activeYn = normalizeYn(request.activeYn(), "Y");

        if (codeRepository.existsByCodeGroupCdAndDeletedYn(codeGroupCd, "N")) {
            throw new IllegalArgumentException("이미 존재하는 코드 그룹 코드입니다. codeGroupCd=" + codeGroupCd);
        }

        TbCode codeGroup = TbCode.create(
                codeGroupCd,
                codeGroupName,
                activeYn,
                normalize(request.remark())
        );

        TbCode savedCodeGroup = codeRepository.save(codeGroup);

        return new CodeGroupCommandResponse(savedCodeGroup.getCodeId());
    }

    @Transactional
    public CodeGroupCommandResponse updateCodeGroup(
            Integer codeId,
            CodeGroupUpdateRequest request
    ) {
        TbCode codeGroup = codeRepository.findByCodeIdAndDeletedYn(codeId, "N")
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 코드 그룹입니다. codeId=" + codeId));

        codeGroup.update(
                normalize(request.codeGroupName()),
                normalizeYnNullable(request.activeYn()),
                normalize(request.remark())
        );

        return new CodeGroupCommandResponse(codeGroup.getCodeId());
    }

    @Transactional
    public void deleteCodeGroup(Integer codeId) {
        TbCode codeGroup = codeRepository.findByCodeIdAndDeletedYn(codeId, "N")
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 코드 그룹입니다. codeId=" + codeId));

        List<TbCodeDtl> details = codeDetailRepository.findByCodeIdAndDeletedYn(codeId, "N");

        for (TbCodeDtl detail : details) {
            detail.delete();
        }

        codeGroup.delete();
    }

    @Transactional
    public CodeDetailCommandResponse createCodeDetail(CodeDetailCreateRequest request) {
        Integer codeId = request.codeId();

        codeRepository.findByCodeIdAndDeletedYnAndActiveYn(codeId, "N", "Y")
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않거나 비활성 상태인 코드 그룹입니다. codeId=" + codeId));

        String codeValueCd = requireText(request.codeValueCd(), "코드값은 필수입니다.");
        String codeName = requireText(request.codeName(), "코드명은 필수입니다.");
        String activeYn = normalizeYn(request.activeYn(), "Y");

        if (codeDetailRepository.existsByCodeIdAndCodeValueCdAndDeletedYn(codeId, codeValueCd, "N")) {
            throw new IllegalArgumentException(
                    "이미 존재하는 코드 상세 값입니다. codeId=" + codeId + ", codeValueCd=" + codeValueCd
            );
        }

        TbCodeDtl codeDetail = TbCodeDtl.create(
                codeId,
                codeValueCd,
                codeName,
                request.sortOrder(),
                activeYn,
                normalize(request.remark())
        );

        TbCodeDtl savedCodeDetail = codeDetailRepository.save(codeDetail);

        return new CodeDetailCommandResponse(savedCodeDetail.getCodeDtlId());
    }

    @Transactional
    public CodeDetailCommandResponse updateCodeDetail(
            Integer codeDtlId,
            CodeDetailUpdateRequest request
    ) {
        TbCodeDtl codeDetail = codeDetailRepository.findByCodeDtlIdAndDeletedYn(codeDtlId, "N")
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 코드 상세입니다. codeDtlId=" + codeDtlId));

        codeDetail.update(
                normalize(request.codeName()),
                request.sortOrder(),
                normalizeYnNullable(request.activeYn()),
                normalize(request.remark())
        );

        return new CodeDetailCommandResponse(codeDetail.getCodeDtlId());
    }

    @Transactional
    public void deleteCodeDetail(Integer codeDtlId) {
        TbCodeDtl codeDetail = codeDetailRepository.findByCodeDtlIdAndDeletedYn(codeDtlId, "N")
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 코드 상세입니다. codeDtlId=" + codeDtlId));

        codeDetail.delete();
    }

    private CodeGroupResponse toCodeGroupResponse(CodeGroupRow row) {
        return new CodeGroupResponse(
                row.getCodeId(),
                row.getCodeGroupCd(),
                row.getCodeGroupName(),
                row.getRemark()
        );
    }

    private CodeDetailResponse toCodeDetailResponse(CodeDetailRow row) {
        return new CodeDetailResponse(
                row.getCodeDtlId(),
                row.getCodeId(),
                row.getCodeGroupCd(),
                row.getCodeGroupName(),
                row.getCodeValueCd(),
                row.getCodeName(),
                row.getSortOrder(),
                row.getRemark()
        );
    }

    private String requireText(String value, String message) {
        String normalized = normalize(value);

        if (normalized == null) {
            throw new IllegalArgumentException(message);
        }

        return normalized;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private String normalizeYn(String value, String defaultValue) {
        String normalized = normalize(value);

        if (normalized == null) {
            return defaultValue;
        }

        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new IllegalArgumentException("activeYn은 Y 또는 N만 사용할 수 있습니다.");
        }

        return normalized;
    }

    private String normalizeYnNullable(String value) {
        String normalized = normalize(value);

        if (normalized == null) {
            return null;
        }

        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new IllegalArgumentException("activeYn은 Y 또는 N만 사용할 수 있습니다.");
        }

        return normalized;
    }
}