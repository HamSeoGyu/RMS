package com.robot4.rms.code.dto;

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
}