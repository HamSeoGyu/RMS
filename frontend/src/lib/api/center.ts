import { api, unwrap } from "@/lib/api";
import type {
  ApiResponse,
  CenterDetail,
  CenterListItem,
  CenterManagerDetail,
  CenterManagerListItem,
  PageResponse,
} from "@/types/api";

export interface CenterSearchParams {
  rentalCompanyId?: number;
  centerTypeCd?: string;
  headquartersYn?: string;
  activeYn?: string;
  centerName?: string;
  searchKeyword?: string;
  page?: number;
  size?: number;
}

export interface CenterManagerSearchParams {
  centerId?: number;
  activeYn?: string;
  managerTypeCd?: string;
  searchKeyword?: string;
  page?: number;
  size?: number;
}

// 등록/수정 페이로드 (백엔드 CenterSaveRequest/CenterUpdateRequest 미러)
export interface CenterCreatePayload {
  rentalCompanyId: number;
  centerName: string;
  centerTypeCd?: string | null;
  headquartersYn?: string | null;
  representativePhone?: string | null;
  representativeFax?: string | null;
  centerHeadName?: string | null;
  address?: string | null;
  addressDetail?: string | null;
  zipCode?: string | null;
  remark?: string | null;
}

// 수정 시 소속 임대업체(rentalCompanyId)는 변경 불가
export type CenterUpdatePayload = Omit<CenterCreatePayload, "rentalCompanyId">;

// 백엔드 CenterManagerSaveRequest/CenterManagerUpdateRequest 미러
export interface CenterManagerCreatePayload {
  centerId: number;
  managerName: string;
  managerRole?: string | null;
  managerTypeCd?: string | null;
  managerPhone?: string | null;
  managerEmail?: string | null;
  sortOrder?: number | null;
  activeYn?: string;
  remark?: string | null;
}

export type CenterManagerUpdatePayload = Omit<CenterManagerCreatePayload, "centerId">;

export const centerApi = {
  list: (params: CenterSearchParams) =>
    unwrap<PageResponse<CenterListItem>>(
      api.get<ApiResponse<PageResponse<CenterListItem>>>("/centers/list", { params }),
    ),

  detail: (centerId: number) =>
    unwrap<CenterDetail>(api.get<ApiResponse<CenterDetail>>(`/centers/detail/${centerId}`)),

  create: (payload: CenterCreatePayload) =>
    unwrap<number>(api.post<ApiResponse<number>>("/centers", payload)),

  update: (centerId: number, payload: CenterUpdatePayload) =>
    unwrap<void>(api.patch<ApiResponse<void>>(`/centers/${centerId}`, payload)),

  remove: (centerId: number) =>
    unwrap<void>(api.delete<ApiResponse<void>>(`/centers/${centerId}`)),

  updateActivation: (centerId: number, activeYn: "Y" | "N") =>
    unwrap<void>(api.patch<ApiResponse<void>>(`/centers/activation/${centerId}`, { activeYn })),
};

export const centerManagerApi = {
  list: (params: CenterManagerSearchParams) =>
    unwrap<PageResponse<CenterManagerListItem>>(
      api.get<ApiResponse<PageResponse<CenterManagerListItem>>>("/center-managers/list", { params }),
    ),

  detail: (managerId: number) =>
    unwrap<CenterManagerDetail>(
      api.get<ApiResponse<CenterManagerDetail>>(`/center-managers/detail/${managerId}`),
    ),

  create: (payload: CenterManagerCreatePayload) =>
    unwrap<number>(api.post<ApiResponse<number>>("/center-managers", payload)),

  update: (managerId: number, payload: CenterManagerUpdatePayload) =>
    unwrap<void>(api.patch<ApiResponse<void>>(`/center-managers/${managerId}`, payload)),

  remove: (managerId: number) =>
    unwrap<void>(api.delete<ApiResponse<void>>(`/center-managers/${managerId}`)),
};