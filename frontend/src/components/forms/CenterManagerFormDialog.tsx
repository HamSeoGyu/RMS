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
import { centerManagerApi } from "@/lib/api/center";

const schema = z.object({
  managerName: z.string().trim().min(1, "담당자명은 필수입니다"),
  managerTypeCd: z.enum(["PRIMARY", "SECONDARY"]),
  managerRole: z.string().trim().optional(),
  managerPhone: z.string().trim().optional(),
  managerEmail: z
    .string()
    .trim()
    .optional()
    .refine((v) => !v || /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v), "이메일 형식이 올바르지 않습니다"),
  sortOrder: z.string().trim().optional(),
  remark: z.string().trim().optional(),
  activeYn: z.enum(["Y", "N"]),
});

type FormValues = z.infer<typeof schema>;

const EMPTY: FormValues = {
  managerName: "",
  managerTypeCd: "SECONDARY",
  managerRole: "",
  managerPhone: "",
  managerEmail: "",
  sortOrder: "",
  remark: "",
  activeYn: "Y",
};

const nz = (v?: string) => {
  const t = v?.trim();
  return t ? t : null;
};

interface Props {
  open: boolean;
  centerId: number;
  centerName?: string;
  editId: number | null;
  onClose: () => void;
}

export function CenterManagerFormDialog({ open, centerId, centerName, editId, onClose }: Props) {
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

  const detailQuery = useQuery({
    queryKey: ["center-managers", "detail", editId],
    queryFn: () => centerManagerApi.detail(editId!),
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
        managerName: d.managerName ?? "",
        managerTypeCd: d.managerTypeCd === "PRIMARY" ? "PRIMARY" : "SECONDARY",
        managerRole: d.managerRole ?? "",
        managerPhone: d.managerPhone ?? "",
        managerEmail: d.managerEmail ?? "",
        sortOrder: d.sortOrder != null ? String(d.sortOrder) : "",
        remark: d.remark ?? "",
        activeYn: d.activeYn === "N" ? "N" : "Y",
      });
    }
  }, [open, isEdit, detailQuery.data, reset]);

  const mutation = useMutation({
    mutationFn: async (values: FormValues) => {
      const sortOrder = values.sortOrder?.trim() ? Number(values.sortOrder) : null;
      const base = {
        managerName: values.managerName.trim(),
        managerTypeCd: values.managerTypeCd,
        managerRole: nz(values.managerRole),
        managerPhone: nz(values.managerPhone),
        managerEmail: nz(values.managerEmail),
        sortOrder,
        activeYn: values.activeYn,
        remark: nz(values.remark),
      };
      if (isEdit) {
        await centerManagerApi.update(editId!, base);
        return;
      }
      await centerManagerApi.create({ centerId, ...base });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["center-managers"] });
      onClose();
    },
    // PRIMARY 중복(CENTER_PRIMARY_MANAGER_DUPLICATED) 등 백엔드 메시지 그대로 노출
    onError: (e) => setErrorMessage(extractErrorMessage(e, "저장에 실패했습니다.")),
  });

  const onSubmit = (values: FormValues) => {
    setErrorMessage(null);
    mutation.mutate(values);
  };

  const loadingDetail = isEdit && detailQuery.isLoading;

  return (
    <Dialog open={open} onOpenChange={(o) => !o && !mutation.isPending && onClose()}>
      <DialogContent className="max-w-xl">
        <DialogHeader>
          <DialogTitle>{isEdit ? "담당자 수정" : "담당자 등록"}</DialogTitle>
          <DialogDescription>
            {centerName ? `${centerName} · ` : ""}담당자 정보를 입력합니다. 주담당자는 지점당 1명만
            등록할 수 있습니다.
          </DialogDescription>
        </DialogHeader>

        {loadingDetail ? (
          <div className="space-y-3">
            {Array.from({ length: 4 }).map((_, i) => (
              <Skeleton key={i} className="h-9 w-full" />
            ))}
          </div>
        ) : (
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div className="space-y-2">
                <Label htmlFor="cm-name">
                  담당자명 <span className="text-destructive">*</span>
                </Label>
                <Input id="cm-name" {...register("managerName")} aria-invalid={!!errors.managerName} />
                {errors.managerName && (
                  <p className="text-xs text-destructive">{errors.managerName.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label>주/부 구분</Label>
                <Select
                  value={watch("managerTypeCd")}
                  onValueChange={(v) => setValue("managerTypeCd", v as "PRIMARY" | "SECONDARY")}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="PRIMARY">주담당자</SelectItem>
                    <SelectItem value="SECONDARY">부담당자</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-2">
                <Label htmlFor="cm-role">직책/역할</Label>
                <Input id="cm-role" {...register("managerRole")} placeholder="예: 운영팀장" />
              </div>

              <div className="space-y-2">
                <Label htmlFor="cm-phone">연락처</Label>
                <Input id="cm-phone" {...register("managerPhone")} />
              </div>

              <div className="space-y-2">
                <Label htmlFor="cm-email">이메일</Label>
                <Input id="cm-email" {...register("managerEmail")} aria-invalid={!!errors.managerEmail} />
                {errors.managerEmail && (
                  <p className="text-xs text-destructive">{errors.managerEmail.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="cm-sort">정렬순서</Label>
                <Input id="cm-sort" type="number" {...register("sortOrder")} />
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
                <Label htmlFor="cm-remark">비고</Label>
                <textarea
                  id="cm-remark"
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
