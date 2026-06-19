# RMS API 명세서

## 개요

- **구성**: 메뉴별 섹션으로 구분된 RMS(Rental Management System) API 명세서
- **최근 반영**: JWT 로그인/토큰검증, `/api/auth/me`, 역할별 권한 제한, FileStorage, 생체 current status, AS/파일/공통코드 등
- **주의사항**: `GET` 조회는 로그인 필요, `POST/PATCH/DELETE`는 인가 권한이 필요
- **테스트 계정**: `admin01` / `rental01` / `center01` / `viewer01` (비밀번호 모두 `1234`)

---

## 1. 인증 / JWT 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 인증/JWT | 로그인 | `POST` | `/api/auth/login` | Body: `LoginRequest(loginId, password)` | `ApiResponse<LoginResponse>` | 계정 검증 후 JWT accessToken 발급 | permitAll |
| 인증/JWT | 내 정보 조회 | `GET` | `/api/auth/me` | Header: `Authorization Bearer Token` | `ApiResponse<AuthMeResponse>` | 현재 로그인 계정 정보 조회 | 로그인 필요 |

---

## 2. 디바이스 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 디바이스 관리 | 디바이스 목록 조회 | `GET` | `/api/device/list` | `DeviceSearchRequest(CommonSearchRequest + centerId, modelId, modelVersionId, deviceStatusCd, rentalAvailabilityCd, warehousedFrom, warehousedTo, activeYn, page, size)` | `ApiResponse<PageResponse<DeviceSummaryDto>>` | device + model/version + center 기준 목록 조회 | 로그인 필요 |
| 디바이스 관리 | 디바이스 총 수량 조회 | `GET` | `/api/device/count` | `DeviceSearchRequest` 조건 중 page/size 제외 | `ApiResponse<DeviceCountDto>` | 전체/상태/임대가능 수량 요약 | 로그인 필요 |
| 디바이스 관리 | 디바이스 상태별 수량 조회 | `GET` | `/api/device/count/by-status` | `centerId, modelId, modelVersionId, deviceStatusCd, rentalAvailabilityCd, activeYn` | `ApiResponse<List<DeviceStatusCountDto>>` | device_status_cd 기준 카운트 | 로그인 필요 |
| 디바이스 관리 | 지점별 디바이스 수량 조회 | `GET` | `/api/device/count/by-center` | `centerId, modelId, modelVersionId, searchKeyword, activeYn` | `ApiResponse<List<DeviceCenterCountDto>>` | 센터별 보유 수량 / AS 수량 확인 | 로그인 필요 |
| 디바이스 관리 | 디바이스 단건 상세 조회 | `GET` | `/api/device/detail/{deviceId}` | Path Variable: `deviceId` | `ApiResponse<DeviceDetailDto>` | device + device_model_version + device_model + center 조인 | 로그인 필요 |
| 디바이스 관리 | 디바이스 신규 등록 | `POST` | `/api/device` | Body: `DeviceCreateRequest` | `ApiResponse<DeviceCommandResponse>` | modelVersionId, centerId, deviceNo, deviceStatusCd 등 등록 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 관리 | 디바이스 정보 수정 | `PATCH` | `/api/device/{deviceId}` | Path: `deviceId`, Body: `DeviceUpdateRequest` | `ApiResponse<DeviceCommandResponse>` | 최신 DB 컬럼 기준 수정 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 관리 | 디바이스 삭제(논리삭제) | `DELETE` | `/api/device/{deviceId}` | Path: `deviceId` | `ApiResponse<Void>` | `deleted_yn='Y'`, `active_yn='N'` 처리 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 관리 | 디바이스 활성/비활성 | `PATCH` | `/api/device/activation/{deviceId}` | Path: `deviceId`, Body: `ActivationUpdateRequest` | `ApiResponse<DeviceCommandResponse>` | `active_yn` 변경 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 관리 | 디바이스 센터 연결(발송) | `PATCH` | `/api/device/assign-center` | Body: `DeviceCenterAssignRequest` | `ApiResponse<DeviceCommandResponse>` | `device.center_id` 변경 / 발송 처리 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 관리 | 디바이스 센터 변경/회수 | `PATCH` | `/api/device/transfer-center` | Body: `DeviceCenterTransferRequest` | `ApiResponse<DeviceCommandResponse>` | `center_id` 변경 또는 회수성 변경 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |

---

## 3. 디바이스 모델 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 디바이스 모델 관리 | 디바이스 모델 목록 조회 | `GET` | `/api/device/models/list` | `DeviceModelSearchRequest(CommonSearchRequest + deviceTypeCd, activeYn)` | `ApiResponse<PageResponse<DeviceModelDto>>` | 모델명/제조사명 검색, 기존 명세 `/api/device/models` 참고 | 로그인 필요 |
| 디바이스 모델 관리 | 디바이스 모델 상세 조회 | `GET` | `/api/device/models/detail/{modelId}` | Path: `modelId` | `ApiResponse<DeviceModelDetailDto>` | 하위 버전 목록 포함 가능 | 로그인 필요 |
| 디바이스 모델 관리 | 디바이스 모델 등록 | `POST` | `/api/device/models` | Body: `DeviceModelCreateRequest` | `ApiResponse<DeviceModelCommandResponse>` | modelName, manufacturerName, deviceTypeCd | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 모델 관리 | 디바이스 모델 수정 | `PATCH` | `/api/device/models/{modelId}` | Path: `modelId`, Body: `DeviceModelUpdateRequest` | `ApiResponse<DeviceModelCommandResponse>` | `device_model` 컬럼 기준 수정 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 모델 관리 | 디바이스 모델 삭제(논리삭제) | `DELETE` | `/api/device/models/{modelId}` | Path: `modelId` | `ApiResponse<Void>` | `deleted_yn='Y'`, `active_yn='N'` | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 모델 관리 | 디바이스 모델 활성/비활성 | `PATCH` | `/api/device/models/activation/{modelId}` | Path: `modelId`, Body: `ActivationUpdateRequest` | `ApiResponse<DeviceModelCommandResponse>` | `active_yn` 변경 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |

---

## 4. 디바이스 모델 버전 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 디바이스 모델 버전 관리 | 모델 버전 목록 조회 | `GET` | `/api/device/model-versions/list` | `DeviceModelVersionSearchRequest(CommonSearchRequest + modelId, activeYn)` | `ApiResponse<PageResponse<DeviceModelVersionDto>>` | `device_model_version` 기준 목록 | 로그인 필요 |
| 디바이스 모델 버전 관리 | 모델별 버전 목록 조회 | `GET` | `/api/device/model-versions/modelid/{modelId}` | Path: `modelId`, `activeYn` | `ApiResponse<List<DeviceModelVersionDto>>` | `model_id` 기준 하위 버전 조회 | 로그인 필요 |
| 디바이스 모델 버전 관리 | 모델 버전 상세 조회 | `GET` | `/api/device/model-versions/detail/{modelVersionId}` | Path: `modelVersionId` | `ApiResponse<DeviceModelVersionDetailDto>` | `manual_file_id`로 file 테이블 매뉴얼 연결 | 로그인 필요 |
| 디바이스 모델 버전 관리 | 모델 버전 등록 | `POST` | `/api/device/model-versions` | Body: `DeviceModelVersionCreateRequest` | `ApiResponse<DeviceModelVersionCommandResponse>` | modelId, manualFileId, modelVersion, modelCode, specification, releasedAt | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 모델 버전 관리 | 모델 버전 수정 | `PATCH` | `/api/device/model-versions/{modelVersionId}` | Path: `modelVersionId`, Body: `DeviceModelVersionUpdateRequest` | `ApiResponse<DeviceModelVersionCommandResponse>` | `device_model_version` 컬럼 기준 수정 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 모델 버전 관리 | 모델 버전 삭제(논리삭제) | `DELETE` | `/api/device/model-versions/{modelVersionId}` | Path: `modelVersionId` | `ApiResponse<Void>` | `deleted_yn='Y'`, `active_yn='N'` | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 모델 버전 관리 | 모델 버전 활성/비활성 | `PATCH` | `/api/device/model-versions/activation/{modelVersionId}` | Path: `modelVersionId`, Body: `ActivationUpdateRequest` | `ApiResponse<DeviceModelVersionCommandResponse>` | `active_yn` 변경 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |

---

## 5. 디바이스 임대 현황 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 디바이스 임대 현황 | 임대 현황 수량 조회 | `GET` | `/api/device/rentals/count` | `RentalSearchCondition` 조건 | `ApiResponse<RentalCountDto>` | 임대 상태/승인 상태별 수량 | 로그인 필요 |
| 디바이스 임대 현황 | 임대 목록 조회 | `GET` | `/api/device/rentals/list` | `centerId, rentalStatusCd, approvalStatusCd, searchKeyword, page, size` | `ApiResponse<PageResponse<RentalSummaryDto>>` | 디바이스 임대 현황 목록 | 로그인 필요 |
| 디바이스 임대 현황 | 임대 상세 조회 | `GET` | `/api/device/rentals/detail/{rentalId}` | Path: `rentalId` | `ApiResponse<RentalDetailResponse>` | 특정 임대 상세 정보 | 로그인 필요 |
| 디바이스 임대 현황 | 사용자별 임대 이력 조회 | `GET` | `/api/device/rentals/userid/{userId}` | Path: `userId`, `page, size` | `ApiResponse<PageResponse<RentalHistoryDto>>` | 신청자 클릭 시 임대 이력 | 로그인 필요 |
| 디바이스 임대 현황 | 사용자 렌탈 상태 모니터링 | `GET` | `/api/device/rentals/status/userid/{userId}` | Path: `userId`, `searchKeyword, page, size` | `ApiResponse<PageResponse<RentalStatusDto>>` | 사용자 기준 현재 렌탈 상태 | 로그인 필요 |
| 디바이스 임대 현황 | 임대 등록 | `POST` | `/api/device/rentals` | Body: `RentalCreateRequest` | `ApiResponse<RentalCommandResponse>` | 임대 신청/등록 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER, ROLE_RENTAL_MANAGER |
| 디바이스 임대 현황 | 임대 수정 | `PATCH` | `/api/device/rentals/{rentalId}` | Path: `rentalId`, Body: `RentalUpdateRequest` | `ApiResponse<RentalCommandResponse>` | 상태 변경 시 `device.rental_availability_cd` 동기화 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER, ROLE_RENTAL_MANAGER |
| 디바이스 임대 현황 | 임대 삭제(논리삭제) | `DELETE` | `/api/device/rentals/{rentalId}` | Path: `rentalId` | `ApiResponse<Void>` | `deleted_yn='Y'`, `active_yn='N'` | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER, ROLE_RENTAL_MANAGER |

---

## 6. 디바이스 생체 정보 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 디바이스 생체 정보 | 생체 현재 상태 목록 조회 | `GET` | `/api/biometric/status/list` | `centerId, modelId, userId, wearingYn, searchKeyword, page, size` | `ApiResponse<PageResponse<BiometricCurrentStatusDto>>` | 현재 착용/배터리/위치 등 조회 | 로그인 필요 |
| 디바이스 생체 정보 | 생체 대시보드 목록 조회 | `GET` | `/api/biometric/dashboard/list` | `modelId, centerId, wearingYn, searchKeyword, page, size` | `ApiResponse<PageResponse<BiometricDashboardDto>>` | PDF 3쪽 화면용 통합 조회 | 로그인 필요 |
| 디바이스 생체 정보 | 모델별 생체 수량 요약 | `GET` | `/api/biometric/logs/summary/by-model` | `searchKeyword` | `ApiResponse<List<BiometricModelSummaryDto>>` | 모델별 총수량/사용중 수량 | 로그인 필요 |
| 디바이스 생체 정보 | 사용자별 생체 로그 조회 | `GET` | `/api/biometric/logs/userid/{userId}` | Path: `userId`, `searchKeyword, page, size` | `ApiResponse<PageResponse<BiometricLogDto>>` | 사용자별 생체 이력 | 로그인 필요 |
| 디바이스 생체 정보 | 생체 로그 상세 조회 | `GET` | `/api/biometric/logs/detail/{logId}` | Path: `logId` | `ApiResponse<BiometricLogDetailDto>` | 생체 로그 상세 | 로그인 필요 |
| 디바이스 생체 정보 | 생체 로그 통계 조회 | `GET` | `/api/biometric/logs/count` | `centerId, modelId, userId, deviceId, fromDate, toDate, searchKeyword` | `ApiResponse<BiometricLogCountDto>` | 기간/사용자/디바이스 조건 통계 | 로그인 필요 |
| 디바이스 생체 정보 | 생체 현재 상태 수신/갱신 | `POST` | `/api/biometric/status` | Body: `BiometricStatusReceiveRequest` | `ApiResponse<BiometricStatusReceiveResponse>` | `device_id` PK 기준 현재상태 insert/update | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 생체 정보 | 생체 로그 직접 등록 | `POST` | `/api/biometric/logs` | Body: `BiometricLogCreateRequest` | `ApiResponse<BiometricLogCommandResponse>` | 테스트/관리자용 일별 로그 등록 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 생체 정보 | 생체 로그 수정 | `PATCH` | `/api/biometric/logs/{logId}` | Path: `logId`, Body: `BiometricLogUpdateRequest` | `ApiResponse<BiometricLogCommandResponse>` | 생체 로그 수정 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 디바이스 생체 정보 | 생체 로그 삭제(논리삭제) | `DELETE` | `/api/biometric/logs/{logId}` | Path: `logId` | `ApiResponse<Void>` | 생체 로그 논리삭제 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |

---

## 7. 응급 정보 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 응급 정보 | 응급 로그 목록 조회 | `GET` | `/api/emergency/logs/list` | `centerId, modelId, userId, deviceId, actionStatusCd, severityCd, searchKeyword, page, size` | `ApiResponse<PageResponse<EmergencyLogDto>>` | 응급 발생 목록 조회 | 로그인 필요 |
| 응급 정보 | 응급 로그 상세 조회 | `GET` | `/api/emergency/logs/detail/{emergencyLogId}` | Path: `emergencyLogId` | `ApiResponse<EmergencyLogDetailDto>` | 응급 상세 조회 | 로그인 필요 |
| 응급 정보 | 사용자별 응급 로그 조회 | `GET` | `/api/emergency/logs/userid/{userId}` | Path: `userId`, `page, size` | `ApiResponse<PageResponse<EmergencyLogDto>>` | 사용자별 응급 이력 | 로그인 필요 |
| 응급 정보 | 응급 수량 조회 | `GET` | `/api/emergency/logs/count` | `centerId, modelId, userId, deviceId, fromDate, toDate` | `ApiResponse<EmergencyCountDto>` | 응급 발생 통계 | 로그인 필요 |
| 응급 정보 | 응급 로그 수신 등록 | `POST` | `/api/emergency/logs/receive` | Body: `EmergencyLogReceiveRequest` | `ApiResponse<EmergencyLogCommandResponse>` | DrValue/외부 수신용 응급 저장 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 응급 정보 | 응급 로그 직접 등록 | `POST` | `/api/emergency/logs` | Body: `EmergencyLogCreateRequest` | `ApiResponse<EmergencyLogCommandResponse>` | 관리자용 응급 로그 등록 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 응급 정보 | 응급 로그 수정 | `PATCH` | `/api/emergency/logs/{emergencyLogId}` | Path: `emergencyLogId`, Body: `EmergencyLogUpdateRequest` | `ApiResponse<EmergencyLogCommandResponse>` | 조치 상태/내용 수정 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 응급 정보 | 응급 로그 삭제(논리삭제) | `DELETE` | `/api/emergency/logs/{emergencyLogId}` | Path: `emergencyLogId` | `ApiResponse<Void>` | 응급 로그 논리삭제 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |

---

## 8. 디바이스 AS 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 디바이스 AS 관리 | 지점별 AS 수량 조회 | `GET` | `/api/device/as/count/by-center` | `searchKeyword` | `ApiResponse<List<AsCountByCenterResponse>>` | PDF 4페이지 좌측 패널: 지점별 출고/AS총횟수/AS접수/AS진행. 첫 행은 centerId=null, centerName="전체" 합계 | 로그인 필요 |
| 디바이스 AS 관리 | AS 목록 조회 | `GET` | `/api/device/as/list` | `deviceId, userId, centerId, requestTypeCd, requestStatusCd, searchKeyword, receivedFrom, receivedTo, page, size` | `ApiResponse<PageResponse<AsRequestListResponse>>` | PDF 4페이지 그리드. 응답에 sentToCenterAt(지점발송일), modelName, pickedUpAt, repairManagerNameSnapshot(담당자), reshippedAt 포함. 신청자 user_name이 "접수자" 컬럼 | 로그인 필요 |
| 디바이스 AS 관리 | AS 상세 조회 | `GET` | `/api/device/as/detail/{asId}` | Path: `asId` | `ApiResponse<AsRequestDetailResponse>` | PDF 4페이지 Draw "AS 접수 및 수리 내역". modelName 포함 | 로그인 필요 |
| 디바이스 AS 관리 | 디바이스별 AS 이력 조회 | `GET` | `/api/device/as/deviceid/{deviceId}` | Path: `deviceId` | `ApiResponse<List<AsHistoryResponse>>` | PDF 1쪽/4쪽 디바이스 클릭 시 이력 Draw | 로그인 필요 |
| 디바이스 AS 관리 | AS 등록 | `POST` | `/api/device/as` | Body: `AsRequestCreateRequest` | `ApiResponse<AsRequestCommandResponse>` | AS 접수 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER, ROLE_CENTER_MANAGER |
| 디바이스 AS 관리 | AS 수정 | `PATCH` | `/api/device/as/{asId}` | Path: `asId`, Body: `AsRequestUpdateRequest` | `ApiResponse<AsRequestCommandResponse>` | AS 진행/완료 상태 수정 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER, ROLE_CENTER_MANAGER |
| 디바이스 AS 관리 | AS 삭제(논리삭제) | `DELETE` | `/api/device/as/{asId}` | Path: `asId` | `ApiResponse<Void>` | AS 요청 논리삭제 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER, ROLE_CENTER_MANAGER |

### 8.1 PDF 상태값 ↔ DB AS_REQUEST_STATUS 매핑

| PDF 상태 | DB `code_value_cd` (집계) |
|---|---|
| 접수 | `RECEIVED` |
| 진행 | `CHECKED`, `PICKED_UP`, `SENT_MC`, `REPAIRING`, `HOLD` |
| 완료 | `COMPLETED` |
| 재출고 | `RESHIPPED` |
| 교체 | `REPLACED` (신규 코드, `sql/02-as-replaced-code.sql` 실행 필요) |

### 8.2 `AsRequestListResponse` 필드 (PDF 4페이지 그리드 매핑)

| PDF 컬럼 | 응답 필드 |
|---|---|
| 상태 | `requestStatusCd` |
| 지점발송일 | `sentToCenterAt` |
| 유형 | `requestTypeCd` |
| 접수일 | `receivedAt` |
| 접수자 | `userName` (신청자) |
| 확인자 | `checkManagerNameSnapshot` |
| 확인일 | `checkedAt` |
| 수거일 | `pickedUpAt` |
| 담당자 | `repairManagerNameSnapshot` |
| 완료일 | `completedAt` |
| 재발송일 | `reshippedAt` |
| 디바이스ID | `deviceNo` |
| 모델명 | `modelName` |

이력/상세 컬럼은 클릭 시 별도 API 호출 (`/api/device/as/deviceid/{deviceId}`, `/api/device/as/detail/{asId}`).

### 8.3 `AsCountByCenterResponse` 응답 예시

```json
{
  "success": true,
  "message": "success",
  "data": [
    { "centerId": null, "centerName": "전체",   "deviceCount": 4, "asTotalCount": 3, "asReceivedCount": 1, "asInProgressCount": 1 },
    { "centerId": 1,    "centerName": "강남지점", "deviceCount": 2, "asTotalCount": 2, "asReceivedCount": 1, "asInProgressCount": 1 },
    { "centerId": 2,    "centerName": "부산지점", "deviceCount": 1, "asTotalCount": 1, "asReceivedCount": 0, "asInProgressCount": 0 }
  ]
}
```

---

## 9. 매뉴얼 파일 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 매뉴얼 파일 관리 | 매뉴얼 파일 목록 조회 | `GET` | `/api/manual-files/list` | `activeYn, searchKeyword, page, size` | `ApiResponse<PageResponse<ManualFileResponse>>` | file 테이블에서 MANUAL 카테고리 조회 | 로그인 필요 |
| 매뉴얼 파일 관리 | 매뉴얼 파일 상세 조회 | `GET` | `/api/manual-files/detail/{manualFileId}` | Path: `manualFileId` | `ApiResponse<ManualFileResponse>` | 매뉴얼 파일 메타데이터 조회 | 로그인 필요 |
| 매뉴얼 파일 관리 | 매뉴얼 파일 업로드 | `POST` | `/api/manual-files` | multipart/form-data: `file(File), activeYn(Text)` | `ApiResponse<ManualFileCommandResponse>` | FileStorage(LocalFileStorage)로 실제 파일 저장 + DB 메타데이터 저장 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 매뉴얼 파일 관리 | 매뉴얼 파일 수정 | `PATCH` | `/api/manual-files/{manualFileId}` | Path: `manualFileId`, Body: `ManualFileUpdateRequest` | `ApiResponse<ManualFileCommandResponse>` | 원본 파일명/활성여부 수정 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 매뉴얼 파일 관리 | 매뉴얼 파일 삭제(논리삭제) | `DELETE` | `/api/manual-files/{manualFileId}` | Path: `manualFileId` | `ApiResponse<Void>` | `file.deleted_yn='Y'`, `active_yn='N'` | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 매뉴얼 파일 관리 | 매뉴얼 파일 다운로드 | `GET` | `/api/manual-files/download/{manualFileId}` | Path: `manualFileId` | `ResponseEntity<Resource>` | 실제 파일 다운로드 | 로그인 필요 |

---

## 10. 사용자(app_user) 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 사용자 관리 | 사용자 목록 조회 | `GET` | `/api/users/list` | `centerId, searchKeyword, activeYn, page, size` | `ApiResponse<PageResponse<UserResponse>>` | 디바이스 착용자/임대 대상자 목록 | 로그인 필요 |
| 사용자 관리 | 사용자 상세 조회 | `GET` | `/api/users/detail/{userId}` | Path: `userId` | `ApiResponse<UserResponse>` | 사용자 상세 | 로그인 필요 |
| 사용자 관리 | 사용자 등록 | `POST` | `/api/users` | Body: `UserCreateRequest` | `ApiResponse<UserCommandResponse>` | 센터 담당자도 등록 가능 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER, ROLE_CENTER_MANAGER |
| 사용자 관리 | 사용자 수정 | `PATCH` | `/api/users/{userId}` | Path: `userId`, Body: `UserUpdateRequest` | `ApiResponse<UserCommandResponse>` | 사용자 정보 수정 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER, ROLE_CENTER_MANAGER |
| 사용자 관리 | 사용자 삭제(논리삭제) | `DELETE` | `/api/users/{userId}` | Path: `userId` | `ApiResponse<Void>` | `deleted_yn='Y'`, `active_yn='N'` | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER, ROLE_CENTER_MANAGER |

---

## 11. 센터 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 센터 관리 | 센터 목록 조회 | `GET` | `/api/centers/list` | `rentalCompanyId, centerTypeCd, headquartersYn, activeYn, centerName, searchKeyword, page, size` | `ApiResponse<PageResponse<CenterListResponse>>` | PDF 5페이지 그리드. 주담당자(`manager_type_cd='PRIMARY'`) LEFT JOIN, 지점장명/대표팩스 포함 | 로그인 필요 |
| 센터 관리 | 센터 상세 조회 | `GET` | `/api/centers/detail/{centerId}` | Path: `centerId` | `ApiResponse<CenterDetailResponse>` | 센터 상세 | 로그인 필요 |
| 센터 관리 | 센터 등록 | `POST` | `/api/centers` | Body: `CenterSaveRequest` | `ApiResponse<Integer>` (centerId) | 센터 등록 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 센터 관리 | 센터 수정 | `PATCH` | `/api/centers/{centerId}` | Path: `centerId`, Body: `CenterUpdateRequest` | `ApiResponse<Void>` | 센터 수정 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 센터 관리 | 센터 활성/비활성 | `PATCH` | `/api/centers/activation/{centerId}` | Path: `centerId`, Body: `ActivationUpdateRequest` | `ApiResponse<Void>` | 활성 상태 변경 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |
| 센터 관리 | 센터 삭제(논리삭제) | `DELETE` | `/api/centers/{centerId}` | Path: `centerId` | `ApiResponse<Void>` | 센터 논리삭제 | ROLE_ADMIN, ROLE_MANAGEMENT_MANAGER |

### 11.1 센터 담당자 관리 (PDF 5페이지 "담당자 현황" Draw)

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 센터 담당자 | 담당자 목록 조회 | `GET` | `/api/center-managers/list` | `centerId, activeYn, managerTypeCd, searchKeyword, page, size` | `Page<CenterManagerListResponse>` | 응답에 centerName, managerTypeCd 포함 | 로그인 필요 |
| 센터 담당자 | 담당자 상세 조회 | `GET` | `/api/center-managers/detail/{managerId}` | Path: `managerId` | `CenterManagerDetailDto` |  | 로그인 필요 |
| 센터 담당자 | 담당자 등록 | `POST` | `/api/center-managers` | Body: `CenterManagerCreateRequest` | `ApiResponse<Integer>` (managerId) | managerTypeCd=PRIMARY는 센터당 1명 제한, 중복 시 `CENTER_PRIMARY_MANAGER_DUPLICATED` | 로그인 필요 |
| 센터 담당자 | 담당자 수정 | `PATCH` | `/api/center-managers/{managerId}` | Path: `managerId`, Body: `CenterManagerUpdateRequest` | `ApiResponse<Void>` | 부→주 승격 시 중복 검증 | 로그인 필요 |
| 센터 담당자 | 담당자 활성/비활성 | `PATCH` | `/api/center-managers/activation/{managerId}` | Path: `managerId`, Body: `ActivationUpdateRequest` | `ApiResponse<Void>` |  | 로그인 필요 |
| 센터 담당자 | 담당자 삭제(논리삭제) | `DELETE` | `/api/center-managers/{managerId}` | Path: `managerId` | `ApiResponse<Void>` |  | 로그인 필요 |

### 11.2 `CenterListResponse` 필드 (PDF 5페이지 그리드 매핑)

| PDF 컬럼 | 응답 필드 |
|---|---|
| 상태 | `activeYn` |
| 지점 | `centerName` |
| 주담당자 | `primaryManagerName` |
| 주담당자 연락처 | `primaryManagerPhone` |
| 주소 | `address` |
| 상세주소 | `addressDetail` |
| 지점장명 | `centerHeadName` 🆕 |
| 대표전화번호 | `representativePhone` |
| 대표팩스번호 | `representativeFax` 🆕 |

### 11.3 `CenterManagerListResponse` 필드 (PDF "담당자 현황" Draw 매핑)

| PDF 컬럼 | 응답 필드 |
|---|---|
| 담당자명 | `managerName` |
| 담당지점 | `centerName` |
| 연락처 | `managerPhone` |
| 이메일 | `managerEmail` |
| 주/부 | `managerTypeCd` (`PRIMARY`/`SECONDARY`) |
| 상태 | `activeYn` |

### 11.4 공통코드 `MANAGER_TYPE`

| code_value_cd | code_name |
|---|---|
| `PRIMARY` | 주담당자 |
| `SECONDARY` | 부담당자 |

### 11.5 ⚠️ DB 스키마 변경 필요

`src/main/resources/sql/03-page5-center-and-manager.sql` 실행 필요:
- `center` 테이블: `center_head_name`, `representative_fax` 컬럼 추가
- `center_manager` 테이블: `manager_type_cd` 컬럼 추가
- `MANAGER_TYPE` 공통코드 그룹 + PRIMARY/SECONDARY 코드 등록

---

## 12. 공통코드 관리

| 메뉴명 | 기능명 | Method | API URL | Request | Response | 코멘트 | 인증/권한 |
|---|---|---|---|---|---|---|---|
| 공통코드 관리 | 코드 그룹 목록 조회 | `GET` | `/api/codes/groups/list` | `searchKeyword, activeYn, page, size` | `ApiResponse<PageResponse<CodeGroupResponse>>` | 공통코드 그룹 조회 | 로그인 필요 |
| 공통코드 관리 | 코드 상세 목록 조회 | `GET` | `/api/codes/details/list` | `codeGroupCd, searchKeyword, activeYn, page, size` | `ApiResponse<PageResponse<CodeDetailResponse>>` | 공통코드 상세 조회 | 로그인 필요 |
| 공통코드 관리 | 코드 그룹별 간편 조회 | `GET` | `/api/codes/{codeGroupCd}` | Path: `codeGroupCd` | `ApiResponse<List<CodeDetailResponse>>` | 프론트 셀렉트박스용 간편 조회 | 로그인 필요 |
| 공통코드 관리 | 코드 그룹 등록 | `POST` | `/api/codes/groups` | Body: `CodeGroupCreateRequest` | `ApiResponse<CodeGroupCommandResponse>` | 시스템 설정 데이터 | ROLE_ADMIN |
| 공통코드 관리 | 코드 그룹 수정 | `PATCH` | `/api/codes/groups/{codeId}` | Path: `codeId`, Body: `CodeGroupUpdateRequest` | `ApiResponse<CodeGroupCommandResponse>` | 코드 그룹 수정 | ROLE_ADMIN |
| 공통코드 관리 | 코드 그룹 삭제(논리삭제) | `DELETE` | `/api/codes/groups/{codeId}` | Path: `codeId` | `ApiResponse<Void>` | 코드 그룹 논리삭제 | ROLE_ADMIN |
| 공통코드 관리 | 코드 상세 등록 | `POST` | `/api/codes/details` | Body: `CodeDetailCreateRequest` | `ApiResponse<CodeDetailCommandResponse>` | 상세 코드 등록 | ROLE_ADMIN |
| 공통코드 관리 | 코드 상세 수정 | `PATCH` | `/api/codes/details/{codeDtlId}` | Path: `codeDtlId`, Body: `CodeDetailUpdateRequest` | `ApiResponse<CodeDetailCommandResponse>` | 상세 코드 수정 | ROLE_ADMIN |
| 공통코드 관리 | 코드 상세 삭제(논리삭제) | `DELETE` | `/api/codes/details/{codeDtlId}` | Path: `codeDtlId` | `ApiResponse<Void>` | 상세 코드 논리삭제 | ROLE_ADMIN |

---

## 13. 요청 Body 예시

### 13.1 로그인

- **Method**: `POST`
- **URL**: `/api/auth/login`
- **권한**: permitAll

```json
{
  "loginId": "admin01",
  "password": "1234"
}
```

### 13.2 디바이스 등록

- **Method**: `POST`
- **URL**: `/api/device`
- **권한**: ROLE_ADMIN / ROLE_MANAGEMENT_MANAGER

```json
{
  "modelVersionId": 1,
  "centerId": 1,
  "deviceNo": "DEV-ADMIN-TEST-001",
  "deviceStatusCd": "NORMAL",
  "rentalAvailabilityCd": "AVAILABLE",
  "batteryLevel": 90,
  "warehousedAt": "2026-05-15T09:00:00",
  "remark": "admin 권한 테스트용 디바이스 등록",
  "sentToCenterAt": "2026-05-15T10:00:00",
  "shipmentStatusCd": "SHIPPED",
  "replacedAt": null,
  "replacementReason": null
}
```

### 13.3 임대 등록

- **Method**: `POST`
- **URL**: `/api/device/rentals`
- **권한**: ROLE_ADMIN / ROLE_MANAGEMENT_MANAGER / ROLE_RENTAL_MANAGER

```json
{
  "deviceId": 1,
  "userId": 1,
  "centerId": 1,
  "requestManagerId": null,
  "requestManagerNameSnapshot": "임대 요청담당자",
  "approvalManagerId": null,
  "approvalManagerNameSnapshot": "임대 승인담당자",
  "plannedStartAt": "2026-05-15T09:00:00",
  "returnDueAt": "2026-05-22T18:00:00",
  "receivedAt": null,
  "returnedAt": null,
  "wearingYn": "N",
  "rentalStatusCd": "REQUESTED",
  "approvalStatusCd": "PENDING",
  "remark": "임대 등록 테스트"
}
```

### 13.4 임대 수정 - 수령

- **Method**: `PATCH`
- **URL**: `/api/device/rentals/{rentalId}`
- **비고**: `RECEIVED` → `device` 상태 `RENTED`, `last_rented_at` 갱신

```json
{
  "rentalStatusCd": "RECEIVED",
  "receivedAt": "2026-05-15T10:00:00",
  "wearingYn": "Y",
  "remark": "수령 완료 테스트"
}
```

### 13.5 임대 수정 - 반납

- **Method**: `PATCH`
- **URL**: `/api/device/rentals/{rentalId}`
- **비고**: 다른 진행 임대 없으면 `AVAILABLE`

```json
{
  "rentalStatusCd": "RETURNED",
  "returnedAt": "2026-05-15T18:00:00",
  "wearingYn": "N",
  "remark": "반납 완료 테스트"
}
```

### 13.6 생체 현재상태 수신

- **Method**: `POST`
- **URL**: `/api/biometric/status`
- **비고**: `device_id` 기준 insert/update

```json
{
  "deviceId": 1,
  "rentalId": 1,
  "userId": 1,
  "batteryLevel": 77,
  "wearingYn": "Y",
  "respRate": 19.2,
  "heartRate": 80,
  "stepCount": 5000,
  "latitude": 37.321123,
  "longitude": 126.830123,
  "locationAddress": "경기도 안산시 단원구 수정 테스트",
  "lastReceivedAt": "2026-05-15T16:40:00"
}
```

### 13.7 AS 등록

- **Method**: `POST`
- **URL**: `/api/device/as`
- **권한**: ROLE_CENTER_MANAGER 허용

```json
{
  "deviceId": 1,
  "userId": 1,
  "centerId": 1,
  "checkManagerId": null,
  "checkManagerNameSnapshot": "센터 점검담당자",
  "repairManagerId": null,
  "repairManagerNameSnapshot": "센터 수리담당자",
  "requestTypeCd": "REPAIR",
  "requestStatusCd": "RECEIVED",
  "receivedAt": "2026-05-15T09:00:00",
  "symptom": "화면 터치 불량",
  "requestDetail": "센터 담당자가 AS 접수 테스트",
  "remark": "AS 등록 테스트"
}
```

### 13.8 매뉴얼 파일 업로드

- **Method**: `POST`
- **URL**: `/api/manual-files`
- **비고**: JSON이 아니라 `multipart/form-data`

```
file: File(PDF)
activeYn: Text(Y)
```

### 13.9 사용자 등록

- **Method**: `POST`
- **URL**: `/api/users`
- **비고**: `UserCreateRequest` 실제 DTO 필드명 기준으로 작성 (예: `userName`, `userPhone` 등). 필드명은 코드 기준 확인 필요

### 13.10 공통코드 그룹 등록

- **Method**: `POST`
- **URL**: `/api/codes/groups`
- **권한**: ROLE_ADMIN

```json
{
  "codeGroupCd": "POSTMAN_TEST",
  "codeGroupName": "Postman 테스트 코드 그룹",
  "activeYn": "Y",
  "remark": "admin 권한 테스트"
}
```

---

## 14. 권한 정책

| 역할 | 조회(GET) | 디바이스/모델/파일 | 임대 | AS/사용자 | 공통코드 | 비고 |
|---|---|---|---|---|---|---|
| `ROLE_ADMIN` | 전체 가능 | 등록/수정/삭제 가능 | 가능 | 가능 | 가능 | 최상위 관리자 |
| `ROLE_MANAGEMENT_MANAGER` | 가능 | 가능 | 가능 | 가능 | 불가 또는 제한 | 관리업체 담당자 |
| `ROLE_RENTAL_MANAGER` | 가능 | 불가 | 가능 | 불가 또는 제한 | 불가 | 임대 업무 중심 |
| `ROLE_CENTER_MANAGER` | 가능 | 불가 | 불가 또는 제한 | AS/사용자 가능 | 불가 | 센터 업무 중심 |
| `ROLE_VIEWER` | 가능 | 불가 | 불가 | 불가 | 불가 | 조회 전용 |

---

## 15. 테스트 계정 / 주요 ID

### 15.1 테스트 계정

| 계정 ID | 비밀번호 | 권한 | 소속 유형 | organizationId |
|---|---|---|---|---|
| `admin01` | `1234` | `ROLE_ADMIN` | MANAGEMENT_COMPANY | 1 |
| `rental01` | `1234` | `ROLE_RENTAL_MANAGER` | RENTAL_COMPANY | 1 |
| `center01` | `1234` | `ROLE_CENTER_MANAGER` | CENTER | 1 |
| `viewer01` | `1234` | `ROLE_VIEWER` | MANAGEMENT_COMPANY | 1 |

### 15.2 주요 ID 기본값

- `centerId = 1`
- `userId = 1`
- `deviceId = 1`
- `rentalId = 1`
- `modelId = 1`
- `modelVersionId = 1`

### 15.3 Authorization

- `Authorization` 헤더에 `Bearer ` 다음 `accessToken`만 붙여넣기
