# RMS DB 테이블 레이아웃

## 개요

RMS(Rental Management System) 데이터베이스 테이블 명세서입니다. 모든 테이블은 공통 컬럼(`created_at`, `updated_at`, `deleted_yn`, `deleted_at`, `active_yn`)을 포함하며, 코드성 컬럼은 공통코드(COM_CD) 값을 직접 저장합니다.

## 목차

### 테이블 목록

1. [`management_company`](#1-management-company) - 관리업체 정보
2. [`management_company_manager`](#2-management-company-manager) - 관리업체 담당자 정보
3. [`rental_company`](#3-rental-company) - 임대업체 정보
4. [`center`](#4-center) - 센터 정보
5. [`center_manager`](#5-center-manager) - 센터 담당자 정보
6. [`device_model`](#6-device-model) - 디바이스 모델 정보
7. [`device_model_version`](#7-device-model-version) - 디바이스 모델 버전 정보
8. [`file`](#8-file) - 공용 파일 정보
9. [`device`](#9-device) - 디바이스 개별 장비 정보
10. [`app_user`](#10-app-user) - 사용자 정보
11. [`device_rental`](#11-device-rental) - 디바이스 임대 이력
12. [`as_request`](#12-as-request) - AS 신청 및 처리 이력
13. [`biometric_current_status`](#13-biometric-current-status) - 생체 현재 상태
14. [`biometric_log`](#14-biometric-log) - 생체 일별 요약 로그
15. [`emergency_log`](#15-emergency-log) - 응급 로그
16. [`tb_code`](#16-tb-code) - 공통 코드 그룹
17. [`tb_code_dtl`](#17-tb-code-dtl) - 공통 코드 상세
18. [`account_user`](#18-account-user) - 로그인 계정 정보(JWT 인증 대상)

### 공통 코드 목록

1. [공통 코드 그룹 및 상세값](#1-공통-코드-그룹-및-상세값)
2. [JWT 계정 공통코드 추가](#2-JWT-계정-공통코드-추가)

---

## 테이블 정의

### 1. `management_company`

**관리업체 정보**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `management_company_id` | 관리업체 ID | `INT AUTO_INCREMENT` | Y |  | N |  |  |
| 2 | `company_name` | 업체명 | `VARCHAR(100)` |  |  | N |  |  |
| 3 | `business_registration_no` | 사업자등록번호 | `VARCHAR(30)` |  |  | Y |  | 기존 business_no 명칭을 명확화 |
| 4 | `representative_phone` | 대표 연락처 | `VARCHAR(30)` |  |  | Y |  | 기존 phone 명칭을 명확화 |
| 5 | `address` | 주소 | `VARCHAR(200)` |  |  | Y |  |  |
| 6 | `address_detail` | 상세주소 | `VARCHAR(150)` |  |  | Y |  |  |
| 7 | `zip_code` | 우편번호 | `VARCHAR(10)` |  |  | Y |  | 기존 zipcode 명칭을 snake_case로 통일 |
| 8 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 9 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 10 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 11 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 12 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 13 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 2. `management_company_manager`

**관리업체 담당자 정보**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `manager_id` | 관리업체 담당자 ID | `INT AUTO_INCREMENT` | Y |  | N |  | 담당자 테이블 내 PK를 manager_id로 단순화 |
| 2 | `management_company_id` | 관리업체 ID | `INT` |  | `management_company.management_company_id` | N |  |  |
| 3 | `manager_name` | 담당자명 | `VARCHAR(50)` |  |  | N |  |  |
| 4 | `manager_role` | 담당 역할 | `VARCHAR(30)` |  |  | Y |  |  |
| 5 | `manager_phone` | 담당자 연락처 | `VARCHAR(30)` |  |  | Y |  | 기존 phone 명칭을 manager 계열로 통일 |
| 6 | `manager_email` | 담당자 이메일 | `VARCHAR(100)` |  |  | Y |  | 기존 email 명칭을 manager 계열로 통일 |
| 7 | `sort_order` | 정렬 순서 | `TINYINT` |  |  | Y |  | 요청 기준에 따라 TINYINT 적용 |
| 8 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 9 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 10 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 11 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 12 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 13 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 3. `rental_company`

**임대업체 정보**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `rental_company_id` | 임대업체 ID | `INT AUTO_INCREMENT` | Y |  | N |  |  |
| 2 | `management_company_id` | 관리업체 ID | `INT` |  | `management_company.management_company_id` | N |  |  |
| 3 | `company_name` | 업체명 | `VARCHAR(100)` |  |  | N |  |  |
| 4 | `business_registration_no` | 사업자등록번호 | `VARCHAR(30)` |  |  | Y |  | 기존 business_no 명칭을 명확화 |
| 5 | `representative_phone` | 대표 연락처 | `VARCHAR(30)` |  |  | Y |  | 기존 phone 명칭을 명확화 |
| 6 | `address` | 주소 | `VARCHAR(200)` |  |  | Y |  |  |
| 7 | `address_detail` | 상세주소 | `VARCHAR(150)` |  |  | Y |  |  |
| 8 | `zip_code` | 우편번호 | `VARCHAR(10)` |  |  | Y |  |  |
| 9 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 10 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 11 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 12 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 13 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 14 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 4. `center`

**센터 정보**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `center_id` | 센터 ID | `INT AUTO_INCREMENT` | Y |  | N |  |  |
| 2 | `rental_company_id` | 임대업체 ID | `INT` |  | `rental_company.rental_company_id` | N |  |  |
| 3 | `center_name` | 센터명 | `VARCHAR(100)` |  |  | N |  |  |
| 4 | `center_type_cd` | 센터 유형 코드 | `VARCHAR(30)` |  |  | Y |  | COM_CD: CENTER_TYPE 코드값 직접 저장 |
| 5 | `headquarters_yn` | 본점 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=본점, N=일반센터 |
| 6 | `representative_phone` | 대표 연락처 | `VARCHAR(30)` |  |  | Y |  | 기존 phone 명칭을 명확화 |
| 7 | `address` | 주소 | `VARCHAR(200)` |  |  | Y |  |  |
| 8 | `address_detail` | 상세주소 | `VARCHAR(150)` |  |  | Y |  |  |
| 9 | `zip_code` | 우편번호 | `VARCHAR(10)` |  |  | Y |  |  |
| 10 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 11 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 12 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 13 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 14 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 15 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 5. `center_manager`

**센터 담당자 정보**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `manager_id` | 센터 담당자 ID | `INT AUTO_INCREMENT` | Y |  | N |  | 담당자 테이블 내 PK를 manager_id로 단순화 |
| 2 | `center_id` | 센터 ID | `INT` |  | `center.center_id` | N |  |  |
| 3 | `manager_name` | 담당자명 | `VARCHAR(50)` |  |  | N |  |  |
| 4 | `manager_role` | 담당 역할 | `VARCHAR(30)` |  |  | Y |  |  |
| 5 | `manager_phone` | 담당자 연락처 | `VARCHAR(30)` |  |  | Y |  | 기존 phone 명칭을 manager 계열로 통일 |
| 6 | `manager_email` | 담당자 이메일 | `VARCHAR(100)` |  |  | Y |  | 기존 email 명칭을 manager 계열로 통일 |
| 7 | `sort_order` | 정렬 순서 | `TINYINT` |  |  | Y |  | 요청 기준에 따라 TINYINT 적용 |
| 8 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 9 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 10 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 11 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 12 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 13 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 6. `device_model`

**디바이스 모델 정보**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `model_id` | 모델 ID | `INT AUTO_INCREMENT` | Y |  | N |  |  |
| 2 | `model_name` | 모델명 | `VARCHAR(100)` |  |  | N |  |  |
| 3 | `manufacturer_name` | 제조사명 | `VARCHAR(100)` |  |  | Y |  | 기존 manufacturer 명칭을 명확화 |
| 4 | `device_type_cd` | 기기 유형 코드 | `VARCHAR(30)` |  |  | Y |  | COM_CD: DEVICE_TYPE 코드값 직접 저장 |
| 5 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 6 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 7 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 8 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 9 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 10 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 7. `device_model_version`

**디바이스 모델 버전 정보**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `model_version_id` | 모델 버전 ID | `INT AUTO_INCREMENT` | Y |  | N |  |  |
| 2 | `model_id` | 모델 ID | `INT` |  | `device_model.model_id` | N |  | 상위 모델 참조 |
| 3 | `manual_file_id` | 매뉴얼 파일 ID | `BIGINT` |  | `file.file_id` | Y |  | file.file_category_cd='MANUAL' 권장 |
| 4 | `model_version` | 모델 버전 | `VARCHAR(30)` |  |  | N |  | 예: v1.0, v2.1 |
| 5 | `model_code` | 모델 코드 | `VARCHAR(50)` |  |  | Y |  | 버전 단위 모델 코드 |
| 6 | `specification` | 스펙 설명 | `TEXT` |  |  | Y |  |  |
| 7 | `released_at` | 출시 일시 | `DATETIME` |  |  | Y |  | 기존 release_date를 _at 규칙으로 변경 |
| 8 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 9 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 10 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 11 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 12 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 13 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 8. `file`

**공용 파일 정보**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `file_id` | 파일 ID | `BIGINT AUTO_INCREMENT` | Y |  | N |  | 파일은 누적 가능성이 있어 BIGINT 유지 |
| 2 | `file_category_cd` | 파일 카테고리 코드 | `VARCHAR(30)` |  |  | N |  | COM_CD: FILE_CATEGORY 코드값 직접 저장 |
| 3 | `original_file_name` | 원본 파일명 | `VARCHAR(255)` |  |  | N |  | 사용자가 업로드한 원본 파일명 |
| 4 | `stored_file_name` | 저장 파일명 | `VARCHAR(255)` |  |  | N |  | 기존 saved_file_name 명칭을 저장 의미로 명확화 |
| 5 | `file_uuid` | 파일 UUID 키 | `VARCHAR(100)` |  |  | N |  | 중복 없는 파일 식별값 |
| 6 | `file_extension` | 파일 확장자 | `VARCHAR(20)` |  |  | N |  | 기존 file_ext 명칭을 명확화 |
| 7 | `file_path_key` | 파일 경로 키 | `VARCHAR(100)` |  |  | N |  | config 파일에 정의한 경로 키 |
| 8 | `file_relative_path` | 파일 상대 경로 | `VARCHAR(255)` |  |  | N |  | config 기준 상대 경로 |
| 9 | `file_size_bytes` | 파일 크기(byte) | `BIGINT` |  |  | Y |  | 기존 file_size 단위를 명확화 |
| 10 | `mime_type` | MIME 타입 | `VARCHAR(100)` |  |  | Y |  | application/pdf 등 |
| 11 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 12 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 13 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 14 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 15 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 9. `device`

**디바이스 개별 장비 정보**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `device_id` | 디바이스 ID | `INT AUTO_INCREMENT` | Y |  | N |  |  |
| 2 | `model_version_id` | 모델 버전 ID | `INT` |  | `device_model_version.model_version_id` | N |  |  |
| 3 | `center_id` | 센터 ID | `INT` |  | `center.center_id` | N |  |  |
| 4 | `sent_to_center_at` | 지점발송일 | `DATETIME` |  |  | Y |  | PDF 디바이스 현황의 지점발송일 표시용 |
| 5 | `shipment_status_cd` | 디바이스 발송 상태 코드 | `VARCHAR(30)` |  |  | Y |  | COM_CD: DEVICE_SHIPMENT_STATUS 코드값 직접 저장 |
| 6 | `device_no` | 디바이스 관리번호 | `VARCHAR(100)` |  |  | N |  | UNIQUE |
| 7 | `device_status_cd` | 디바이스 상태 코드 | `VARCHAR(30)` |  |  | N |  | COM_CD: DEVICE_STATUS 코드값 직접 저장 |
| 8 | `rental_availability_cd` | 임대 가능 상태 코드 | `VARCHAR(30)` |  |  | N |  | COM_CD: DEVICE_RENTAL_AVAILABILITY 코드값 직접 저장 |
| 9 | `battery_level` | 배터리 잔량 | `INT` |  |  | Y |  |  |
| 10 | `warehoused_at` | 입고 일시 | `DATETIME` |  |  | Y |  | 기존 warehousing_date를 _at 규칙으로 변경 |
| 11 | `last_rented_at` | 최근 임대 일시 | `DATETIME` |  |  | Y |  | 기존 last_rental_date를 _at 규칙으로 변경 |
| 12 | `last_as_at` | 최근 AS 일시 | `DATETIME` |  |  | Y |  | 기존 last_as_date를 _at 규칙으로 변경 |
| 13 | `disposed_at` | 폐기 일시 | `DATETIME` |  |  | Y |  | 폐기 상태가 된 일시 |
| 14 | `replaced_at` | 최근 교체일 | `DATETIME` |  |  | Y |  | PDF 디바이스 현황의 교체 수량/최근 교체 기준 보강 |
| 15 | `replacement_reason` | 최근 교체 사유 | `TEXT` |  |  | Y |  | 교체 사유 또는 참고 내용 |
| 16 | `status_updated_at` | 상태 변경일시 | `DATETIME` |  |  | Y |  | 디바이스 상태/발송 상태 변경 시각 |
| 17 | `disposal_reason_cd` | 폐기 사유 코드 | `VARCHAR(30)` |  |  | Y |  | COM_CD: DISPOSAL_REASON 코드값 직접 저장 |
| 18 | `disposal_reason_detail` | 폐기 사유 상세 | `TEXT` |  |  | Y |  | 수리불가 등 상세 사유 |
| 19 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 20 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 21 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 22 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 23 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 24 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 10. `app_user`

**사용자 정보**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `user_id` | 사용자 ID | `INT AUTO_INCREMENT` | Y |  | N |  |  |
| 2 | `user_name` | 사용자명 | `VARCHAR(50)` |  |  | N |  |  |
| 3 | `birth_date` | 생년월일 | `DATE` |  |  | N |  | 날짜만 필요하므로 DATE 유지 |
| 4 | `user_phone` | 사용자 연락처 | `VARCHAR(30)` |  |  | N |  | 기존 phone 명칭을 사용자 기준으로 명확화 |
| 5 | `gender` | 성별 | `VARCHAR(10)` |  |  | Y |  |  |
| 6 | `address` | 주소 | `VARCHAR(200)` |  |  | Y |  |  |
| 7 | `address_detail` | 상세주소 | `VARCHAR(150)` |  |  | Y |  |  |
| 8 | `zip_code` | 우편번호 | `VARCHAR(10)` |  |  | Y |  |  |
| 9 | `joined_at` | 가입 일시 | `DATETIME` |  |  | Y |  | 기존 join_date를 _at 규칙으로 변경 |
| 10 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 11 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 12 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 13 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 14 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 15 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 11. `device_rental`

**디바이스 임대 이력**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `rental_id` | 임대 이력 ID | `BIGINT AUTO_INCREMENT` | Y |  | N |  | 이력 테이블이므로 BIGINT 유지 |
| 2 | `device_id` | 디바이스 ID | `INT` |  | `device.device_id` | N |  |  |
| 3 | `user_id` | 사용자 ID | `INT` |  | `app_user.user_id` | N |  |  |
| 4 | `center_id` | 센터 ID | `INT` |  | `center.center_id` | N |  |  |
| 5 | `request_manager_id` | 접수 담당자 ID | `INT` |  | `center_manager.manager_id` | Y |  | 기존 req_center_manager_id 단순화 |
| 6 | `request_manager_name_snapshot` | 접수 담당자명 스냅샷 | `VARCHAR(50)` |  |  | Y |  | 접수 시점 담당자 이름 보관 |
| 7 | `approval_manager_id` | 승인 담당자 ID | `INT` |  | `center_manager.manager_id` | Y |  | 기존 approve_center_manager_id 단순화 |
| 8 | `approval_manager_name_snapshot` | 승인 담당자명 스냅샷 | `VARCHAR(50)` |  |  | Y |  | 승인 시점 담당자 이름 보관 |
| 9 | `planned_start_at` | 사용 예정 시작 일시 | `DATETIME` |  |  | Y |  |  |
| 10 | `return_due_at` | 반납 예정 일시 | `DATETIME` |  |  | Y |  | 기존 return_due_date를 _at 규칙으로 변경 |
| 11 | `received_at` | 실제 기기 수령 일시 | `DATETIME` |  |  | Y |  | 기존 actual_received_at 명칭 단순화 |
| 12 | `returned_at` | 실제 기기 반납 일시 | `DATETIME` |  |  | Y |  | 기존 actual_return_at 명칭 단순화 |
| 13 | `wearing_yn` | 디바이스 착용 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=착용중, N=미착용 |
| 14 | `rental_status_cd` | 임대 진행 상태 코드 | `VARCHAR(30)` |  |  | N |  | COM_CD: RENTAL_STATUS 코드값 직접 저장 |
| 15 | `approval_status_cd` | 승인 상태 코드 | `VARCHAR(30)` |  |  | Y |  | COM_CD: RENTAL_APPROVAL_STATUS 코드값 직접 저장 |
| 16 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 17 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 18 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 19 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 20 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 21 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 12. `as_request`

**AS 신청 및 처리 이력**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `as_id` | AS 이력 ID | `BIGINT AUTO_INCREMENT` | Y |  | N |  | 기존 as_request_id를 as_id로 단순화 |
| 2 | `device_id` | 디바이스 ID | `INT` |  | `device.device_id` | N |  |  |
| 3 | `user_id` | 신청자(사용자) ID | `INT` |  | `app_user.user_id` | N |  |  |
| 4 | `center_id` | 접수 센터 ID | `INT` |  | `center.center_id` | N |  |  |
| 5 | `check_manager_id` | 확인 담당자 ID | `INT` |  | `center_manager.manager_id` | Y |  | 기존 check_center_manager_id 단순화 |
| 6 | `check_manager_name_snapshot` | 확인 담당자명 스냅샷 | `VARCHAR(50)` |  |  | Y |  | 확인 시점 담당자 이름 보관 |
| 7 | `repair_manager_id` | 수리 담당자 ID | `INT` |  | `management_company_manager.manager_id` | Y |  | 기존 repair_management_company_manager_id 단순화 |
| 8 | `repair_manager_name_snapshot` | 수리 담당자명 스냅샷 | `VARCHAR(50)` |  |  | Y |  | 수리 시점 담당자 이름 보관 |
| 9 | `request_type_cd` | AS 요청 유형 코드 | `VARCHAR(30)` |  |  | Y |  | COM_CD: AS_REQUEST_TYPE 코드값 직접 저장 |
| 10 | `request_status_cd` | AS 요청 상태 코드 | `VARCHAR(30)` |  |  | N |  | COM_CD: AS_REQUEST_STATUS 코드값 직접 저장 |
| 11 | `received_at` | 접수 일시 | `DATETIME` |  |  | N |  | 기존 receipt_at 명칭을 _at 규칙으로 변경 |
| 12 | `checked_at` | 확인 일시 | `DATETIME` |  |  | Y |  | 기존 check_at 명칭을 _at 규칙으로 변경 |
| 13 | `picked_up_at` | 수거 일시 | `DATETIME` |  |  | Y |  | 기존 pickup_at 명칭을 _at 규칙으로 변경 |
| 14 | `completed_at` | 완료 일시 | `DATETIME` |  |  | Y |  | 기존 complete_at 명칭을 _at 규칙으로 변경 |
| 15 | `sent_to_management_company_at` | 관리업체 발송 일시 | `DATETIME` |  |  | Y |  | AS 처리를 위해 관리업체로 발송한 일시 |
| 16 | `reshipped_at` | 재발송 일시 | `DATETIME` |  |  | Y |  | 기존 재발송일은 유지하되 _at 규칙으로 명칭 정리 |
| 17 | `symptom` | 증상 | `VARCHAR(100)` |  |  | Y |  |  |
| 18 | `request_detail` | 접수 상세 | `TEXT` |  |  | Y |  |  |
| 19 | `process_result_detail` | 처리 결과 상세 | `TEXT` |  |  | Y |  |  |
| 20 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 21 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 22 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 23 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 24 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 25 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 13. `biometric_current_status`

**생체 현재 상태**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `device_id` | 디바이스 ID | `INT` | Y | `device.device_id` | N |  | 디바이스별 최신 상태 1건 저장 |
| 2 | `rental_id` | 임대 이력 ID | `BIGINT` |  | `device_rental.rental_id` | Y |  | 임대 중인 경우 연결 |
| 3 | `user_id` | 사용자 ID | `INT` |  | `app_user.user_id` | Y |  | 디바이스 착용 사용자 |
| 4 | `battery_level` | 배터리 잔량(%) | `TINYINT` |  |  | Y |  | 최근 MQTT 수신 배터리값 |
| 5 | `wearing_yn` | 착용 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=착용, N=미착용 |
| 6 | `resp_rate` | 현재 호흡수 | `DECIMAL(5,2)` |  |  | Y |  | 최근 수신 호흡수 |
| 7 | `heart_rate` | 현재 심박수 | `SMALLINT` |  |  | Y |  | 최근 수신 심박수 |
| 8 | `step_count` | 현재 걸음수 | `INT` |  |  | N | `0` | 디바이스가 전송한 최신 누적 걸음수 |
| 9 | `latitude` | 최근 위치 위도 | `DECIMAL(10,7)` |  |  | Y |  |  |
| 10 | `longitude` | 최근 위치 경도 | `DECIMAL(10,7)` |  |  | Y |  |  |
| 11 | `location_address` | 최근 사용자 위치 주소 | `VARCHAR(255)` |  |  | Y |  | 위경도 기반 변환 주소 또는 디바이스 전송 주소 |
| 12 | `last_received_at` | 최근 데이터 수신 일시 | `DATETIME(3)` |  |  | N |  | 500ms 단위 MQTT 데이터 수신 시각 |
| 13 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 14 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 15 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 16 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 17 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 14. `biometric_log`

**생체 일별 요약 로그**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `log_id` | 생체 로그 ID | `BIGINT AUTO_INCREMENT` | Y |  | N |  | 로그/요약 이력 테이블이므로 BIGINT 유지 |
| 2 | `device_id` | 디바이스 ID | `INT` |  | `device.device_id` | N |  |  |
| 3 | `rental_id` | 임대 이력 ID | `BIGINT` |  | `device_rental.rental_id` | N |  |  |
| 4 | `user_id` | 사용자 ID | `INT` |  | `app_user.user_id` | N |  |  |
| 5 | `log_date` | 생체 로그 기준 날짜 | `DATE` |  |  | N |  | device_id + user_id + log_date UNIQUE 권장 |
| 6 | `daily_usage_mins` | 일일 사용시간(분) | `INT` |  |  | N | `0` | 착용 상태 수신 구간 기준 일별 집계 |
| 7 | `avg_resp_rate` | 일일 평균 호흡수 | `DECIMAL(5,2)` |  |  | Y |  | 500ms 수신 호흡수의 일별 평균 |
| 8 | `daily_steps` | 일일 총 걸음 수 | `INT` |  |  | N | `0` | 오늘 00:00부터 현재까지의 누적 걸음수 |
| 9 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 10 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 11 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 12 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 13 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 14 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 15. `emergency_log`

**응급 로그**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `emergency_log_id` | 응급 로그 ID | `BIGINT AUTO_INCREMENT` | Y |  | N |  | 로그 테이블이므로 BIGINT 유지 |
| 2 | `device_id` | 디바이스 ID | `INT` |  | `device.device_id` | N |  |  |
| 3 | `rental_id` | 임대 이력 ID | `BIGINT` |  | `device_rental.rental_id` | N |  |  |
| 4 | `user_id` | 사용자 ID | `INT` |  | `app_user.user_id` | N |  |  |
| 5 | `occurred_at` | 발생 시각 | `DATETIME` |  |  | N |  |  |
| 6 | `emergency_type_cd` | 응급 유형 코드 | `VARCHAR(30)` |  |  | N |  | COM_CD: EMERGENCY_TYPE 코드값 직접 저장 |
| 7 | `severity_cd` | 응급 심각도 코드 | `VARCHAR(30)` |  |  | Y |  | COM_CD: EMERGENCY_SEVERITY 코드값 직접 저장 |
| 8 | `action_status_cd` | 조치 상태 코드 | `VARCHAR(30)` |  |  | Y |  | COM_CD: EMERGENCY_ACTION_STATUS 코드값 직접 저장 |
| 9 | `resp_rate_at_event` | 발생 시점 호흡수 | `INT` |  |  | Y |  | 응급 발생 시점 순간 호흡수 |
| 10 | `action_content` | 조치 내용 | `TEXT` |  |  | Y |  |  |
| 11 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 12 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 13 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 14 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 15 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 16 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

### 16. `tb_code`

**공통 코드 그룹**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `code_id` | 코드 그룹 ID | `INT AUTO_INCREMENT` | Y |  | N |  | 공통코드 기준 테이블이므로 INT 적용 |
| 2 | `code_group_cd` | 코드 그룹 코드 | `VARCHAR(50)` |  |  | N |  | UNIQUE, 예: DEVICE_STATUS |
| 3 | `code_group_name` | 코드 그룹명 | `VARCHAR(100)` |  |  | N |  |  |
| 4 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |
| 5 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 6 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 7 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 8 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 9 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |

### 17. `tb_code_dtl`

**공통 코드 상세**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `code_dtl_id` | 코드 상세 ID | `INT AUTO_INCREMENT` | Y |  | N |  | 공통코드 기준 테이블이므로 INT 적용 |
| 2 | `code_id` | 코드 그룹 ID | `INT` |  | `tb_code.code_id` | N |  |  |
| 3 | `code_value_cd` | 코드값 | `VARCHAR(50)` |  |  | N |  | 예: NORMAL, APPROVED |
| 4 | `code_name` | 코드명 | `VARCHAR(100)` |  |  | N |  | 화면 표시명 |
| 5 | `sort_order` | 정렬 순서 | `TINYINT` |  |  | Y |  | 요청 기준에 따라 TINYINT 적용 |
| 6 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |
| 7 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 8 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 9 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 10 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 11 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |

### 18. `account_user`

**로그인 계정 정보(JWT 인증 대상)**

| No | 컬럼명 | 한글명(설명) | 데이터 타입 | PK | FK | NULL | 기본값 | 비고 |
|---|---|---|---|---|---|---|---|---|
| 1 | `account_id` | 로그인 계정 ID | `BIGINT AUTO_INCREMENT` | Y |  | N |  | JWT 인증 대상 계정 PK |
| 2 | `login_id` | 로그인 ID | `VARCHAR(50)` |  |  | N |  | 로그인에 사용하는 ID, UNIQUE 필요 |
| 3 | `password_hash` | 비밀번호 해시 | `VARCHAR(255)` |  |  | N |  | 평문 저장 금지. BCrypt 등 단방향 해시 저장 |
| 4 | `account_name` | 계정 사용자명 | `VARCHAR(50)` |  |  | N |  | 관리업체/임대업체/센터 담당자 이름 |
| 5 | `email` | 이메일 | `VARCHAR(100)` |  |  | Y |  | 알림/계정 식별 보조용 |
| 6 | `phone` | 연락처 | `VARCHAR(30)` |  |  | Y |  |  |
| 7 | `organization_type_cd` | 소속 유형 코드 | `VARCHAR(30)` |  | `tb_code_dtl.code_value_cd` | N |  | ACCOUNT_ORG_TYPE: MANAGEMENT_COMPANY/RENTAL_COMPANY/CENTER |
| 8 | `organization_id` | 소속 ID | `INT` |  |  | N |  | organization_type_cd에 따라 management_company_id/rental_company_id/center_id 의미 |
| 9 | `role_cd` | 권한 코드 | `VARCHAR(30)` |  | `tb_code_dtl.code_value_cd` | N |  | ACCOUNT_ROLE: ROLE_ADMIN 등 |
| 10 | `last_login_at` | 마지막 로그인 일시 | `DATETIME` |  |  | Y |  | 로그인 성공 시 갱신 |
| 11 | `password_changed_at` | 비밀번호 변경 일시 | `DATETIME` |  |  | Y |  | 비밀번호 변경 이력 관리용 |
| 12 | `failed_login_count` | 로그인 실패 횟수 | `INT` |  |  | N | `0` | 계정 잠금 정책 확장용 |
| 13 | `locked_yn` | 계정 잠금 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=잠금, N=정상 |
| 14 | `remark` | 비고 | `TEXT` |  |  | Y |  |  |
| 15 | `created_at` | 생성일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 16 | `updated_at` | 수정일시 | `DATETIME` |  |  | N | `CURRENT_TIMESTAMP` |  |
| 17 | `deleted_yn` | 삭제 여부 | `CHAR(1)` |  |  | N | `'N'` | Y=삭제, N=미삭제 |
| 18 | `deleted_at` | 삭제 일시 | `DATETIME` |  |  | Y |  | deleted_yn='Y'인 경우 삭제 일시 저장 |
| 19 | `active_yn` | 현재 사용 여부 | `CHAR(1)` |  |  | N | `'Y'` | Y=사용, N=미사용 |

---

## 공통 코드 정의

### 1. 공통 코드 그룹 및 상세값

| 코드 그룹 | 코드 그룹명 | 사용 컬럼 | code_value_cd | code_name |
|---|---|---|---|---|
| `CENTER_TYPE` | 센터 유형 | `center.center_type_cd` | `HEAD` | 본점 |
| `CENTER_TYPE` | 센터 유형 | `center.center_type_cd` | `CENTER` | 일반센터 |
| `CENTER_TYPE` | 센터 유형 | `center.center_type_cd` | `SERVICE` | 서비스센터 |
| `DEVICE_TYPE` | 디바이스 유형 | `device_model.device_type_cd` | `WATCH` | 시계형 |
| `DEVICE_TYPE` | 디바이스 유형 | `device_model.device_type_cd` | `BAND` | 밴드형 |
| `DEVICE_TYPE` | 디바이스 유형 | `device_model.device_type_cd` | `SENSOR` | 센서형 |
| `DEVICE_STATUS` | 디바이스 상태 | `device.device_status_cd` | `NORMAL` | 정상 |
| `DEVICE_STATUS` | 디바이스 상태 | `device.device_status_cd` | `CHECK` | 점검중 |
| `DEVICE_STATUS` | 디바이스 상태 | `device.device_status_cd` | `REPAIR` | 수리중 |
| `DEVICE_STATUS` | 디바이스 상태 | `device.device_status_cd` | `BROKEN` | 고장 |
| `DEVICE_STATUS` | 디바이스 상태 | `device.device_status_cd` | `DISPOSAL` | 폐기 |
| `DEVICE_RENTAL_AVAILABILITY` | 디바이스 임대 가능 상태 | `device.rental_availability_cd` | `AVAILABLE` | 임대가능 |
| `DEVICE_RENTAL_AVAILABILITY` | 디바이스 임대 가능 상태 | `device.rental_availability_cd` | `RENTED` | 임대중 |
| `DEVICE_RENTAL_AVAILABILITY` | 디바이스 임대 가능 상태 | `device.rental_availability_cd` | `RETURN_WAIT` | 반납대기 |
| `DEVICE_RENTAL_AVAILABILITY` | 디바이스 임대 가능 상태 | `device.rental_availability_cd` | `UNAVAILABLE` | 임대불가 |
| `DEVICE_SHIPMENT_STATUS` | 디바이스 발송 상태 | `device.shipment_status_cd` | `UNSHIPPED` | 미발송 |
| `DEVICE_SHIPMENT_STATUS` | 디바이스 발송 상태 | `device.shipment_status_cd` | `SHIPPED` | 출고 |
| `DEVICE_SHIPMENT_STATUS` | 디바이스 발송 상태 | `device.shipment_status_cd` | `RETURNED_TO_CENTER` | 회수 |
| `DEVICE_SHIPMENT_STATUS` | 디바이스 발송 상태 | `device.shipment_status_cd` | `CANCELLED` | 취소 |
| `DISPOSAL_REASON` | 폐기 사유 | `device.disposal_reason_cd` | `REPAIR_IMPOSSIBLE` | 수리불가 |
| `DISPOSAL_REASON` | 폐기 사유 | `device.disposal_reason_cd` | `LIFESPAN_EXPIRED` | 수명만료 |
| `DISPOSAL_REASON` | 폐기 사유 | `device.disposal_reason_cd` | `LOST` | 분실 |
| `DISPOSAL_REASON` | 폐기 사유 | `device.disposal_reason_cd` | `ETC` | 기타 |
| `RENTAL_STATUS` | 임대 진행 상태 | `device_rental.rental_status_cd` | `REQUESTED` | 신청 |
| `RENTAL_STATUS` | 임대 진행 상태 | `device_rental.rental_status_cd` | `RENTAL_APPROVED` | 임대승인 |
| `RENTAL_STATUS` | 임대 진행 상태 | `device_rental.rental_status_cd` | `RECEIVED` | 수령완료 |
| `RENTAL_STATUS` | 임대 진행 상태 | `device_rental.rental_status_cd` | `IN_USE` | 사용중 |
| `RENTAL_STATUS` | 임대 진행 상태 | `device_rental.rental_status_cd` | `RETURN_REQUEST` | 반납신청 |
| `RENTAL_STATUS` | 임대 진행 상태 | `device_rental.rental_status_cd` | `RETURNING` | 반납중 |
| `RENTAL_STATUS` | 임대 진행 상태 | `device_rental.rental_status_cd` | `RETURNED` | 반납완료 |
| `RENTAL_STATUS` | 임대 진행 상태 | `device_rental.rental_status_cd` | `LATE` | 연체 |
| `RENTAL_STATUS` | 임대 진행 상태 | `device_rental.rental_status_cd` | `CANCELLED` | 취소 |
| `RENTAL_APPROVAL_STATUS` | 임대 승인 상태 | `device_rental.approval_status_cd` | `PENDING` | 승인대기 |
| `RENTAL_APPROVAL_STATUS` | 임대 승인 상태 | `device_rental.approval_status_cd` | `APPROVED` | 승인 |
| `RENTAL_APPROVAL_STATUS` | 임대 승인 상태 | `device_rental.approval_status_cd` | `REJECTED` | 반려 |
| `RENTAL_APPROVAL_STATUS` | 임대 승인 상태 | `device_rental.approval_status_cd` | `CANCELLED` | 취소 |
| `AS_REQUEST_TYPE` | AS 요청 유형 | `as_request.request_type_cd` | `DEVICE_FAIL` | 기기고장 |
| `AS_REQUEST_TYPE` | AS 요청 유형 | `as_request.request_type_cd` | `BATTERY` | 배터리이상 |
| `AS_REQUEST_TYPE` | AS 요청 유형 | `as_request.request_type_cd` | `SENSOR` | 센서오류 |
| `AS_REQUEST_TYPE` | AS 요청 유형 | `as_request.request_type_cd` | `WEAR` | 착용불편 |
| `AS_REQUEST_TYPE` | AS 요청 유형 | `as_request.request_type_cd` | `ETC` | 기타 |
| `AS_REQUEST_STATUS` | AS 요청 상태 | `as_request.request_status_cd` | `RECEIVED` | 접수 |
| `AS_REQUEST_STATUS` | AS 요청 상태 | `as_request.request_status_cd` | `CHECKED` | 확인완료 |
| `AS_REQUEST_STATUS` | AS 요청 상태 | `as_request.request_status_cd` | `PICKED_UP` | 수거완료 |
| `AS_REQUEST_STATUS` | AS 요청 상태 | `as_request.request_status_cd` | `SENT_MC` | 관리업체발송 |
| `AS_REQUEST_STATUS` | AS 요청 상태 | `as_request.request_status_cd` | `REPAIRING` | 수리중 |
| `AS_REQUEST_STATUS` | AS 요청 상태 | `as_request.request_status_cd` | `COMPLETED` | 완료 |
| `AS_REQUEST_STATUS` | AS 요청 상태 | `as_request.request_status_cd` | `RESHIPPED` | 재발송완료 |
| `AS_REQUEST_STATUS` | AS 요청 상태 | `as_request.request_status_cd` | `HOLD` | 보류 |
| `AS_REQUEST_STATUS` | AS 요청 상태 | `as_request.request_status_cd` | `UNREPAIRABLE` | 수리불가 |
| `AS_REQUEST_STATUS` | AS 요청 상태 | `as_request.request_status_cd` | `DISPOSED` | 폐기처리 |
| `EMERGENCY_TYPE` | 응급 유형 | `emergency_log.emergency_type_cd` | `RESP_ABNORMAL` | 호흡이상 |
| `EMERGENCY_TYPE` | 응급 유형 | `emergency_log.emergency_type_cd` | `FALL_DETECT` | 낙상의심 |
| `EMERGENCY_TYPE` | 응급 유형 | `emergency_log.emergency_type_cd` | `SOS` | 긴급호출 |
| `EMERGENCY_TYPE` | 응급 유형 | `emergency_log.emergency_type_cd` | `DEVICE_ALERT` | 기기이상알림 |
| `EMERGENCY_SEVERITY` | 응급 심각도 | `emergency_log.severity_cd` | `LOW` | 낮음 |
| `EMERGENCY_SEVERITY` | 응급 심각도 | `emergency_log.severity_cd` | `MEDIUM` | 보통 |
| `EMERGENCY_SEVERITY` | 응급 심각도 | `emergency_log.severity_cd` | `HIGH` | 높음 |
| `EMERGENCY_SEVERITY` | 응급 심각도 | `emergency_log.severity_cd` | `CRITICAL` | 긴급 |
| `EMERGENCY_ACTION_STATUS` | 응급 조치 상태 | `emergency_log.action_status_cd` | `WAIT` | 미조치 |
| `EMERGENCY_ACTION_STATUS` | 응급 조치 상태 | `emergency_log.action_status_cd` | `CHECKING` | 확인중 |
| `EMERGENCY_ACTION_STATUS` | 응급 조치 상태 | `emergency_log.action_status_cd` | `DONE` | 조치완료 |
| `FILE_CATEGORY` | 파일 카테고리 | `file.file_category_cd` | `MANUAL` | 매뉴얼 |
| `FILE_CATEGORY` | 파일 카테고리 | `file.file_category_cd` | `IMAGE` | 이미지 |
| `FILE_CATEGORY` | 파일 카테고리 | `file.file_category_cd` | `ATTACHMENT` | 일반첨부 |
| `FILE_CATEGORY` | 파일 카테고리 | `file.file_category_cd` | `ETC` | 기타 |

### 2. JWT 계정 공통코드 추가

| 코드 그룹 | 코드 그룹명 | 사용 컬럼 | code_value_cd | code_name |
|---|---|---|---|---|
| `ACCOUNT_ORG_TYPE` | 계정 소속 유형 | `account_user.organization_type_cd` | `MANAGEMENT_COMPANY` | 관리업체 |
| `ACCOUNT_ORG_TYPE` | 계정 소속 유형 | `account_user.organization_type_cd` | `RENTAL_COMPANY` | 임대업체 |
| `ACCOUNT_ORG_TYPE` | 계정 소속 유형 | `account_user.organization_type_cd` | `CENTER` | 센터 |
| `ACCOUNT_ROLE` | 계정 권한 | `account_user.role_cd` | `ROLE_ADMIN` | 관리자 |
| `ACCOUNT_ROLE` | 계정 권한 | `account_user.role_cd` | `ROLE_MANAGEMENT_MANAGER` | 관리업체 담당자 |
| `ACCOUNT_ROLE` | 계정 권한 | `account_user.role_cd` | `ROLE_RENTAL_MANAGER` | 임대업체 담당자 |
| `ACCOUNT_ROLE` | 계정 권한 | `account_user.role_cd` | `ROLE_CENTER_MANAGER` | 센터 담당자 |
| `ACCOUNT_ROLE` | 계정 권한 | `account_user.role_cd` | `ROLE_VIEWER` | 조회 전용 |

---

## 수정 메모 / 설계 변경 사항

주요 명명 규칙, 컬럼 통일, 신규 테이블 추가 등 설계 결정 사항입니다.

| 구분 | 항목 | 내용 | 비고 |
|---|---|---|---|
| 반영 | 이름 규칙 통일 | DATETIME 성격 컬럼은 *_at로 통일하고, phone/zipcode/business_no 등 모호한 명칭을 명확화 | 예: representative_phone, zip_code, business_registration_no |
| 반영 | 삭제 컬럼 통일 | is_deleted를 deleted_yn으로 변경하고 deleted_at 추가 | deleted_yn CHAR(1) DEFAULT 'N' |
| 반영 | 사용 여부 통일 | is_active를 active_yn으로 변경 | active_yn CHAR(1) DEFAULT 'Y' |
| 반영 | ID 타입 정리 | 기준성 테이블은 INT, 로그/이력성 PK는 BIGINT 기준으로 정리 | device_rental, as_request, biometric_log, emergency_log는 BIGINT PK 유지 |
| 반영 | 담당자 ID 단순화 | management_company_manager와 center_manager는 분리 유지하되 PK를 manager_id로 단순화 | FK도 *.manager_id 참조로 변경 |
| 반영 | 공통코드 직접 저장 | 업무 테이블의 코드 FK 컬럼을 *_cd VARCHAR 컬럼으로 변경 | COM_CD 규칙 적용, tb_code_dtl 조인은 필요 시만 수행 |
| 반영 | 정렬 순서 타입 | sort_order를 TINYINT로 변경 | 요청 기준 반영 |
| 반영 | 모델/버전 분리 | 모델 기본 정보는 device_model, 버전/매뉴얼은 device_model_version에 유지 | manual_file_id는 버전 테이블에 유지 |
| 반영 | 폐기 정보 추가 | device에 disposed_at, disposal_reason_cd, disposal_reason_detail 추가 | DISPOSAL_REASON 공통코드 추가 |
| 반영 | 임대 상태 정리 | rental_status_cd와 approval_status_cd로 분리 | RENTAL_STATUS / RENTAL_APPROVAL_STATUS 코드 그룹 사용 |
| 반영 | AS ID 단순화 | as_request_id를 as_id로 변경 | AS 재발송일은 reshipped_at으로 유지 |
| 반영 | AS 상태 추가 | AS_REQUEST_STATUS에 UNREPAIRABLE, DISPOSED 추가 | 수리불가/폐기처리 흐름 반영 |
| 반영 | biometric_current_status 추가 | MQTT로 수신되는 최신 생체/위치 상태를 디바이스별 1건으로 저장 | 최근 위치, 배터리, 착용 여부, 최근 수신 시간 저장 |
| 반영 | biometric_log 일별 요약 정리 | 기존 biometric_log를 500ms 원본 로그가 아니라 일별 요약 로그로 정리 | log_date 추가, daily_steps/daily_usage_mins/avg_resp_rate 사용 |
| 유지 | emergency_log 유지 | 응급 로그는 위급상황 발생 시마다 INSERT하는 이벤트 로그로 유지 | 기존 emergency_log 구조 유지 |
| 반영 | 디바이스 현황 보강 컬럼 | device에 sent_to_center_at, shipment_status_cd, replaced_at, replacement_reason, status_updated_at 추가 | PDF 1쪽 지점발송일/미발송/출고/교체/폐기 요약 기준 보강 |
| 반영 | 디바이스 발송 상태 공통코드 | DEVICE_SHIPMENT_STATUS 코드 그룹과 UNSHIPPED/SHIPPED/RETURNED_TO_CENTER/CANCELLED 상세값 추가 | device.shipment_status_cd에서 사용 |
| 반영 | JWT 로그인 계정 테이블 추가 | account_user 테이블을 추가하여 관리업체/임대업체/센터 담당자 로그인 계정을 분리 | app_user는 디바이스 사용자/착용자, account_user는 시스템 로그인 계정 |
| 반영 | 계정 권한/소속 코드 추가 | ACCOUNT_ORG_TYPE, ACCOUNT_ROLE 공통코드 추가 | organization_type_cd + organization_id + role_cd 기준 권한 확장 |

---

## JWT 계정 설계 요약

### 설계 원칙

| 구분 | 권장 설계 | 이유 | 비고 |
|---|---|---|---|
| 기존 app_user | 디바이스 착용자/임대 대상자 유지 | 생체/응급/임대 이력의 대상자이므로 로그인 계정과 분리 | 기존 API 영향 최소화 |
| 신규 account_user | 시스템 로그인 계정 | 관리업체/임대업체/센터 담당자가 로그인하는 계정 | JWT subject는 account_id 또는 login_id |
| 소속 표현 | organization_type_cd + organization_id | 관리업체/임대업체/센터 중 하나를 가리키기 위함 | 물리 FK 대신 서비스 검증 권장 |
| 권한 표현 | role_cd | ROLE_ADMIN, ROLE_CENTER_MANAGER 등 접근 제어 기준 | Spring Security 권한으로 변환 가능 |

### 예시 계정

| 구분 | login_id | 소속 | 권한 |
|---|---|---|---|
| 관리업체 관리자 | `admin01` | MANAGEMENT_COMPANY / 1 | `ROLE_ADMIN` |
| 임대업체 담당자 | `rental01` | RENTAL_COMPANY / 1 | `ROLE_RENTAL_MANAGER` |
| 센터 담당자 | `center01` | CENTER / 1 | `ROLE_CENTER_MANAGER` |
