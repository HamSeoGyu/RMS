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
}