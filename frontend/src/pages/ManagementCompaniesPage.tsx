import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Briefcase, Plus, Users, User, Pencil, Trash2 } from "lucide-react";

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
import { ManagementCompanyFormDialog } from "@/components/forms/ManagementCompanyFormDialog";
import { ManagementCompanyManagerFormDialog } from "@/components/forms/ManagementCompanyManagerFormDialog";

import { extractErrorMessage } from "@/lib/api";
import { managementCompanyApi, managementCompanyManagerApi } from "@/lib/api/company";
import { codeMap } from "@/lib/status";
import { formatDate } from "@/lib/format";
import type { ManagementCompanyListItem } from "@/types/api";

export default function ManagementCompaniesPage() {
  const [keyword, setKeyword] = useState("");
  const [appliedKeyword, setAppliedKeyword] = useState("");
  const [activeYn, setActiveYn] = useState<string>("ALL");
  const [page, setPage] = useState(0);
  const [managerDialogCompany, setManagerDialogCompany] =
    useState<ManagementCompanyListItem | null>(null);

  const [formOpen, setFormOpen] = useState(false);
  const [editId, setEditId] = useState<number | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<ManagementCompanyListItem | null>(null);
  const [deleteError, setDeleteError] = useState<string | null>(null);

  const queryClient = useQueryClient();

  const deleteMutation = useMutation({
    mutationFn: (id: number) => managementCompanyApi.remove(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["management-companies"] });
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

  const listQuery = useQuery({
    queryKey: ["management-companies", "list", { keyword: appliedKeyword, activeYn, page }],
    queryFn: () =>
      managementCompanyApi.list({
        searchKeyword: appliedKeyword || undefined,
        activeYn: activeYn !== "ALL" ? activeYn : undefined,
        page,
        size: 20,
      }),
  });

  const handleSearch = () => {
    setAppliedKeyword(keyword.trim());
    setPage(0);
  };

  return (
    <>
      <PageHeader
        title="관리업체 관리"
        description="디바이스 임대 관리 체계의 최상위 관리업체와 담당자를 관리합니다."
      >
        <Button onClick={openCreate}>
          <Plus className="h-4 w-4" />
          관리업체 신규 등록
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
              placeholder="업체명으로 검색"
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
            <EmptyState description="검색 조건에 맞는 관리업체가 없습니다." />
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead className="w-[80px]">상태</TableHead>
                    <TableHead>업체명</TableHead>
                    <TableHead>사업자등록번호</TableHead>
                    <TableHead>등록일</TableHead>
                    <TableHead className="text-right">작업</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {listQuery.data?.content.map((row) => {
                    const active = codeMap.activeYn(row.activeYn);
                    return (
                      <TableRow key={row.managementCompanyId}>
                        <TableCell>
                          {active && <Badge variant={active.variant}>{active.label}</Badge>}
                        </TableCell>
                        <TableCell>
                          <div className="flex items-center gap-2 font-medium">
                            <Briefcase className="h-4 w-4 text-muted-foreground" />
                            {row.companyName}
                          </div>
                        </TableCell>
                        <TableCell className="tabular-nums text-sm text-muted-foreground">
                          {row.businessRegistrationNo ?? "-"}
                        </TableCell>
                        <TableCell className="text-sm text-muted-foreground">
                          {formatDate(row.createdAt)}
                        </TableCell>
                        <TableCell className="text-right">
                          <div className="flex items-center justify-end gap-1">
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => setManagerDialogCompany(row)}
                            >
                              <Users className="h-4 w-4" />
                              현황
                            </Button>
                            <Button
                              variant="ghost"
                              size="icon"
                              aria-label="수정"
                              onClick={() => openEdit(row.managementCompanyId)}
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
                                setDeleteTarget(row);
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

      <ManagementCompanyManagersDialog
        company={managerDialogCompany}
        onClose={() => setManagerDialogCompany(null)}
      />

      <ManagementCompanyFormDialog
        open={formOpen}
        editId={editId}
        onClose={() => setFormOpen(false)}
      />

      <ConfirmDialog
        open={deleteTarget !== null}
        title="관리업체 삭제"
        description={`'${deleteTarget?.companyName}' 관리업체를 삭제하시겠습니까?`}
        loading={deleteMutation.isPending}
        errorMessage={deleteError}
        onConfirm={() => deleteTarget && deleteMutation.mutate(deleteTarget.managementCompanyId)}
        onClose={() => setDeleteTarget(null)}
      />
    </>
  );
}

const MANAGER_ROLE_LABEL: Record<string, string> = {
  MAIN: "주담당자",
  SUB: "부담당자",
  PRIMARY: "주담당자",
  SECONDARY: "부담당자",
};

function ManagementCompanyManagersDialog({
  company,
  onClose,
}: {
  company: ManagementCompanyListItem | null;
  onClose: () => void;
}) {
  const queryClient = useQueryClient();
  const [formOpen, setFormOpen] = useState(false);
  const [editId, setEditId] = useState<number | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<{ managerId: number; managerName: string } | null>(
    null,
  );
  const [deleteError, setDeleteError] = useState<string | null>(null);

  const query = useQuery({
    queryKey: ["management-company-managers", company?.managementCompanyId],
    queryFn: () =>
      managementCompanyManagerApi.list({
        managementCompanyId: company!.managementCompanyId,
        size: 50,
      }),
    enabled: company !== null,
  });

  const deleteMutation = useMutation({
    mutationFn: (managerId: number) => managementCompanyManagerApi.remove(managerId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["management-company-managers"] });
      setDeleteTarget(null);
    },
    onError: (e) => setDeleteError(extractErrorMessage(e, "삭제에 실패했습니다.")),
  });

  return (
    <>
      <Dialog open={company !== null} onOpenChange={(open) => !open && onClose()}>
        <DialogContent className="max-w-3xl">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <Users className="h-5 w-5" />
              담당자 현황
            </DialogTitle>
            <DialogDescription>
              {company?.companyName} · 등록된 담당자 목록
            </DialogDescription>
          </DialogHeader>

          <div className="flex justify-end">
            <Button
              size="sm"
              onClick={() => {
                setEditId(null);
                setFormOpen(true);
              }}
            >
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
                  <TableHead>구분</TableHead>
                  <TableHead>담당자명</TableHead>
                  <TableHead>연락처</TableHead>
                  <TableHead className="w-[80px]">상태</TableHead>
                  <TableHead className="text-right">작업</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {query.data.content.map((m) => {
                  const active = codeMap.activeYn(m.activeYn);
                  return (
                    <TableRow key={m.managerId}>
                      <TableCell className="text-sm text-muted-foreground">
                        {m.managerRole
                          ? MANAGER_ROLE_LABEL[m.managerRole] ?? m.managerRole
                          : "-"}
                      </TableCell>
                      <TableCell className="font-medium">
                        <div className="flex items-center gap-1.5">
                          <User className="h-3.5 w-3.5 text-muted-foreground" />
                          {m.managerName}
                        </div>
                      </TableCell>
                      <TableCell className="tabular-nums text-sm">
                        {m.managerPhone ?? "-"}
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
                            onClick={() => {
                              setEditId(m.managerId);
                              setFormOpen(true);
                            }}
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
                              setDeleteTarget({ managerId: m.managerId, managerName: m.managerName });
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

      {company && (
        <ManagementCompanyManagerFormDialog
          open={formOpen}
          managementCompanyId={company.managementCompanyId}
          companyName={company.companyName}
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
