import { useMemo, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  ClipboardList,
  Activity,
  RefreshCw,
  Plus,
  History,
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

import { StatCard } from "@/components/StatCard";
import { Pagination } from "@/components/Pagination";
import { SearchBar } from "@/components/SearchBar";
import { EmptyState } from "@/components/EmptyState";

import { rentalApi } from "@/lib/api/rental";
import { formatDateTime } from "@/lib/format";
import { codeMap } from "@/lib/status";
import type { RentalListItem } from "@/types/api";

const RENTAL_STATUS_FILTERS = [
  { value: "ALL", label: "전체 상태" },
  { value: "REQUESTED", label: "신청" },
  { value: "RENTAL_APPROVED", label: "임대승인" },
  { value: "RECEIVED", label: "수령완료" },
  { value: "IN_USE", label: "사용중" },
  { value: "RETURN_REQUEST", label: "반납신청" },
  { value: "RETURNING", label: "반납중" },
  { value: "RETURNED", label: "반납완료" },
  { value: "LATE", label: "연체" },
  { value: "CANCELLED", label: "취소" },
];

export default function RentalsPage() {
  const [keyword, setKeyword] = useState("");
  const [appliedKeyword, setAppliedKeyword] = useState("");
  const [centerId, setCenterId] = useState<string>("ALL");
  const [statusCd, setStatusCd] = useState<string>("ALL");
  const [page, setPage] = useState(0);
  const [userHistoryFor, setUserHistoryFor] = useState<{ userId: number; userName: string } | null>(null);

  const countQuery = useQuery({
    queryKey: ["rentals", "count-by-center", appliedKeyword],
    queryFn: () => rentalApi.countByCenter(appliedKeyword || undefined),
  });

  const overall = countQuery.data?.find((r) => r.centerId === null);
  const centerOptions = useMemo(
    () => countQuery.data?.filter((r) => r.centerId !== null) ?? [],
    [countQuery.data],
  );

  const listQuery = useQuery({
    queryKey: ["rentals", "list", { keyword: appliedKeyword, centerId, statusCd, page }],
    queryFn: () =>
      rentalApi.list({
        searchKeyword: appliedKeyword || undefined,
        centerId: centerId !== "ALL" ? Number(centerId) : undefined,
        rentalStatusCd: statusCd !== "ALL" ? statusCd : undefined,
        page,
        size: 20,
      }),
  });

  const handleSearch = () => {
    setAppliedKeyword(keyword.trim());
    setPage(0);
  };
  const resetFilters = () => {
    setKeyword("");
    setAppliedKeyword("");
    setCenterId("ALL");
    setStatusCd("ALL");
    setPage(0);
  };

  return (
    <>
      <PageHeader title="디바이스 임대 현황" description="임대 신청부터 반납까지 진행 상태를 관리합니다.">
        <Button variant="outline" disabled>
          <Plus className="h-4 w-4" />
          임대 등록
        </Button>
      </PageHeader>

      <div className="space-y-6 p-8">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          <StatCard
            label="전체 디바이스 (지점 합계)"
            value={(overall?.totalDeviceCount ?? 0).toLocaleString()}
            icon={ClipboardList}
            tone="primary"
            loading={countQuery.isLoading}
          />
          <StatCard
            label="임대중"
            value={(overall?.rentedDeviceCount ?? 0).toLocaleString()}
            icon={Activity}
            tone="success"
            loading={countQuery.isLoading}
          />
          <StatCard
            label="가용률"
            value={
              overall && overall.totalDeviceCount > 0
                ? `${Math.round((1 - overall.rentedDeviceCount / overall.totalDeviceCount) * 100)}%`
                : "-"
            }
            icon={Activity}
            tone="default"
            loading={countQuery.isLoading}
            hint="(전체 - 임대중) / 전체"
          />
        </div>

        <Card>
          <CardContent className="flex flex-col gap-3 p-4 lg:flex-row lg:items-center">
            <SearchBar
              value={keyword}
              onChange={setKeyword}
              onSubmit={handleSearch}
              placeholder="디바이스ID · 모델명 · 신청자 · 지점명으로 검색"
            />
            <div className="flex flex-wrap gap-2">
              <Select value={centerId} onValueChange={(v) => { setCenterId(v); setPage(0); }}>
                <SelectTrigger className="w-[160px]"><SelectValue placeholder="지점" /></SelectTrigger>
                <SelectContent>
                  <SelectItem value="ALL">전체 지점</SelectItem>
                  {centerOptions.map((c) => (
                    <SelectItem key={c.centerId!} value={String(c.centerId)}>{c.centerName}</SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <Select value={statusCd} onValueChange={(v) => { setStatusCd(v); setPage(0); }}>
                <SelectTrigger className="w-[150px]"><SelectValue placeholder="임대 상태" /></SelectTrigger>
                <SelectContent>
                  {RENTAL_STATUS_FILTERS.map((s) => (
                    <SelectItem key={s.value} value={s.value}>{s.label}</SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <Button variant="ghost" size="sm" onClick={resetFilters}>
                <RefreshCw className="h-3.5 w-3.5" />
                초기화
              </Button>
            </div>
          </CardContent>
        </Card>

        <Card className="overflow-hidden">
          {listQuery.isLoading ? (
            <div className="space-y-2 p-4">
              {Array.from({ length: 8 }).map((_, i) => <Skeleton key={i} className="h-12 w-full" />)}
            </div>
          ) : listQuery.isError ? (
            <div className="p-12 text-center text-sm text-destructive">데이터를 불러오지 못했습니다.</div>
          ) : listQuery.data && listQuery.data.content.length === 0 ? (
            <EmptyState description="검색 조건에 맞는 임대 기록이 없습니다." />
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead className="w-[100px]">상태</TableHead>
                    <TableHead>지점</TableHead>
                    <TableHead>신청자</TableHead>
                    <TableHead>신청일</TableHead>
                    <TableHead>사용예정</TableHead>
                    <TableHead>반납예정</TableHead>
                    <TableHead>수령일</TableHead>
                    <TableHead className="text-center">착용</TableHead>
                    <TableHead>디바이스ID</TableHead>
                    <TableHead>모델</TableHead>
                    <TableHead className="text-right">이력</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {listQuery.data?.content.map((row) => (
                    <RentalRow
                      key={row.rentalId}
                      row={row}
                      onUserHistory={() => setUserHistoryFor({ userId: row.userId, userName: row.userName })}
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

      <UserHistoryDialog user={userHistoryFor} onClose={() => setUserHistoryFor(null)} />
    </>
  );
}

function RentalRow({ row, onUserHistory }: { row: RentalListItem; onUserHistory: () => void }) {
  const status = codeMap.rentalStatus(row.rentalStatusCd);
  return (
    <TableRow>
      <TableCell>{status && <Badge variant={status.variant}>{status.label}</Badge>}</TableCell>
      <TableCell>{row.centerName}</TableCell>
      <TableCell>
        <button
          onClick={onUserHistory}
          className="font-medium text-primary hover:underline"
        >
          {row.userName}
        </button>
      </TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {formatDateTime(row.requestedAt, "yyyy-MM-dd")}
      </TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {formatDateTime(row.plannedStartAt, "yyyy-MM-dd")}
      </TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {formatDateTime(row.returnDueAt, "yyyy-MM-dd")}
      </TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {formatDateTime(row.receivedAt, "yyyy-MM-dd")}
      </TableCell>
      <TableCell className="text-center">
        {row.wearingYn === "Y" ? (
          <Badge variant="success">착용</Badge>
        ) : (
          <span className="text-xs text-muted-foreground">미착용</span>
        )}
      </TableCell>
      <TableCell className="font-medium">{row.deviceNo}</TableCell>
      <TableCell className="text-sm text-muted-foreground">{row.modelName}</TableCell>
      <TableCell className="text-right">
        <Button variant="ghost" size="icon" className="h-8 w-8" onClick={onUserHistory}>
          <History className="h-4 w-4" />
        </Button>
      </TableCell>
    </TableRow>
  );
}

function UserHistoryDialog({
  user,
  onClose,
}: {
  user: { userId: number; userName: string } | null;
  onClose: () => void;
}) {
  const query = useQuery({
    queryKey: ["rentals", "user-history", user?.userId],
    queryFn: () => rentalApi.userHistory(user!.userId),
    enabled: user !== null,
  });

  return (
    <Dialog open={user !== null} onOpenChange={(open) => !open && onClose()}>
      <DialogContent className="max-w-3xl">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <History className="h-5 w-5" />
            임대 이력
          </DialogTitle>
          <DialogDescription>{user?.userName} 님의 모든 임대 이력</DialogDescription>
        </DialogHeader>

        {query.isLoading ? (
          <div className="space-y-2">
            {Array.from({ length: 3 }).map((_, i) => <Skeleton key={i} className="h-10 w-full" />)}
          </div>
        ) : query.data && query.data.length > 0 ? (
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead className="w-[100px]">상태</TableHead>
                <TableHead>지점</TableHead>
                <TableHead>디바이스ID</TableHead>
                <TableHead>모델</TableHead>
                <TableHead>사용예정</TableHead>
                <TableHead>반납예정</TableHead>
                <TableHead>반납일</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {query.data.map((r) => {
                const status = codeMap.rentalStatus(r.rentalStatusCd);
                return (
                  <TableRow key={r.rentalId}>
                    <TableCell>{status && <Badge variant={status.variant}>{status.label}</Badge>}</TableCell>
                    <TableCell>{r.centerName}</TableCell>
                    <TableCell className="font-medium">{r.deviceNo}</TableCell>
                    <TableCell className="text-sm text-muted-foreground">{r.modelName}</TableCell>
                    <TableCell className="tabular-nums text-sm text-muted-foreground">
                      {formatDateTime(r.plannedStartAt, "yyyy-MM-dd")}
                    </TableCell>
                    <TableCell className="tabular-nums text-sm text-muted-foreground">
                      {formatDateTime(r.returnDueAt, "yyyy-MM-dd")}
                    </TableCell>
                    <TableCell className="tabular-nums text-sm text-muted-foreground">
                      {formatDateTime(r.returnedAt, "yyyy-MM-dd")}
                    </TableCell>
                  </TableRow>
                );
              })}
            </TableBody>
          </Table>
        ) : (
          <EmptyState description="임대 이력이 없습니다." />
        )}
      </DialogContent>
    </Dialog>
  );
}
