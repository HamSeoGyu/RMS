// 백엔드 응답 공통 타입 (com.robot4.rms.global.response.ApiResponse, PageResponse 미러)

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

// ──────────────────────────────────────────────────────────────────
// Auth (PDF 1장)
// ──────────────────────────────────────────────────────────────────

export interface LoginRequest {
  loginId: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  accountId: number;
  loginId: string;
  accountName: string;
  organizationTypeCd: "MANAGEMENT_COMPANY" | "RENTAL_COMPANY" | "CENTER";
  organizationId: number;
  roleCd: AccountRole;
}

export type AccountRole =
  | "ROLE_ADMIN"
  | "ROLE_MANAGEMENT_MANAGER"
  | "ROLE_RENTAL_MANAGER"
  | "ROLE_CENTER_MANAGER"
  | "ROLE_VIEWER";

export interface AuthMeResponse {
  accountId: number;
  loginId: string;
  accountName: string;
  organizationTypeCd: string;
  organizationId: number;
  roleCd: AccountRole;
}

// ──────────────────────────────────────────────────────────────────
// Page 1 — 디바이스 현황
// ──────────────────────────────────────────────────────────────────

export interface DeviceCenterCountResponse {
  centerId: number | null;
  centerName: string;
  deviceCount: number;
}

export interface DeviceListItem {
  deviceId: number;
  deviceNo: string;
  centerId: number;
  centerName: string;
  modelId: number;
  modelName: string;
  deviceStatusCd: string;
  rentalAvailabilityCd: string;
  batteryLevel: number | null;
  lastRentedAt: string | null;
  lastAsAt: string | null;
  warehousedAt: string | null;
  remark: string | null;
  sentToCenterAt: string | null;
  shipmentStatusCd: string | null;
  shipmentStatusName: string | null;
  replacedAt: string | null;
  replacementReason: string | null;
  statusUpdatedAt: string | null;
}

// ──────────────────────────────────────────────────────────────────
// Page 2 — 임대 현황
// ──────────────────────────────────────────────────────────────────

export interface RentalCenterCountResponse {
  centerId: number | null;
  centerName: string;
  totalDeviceCount: number;
  rentedDeviceCount: number;
  availableDeviceCount: number;
}

export interface RentalListItem {
  rentalId: number;
  rentalStatusCd: string;
  approvalStatusCd: string | null;
  centerId: number;
  centerName: string;
  userId: number;
  userName: string;
  requestedAt: string | null;
  plannedStartAt: string | null;
  returnDueAt: string | null;
  receivedAt: string | null;
  wearingYn: string;
  deviceId: number;
  deviceNo: string;
  modelId: number;
  modelName: string;
  modelVersionId: number;
  modelVersion: string;
  batteryLevel: number | null;
  returnedAt: string | null;
}

// ──────────────────────────────────────────────────────────────────
// Page 3 — 생체 정보
// ──────────────────────────────────────────────────────────────────

export interface BiometricDashboardItem {
  centerId: number | null;
  centerName: string | null;
  deviceId: number;
  deviceNo: string;
  modelId: number | null;
  modelName: string | null;
  modelVersionId: number | null;
  modelVersion: string | null;
  batteryLevel: number | null;
  userId: number | null;
  userName: string | null;
  recentUseDate: string | null;
  recentUseTime: string | null;
  dailyUsageMins: number | null;
  avgRespRate: number | null;
  dailySteps: number | null;
  totalUsageMins: number | null;
  totalSteps: number | null;
  emergencyTypeCd: string | null;
  emergencyTypeName: string | null;
  emergencyOccurredAt: string | null;
  lastReceivedAt: string | null;
  locationAddress: string | null;
  latitude: number | null;
  longitude: number | null;
}

// ──────────────────────────────────────────────────────────────────
// Page 4 — AS 관리
// ──────────────────────────────────────────────────────────────────

export interface AsCountByCenterResponse {
  centerId: number | null;
  centerName: string;
  deviceCount: number;
  asTotalCount: number;
  asReceivedCount: number;
  asInProgressCount: number;
}

export interface AsRequestListItem {
  asId: number;
  deviceId: number;
  deviceNo: string;
  sentToCenterAt: string | null;
  modelId: number;
  modelName: string;
  modelVersionId: number;
  modelVersion: string;
  userId: number;
  userName: string;
  centerId: number;
  centerName: string;
  requestTypeCd: string | null;
  requestStatusCd: string;
  receivedAt: string;
  checkManagerNameSnapshot: string | null;
  checkedAt: string | null;
  pickedUpAt: string | null;
  repairManagerNameSnapshot: string | null;
  completedAt: string | null;
  reshippedAt: string | null;
  symptom: string | null;
  activeYn: string;
  createdAt: string;
  updatedAt: string;
}

// ──────────────────────────────────────────────────────────────────
// Page 5 — 지점 관리
// ──────────────────────────────────────────────────────────────────

export interface CenterListItem {
  centerId: number;
  centerName: string;
  centerTypeCd: string | null;
  activeYn: string;
  primaryManagerId: number | null;
  primaryManagerName: string | null;
  primaryManagerPhone: string | null;
  address: string | null;
  addressDetail: string | null;
  zipCode: string | null;
  centerHeadName: string | null;
  representativePhone: string | null;
  representativeFax: string | null;
  createdAt: string;
}

export interface CenterManagerListItem {
  managerId: number;
  centerId: number;
  centerName: string | null;
  managerName: string;
  managerRole: string | null;
  managerTypeCd: "PRIMARY" | "SECONDARY" | null;
  managerPhone: string | null;
  managerEmail: string | null;
  activeYn: string;
  createdAt: string;
}

export interface CenterDetail {
  centerId: number;
  rentalCompanyId: number;
  centerName: string;
  centerTypeCd: string | null;
  headquartersYn: string | null;
  representativePhone: string | null;
  representativeFax: string | null;
  centerHeadName: string | null;
  address: string | null;
  addressDetail: string | null;
  zipCode: string | null;
  remark: string | null;
  activeYn: string;
  createdAt: string;
  updatedAt: string;
}

export interface CenterManagerDetail {
  managerId: number;
  centerId: number;
  managerName: string;
  managerRole: string | null;
  managerTypeCd: "PRIMARY" | "SECONDARY" | null;
  managerPhone: string | null;
  managerEmail: string | null;
  sortOrder: number | null;
  remark: string | null;
  activeYn: string;
  createdAt: string;
  updatedAt: string;
}

// ──────────────────────────────────────────────────────────────────
// 관리업체 / 임대업체 (조직 관리 — 코드 역설계 스펙 기준)
// 계층: 관리업체(MANAGEMENT_COMPANY) > 임대업체(RENTAL_COMPANY)
// ──────────────────────────────────────────────────────────────────

export interface ManagementCompanyListItem {
  managementCompanyId: number;
  companyName: string;
  businessRegistrationNo: string | null;
  activeYn: string;
  createdAt: string;
}

export interface ManagementCompanyManagerListItem {
  managerId: number;
  managementCompanyId: number;
  managerName: string;
  managerRole: string | null;
  managerPhone: string | null;
  activeYn: string;
  createdAt: string;
}

export interface ManagementCompanyManagerDetail {
  managerId: number;
  managementCompanyId: number;
  managerName: string;
  managerRole: string | null;
  managerPhone: string | null;
  managerEmail: string | null;
  sortOrder: number | null;
  remark: string | null;
  activeYn: string;
  createdAt: string;
  updatedAt: string;
}

export interface ManagementCompanyDetail {
  managementCompanyId: number;
  companyName: string;
  businessRegistrationNo: string | null;
  representativePhone: string | null;
  address: string | null;
  addressDetail: string | null;
  zipCode: string | null;
  remark: string | null;
  activeYn: string;
  createdAt: string;
  updatedAt: string;
}

export interface RentalCompanyListItem {
  rentalCompanyId: number;
  managementCompanyId: number;
  companyName: string;
  businessRegistrationNo: string | null;
  activeYn: string;
  createdAt: string;
}

export interface RentalCompanyDetail {
  rentalCompanyId: number;
  managementCompanyId: number;
  companyName: string;
  businessRegistrationNo: string | null;
  representativePhone: string | null;
  address: string | null;
  addressDetail: string | null;
  zipCode: string | null;
  remark: string | null;
  activeYn: string;
  createdAt: string;
  updatedAt: string;
}

// ──────────────────────────────────────────────────────────────────
// Code (공통코드)
// ──────────────────────────────────────────────────────────────────

export interface CodeDetailItem {
  codeDtlId: number;
  codeId: number;
  codeGroupCd: string;
  codeValueCd: string;
  codeName: string;
  sortOrder: number | null;
  activeYn: string;
}