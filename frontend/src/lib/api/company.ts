import { api, unwrap } from "@/lib/api";
import type {
  ApiResponse,
  ManagementCompanyDetail,
  ManagementCompanyListItem,
  ManagementCompanyManagerDetail,
  ManagementCompanyManagerListItem,
  PageResponse,
  RentalCompanyDetail,
  RentalCompanyListItem,
} from "@/types/api";

export interface ManagementCompanyManagerCreatePayload {
  managementCompanyId: number;
  managerName: string;
  managerRole?: string | null;
  managerPhone?: string | null;
  managerEmail?: string | null;
  sortOrder?: number | null;
  activeYn?: string;
  remark?: string | null;
}

export type ManagementCompanyManagerUpdatePayload = Omit<
  ManagementCompanyManagerCreatePayload,
  "managementCompanyId"
>;

// 등록/수정 페이로드 (백엔드 Create/Update Request 미러)
export interface ManagementCompanyCreatePayload {
  companyName: string;
  businessRegistrationNo?: string | null;
  representativePhone?: string | null;
  address?: string | null;
  addressDetail?: string | null;
  zipCode?: string | null;
  remark?: string | null;
}

export interface ManagementCompanyUpdatePayload extends ManagementCompanyCreatePayload {
  activeYn?: string;
}

export interface RentalCompanyCreatePayload {
  managementCompanyId: number;
  companyName: string;
  businessRegistrationNo?: string | null;
  representativePhone?: string | null;
  address?: string | null;
  addressDetail?: string | null;
  zipCode?: string | null;
  activeYn?: string;
  remark?: string | null;
}

export type RentalCompanyUpdatePayload = Omit<RentalCompanyCreatePayload, "managementCompanyId">;

export interface ManagementCompanySearchParams {
  activeYn?: string;
  searchKeyword?: string;
  page?: number;
  size?: number;
}

export interface ManagementCompanyManagerSearchParams {
  managementCompanyId?: number;
  activeYn?: string;
  searchKeyword?: string;
  page?: number;
  size?: number;
}

export interface RentalCompanySearchParams {
  managementCompanyId?: number;
  activeYn?: string;
  searchKeyword?: string;
  page?: number;
  size?: number;
}

export const managementCompanyApi = {
  list: (params: ManagementCompanySearchParams) =>
    unwrap<PageResponse<ManagementCompanyListItem>>(
      api.get<ApiResponse<PageResponse<ManagementCompanyListItem>>>(
        "/management-companies/list",
        { params },
      ),
    ),

  detail: (managementCompanyId: number) =>
    unwrap<ManagementCompanyDetail>(
      api.get<ApiResponse<ManagementCompanyDetail>>(
        `/management-companies/detail/${managementCompanyId}`,
      ),
    ),

  create: (payload: ManagementCompanyCreatePayload) =>
    unwrap<number>(api.post<ApiResponse<number>>("/management-companies", payload)),

  update: (managementCompanyId: number, payload: ManagementCompanyUpdatePayload) =>
    unwrap<void>(
      api.patch<ApiResponse<void>>(`/management-companies/${managementCompanyId}`, payload),
    ),

  remove: (managementCompanyId: number) =>
    unwrap<void>(
      api.delete<ApiResponse<void>>(`/management-companies/${managementCompanyId}`),
    ),

  updateActivation: (managementCompanyId: number, activeYn: "Y" | "N") =>
    unwrap<void>(
      api.patch<ApiResponse<void>>(
        `/management-companies/activation/${managementCompanyId}`,
        { activeYn },
      ),
    ),
};

export const managementCompanyManagerApi = {
  list: (params: ManagementCompanyManagerSearchParams) =>
    unwrap<PageResponse<ManagementCompanyManagerListItem>>(
      api.get<ApiResponse<PageResponse<ManagementCompanyManagerListItem>>>(
        "/management-company-managers/list",
        { params },
      ),
    ),

  detail: (managerId: number) =>
    unwrap<ManagementCompanyManagerDetail>(
      api.get<ApiResponse<ManagementCompanyManagerDetail>>(
        `/management-company-managers/detail/${managerId}`,
      ),
    ),

  create: (payload: ManagementCompanyManagerCreatePayload) =>
    unwrap<number>(
      api.post<ApiResponse<number>>("/management-company-managers", payload),
    ),

  update: (managerId: number, payload: ManagementCompanyManagerUpdatePayload) =>
    unwrap<void>(
      api.patch<ApiResponse<void>>(`/management-company-managers/${managerId}`, payload),
    ),

  remove: (managerId: number) =>
    unwrap<void>(
      api.delete<ApiResponse<void>>(`/management-company-managers/${managerId}`),
    ),
};

export const rentalCompanyApi = {
  list: (params: RentalCompanySearchParams) =>
    unwrap<PageResponse<RentalCompanyListItem>>(
      api.get<ApiResponse<PageResponse<RentalCompanyListItem>>>(
        "/rental-companies/list",
        { params },
      ),
    ),

  detail: (rentalCompanyId: number) =>
    unwrap<RentalCompanyDetail>(
      api.get<ApiResponse<RentalCompanyDetail>>(
        `/rental-companies/detail/${rentalCompanyId}`,
      ),
    ),

  create: (payload: RentalCompanyCreatePayload) =>
    unwrap<number>(api.post<ApiResponse<number>>("/rental-companies", payload)),

  update: (rentalCompanyId: number, payload: RentalCompanyUpdatePayload) =>
    unwrap<void>(
      api.patch<ApiResponse<void>>(`/rental-companies/${rentalCompanyId}`, payload),
    ),

  remove: (rentalCompanyId: number) =>
    unwrap<void>(api.delete<ApiResponse<void>>(`/rental-companies/${rentalCompanyId}`)),

  updateActivation: (rentalCompanyId: number, activeYn: "Y" | "N") =>
    unwrap<void>(
      api.patch<ApiResponse<void>>(`/rental-companies/activation/${rentalCompanyId}`, {
        activeYn,
      }),
    ),
};
