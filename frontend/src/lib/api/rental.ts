import { api, unwrap } from "@/lib/api";
import type {
  ApiResponse,
  PageResponse,
  RentalCenterCountResponse,
  RentalListItem,
} from "@/types/api";

export interface RentalSearchParams {
  centerId?: number;
  rentalStatusCd?: string;
  approvalStatusCd?: string;
  searchKeyword?: string;
  page?: number;
  size?: number;
}

export const rentalApi = {
  countByCenter: (searchKeyword?: string) =>
    unwrap<RentalCenterCountResponse[]>(
      api.get<ApiResponse<RentalCenterCountResponse[]>>("/device/rentals/count", {
        params: { searchKeyword },
      }),
    ),

  list: (params: RentalSearchParams) =>
    unwrap<PageResponse<RentalListItem>>(
      api.get<ApiResponse<PageResponse<RentalListItem>>>("/device/rentals/list", { params }),
    ),

  userHistory: (userId: number) =>
    unwrap<RentalListItem[]>(
      api.get<ApiResponse<RentalListItem[]>>(`/device/rentals/userid/${userId}`),
    ),
};
