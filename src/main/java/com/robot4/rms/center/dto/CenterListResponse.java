package com.robot4.rms.center.dto;

import java.time.LocalDateTime;

/**
 * PDF 화면설계 5페이지 "지점 관리" 그리드 응답.
 *
 * 그리드 컬럼 매핑:
 *   상태       = activeYn
 *   지점       = centerName
 *   주담당자   = primaryManagerName (manager_type_cd='PRIMARY' LEFT JOIN)
 *   주담당자연락처 = primaryManagerPhone
 *   주소       = address
 *   상세주소   = addressDetail
 *   지점장명   = centerHeadName
 *   대표전화번호 = representativePhone
 *   대표팩스번호 = representativeFax
 */
public record CenterListResponse(
        Integer centerId,
        String centerName,
        String centerTypeCd,
        String activeYn,
        Integer primaryManagerId,
        String primaryManagerName,
        String primaryManagerPhone,
        String address,
        String addressDetail,
        String zipCode,
        String centerHeadName,
        String representativePhone,
        String representativeFax,
        LocalDateTime createdAt
) {}