import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  Building2,
  MapPin,
  Phone,
  Printer,
  User,
  Plus,
  Users,
  Pencil,
  Trash2,
} from "lucide-react";

import { PageHeader } from "@/components/layout/PageHeader";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Skeleton } from "@/components/ui/skeleton";

import { Pagination } from "@/components/Pagination";
import { SearchBar } from "@/components/SearchBar";
import { EmptyState } from "@/components/EmptyState";
import { ConfirmDialog } from "@/components/ConfirmDialog";
import { CenterFormDialog } from "@/components/forms/CenterFormDialog";
import { CenterManagerFormDialog } from "@/components/forms/CenterManagerFormDialog";

import { extractErrorMessage } from "@/lib/api";
import { centerApi, centerManagerApi } from "@/lib/api/center";
import { codeMap } from "@/lib/status";
import type { CenterListItem, CenterManagerListItem } from "@/types/api";

export default function CentersPage() {
  const [keyword, setKeyword] = useState("");
  const [appliedKeyword, setAppliedKeyword] = useState("");
  const [activeYn, setActiveYn] = useState<string>("ALL");
  const [page, setPage] = useState(0);
  const [managerDialogCenter, setManagerDialogCenter] = useState<CenterListItem | null>(null);

  const [formOpen, setFormOpen] = useState(false);
  const [editId, setEditId] = useState<number | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<CenterListItem | null>(null);
  const [deleteError, setDeleteError] = useState<string | null>(null);

  const queryClient = useQueryClient();

  const listQuery = useQuery({
    queryKey: ["centers", "list", { keyword: appliedKeyword, activeYn, page }],
    queryFn: () =>
      centerApi.list({
        searchKeyword: appliedKeyword || undefined,
        activeYn: activeYn !== "ALL" ? activeYn : undefined,
        page,
        size: 20,
      }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => centerApi.remove(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["centers"] });
      setDeleteTarget(null);
    },
    onError: (e) => setDeleteError(extractErrorMessage(e, "삭제에 실패했습니다.")),
  });

  const openCreate = () => {
    setEditId(null);
    setFormOpen(true);
  };
  const openEdit = (id: number) => {
    setEditId(id);
    setFormOpen(true);
  };

  const handleSearch = () => {
    setAppliedKeyword(keyword.trim());
    setPage(0);
  };

  return (
    <>
      <PageHeader
        title="지점 관리"
        description="임대 관리 지점의 기본 정보와 담당자를 관리합니다."
      >
        <Button onClick={openCreate}>
          <Plus className="h-4 w-4" />
          지점 신규 등록
        </Button>
      </PageHeader>

      <div className="space-y-6 p-8">
        {/* 필터 */}
        <Card>
          <CardContent className="flex flex-col gap-3 p-4 lg:flex-row lg:items-center">
            <SearchBar
              value={keyword}
              onChange={setKeyword}
              onSubmit={handleSearch}
              placeholder="지점명 · 주소 · 주담당자명으로 검색"
            />

            <div className="flex flex-wrap gap-2">
              <Select
                value={activeYn}
                onValueChange={(v) => {
                  setActiveYn(v);
                  setPage(0);
                }}
              >
                <SelectTrigger className="w-[140px]">
                  <SelectValue placeholder="상태" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="ALL">전체 상태</SelectItem>
                  <SelectItem value="Y">활성</SelectItem>
                  <SelectItem value="N">비활성</SelectItem>
                </SelectContent>
              </Select>
              <Button
                variant="ghost"
                size="sm"
                onClick={() => {
                  setKeyword("");
                  setAppliedKeyword("");
                  setActiveYn("ALL");
                  setPage(0);
                }}
              >
                초기화
              </Button>
            </div>
          </CardContent>
        </Card>

        {/* 그리드 */}
        <Card className="overflow-hidden">
          {listQuery.isLoading ? (
            <div className="space-y-2 p-4">
              {Array.from({ length: 6 }).map((_, i) => (
                <Skeleton key={i} className="h-14 w-full" />
              ))}
            </div>
          ) : listQuery.isError ? (
            <div className="p-12 text-center text-sm text-destructive">
              데이터를 불러오지 못했습니다.
            </div>
          ) : listQuery.data && listQuery.data.content.length === 0 ? (
            <EmptyState description="검색 조건에 맞는 지점이 없습니다." />
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead className="w-[80px]">상태</TableHead>
                    <TableHead>지점명</TableHead>
                    <TableHead>주담당자</TableHead>
                    <TableHead>주담당자 연락처</TableHead>
                    <TableHead>주소</TableHead>
                    <TableHead>지점장</TableHead>
                    <TableHead>대표 전화</TableHead>
                    <TableHead>대표 팩스</TableHead>
                    <TableHead className="text-right">작업</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {listQuery.data?.content.map((row) => (
                    <CenterRow
                      key={row.centerId}
                      row={row}
                      onOpenManagers={() => setManagerDialogCenter(row)}
                      onEdit={() => openEdit(row.centerId)}
                      onDelete={() => {
                        setDeleteError(null);
                        setDeleteTarget(row);
                      }}
                    />
                  ))}
                </TableBody>
              </Table>
              {listQuery.data && (
                <Pagination
                  page={listQuery.data.page}
                  totalPages={listQuery.data.totalPages}
                  totalElements={listQuery.data.totalElements}
                  onPageChange={setPage}
                />
              )}
            </>
          )}
        </Card>
      </div>

      <CenterFormDialog open={formOpen} editId={editId} onClose={() => setFormOpen(false)} />

      <CenterManagersDialog
        center={managerDialogCenter}
        onClose={() => setManagerDialogCenter(null)}
      />

      <ConfirmDialog
        open={deleteTarget !== null}
        title="지점 삭제"
        description={`'${deleteTarget?.centerName}' 지점을 삭제하시겠습니까?`}
        loading={deleteMutation.isPending}
        errorMessage={deleteError}
        onConfirm={() => deleteTarget && deleteMutation.mutate(deleteTarget.centerId)}
        onClose={() => setDeleteTarget(null)}
      />
    </>
  );
}

function CenterRow({
  row,
  onOpenManagers,
  onEdit,
  onDelete,
}: {
  row: CenterListItem;
  onOpenManagers: () => void;
  onEdit: () => void;
  onDelete: () => void;
}) {
  const active = codeMap.activeYn(row.activeYn);

  return (
    <TableRow>
      <TableCell>{active && <Badge variant={active.variant}>{active.label}</Badge>}</TableCell>
      <TableCell>
        <div className="flex items-center gap-2 font-medium">
          <Building2 className="h-4 w-4 text-muted-foreground" />
          {row.centerName}
        </div>
      </TableCell>
      <TableCell>
        {row.primaryManagerName ? (
          <div className="flex items-center gap-1.5 text-sm">
            <User className="h-3.5 w-3.5 text-muted-foreground" />
            {row.primaryManagerName}
          </div>
        ) : (
          <span className="text-xs text-muted-foreground">미지정</span>
        )}
      </TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {row.primaryManagerPhone ?? "-"}
      </TableCell>
      <TableCell className="max-w-[280px]">
        {row.address ? (
          <div className="flex items-start gap-1.5 text-sm">
            <MapPin className="h-3.5 w-3.5 shrink-0 mt-0.5 text-muted-foreground" />
            <span className="line-clamp-2">
              {row.address}
              {row.addressDetail && <span className="text-muted-foreground"> {row.addressDetail}</span>}
            </span>
          </div>
        ) : (
          <span className="text-xs text-muted-foreground">-</span>
        )}
      </TableCell>
      <TableCell className="text-sm">{row.centerHeadName ?? "-"}</TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {row.representativePhone ? (
          <span className="flex items-center gap-1">
            <Phone className="h-3 w-3" />
            {row.representativePhone}
          </span>
        ) : (
          "-"
        )}
      </TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {row.representativeFax ? (
          <span className="flex items-center gap-1">
            <Printer className="h-3 w-3" />
            {row.representativeFax}
          </span>
        ) : (
          "-"
        )}
      </TableCell>
      <TableCell className="text-right">
        <div className="flex items-center justify-end gap-1">
          <Button variant="ghost" size="sm" onClick={onOpenManagers}>
            <Users className="h-4 w-4" />
            담당자
          </Button>
          <Button variant="ghost" size="icon" aria-label="수정" onClick={onEdit}>
            <Pencil className="h-4 w-4" />
          </Button>
          <Button
            variant="ghost"
            size="icon"
            aria-label="삭제"
            className="text-destructive hover:text-destructive"
            onClick={onDelete}
          >
            <Trash2 className="h-4 w-4" />
          </Button>
        </div>
      </TableCell>
    </TableRow>
  );
}

function CenterManagersDialog({
  center,
  onClose,
}: {
  center: CenterListItem | null;
  onClose: () => void;
}) {
  const queryClient = useQueryClient();
  const [formOpen, setFormOpen] = useState(false);
  const [editId, setEditId] = useState<number | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<CenterManagerListItem | null>(null);
  const [deleteError, setDeleteError] = useState<string | null>(null);

  const query = useQuery({
    queryKey: ["center-managers", center?.centerId],
    queryFn: () => centerManagerApi.list({ centerId: center!.centerId, size: 50 }),
    enabled: center !== null,
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => centerManagerApi.remove(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["center-managers"] });
      setDeleteTarget(null);
    },
    onError: (e) => setDeleteError(extractErrorMessage(e, "삭제에 실패했습니다.")),
  });

  const openCreate = () => {
    setEditId(null);
    setFormOpen(true);
  };
  const openEdit = (id: number) => {
    setEditId(id);
    setFormOpen(true);
  };

  return (
    <>
      <Dialog open={center !== null} onOpenChange={(open) => !open && onClose()}>
        <DialogContent className="max-w-3xl">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <Users className="h-5 w-5" />
              담당자 현황
            </DialogTitle>
            <DialogDescription>{center?.centerName} · 등록된 담당자 목록</DialogDescription>
          </DialogHeader>

          <div className="flex justify-end">
            <Button size="sm" onClick={openCreate} disabled={center === null}>
              <Plus className="h-4 w-4" />
              담당자 등록
            </Button>
          </div>

          {query.isLoading ? (
            <div className="space-y-2">
              {Array.from({ length: 3 }).map((_, i) => (
                <Skeleton key={i} className="h-10 w-full" />
              ))}
            </div>
          ) : query.data && query.data.content.length > 0 ? (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead className="w-[60px]">주/부</TableHead>
                  <TableHead>담당자명</TableHead>
                  <TableHead>연락처</TableHead>
                  <TableHead>이메일</TableHead>
                  <TableHead className="w-[80px]">상태</TableHead>
                  <TableHead className="w-[90px] text-right">작업</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {query.data.content.map((m) => {
                  const type = codeMap.managerType(m.managerTypeCd);
                  const active = codeMap.activeYn(m.activeYn);
                  return (
                    <TableRow key={m.managerId}>
                      <TableCell>
                        {type ? (
                          <Badge variant={type.variant}>{type.label}</Badge>
                        ) : (
                          <span className="text-xs text-muted-foreground">-</span>
                        )}
                      </TableCell>
                      <TableCell className="font-medium">{m.managerName}</TableCell>
                      <TableCell className="tabular-nums text-sm">{m.managerPhone ?? "-"}</TableCell>
                      <TableCell className="text-sm text-muted-foreground">
                        {m.managerEmail ?? "-"}
                      </TableCell>
                      <TableCell>
                        {active && <Badge variant={active.variant}>{active.label}</Badge>}
                      </TableCell>
                      <TableCell className="text-right">
                        <div className="flex items-center justify-end gap-1">
                          <Button
                            variant="ghost"
                            size="icon"
                            aria-label="수정"
                            onClick={() => openEdit(m.managerId)}
                          >
                            <Pencil className="h-4 w-4" />
                          </Button>
                          <Button
                            variant="ghost"
                            size="icon"
                            aria-label="삭제"
                            className="text-destructive hover:text-destructive"
                            onClick={() => {
                              setDeleteError(null);
                              setDeleteTarget(m);
                            }}
                          >
                            <Trash2 className="h-4 w-4" />
                          </Button>
                        </div>
                      </TableCell>
                    </TableRow>
                  );
                })}
              </TableBody>
            </Table>
          ) : (
            <EmptyState description="등록된 담당자가 없습니다." />
          )}
        </DialogContent>
      </Dialog>

      {center && (
        <CenterManagerFormDialog
          open={formOpen}
          centerId={center.centerId}
          centerName={center.centerName}
          editId={editId}
          onClose={() => setFormOpen(false)}
        />
      )}

      <ConfirmDialog
        open={deleteTarget !== null}
        title="담당자 삭제"
        description={`'${deleteTarget?.managerName}' 담당자를 삭제하시겠습니까?`}
        loading={deleteMutation.isPending}
        errorMessage={deleteError}
        onConfirm={() => deleteTarget && deleteMutation.mutate(deleteTarget.managerId)}
        onClose={() => setDeleteTarget(null)}
      />
    </>
  );
}
