import { format, parseISO } from "date-fns";
import { ko } from "date-fns/locale";

export function formatDateTime(value: string | null | undefined, pattern = "yyyy-MM-dd HH:mm") {
  if (!value) return "-";
  try {
    return format(parseISO(value), pattern, { locale: ko });
  } catch {
    return value;
  }
}

export function formatDate(value: string | null | undefined, pattern = "yyyy-MM-dd") {
  if (!value) return "-";
  try {
    return format(parseISO(value), pattern, { locale: ko });
  } catch {
    return value;
  }
}

export function formatNumber(value: number | null | undefined) {
  if (value === null || value === undefined) return "-";
  return value.toLocaleString("ko-KR");
}
