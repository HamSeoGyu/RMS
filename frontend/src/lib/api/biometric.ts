import { api, unwrap } from "@/lib/api";
import type {
  ApiResponse,
  BiometricDashboardItem,
  PageResponse,
} from "@/types/api";

export interface BiometricDashboardParams {
  modelId?: number;
  centerId?: number;
  wearingYn?: string;
  searchKeyword?: string;
  page?: number;
  size?: number;
}

export interface BiometricModelCount {
  modelId: number;
  modelName: string;
  totalCount: number;
  usingCount: number;
}

export const biometricApi = {
  dashboardList: (params: BiometricDashboardParams) =>
    unwrap<PageResponse<BiometricDashboardItem>>(
      api.get<ApiResponse<PageResponse<BiometricDashboardItem>>>("/biometric/dashboard/list", {
        params,
      }),
    ),

  countByModel: (searchKeyword?: string) =>
    unwrap<BiometricModelCount[]>(
      api.get<ApiResponse<BiometricModelCount[]>>("/biometric/logs/summary/by-model", {
        params: { searchKeyword },
      }),
    ),
};
