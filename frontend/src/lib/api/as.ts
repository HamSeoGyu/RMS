import { api, unwrap } from "@/lib/api";
import type {
  ApiResponse,
  AsCountByCenterResponse,
  AsRequestListItem,
  PageResponse,
} from "@/types/api";

export interface AsSearchParams {
  deviceId?: number;
  userId?: number;
  centerId?: number;
  requestTypeCd?: string;
  requestStatusCd?: string;
  searchKeyword?: string;
  receivedFrom?: string;
  receivedTo?: string;
  page?: number;
  size?: number;
}

export const asApi = {
  countByCenter: (searchKeyword?: string) =>
    unwrap<AsCountByCenterResponse[]>(
      api.get<ApiResponse<AsCountByCenterResponse[]>>("/device/as/count/by-center", {
        params: { searchKeyword },
      }),
    ),

  list: (params: AsSearchParams) =>
    unwrap<PageResponse<AsRequestListItem>>(
      api.get<ApiResponse<PageResponse<AsRequestListItem>>>("/device/as/list", { params }),
    ),

  detail: (asId: number) =>
    unwrap<AsRequestListItem>(api.get<ApiResponse<AsRequestListItem>>(`/device/as/detail/${asId}`)),

  remove: (asId: number) =>
    unwrap<void>(api.delete<ApiResponse<void>>(`/device/as/${asId}`)),
};
