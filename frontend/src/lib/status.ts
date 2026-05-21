/**
 * 백엔드 공통코드를 한글 표시 + 배지 variant로 매핑하는 유틸.
 * 코드값이 추가되면 여기에 반영.
 */

import type { BadgeProps } from "@/components/ui/badge";

type Variant = NonNullable<BadgeProps["variant"]>;

// 디바이스 상태
const DEVICE_STATUS: Record<string, { label: string; variant: Variant }> = {
  NORMAL: { label: "정상", variant: "success" },
  CHECK: { label: "점검중", variant: "warning" },
  REPAIR: { label: "수리중", variant: "warning" },
  BROKEN: { label: "고장", variant: "destructive" },
  DISPOSAL: { label: "폐기", variant: "secondary" },
};

// 임대 가능 상태
const RENTAL_AVAILABILITY: Record<string, { label: string; variant: Variant }> = {
  AVAILABLE: { label: "임대가능", variant: "success" },
  RENTED: { label: "임대중", variant: "default" },
  RETURN_WAIT: { label: "반납대기", variant: "warning" },
  UNAVAILABLE: { label: "임대불가", variant: "secondary" },
};

// 임대 진행 상태
const RENTAL_STATUS: Record<string, { label: string; variant: Variant }> = {
  REQUESTED: { label: "신청", variant: "secondary" },
  RENTAL_APPROVED: { label: "임대승인", variant: "default" },
  RECEIVED: { label: "수령완료", variant: "default" },
  IN_USE: { label: "사용중", variant: "default" },
  RETURN_REQUEST: { label: "반납신청", variant: "warning" },
  RETURNING: { label: "반납중", variant: "warning" },
  RETURNED: { label: "반납완료", variant: "success" },
  LATE: { label: "연체", variant: "destructive" },
  CANCELLED: { label: "취소", variant: "secondary" },
};

// AS 상태 (PDF 5종 묶음)
const AS_STATUS: Record<string, { label: string; variant: Variant; group: "RECEIVED" | "IN_PROGRESS" | "COMPLETED" | "RESHIPPED" | "REPLACED" }> = {
  RECEIVED: { label: "접수", variant: "secondary", group: "RECEIVED" },
  CHECKED: { label: "확인완료", variant: "default", group: "IN_PROGRESS" },
  PICKED_UP: { label: "수거완료", variant: "default", group: "IN_PROGRESS" },
  SENT_MC: { label: "관리업체발송", variant: "default", group: "IN_PROGRESS" },
  REPAIRING: { label: "수리중", variant: "warning", group: "IN_PROGRESS" },
  HOLD: { label: "보류", variant: "warning", group: "IN_PROGRESS" },
  COMPLETED: { label: "완료", variant: "success", group: "COMPLETED" },
  RESHIPPED: { label: "재발송완료", variant: "success", group: "RESHIPPED" },
  REPLACED: { label: "교체", variant: "default", group: "REPLACED" },
  UNREPAIRABLE: { label: "수리불가", variant: "destructive", group: "COMPLETED" },
  DISPOSED: { label: "폐기처리", variant: "destructive", group: "COMPLETED" },
};

const AS_REQUEST_TYPE: Record<string, string> = {
  DEVICE_FAIL: "기기고장",
  BATTERY: "배터리이상",
  SENSOR: "센서오류",
  WEAR: "착용불편",
  ETC: "기타",
};

const MANAGER_TYPE: Record<string, { label: string; variant: Variant }> = {
  PRIMARY: { label: "주", variant: "default" },
  SECONDARY: { label: "부", variant: "secondary" },
};

const ACTIVE_YN: Record<string, { label: string; variant: Variant }> = {
  Y: { label: "활성", variant: "success" },
  N: { label: "비활성", variant: "secondary" },
};

export const codeMap = {
  deviceStatus: (cd?: string | null) => (cd ? DEVICE_STATUS[cd] ?? { label: cd, variant: "outline" as Variant } : null),
  rentalAvailability: (cd?: string | null) =>
    cd ? RENTAL_AVAILABILITY[cd] ?? { label: cd, variant: "outline" as Variant } : null,
  rentalStatus: (cd?: string | null) =>
    cd ? RENTAL_STATUS[cd] ?? { label: cd, variant: "outline" as Variant } : null,
  asStatus: (cd?: string | null) => (cd ? AS_STATUS[cd] ?? { label: cd, variant: "outline" as Variant, group: undefined } : null),
  asRequestType: (cd?: string | null) => (cd ? AS_REQUEST_TYPE[cd] ?? cd : "-"),
  managerType: (cd?: string | null) =>
    cd ? MANAGER_TYPE[cd] ?? { label: cd, variant: "outline" as Variant } : null,
  activeYn: (cd?: string | null) => (cd ? ACTIVE_YN[cd] ?? { label: cd, variant: "outline" as Variant } : null),
};

// AS 진행 그룹에 속하는 코드 (count by-center API 기준과 동일)
export const AS_IN_PROGRESS_CODES = ["CHECKED", "PICKED_UP", "SENT_MC", "REPAIRING", "HOLD"] as const;
