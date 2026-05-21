import { api, unwrap } from "@/lib/api";
import type {
  ApiResponse,
  CenterListItem,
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

export const centerApi = {
  list: (params: CenterSearchParams) =>
    unwrap<PageResponse<CenterListItem>>(
      api.get<ApiResponse<PageResponse<CenterListItem>>>("/centers/list", { params }),
    ),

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
};
