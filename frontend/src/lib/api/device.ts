import { api, unwrap } from "@/lib/api";
import type {
  ApiResponse,
  DeviceCenterCountResponse,
  DeviceListItem,
  PageResponse,
} from "@/types/api";

export interface DeviceSearchParams {
  centerId?: number;
  modelId?: number;
  deviceStatusCd?: string;
  rentalAvailabilityCd?: string;
  searchKeyword?: string;
  page?: number;
  size?: number;
}

export interface DeviceCount {
  totalCount: number;
  unshippedCount: number;
  shippedCount: number;
  replacedCount: number;
  disposedCount: number;
  rentedCount: number;
  rentalWaitingCount: number;
  asReceivedCount: number;
  asInProgressCount: number;
  returnedCount: number;
}

export interface DeviceStatusCount {
  deviceStatusCd: string;
  deviceStatusName: string;
  deviceCount: number;
}

export const deviceApi = {
  count: (params: Omit<DeviceSearchParams, "page" | "size">) =>
    unwrap<DeviceCount>(api.get<ApiResponse<DeviceCount>>("/device/count", { params })),

  countByCenter: (searchKeyword?: string) =>
    unwrap<DeviceCenterCountResponse[]>(
      api.get<ApiResponse<DeviceCenterCountResponse[]>>("/device/count/by-center", {
        params: { searchKeyword },
      }),
    ),

  countByStatus: (params: Omit<DeviceSearchParams, "page" | "size" | "deviceStatusCd">) =>
    unwrap<DeviceStatusCount[]>(
      api.get<ApiResponse<DeviceStatusCount[]>>("/device/count/by-status", { params }),
    ),

  list: (params: DeviceSearchParams) =>
    unwrap<PageResponse<DeviceListItem>>(
      api.get<ApiResponse<PageResponse<DeviceListItem>>>("/device/list", { params }),
    ),
};
