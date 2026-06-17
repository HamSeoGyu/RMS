package com.robot4.rms.code.dto;

import com.robot4.rms.code.repository.CodeGroupRow;

public record CodeGroupResponse(
        Integer codeId,
        String codeGroupCd,
        String codeGroupName,
        String remark
) {
    public static CodeGroupResponse from(CodeGroupRow row) {
        return new CodeGroupResponse(
                row.getCodeId(),
                row.getCodeGroupCd(),
                row.getCodeGroupName(),
                row.getRemark()
        );
    }
}