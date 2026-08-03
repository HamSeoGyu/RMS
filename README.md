# RMS (Rental Management System)

웨어러블 디바이스 임대·생체정보·응급상황 통합 관리 REST API 서버

[![Java](https://img.shields.io/badge/Java-21-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-brightgreen)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-9.6-blue)](https://www.mysql.com/)
[![React](https://img.shields.io/badge/React-TypeScript-61DAFB)](https://react.dev/)
[![TanStack Query](https://img.shields.io/badge/TanStack%20Query-v5-FF4154)](https://tanstack.com/query)

> 📄 상세한 프로젝트 배경, 트러블슈팅 과정, AI 활용 내역은 **[포트폴리오 문서(PDF)](./docs/RMS_포트폴리오.pdf)** 에 정리되어 있습니다.

---

## 📌 프로젝트 소개

병원·시설에서 웨어러블 디바이스를 임대하고, 착용자의 생체 데이터(걸음수, 호흡수 등)를 실시간으로 모니터링하며 응급상황을 감지하는 통합 관리 시스템입니다.

관리업체 / 임대업체 / 센터 사용자가 JWT 인증을 통해 접근하며, 조직 유형과 역할에 따라 API 접근 범위가 세분화되어 있습니다.

**개발 기간**: 2026.03 ~ 2026.06 (팀 프로젝트, 3인)
**담당 역할**: 백엔드 개발 (디바이스, 임대, 생체정보, 응급상황, AS, 파일, 공통코드, 인증 도메인)
**배포 이력**: 학교 제공 서버에 배포해 운영 (PM2로 `./gradlew bootRun` 프로세스 관리) — 강의 종료로 현재는 폐쇄되어 아래 화면은 로컬 재실행 캡처본입니다.

---

## 🖥️ 화면 미리보기

| 로그인 | 디바이스 현황 |
|---|---|
| ![로그인](./docs/images/login.png) | ![디바이스 현황](./docs/images/device-status.png) |

| 임대 현황 | 생체 모니터링 |
|---|---|
| ![임대 현황](./docs/images/rental-status.png) | ![생체 모니터링](./docs/images/biometric-monitoring.png) |

| AS 관리 |
|---|
| ![AS 관리](./docs/images/as-management.png) |

더 자세한 화면과 설명은 **[포트폴리오 문서](./docs/RMS_포트폴리오.pdf)** 에서 확인할 수 있습니다.

---

## 🛠️ 기술 스택

| 구분 | 기술 |
|---|---|
| **Backend** | Java 21, Spring Boot, Spring Security, Spring Data JPA, Hibernate, Gradle |
| **Database** | MySQL |
| **Auth** | JWT (Access Token), Refresh Token (DB 관리, Rotation) |
| **Frontend** | React, TypeScript, Vite, TanStack Query v5 |
| **정적 분석** | SpotBugs, Find Security Bugs |
| **기타** | Git / GitHub, Postman, HeidiSQL |

---

## 🏗️ 아키텍처

```
[React Frontend]  ⟷  [Spring Boot REST API]  ⟷  [MySQL]
   Vite Dev Server        도메인 중심 패키지 구조      19개 테이블
   (Port 5173)            (Port 8080)
```

**도메인 구조** (담당 영역)

```
device (디바이스 · 모델 · 버전)
  └─ rental (임대)
       ├─ biometric (생체정보 · 현재상태)
       ├─ emergency (응급상황)
       └─ asrequest (AS)
file (매뉴얼 파일)
code (공통코드)
auth / account (인증 · 계정)
```

각 도메인은 `controller / service / repository / entity / dto` 계층으로 분리되어 있으며, 공통 응답 형식(`ApiResponse<T>`)과 예외 처리(`BusinessException`, `GlobalExceptionHandler`)를 통일했습니다.

**ERD** (전체 19개 테이블, 파란색 = 담당 도메인 14개 / 회색 = 팀원 담당 도메인 5개)

![RMS ERD](./docs/images/erd.png)

---

## ✨ 핵심 구현 사항

### 1. 동시성(Race Condition) 방지
디바이스 번호 중복 등록처럼 동시 요청 시 발생할 수 있는 데이터 무결성 문제를, DB Unique 제약과 `DataIntegrityViolationException` 예외 처리로 이중 방어했습니다.

```java
@Column(name = "device_no", unique = true)
private String deviceNo;
```
```java
try {
    return deviceRepository.save(device);
} catch (DataIntegrityViolationException e) {
    throw new BusinessException(ErrorCode.DEVICE_NO_DUPLICATED, "...");
}
```

### 2. JPA Auditing 기반 타임스탬프 자동화
`BaseEntity`를 도입해 14개 엔티티의 `createdAt` / `updatedAt`을 자동 관리하도록 통일했습니다.

```java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {
    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

### 3. Request DTO 순서 의존성 제거
`record` 기반 Request DTO를 `@Builder` 패턴으로 전환해, 필드가 많은 요청(최대 19개)에서도 이름 기반으로 안전하게 값을 채울 수 있도록 개선했습니다.

### 4. 응답 DTO 정적 팩토리 패턴
서비스마다 반복되던 `private toXxxResponse()` 변환 로직을 DTO의 `from()` 정적 팩토리로 옮겨 중복 코드를 제거했습니다.

### 5. OWASP Top 10 대응
로그인 실패 잠금, 파일 업로드 검증, 보안 헤더, Rate Limiting, CORS 화이트리스트, JWT+RefreshToken, 구조화된 보안 로깅을 적용했습니다. SpotBugs + Find Security Bugs 정적 분석으로 실제 취약점 30건을 수정했습니다.

> 각 항목의 상세 설계 배경(Alternatives/Trade-off 포함)과 트러블슈팅 과정은 **[포트폴리오 문서](./docs/RMS_포트폴리오.pdf)** 에서 확인할 수 있습니다.

---

## 🚀 로컬 실행 방법

배포 서버는 학기 종료로 종료되어, 로컬 환경에서 직접 실행해 확인할 수 있습니다.

### 사전 준비물
- Java 21
- Node.js 18 이상
- MySQL 8 이상

### 1. 저장소 클론
```bash
git clone https://github.com/HamSeoGyu/rms.git
cd rms
```

### 2. 데이터베이스 준비
```sql
CREATE DATABASE rms_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'rms_user'@'localhost' IDENTIFIED BY '원하는_비밀번호';
GRANT ALL PRIVILEGES ON rms_db.* TO 'rms_user'@'localhost';
```

`src/main/resources/application.yml`에서 DB 접속 정보를 위에서 만든 계정으로 수정합니다.

### 3. 백엔드 실행
```bash
./gradlew bootRun
```
`http://localhost:8080`에서 서버가 실행됩니다.

### 4. 프론트엔드 실행
```bash
cd frontend
npm install
npm run dev
```
`http://localhost:5173`에서 접속할 수 있습니다.

> ⚠️ `frontend/vite.config.ts`의 API 프록시 대상이 백엔드 포트(8080)와 일치하는지 확인하세요.

---

## 📁 프로젝트 구조

```
rms/
├── src/main/java/com/robot4/rms/
│   ├── device/          # 디바이스 · 모델 · 버전
│   ├── rental/           # 임대
│   ├── biometric/        # 생체정보
│   ├── emergency/        # 응급상황
│   ├── asrequest/        # AS
│   ├── file/             # 매뉴얼 파일
│   ├── code/              # 공통코드
│   ├── auth/ account/    # 인증 · 계정
│   └── global/            # 공통 응답 · 예외 처리 · 보안 설정
├── frontend/
│   └── src/
│       ├── pages/        # 도메인별 관리 화면
│       └── lib/api/      # API 클라이언트
└── docs/
    ├── RMS_포트폴리오.pdf
    ├── RMS_DB_테이블레이아웃.xlsx
    └── images/
```

---

## 📚 더 알아보기

- **[포트폴리오 문서 (PDF)](./docs/RMS_포트폴리오.pdf)** — 트러블슈팅 5건, 교수님 피드백 기반 리팩토링 4가지(Alternatives/Trade-off 포함), AI 활용 내역
- **[DB 설계 문서](./docs/RMS_DB_테이블레이아웃.xlsx)** — 전체 19개 테이블 스키마 (본인 설계 14개 테이블 포함)
- **[ERD](./docs/images/erd.png)** — 전체 테이블 관계도, 담당/팀원 도메인 색 구분
