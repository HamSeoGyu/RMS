import { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Loader2 } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";

import { extractErrorMessage } from "@/lib/api";
import { centerApi } from "@/lib/api/center";
import { rentalCompanyApi } from "@/lib/api/company";
import { useAuthStore } from "@/lib/auth";

const schema = z.object({
  rentalCompanyId: z.string().min(1, "소속 임대업체를 선택해 주세요"),
  centerName: z.string().trim().min(1, "지점명은 필수입니다"),
  centerTypeCd: z.enum(["CENTER", "HEADQUARTERS"]),
  centerHeadName: z.string().trim().optional(),
  representativePhone: z.string().trim().optional(),
  representativeFax: z.string().trim().optional(),
  zipCode: z.string().trim().optional(),
  address: z.string().trim().optional(),
  addressDetail: z.string().trim().optional(),
  remark: z.string().trim().optional(),
});

type FormValues = z.infer<typeof schema>;

const EMPTY: FormValues = {
  rentalCompanyId: "",
  centerName: "",
  centerTypeCd: "CENTER",
  centerHeadName: "",
  representativePhone: "",
  representativeFax: "",
  zipCode: "",
  address: "",
  addressDetail: "",
  remark: "",
};

const nz = (v?: string) => {
  const t = v?.trim();
  return t ? t : null;
};

interface Props {
  open: boolean;
  editId: number | null;
  onClose: () => void;
}

export function CenterFormDialog({ open, editId, onClose }: Props) {
  const queryClient = useQueryClient();
  const isEdit = editId !== null;
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  // 로그인 계정이 임대업체면 기본 소속으로 선택
  const account = useAuthStore((s) => s.account);
  const defaultRentalCompanyId =
    account?.organizationTypeCd === "RENTAL_COMPANY" ? account.organizationId : null;

  const {
    register,
    handleSubmit,
    reset,
    setValue,
    watch,
    formState: { errors },
  } = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: EMPTY });

  // 소속 임대업체 선택 옵션
  const rcQuery = useQuery({
    queryKey: ["rental-companies", "options"],
    queryFn: () => rentalCompanyApi.list({ size: 200, activeYn: "Y" }),
    enabled: open,
  });

  const detailQuery = useQuery({
    queryKey: ["centers", "detail", editId],
    queryFn: () => centerApi.detail(editId!),
    enabled: open && isEdit,
  });

  useEffect(() => {
    if (!open) return;
    setErrorMessage(null);
    if (!isEdit) {
      reset({
        ...EMPTY,
        rentalCompanyId: defaultRentalCompanyId != null ? String(defaultRentalCompanyId) : "",
      });
    } else if (detailQuery.data) {
      const d = detailQuery.data;
      reset({
        rentalCompanyId: String(d.rentalCompanyId),
        centerName: d.centerName ?? "",
        centerTypeCd: d.centerTypeCd === "HEADQUARTERS" ? "HEADQUARTERS" : "CENTER",
        centerHeadName: d.centerHeadName ?? "",
        representativePhone: d.representativePhone ?? "",
        representativeFax: d.representativeFax ?? "",
        zipCode: d.zipCode ?? "",
        address: d.address ?? "",
        addressDetail: d.addressDetail ?? "",
        remark: d.remark ?? "",
      });
    }
  }, [open, isEdit, detailQuery.data, defaultRentalCompanyId, reset]);

  const mutation = useMutation({
    mutationFn: async (values: FormValues) => {
      const headquartersYn = values.centerTypeCd === "HEADQUARTERS" ? "Y" : "N";
      const base = {
        centerName: values.centerName.trim(),
        centerTypeCd: values.centerTypeCd,
        headquartersYn,
        representativePhone: nz(values.representativePhone),
        representativeFax: nz(values.representativeFax),
        centerHeadName: nz(values.centerHeadName),
        zipCode: nz(values.zipCode),
        address: nz(values.address),
        addressDetail: nz(values.addressDetail),
        remark: nz(values.remark),
      };
      if (isEdit) {
        // 수정 시 소속 임대업체(rentalCompanyId)는 변경 불가
        await centerApi.update(editId!, base);
        return;
      }
      await centerApi.create({ rentalCompanyId: Number(values.rentalCompanyId), ...base });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["centers"] });
      onClose();
    },
    onError: (e) => setErrorMessage(extractErrorMessage(e, "저장에 실패했습니다.")),
  });

  const onSubmit = (values: FormValues) => {
    setErrorMessage(null);
    mutation.mutate(values);
  };

  const loadingDetail = isEdit && detailQuery.isLoading;
  const selectedRcName = rcQuery.data?.content.find(
    (rc) => String(rc.rentalCompanyId) === watch("rentalCompanyId"),
  )?.companyName;

  return (
    <Dialog open={open} onOpenChange={(o) => !o && !mutation.isPending && onClose()}>
      <DialogContent className="max-w-2xl">
        <DialogHeader>
          <DialogTitle>{isEdit ? "지점 수정" : "지점 신규 등록"}</DialogTitle>
          <DialogDescription>
            지점의 기본 정보를 입력합니다. 소속 임대업체와 지점명은 필수입니다.
          </DialogDescription>
        </DialogHeader>

        {loadingDetail ? (
          <div className="space-y-3">
            {Array.from({ length: 5 }).map((_, i) => (
              <Skeleton key={i} className="h-9 w-full" />
            ))}
          </div>
        ) : (
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div className="space-y-2">
                <Label>
                  소속 임대업체 <span className="text-destructive">*</span>
                </Label>
                {isEdit ? (
                  <Input value={selectedRcName ?? `#${watch("rentalCompanyId")}`} disabled />
                ) : (
                  <>
                    <Select
                      value={watch("rentalCompanyId")}
                      onValueChange={(v) => setValue("rentalCompanyId", v, { shouldValidate: true })}
                    >
                      <SelectTrigger aria-invalid={!!errors.rentalCompanyId}>
                        <SelectValue placeholder="임대업체 선택" />
                      </SelectTrigger>
                      <SelectContent>
                        {rcQuery.data?.content.map((rc) => (
                          <SelectItem key={rc.rentalCompanyId} value={String(rc.rentalCompanyId)}>
                            {rc.companyName}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    {errors.rentalCompanyId && (
                      <p className="text-xs text-destructive">{errors.rentalCompanyId.message}</p>
                    )}
                  </>
                )}
              </div>

              <div className="space-y-2">
                <Label>지점 유형</Label>
                <Select
                  value={watch("centerTypeCd")}
                  onValueChange={(v) => setValue("centerTypeCd", v as "CENTER" | "HEADQUARTERS")}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="CENTER">일반지점</SelectItem>
                    <SelectItem value="HEADQUARTERS">본점</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-2 sm:col-span-2">
                <Label htmlFor="ct-name">
                  지점명 <span className="text-destructive">*</span>
                </Label>
                <Input id="ct-name" {...register("centerName")} aria-invalid={!!errors.centerName} />
                {errors.centerName && (
                  <p className="text-xs text-destructive">{errors.centerName.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="ct-head">지점장명</Label>
                <Input id="ct-head" {...register("centerHeadName")} />
              </div>

              <div className="space-y-2">
                <Label htmlFor="ct-zip">우편번호</Label>
                <Input id="ct-zip" {...register("zipCode")} />
              </div>

              <div className="space-y-2">
                <Label htmlFor="ct-phone">대표전화번호</Label>
                <Input id="ct-phone" {...register("representativePhone")} />
              </div>

              <div className="space-y-2">
                <Label htmlFor="ct-fax">대표팩스번호</Label>
                <Input id="ct-fax" {...register("representativeFax")} />
              </div>

              <div className="space-y-2 sm:col-span-2">
                <Label htmlFor="ct-address">주소</Label>
                <Input id="ct-address" {...register("address")} />
              </div>

              <div className="space-y-2 sm:col-span-2">
                <Label htmlFor="ct-addressDetail">상세주소</Label>
                <Input id="ct-addressDetail" {...register("addressDetail")} />
              </div>

              <div className="space-y-2 sm:col-span-2">
                <Label htmlFor="ct-remark">비고</Label>
                <textarea
                  id="ct-remark"
                  rows={2}
                  {...register("remark")}
                  className="flex w-full rounded-md border border-input bg-transparent px-3 py-2 text-sm shadow-sm placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-1 disabled:cursor-not-allowed disabled:opacity-50"
                />
              </div>
            </div>

            {errorMessage && (
              <div className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
                {errorMessage}
              </div>
            )}

            <DialogFooter className="gap-2">
              <Button type="button" variant="ghost" onClick={onClose} disabled={mutation.isPending}>
                취소
              </Button>
              <Button type="submit" disabled={mutation.isPending}>
                {mutation.isPending && <Loader2 className="h-4 w-4 animate-spin" />}
                {isEdit ? "수정" : "등록"}
              </Button>
            </DialogFooter>
          </form>
        )}
      </DialogContent>
    </Dialog>
  );
}