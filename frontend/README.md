# RMS Frontend

> RMS(임대 관리 시스템) 프론트엔드 — React + Vite + TypeScript + Tailwind + shadcn/ui

## 실행

```bash
pnpm install
pnpm dev          # http://localhost:5173 (백엔드 :8080 자동 프록시)
pnpm build
```

백엔드 Spring Boot 서버가 `http://localhost:8080` 에서 실행 중이어야 합니다 (Vite proxy 설정으로 `/api` 요청을 자동 포워딩).

## 디렉토리

```
src/
  components/      # 공용 UI/레이아웃 컴포넌트
    ui/            # shadcn 기반 atomic 컴포넌트
    layout/        # AppLayout, Sidebar, Header
  pages/           # 페이지 단위 컴포넌트 (라우트 매핑)
  routes/          # 라우터 설정
  lib/             # api 클라이언트, auth, utils
  hooks/           # 커스텀 훅
  types/           # API DTO 타입 (백엔드 스펙 미러)
```

## 기술 스택

| | |
|---|---|
| 빌드 | Vite 6 |
| 언어 | TypeScript 5 |
| UI | React 18 + Tailwind + shadcn/ui (Radix) |
| 상태 | TanStack Query (서버), Zustand (전역) |
| 라우팅 | React Router v6 |
| 폼 | react-hook-form + zod |
| HTTP | axios + JWT 인터셉터 |
| 차트 | recharts |
