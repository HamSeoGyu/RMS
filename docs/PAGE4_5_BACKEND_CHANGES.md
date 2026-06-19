# PDF 4·5페이지 백엔드 변경 명세서

> 작성일: 2026-05-21
> 대상: PDF `화면설계_임대관리시스템(임대업체).pdf`의 4페이지(디바이스 AS 관리), 5페이지(지점 관리)
> 목적: 프론트엔드 연동을 위한 API 스펙·DB 변경·코드 변경 통합 정리

---

## 0. 적용 전 운영 DB 실행 SQL

다음 SQL을 **순서대로** 실행해야 새 컬럼/공통코드가 적용됩니다.

```text
src/main/resources/sql/02-as-replaced-code.sql
src/main/resources/sql/03-page5-center-and-manager.sql
```

실행하지 않으면:
- 4페이지: "교체(REPLACED)" 상태 매핑 실패
- 5페이지: `centerHeadName`, `representativeFax`, `managerTypeCd` 가 항상 NULL 반환 + PRIMARY 중복 검증 무력화

---

## 1. PDF 4페이지 — 디바이스 AS 관리

### 1.1 신규 API

#### `GET /api/device/as/count/by-center`
좌측 패널의 지점별 4종 수량.

**Request**
| 파라미터 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `searchKeyword` | string | N | 센터명 부분일치 |

**Response** — `ApiResponse<List<AsCountByCenterResponse>>`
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

- 첫 행은 `centerId=null, centerName="전체"` 합계.
- `deviceCount` → PDF "출고"
- `asTotalCount` → PDF "AS"
- `asReceivedCount` → PDF "AS접수" (`request_status_cd='RECEIVED'`)
- `asInProgressCount` → PDF "AS진행" (`CHECKED`/`PICKED_UP`/`SENT_MC`/`REPAIRING`/`HOLD` 합산)

### 1.2 보강된 API

#### `GET /api/device/as/list`
호출 방식 변경 없음. 응답 필드 확장.

**Request 파라미터** (변경 없음)
`deviceId, userId, centerId, requestTypeCd, requestStatusCd, searchKeyword, receivedFrom, receivedTo, page, size`

**Response** — `AsRequestListResponse` 필드 (PDF 그리드 매핑)
| PDF 컬럼 | 응답 필드 | 비고 |
|---|---|---|
| 상태 | `requestStatusCd` |  |
| 지점발송일 | `sentToCenterAt` | 🆕 device 조인 |
| 유형 | `requestTypeCd` |  |
| 접수일 | `receivedAt` |  |
| 접수자 | `userName` | 신청자(app_user) 매핑 |
| 확인자 | `checkManagerNameSnapshot` | 🆕 |
| 확인일 | `checkedAt` |  |
| 수거일 | `pickedUpAt` | 🆕 |
| 담당자 | `repairManagerNameSnapshot` | 🆕 |
| 완료일 | `completedAt` |  |
| 재발송일 | `reshippedAt` | 🆕 |
| 디바이스ID | `deviceNo` |  |
| 모델명 | `modelName` | 🆕 device_model 조인 |

전체 필드:
```
asId, deviceId, deviceNo, sentToCenterAt,
modelId, modelName, modelVersionId, modelVersion,
userId, userName, centerId, centerName,
requestTypeCd, requestStatusCd,
receivedAt, checkManagerNameSnapshot, checkedAt, pickedUpAt,
repairManagerNameSnapshot, completedAt, reshippedAt,
symptom, activeYn, createdAt, updatedAt
```

#### `GET /api/device/as/detail/{asId}`
응답 DTO `AsRequestDetailResponse`에 `sentToCenterAt`, `modelId`, `modelName`, `modelVersionId`, `modelVersion` 추가.

### 1.3 PDF 상태 ↔ DB 코드 매핑

| PDF | DB `AS_REQUEST_STATUS` |
|---|---|
| 접수 | `RECEIVED` |
| 진행 | `CHECKED`, `PICKED_UP`, `SENT_MC`, `REPAIRING`, `HOLD` |
| 완료 | `COMPLETED` |
| 재출고 | `RESHIPPED` |
| 교체 | `REPLACED` 🆕 |

> ⚠ 현재 list API는 `requestStatusCd` 단일 값만 받습니다. "진행" 묶음 필터가 필요하면 프론트가 5번 호출하거나, 백엔드에 `requestStatusGroup` 파라미터 추가 가능 (요청 시 추가).

### 1.4 변경 파일

**신규**
- `src/main/java/com/robot4/rms/asrequest/dto/AsCountByCenterResponse.java`
- `src/main/java/com/robot4/rms/asrequest/repository/AsCountByCenterRow.java`
- `src/main/resources/sql/02-as-replaced-code.sql`

**수정**
- `asrequest/repository/AsRequestRepository.java` — count 쿼리 추가, list/detail 쿼리에 device_model 조인
- `asrequest/repository/AsRequestRow.java` — 모델/지점발송일 getter
- `asrequest/dto/AsRequestListResponse.java` — PDF 컬럼 보강
- `asrequest/dto/AsRequestDetailResponse.java` — 모델/지점발송일 추가
- `asrequest/service/AsRequestService.java` — `getAsCountByCenter()` + 매핑 갱신
- `asrequest/controller/AsRequestController.java` — `GET /count/by-center` 엔드포인트
- `docs/RMS_API명세서.md` — 8장 갱신

---

## 2. PDF 5페이지 — 지점 관리

### 2.1 DB 스키마 변경

```sql
-- center 테이블
ALTER TABLE center ADD COLUMN center_head_name VARCHAR(50) NULL;
ALTER TABLE center ADD COLUMN representative_fax VARCHAR(30) NULL;

-- center_manager 테이블
ALTER TABLE center_manager ADD COLUMN manager_type_cd VARCHAR(30) NULL;

-- 공통코드 MANAGER_TYPE
INSERT INTO tb_code (code_group_cd, code_group_name, ...) VALUES ('MANAGER_TYPE', '담당자 유형', ...);
INSERT INTO tb_code_dtl (code_value_cd, code_name, ...) VALUES ('PRIMARY', '주담당자', ...), ('SECONDARY', '부담당자', ...);
```

### 2.2 보강된 API

#### `GET /api/centers/list`

**Request 파라미터**
| 파라미터 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `rentalCompanyId` | int | N | 임대업체 ID |
| `centerTypeCd` | string | N | 센터 유형 코드 |
| `headquartersYn` | string | N | 본점 여부 Y/N |
| `activeYn` | string | N | 활성 여부 Y/N |
| `centerName` | string | N | 센터명 부분일치 |
| `searchKeyword` | string | N | 통합검색: 센터명/주소/주담당자명 |
| `page, size` | int | N | 페이징 |

**Response** — `Page<CenterListResponse>` 필드 (PDF 그리드 매핑)
| PDF 컬럼 | 응답 필드 |
|---|---|
| 상태 | `activeYn` |
| 지점 | `centerName` |
| 주담당자 | `primaryManagerName` 🆕 |
| 주담당자 연락처 | `primaryManagerPhone` 🆕 |
| 주소 | `address` |
| 상세주소 | `addressDetail` |
| 지점장명 | `centerHeadName` 🆕 |
| 대표전화번호 | `representativePhone` |
| 대표팩스번호 | `representativeFax` 🆕 |

전체 필드:
```
centerId, centerName, centerTypeCd, activeYn,
primaryManagerId, primaryManagerName, primaryManagerPhone,
address, addressDetail, zipCode,
centerHeadName, representativePhone, representativeFax,
createdAt
```

주담당자는 `center_manager` 테이블에서 `manager_type_cd='PRIMARY' AND deleted_yn='N' AND active_yn='Y'` 로 LEFT JOIN.

#### `POST /api/centers` / `PATCH /api/centers/{centerId}`

Body DTO에 `centerHeadName`, `representativeFax` 필드 추가.

**`CenterSaveRequest`**
```json
{
  "rentalCompanyId": 1,
  "centerName": "강남지점",
  "centerTypeCd": "CENTER",
  "headquartersYn": "N",
  "representativePhone": "02-555-1234",
  "representativeFax": "02-555-1235",
  "centerHeadName": "이지점장",
  "address": "서울 강남구 ...",
  "addressDetail": "101호",
  "zipCode": "06234",
  "remark": null
}
```

`CenterDetailResponse`에도 동일하게 추가.

### 2.3 센터 담당자 API (`/api/center-managers`)

#### `GET /api/center-managers/list`
**Request 파라미터 추가**: `managerTypeCd` (`PRIMARY` | `SECONDARY`)

**Response** — `Page<CenterManagerListResponse>` (PDF "담당자 현황" Draw 매핑)
| PDF 컬럼 | 응답 필드 |
|---|---|
| 담당자명 | `managerName` |
| 담당지점 | `centerName` 🆕 (center JOIN) |
| 연락처 | `managerPhone` |
| 이메일 | `managerEmail` |
| 주/부 | `managerTypeCd` 🆕 |
| 상태 | `activeYn` |

전체 필드: `managerId, centerId, centerName, managerName, managerRole, managerTypeCd, managerPhone, managerEmail, activeYn, createdAt`

#### `POST /api/center-managers` / `PATCH /api/center-managers/{managerId}`
Body에 `managerTypeCd` 필드 추가.

```json
{
  "centerId": 1,
  "managerName": "홍길동",
  "managerRole": "운영팀장",
  "managerTypeCd": "PRIMARY",
  "managerPhone": "010-1234-5678",
  "managerEmail": "hong@example.com",
  "sortOrder": 1,
  "remark": null
}
```

**중복 검증**: 같은 센터에 `managerTypeCd='PRIMARY'`이고 활성 상태인 담당자가 이미 존재할 때 신규 등록 또는 부→주 승격 시도 시:
```
HTTP 400
{"success": false, "message": "해당 센터에는 이미 주담당자가 존재합니다. centerId=1, existingManagerId=7", "data": null}
```
Error code: `CENTER_PRIMARY_MANAGER_DUPLICATED`

### 2.4 공통코드 `MANAGER_TYPE`

| code_value_cd | code_name |
|---|---|
| `PRIMARY` | 주담당자 |
| `SECONDARY` | 부담당자 |

### 2.5 변경 파일

**신규**
- `src/main/resources/sql/03-page5-center-and-manager.sql`
- `src/main/java/com/robot4/rms/center/repository/CenterListRow.java`
- `src/main/java/com/robot4/rms/centermanager/repository/CenterManagerListRow.java`

**수정 (Center 도메인)**
- `center/entity/Center.java` — 신규 필드 + updateInfo 시그니처
- `center/repository/CenterRepository.java` — native SQL + 주담당자 LEFT JOIN
- `center/service/CenterService.java`
- `center/dto/CenterListResponse.java` — PDF 컬럼 기준 9개 필드로 재설계
- `center/dto/CenterDetailResponse.java`, `CenterSaveRequest.java`, `CenterUpdateRequest.java`, `CenterSearchRequest.java`

**수정 (CenterManager 도메인)**
- `centermanager/entity/CenterManager.java` — `managerTypeCd` 필드 + `changeManagerType()` + updateInfo 시그니처
- `centermanager/repository/CenterManagerRepository.java` — native SQL + `findActivePrimaryByCenterId()`
- `centermanager/service/CenterManagerService.java` — PRIMARY 중복 검증
- `centermanager/dto/CenterManagerListResponse.java`, `CenterManagerDetailDto.java`, `CenterManagerCreateRequest.java`, `CenterManagerUpdateRequest.java`, `CenterManagerSearchRequest.java`

**기타**
- `global/exception/ErrorCode.java` — `CENTER_PRIMARY_MANAGER_DUPLICATED` 추가
- `docs/RMS_API명세서.md` — 11장 갱신

---

## 3. 검증 상태

- ✅ `./gradlew compileJava` 통과 (Page 4 변경 후, Page 5 변경 후 각 1회)
- ⚠ 단위/통합 테스트 미작성 (기존 프로젝트에 테스트 구조 부재)
- ⚠ 운영 DB SQL 미실행 — 위 `0. 적용 전 운영 DB 실행 SQL` 참고

---

## 4. 프론트엔드 연동 체크리스트

- [ ] 운영 DB에 `02-as-replaced-code.sql`, `03-page5-center-and-manager.sql` 실행 (운영 작업)
- [x] 4페이지: 좌측 패널은 `GET /api/device/as/count/by-center` 호출. 첫 행 `centerId=null`을 "전체"로 표시
- [x] 4페이지: 그리드는 `GET /api/device/as/list` 응답의 새 필드 사용. "접수자" 컬럼은 `userName` 매핑
- [x] 4페이지: 상태 5종 표시는 PDF↔DB 매핑 참조 (1.3 표) — `lib/status.ts`의 `AS_STATUS`
- [x] 5페이지: 지점 그리드는 `GET /api/centers/list` 응답의 새 필드 사용
- [x] 5페이지: 등록/수정 폼에 `centerHeadName`, `representativeFax` 입력 필드 추가 — `components/forms/CenterFormDialog.tsx`
- [x] 5페이지: 담당자 현황 Draw는 `GET /api/center-managers/list?centerId=X`. 주/부 표시는 `managerTypeCd`
- [x] 5페이지: 담당자 등록/수정 시 PRIMARY 중복 에러(`CENTER_PRIMARY_MANAGER_DUPLICATED`) 처리 — `components/forms/CenterManagerFormDialog.tsx`에서 백엔드 메시지 그대로 노출

> 프론트 반영 (2026-06-19): 4페이지는 조회 연동이 이미 완료돼 있었고, 5페이지는 지점/센터담당자 등록·수정·삭제(쓰기) 연동을 추가. `pnpm build` 타입체크/번들 통과.