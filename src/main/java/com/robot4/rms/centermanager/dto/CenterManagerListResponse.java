package com.robot4.rms.centermanager.dto;

import java.time.LocalDateTime;

/**
 * PDF 5페이지 "담당자 현황" Draw 그리드 응답.
 *
 * 컬럼 매핑:
 *   담당자명   = managerName
 *   담당지점   = centerName (centerId로 JOIN)
 *   연락처     = managerPhone
 *   이메일     = managerEmail
 *   주/부      = managerTypeCd (PRIMARY/SECONDARY)
 *   상태       = activeYn
 */
public record CenterManagerListResponse(
        Integer managerId,
        Integer centerId,
        String centerName,
        String managerName,
        String managerRole,
        String managerTypeCd,
        String managerPhone,
        String managerEmail,
        String activeYn,
        LocalDateTime createdAt
) {}