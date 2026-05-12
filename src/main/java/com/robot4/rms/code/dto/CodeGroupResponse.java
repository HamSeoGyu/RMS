package com.robot4.rms.code.dto;

public record CodeGroupResponse(
        Integer codeId,
        String codeGroupCd,
        String codeGroupName,
        String remark
) {
}