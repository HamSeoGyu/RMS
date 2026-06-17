package com.robot4.rms.code.dto;

import com.robot4.rms.code.repository.CodeDetailRow;

public record CodeDetailResponse(
        Integer codeDtlId,
        Integer codeId,
        String codeGroupCd,
        String codeGroupName,
        String codeValueCd,
        String codeName,
        Integer sortOrder,
        String remark
) {
    public static CodeDetailResponse from(CodeDetailRow row) {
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