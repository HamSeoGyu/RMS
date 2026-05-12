# RMS 백엔드 시작 코드

## 이번에 추가한 범위

- 공통 응답 구조
  - `ApiResponse`
  - `PageResponse`
  - `GlobalExceptionHandler`
- 디바이스 현황 시작 API
  - `GET /api/devices/count/by-center`
  - `GET /api/devices`
- JPA Entity
  - `Center`
  - `Device`
  - `DeviceModel`
  - `DeviceModelVersion`
- 개발 테스트용 최소 SQL
  - `src/main/resources/sql/01-starter-schema-and-data.sql`

## 실행 전 해야 할 일

### 1. MySQL DB 생성 및 테스트 SQL 실행

MySQL 또는 HeidiSQL에서 아래 파일을 실행합니다.

```text
src/main/resources/sql/01-starter-schema-and-data.sql
```

### 2. DB 비밀번호 수정

`src/main/resources/application.yml`에서 본인 MySQL 비밀번호로 수정합니다.

```yaml
spring:
  datasource:
    username: root
    password: 본인비밀번호
```

### 3. 프로젝트 실행

IntelliJ에서 `RmsApplication.java` 실행 버튼을 누릅니다.

또는 터미널에서 실행합니다.

```bash
./gradlew bootRun
```

Windows PowerShell에서는 다음 명령도 가능합니다.

```powershell
.\gradlew.bat bootRun
```

## 먼저 테스트할 API

### 지점별 디바이스 수량

```http
GET http://localhost:8080/api/devices/count/by-center
```

예상 응답 형태:

```json
{
  "success": true,
  "message": "success",
  "data": [
    {
      "centerId": null,
      "centerName": "전체",
      "deviceCount": 4
    },
    {
      "centerId": 1,
      "centerName": "강남지점",
      "deviceCount": 2
    }
  ]
}
```

### 디바이스 목록

```http
GET http://localhost:8080/api/devices?page=0&size=20
```

### 지점 선택 후 디바이스 목록

```http
GET http://localhost:8080/api/devices?centerId=1&page=0&size=20
```

### 통합검색

```http
GET http://localhost:8080/api/devices?searchKeyword=DR&page=0&size=20
```

## 현재 JWT 처리

JWT는 아직 로그인 주체가 확정되지 않았으므로 제외했습니다.
`build.gradle`에 Spring Security 의존성을 주석 처리해두었습니다.
나중에 관리자/센터담당자 로그인 방식이 정해지면 다시 추가하면 됩니다.
