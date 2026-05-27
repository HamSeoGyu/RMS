package com.robot4.rms.code.service;

import com.robot4.rms.code.dto.*;
import com.robot4.rms.code.entity.TbCode;
import com.robot4.rms.code.entity.TbCodeDtl;
import com.robot4.rms.code.repository.CodeDetailRepository;
import com.robot4.rms.code.repository.CodeDetailRow;
import com.robot4.rms.code.repository.CodeGroupRow;
import com.robot4.rms.code.repository.CodeRepository;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.robot4.rms.global.util.TextUtils.*;
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CodeService {

    private final CodeRepository codeRepository;
    private final CodeDetailRepository codeDetailRepository;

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
     * 공통코드 상세 목록 조회
     *
     * codeGroupCd가 있으면 해당 그룹만 조회하고,
     * codeGroupCd가 없으면 전체 상세 코드를 조회합니다.
     */
    public List<CodeDetailResponse> getCodeDetails(String codeGroupCd) {
        String normalizedCodeGroupCd = normalize(codeGroupCd);

        return codeDetailRepository.findCodeDetails(normalizedCodeGroupCd)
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
            throw new BusinessException(ErrorCode.CODE_GROUP_DUPLICATED, "codeGroupCd=" + codeGroupCd);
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
                .orElseThrow(() -> new BusinessException(ErrorCode.CODE_GROUP_NOT_FOUND, "codeId=" + codeId));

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
                .orElseThrow(() -> new BusinessException(ErrorCode.CODE_GROUP_NOT_FOUND, "codeId=" + codeId));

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
                .orElseThrow(() -> new BusinessException(ErrorCode.CODE_GROUP_INACTIVE, "codeId=" + codeId));

        String codeValueCd = requireText(request.codeValueCd(), "코드값은 필수입니다.");
        String codeName = requireText(request.codeName(), "코드명은 필수입니다.");
        String activeYn = normalizeYn(request.activeYn(), "Y");

        if (codeDetailRepository.existsByCodeIdAndCodeValueCdAndDeletedYn(codeId, codeValueCd, "N")) {
            throw new BusinessException(
                    ErrorCode.CODE_DETAIL_DUPLICATED,
                    "codeId=" + codeId + ", codeValueCd=" + codeValueCd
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
                .orElseThrow(() -> new BusinessException(ErrorCode.CODE_DETAIL_NOT_FOUND, "codeDtlId=" + codeDtlId));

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
                .orElseThrow(() -> new BusinessException(ErrorCode.CODE_DETAIL_NOT_FOUND, "codeDtlId=" + codeDtlId));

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

}