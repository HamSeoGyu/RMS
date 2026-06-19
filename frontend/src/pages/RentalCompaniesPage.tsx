import { useMemo, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Building, Briefcase, Plus, Pencil, Trash2 } from "lucide-react";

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
import { Skeleton } from "@/components/ui/skeleton";

import { Pagination } from "@/components/Pagination";
import { SearchBar } from "@/components/SearchBar";
import { EmptyState } from "@/components/EmptyState";

import { ConfirmDialog } from "@/components/ConfirmDialog";
import { RentalCompanyFormDialog } from "@/components/forms/RentalCompanyFormDialog";

import { extractErrorMessage } from "@/lib/api";
import { managementCompanyApi, rentalCompanyApi } from "@/lib/api/company";
import { codeMap } from "@/lib/status";
import { formatDate } from "@/lib/format";
import type { RentalCompanyListItem } from "@/types/api";

export default function RentalCompaniesPage() {
  const [keyword, setKeyword] = useState("");
  const [appliedKeyword, setAppliedKeyword] = useState("");
  const [activeYn, setActiveYn] = useState<string>("ALL");
  const [managementCompanyId, setManagementCompanyId] = useState<string>("ALL");
  const [page, setPage] = useState(0);

  const [formOpen, setFormOpen] = useState(false);
  const [editId, setEditId] = useState<number | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<RentalCompanyListItem | null>(null);
  const [deleteError, setDeleteError] = useState<string | null>(null);

  const queryClient = useQueryClient();

  const deleteMutation = useMutation({
    mutationFn: (id: number) => rentalCompanyApi.remove(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["rental-companies"] });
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

  // 소속 관리업체 필터 옵션 + ID→업체명 매핑용
  const mcQuery = useQuery({
    queryKey: ["management-companies", "options"],
    queryFn: () => managementCompanyApi.list({ size: 200 }),
  });

  const mcNameMap = useMemo(() => {
    const map = new Map<number, string>();
    mcQuery.data?.content.forEach((mc) => map.set(mc.managementCompanyId, mc.companyName));
    return map;
  }, [mcQuery.data]);

  const listQuery = useQuery({
    queryKey: [
      "rental-companies",
      "list",
      { keyword: appliedKeyword, activeYn, managementCompanyId, page },
    ],
    queryFn: () =>
      rentalCompanyApi.list({
        searchKeyword: appliedKeyword || undefined,
        activeYn: activeYn !== "ALL" ? activeYn : undefined,
        managementCompanyId:
          managementCompanyId !== "ALL" ? Number(managementCompanyId) : undefined,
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
        title="임대업체 관리"
        description="관리업체 산하 임대업체의 기본 정보를 관리합니다."
      >
        <Button onClick={openCreate}>
          <Plus className="h-4 w-4" />
          임대업체 신규 등록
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
                value={managementCompanyId}
                onValueChange={(v) => {
                  setManagementCompanyId(v);
                  setPage(0);
                }}
              >
                <SelectTrigger className="w-[200px]">
                  <SelectValue placeholder="소속 관리업체" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="ALL">전체 관리업체</SelectItem>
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
                  setManagementCompanyId("ALL");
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
            <EmptyState description="검색 조건에 맞는 임대업체가 없습니다." />
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead className="w-[80px]">상태</TableHead>
                    <TableHead>업체명</TableHead>
                    <TableHead>사업자등록번호</TableHead>
                    <TableHead>소속 관리업체</TableHead>
                    <TableHead>등록일</TableHead>
                    <TableHead className="text-right">작업</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {listQuery.data?.content.map((row) => {
                    const active = codeMap.activeYn(row.activeYn);
                    return (
                      <TableRow key={row.rentalCompanyId}>
                        <TableCell>
                          {active && <Badge variant={active.variant}>{active.label}</Badge>}
                        </TableCell>
                        <TableCell>
                          <div className="flex items-center gap-2 font-medium">
                            <Building className="h-4 w-4 text-muted-foreground" />
                            {row.companyName}
                          </div>
                        </TableCell>
                        <TableCell className="tabular-nums text-sm text-muted-foreground">
                          {row.businessRegistrationNo ?? "-"}
                        </TableCell>
                        <TableCell className="text-sm">
                          <div className="flex items-center gap-1.5 text-muted-foreground">
                            <Briefcase className="h-3.5 w-3.5" />
                            {mcNameMap.get(row.managementCompanyId) ??
                              `#${row.managementCompanyId}`}
                          </div>
                        </TableCell>
                        <TableCell className="text-sm text-muted-foreground">
                          {formatDate(row.createdAt)}
                        </TableCell>
                        <TableCell className="text-right">
                          <div className="flex items-center justify-end gap-1">
                            <Button
                              variant="ghost"
                              size="icon"
                              aria-label="수정"
                              onClick={() => openEdit(row.rentalCompanyId)}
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

      <RentalCompanyFormDialog
        open={formOpen}
        editId={editId}
        onClose={() => setFormOpen(false)}
      />

      <ConfirmDialog
        open={deleteTarget !== null}
        title="임대업체 삭제"
        description={`'${deleteTarget?.companyName}' 임대업체를 삭제하시겠습니까?`}
        loading={deleteMutation.isPending}
        errorMessage={deleteError}
        onConfirm={() => deleteTarget && deleteMutation.mutate(deleteTarget.rentalCompanyId)}
        onClose={() => setDeleteTarget(null)}
      />
    </>
  );
}
