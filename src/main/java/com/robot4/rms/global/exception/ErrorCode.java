package com.robot4.rms.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 공통
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "요청값이 올바르지 않습니다."),
    INVALID_JSON(HttpStatus.BAD_REQUEST, "요청 JSON 형식이 올바르지 않습니다."),
    DUPLICATE_RESOURCE(HttpStatus.BAD_REQUEST, "이미 등록된 데이터입니다."),
    DATA_INTEGRITY_VIOLATION(HttpStatus.BAD_REQUEST, "데이터 제약조건을 위반했습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),

    // 인증
    INVALID_LOGIN(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다."),
    ACCOUNT_LOCKED(HttpStatus.FORBIDDEN, "잠긴 계정입니다."),
    ACCOUNT_INACTIVE(HttpStatus.FORBIDDEN, "비활성 계정입니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증이 필요합니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),

    // 디바이스
    DEVICE_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 디바이스입니다."),
    DEVICE_NO_DUPLICATED(HttpStatus.BAD_REQUEST, "이미 등록된 디바이스 ID입니다."),
    DEVICE_MODEL_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 모델입니다."),
    DEVICE_MODEL_VERSION_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 모델 버전입니다."),
    DEVICE_MODEL_DUPLICATED(HttpStatus.BAD_REQUEST, "이미 존재하는 모델명입니다."),
    DEVICE_MODEL_VERSION_DUPLICATED(HttpStatus.BAD_REQUEST, "이미 존재하는 모델 버전입니다."),
    DEVICE_MODEL_DELETE_BLOCKED(HttpStatus.BAD_REQUEST, "하위 모델 버전이 존재하여 모델을 삭제할 수 없습니다."),
    DEVICE_MODEL_VERSION_DELETE_BLOCKED(HttpStatus.BAD_REQUEST, "해당 모델 버전을 사용하는 디바이스가 존재하여 삭제할 수 없습니다."),

    // 임대
    RENTAL_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 임대 정보입니다."),
    RENTAL_MAPPING_MISMATCH(HttpStatus.BAD_REQUEST, "임대 정보와 디바이스/사용자 정보가 일치하지 않습니다."),

    // 사용자 / 센터
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 사용자입니다."),
    CENTER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 센터입니다."),
    RENTAL_COMPANY_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 렌탈 업체입니다."),
    MANAGEMENT_COMPANY_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 관리업체입니다."),
    CENTER_MANAGER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 센터 담당자입니다."),
    CENTER_PRIMARY_MANAGER_DUPLICATED(HttpStatus.BAD_REQUEST, "해당 센터에는 이미 주담당자가 존재합니다."),
    MANAGEMENT_COMPANY_MANAGER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 관리업체 담당자입니다."),

    // 공통코드
    CODE_GROUP_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 코드 그룹입니다."),
    CODE_GROUP_INACTIVE(HttpStatus.BAD_REQUEST, "존재하지 않거나 비활성 상태인 코드 그룹입니다."),
    CODE_GROUP_DUPLICATED(HttpStatus.BAD_REQUEST, "이미 존재하는 코드 그룹 코드입니다."),
    CODE_DETAIL_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 코드 상세입니다."),
    CODE_DETAIL_DUPLICATED(HttpStatus.BAD_REQUEST, "이미 존재하는 코드 상세 값입니다."),

    // 파일
    FILE_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 파일입니다."),
    MANUAL_FILE_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 매뉴얼 파일입니다."),
    NOT_MANUAL_FILE(HttpStatus.BAD_REQUEST, "매뉴얼 파일이 아닙니다."),
    FILE_REQUIRED(HttpStatus.BAD_REQUEST, "업로드할 파일은 필수입니다."),
    ORIGINAL_FILE_NAME_REQUIRED(HttpStatus.BAD_REQUEST, "원본 파일명이 없습니다."),
    INVALID_ORIGINAL_FILE_NAME(HttpStatus.BAD_REQUEST, "원본 파일명이 올바르지 않습니다."),
    STORED_FILE_NAME_REQUIRED(HttpStatus.BAD_REQUEST, "저장 파일명이 없습니다."),
    INVALID_STORED_FILE_NAME(HttpStatus.BAD_REQUEST, "저장 파일명이 올바르지 않습니다."),
    INVALID_FILE_PATH(HttpStatus.BAD_REQUEST, "허용되지 않은 파일 경로입니다."),
    INVALID_FILE_NAME(HttpStatus.BAD_REQUEST, "허용되지 않은 파일명입니다."),
    FILE_BASE_PATH_NOT_CONFIGURED(HttpStatus.BAD_REQUEST, "파일 기본 경로 설정이 없습니다."),
    FILE_SAVE_FAILED(HttpStatus.BAD_REQUEST, "파일 저장 중 오류가 발생했습니다."),
    FILE_NOT_EXISTS(HttpStatus.BAD_REQUEST, "실제 파일이 존재하지 않습니다."),
    FILE_NOT_READABLE(HttpStatus.BAD_REQUEST, "파일을 읽을 수 없습니다."),

    // 생체
    BIOMETRIC_LOG_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 생체 로그입니다."),
    BIOMETRIC_LOG_DUPLICATED(HttpStatus.BAD_REQUEST, "이미 해당 날짜의 생체 로그가 존재합니다."),

    // 응급
    EMERGENCY_LOG_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 응급 로그입니다."),

    // AS
    AS_REQUEST_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 AS 요청입니다.");

    private final HttpStatus status;
    private final String message;
}