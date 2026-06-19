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
import { managementCompanyApi, rentalCompanyApi } from "@/lib/api/company";

const schema = z.object({
  managementCompanyId: z.string().min(1, "소속 관리업체를 선택해 주세요"),
  companyName: z.string().trim().min(1, "업체명은 필수입니다"),
  businessRegistrationNo: z.string().trim().optional(),
  representativePhone: z.string().trim().optional(),
  zipCode: z.string().trim().optional(),
  address: z.string().trim().optional(),
  addressDetail: z.string().trim().optional(),
  remark: z.string().trim().optional(),
  activeYn: z.enum(["Y", "N"]),
});

type FormValues = z.infer<typeof schema>;

const EMPTY: FormValues = {
  managementCompanyId: "",
  companyName: "",
  businessRegistrationNo: "",
  representativePhone: "",
  zipCode: "",
  address: "",
  addressDetail: "",
  remark: "",
  activeYn: "Y",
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

export function RentalCompanyFormDialog({ open, editId, onClose }: Props) {
  const queryClient = useQueryClient();
  const isEdit = editId !== null;
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    reset,
    setValue,
    watch,
    formState: { errors },
  } = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: EMPTY });

  // 소속 관리업체 선택 옵션
  const mcQuery = useQuery({
    queryKey: ["management-companies", "options"],
    queryFn: () => managementCompanyApi.list({ size: 200, activeYn: "Y" }),
    enabled: open,
  });

  const detailQuery = useQuery({
    queryKey: ["rental-companies", "detail", editId],
    queryFn: () => rentalCompanyApi.detail(editId!),
    enabled: open && isEdit,
  });

  useEffect(() => {
    if (!open) return;
    setErrorMessage(null);
    if (!isEdit) {
      reset(EMPTY);
    } else if (detailQuery.data) {
      const d = detailQuery.data;
      reset({
        managementCompanyId: String(d.managementCompanyId),
        companyName: d.companyName ?? "",
        businessRegistrationNo: d.businessRegistrationNo ?? "",
        representativePhone: d.representativePhone ?? "",
        zipCode: d.zipCode ?? "",
        address: d.address ?? "",
        addressDetail: d.addressDetail ?? "",
        remark: d.remark ?? "",
        activeYn: d.activeYn === "N" ? "N" : "Y",
      });
    }
  }, [open, isEdit, detailQuery.data, reset]);

  const mutation = useMutation({
    mutationFn: async (values: FormValues) => {
      if (isEdit) {
        // 수정 시 소속 관리업체(managementCompanyId)는 변경 불가
        await rentalCompanyApi.update(editId!, {
          companyName: values.companyName.trim(),
          businessRegistrationNo: nz(values.businessRegistrationNo),
          representativePhone: nz(values.representativePhone),
          zipCode: nz(values.zipCode),
          address: nz(values.address),
          addressDetail: nz(values.addressDetail),
          remark: nz(values.remark),
          activeYn: values.activeYn,
        });
        return;
      }
      await rentalCompanyApi.create({
        managementCompanyId: Number(values.managementCompanyId),
        companyName: values.companyName.trim(),
        businessRegistrationNo: nz(values.businessRegistrationNo),
        representativePhone: nz(values.representativePhone),
        zipCode: nz(values.zipCode),
        address: nz(values.address),
        addressDetail: nz(values.addressDetail),
        remark: nz(values.remark),
        activeYn: values.activeYn,
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["rental-companies"] });
      onClose();
    },
    onError: (e) => setErrorMessage(extractErrorMessage(e, "저장에 실패했습니다.")),
  });

  const onSubmit = (values: FormValues) => {
    setErrorMessage(null);
    mutation.mutate(values);
  };

  const loadingDetail = isEdit && detailQuery.isLoading;
  const selectedMcName = mcQuery.data?.content.find(
    (mc) => String(mc.managementCompanyId) === watch("managementCompanyId"),
  )?.companyName;

  return (
    <Dialog open={open} onOpenChange={(o) => !o && !mutation.isPending && onClose()}>
      <DialogContent className="max-w-2xl">
        <DialogHeader>
          <DialogTitle>{isEdit ? "임대업체 수정" : "임대업체 신규 등록"}</DialogTitle>
          <DialogDescription>
            임대업체의 기본 정보를 입력합니다. 소속 관리업체와 업체명은 필수입니다.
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
              <div className="space-y-2 sm:col-span-2">
                <Label>
                  소속 관리업체 <span className="text-destructive">*</span>
                </Label>
                {isEdit ? (
                  <Input value={selectedMcName ?? `#${watch("managementCompanyId")}`} disabled />
                ) : (
                  <>
                    <Select
                      value={watch("managementCompanyId")}
                      onValueChange={(v) =>
                        setValue("managementCompanyId", v, { shouldValidate: true })
                      }
                    >
                      <SelectTrigger aria-invalid={!!errors.managementCompanyId}>
                        <SelectValue placeholder="관리업체 선택" />
                      </SelectTrigger>
                      <SelectContent>
                        {mcQuery.data?.content.map((mc) => (
                          <SelectItem
                            key={mc.managementCompanyId}
                            value={String(mc.managementCompanyId)}
                          >
                            {mc.companyName}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    {errors.managementCompanyId && (
                      <p className="text-xs text-destructive">
                        {errors.managementCompanyId.message}
                      </p>
                    )}
                  </>
                )}
              </div>

              <div className="space-y-2 sm:col-span-2">
                <Label htmlFor="rc-companyName">
                  업체명 <span className="text-destructive">*</span>
                </Label>
                <Input id="rc-companyName" {...register("companyName")} aria-invalid={!!errors.companyName} />
                {errors.companyName && (
                  <p className="text-xs text-destructive">{errors.companyName.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="rc-brn">사업자등록번호</Label>
                <Input id="rc-brn" {...register("businessRegistrationNo")} />
              </div>

              <div className="space-y-2">
                <Label htmlFor="rc-phone">대표전화번호</Label>
                <Input id="rc-phone" {...register("representativePhone")} />
              </div>

              <div className="space-y-2">
                <Label htmlFor="rc-zip">우편번호</Label>
                <Input id="rc-zip" {...register("zipCode")} />
              </div>

              <div className="space-y-2">
                <Label>상태</Label>
                <Select
                  value={watch("activeYn")}
                  onValueChange={(v) => setValue("activeYn", v as "Y" | "N")}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="Y">활성</SelectItem>
                    <SelectItem value="N">비활성</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-2 sm:col-span-2">
                <Label htmlFor="rc-address">주소</Label>
                <Input id="rc-address" {...register("address")} />
              </div>

              <div className="space-y-2 sm:col-span-2">
                <Label htmlFor="rc-addressDetail">상세주소</Label>
                <Input id="rc-addressDetail" {...register("addressDetail")} />
              </div>

              <div className="space-y-2 sm:col-span-2">
                <Label htmlFor="rc-remark">비고</Label>
                <textarea
                  id="rc-remark"
                  rows={3}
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
