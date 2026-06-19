import { useMemo, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  Wrench,
  Inbox,
  Clock4,
  PackageCheck,
  Loader2,
  Plus,
  FileText,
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

import { asApi } from "@/lib/api/as";
import { formatDateTime } from "@/lib/format";
import { codeMap } from "@/lib/status";
import type { AsRequestListItem } from "@/types/api";

const STATUS_FILTERS = [
  { value: "ALL", label: "전체 상태" },
  { value: "RECEIVED", label: "접수" },
  { value: "CHECKED", label: "확인완료" },
  { value: "PICKED_UP", label: "수거완료" },
  { value: "SENT_MC", label: "관리업체발송" },
  { value: "REPAIRING", label: "수리중" },
  { value: "HOLD", label: "보류" },
  { value: "COMPLETED", label: "완료" },
  { value: "RESHIPPED", label: "재발송완료" },
  { value: "REPLACED", label: "교체" },
];

const TYPE_FILTERS = [
  { value: "ALL", label: "전체 유형" },
  { value: "DEVICE_FAIL", label: "기기고장" },
  { value: "BATTERY", label: "배터리이상" },
  { value: "SENSOR", label: "센서오류" },
  { value: "WEAR", label: "착용불편" },
  { value: "ETC", label: "기타" },
];

export default function AsPage() {
  const [keyword, setKeyword] = useState("");
  const [appliedKeyword, setAppliedKeyword] = useState("");
  const [centerId, setCenterId] = useState<string>("ALL");
  const [statusCd, setStatusCd] = useState<string>("ALL");
  const [typeCd, setTypeCd] = useState<string>("ALL");
  const [page, setPage] = useState(0);
  const [detailId, setDetailId] = useState<number | null>(null);

  // 좌측 통계 (지점별 카운트)
  const countQuery = useQuery({
    queryKey: ["as", "count-by-center", appliedKeyword],
    queryFn: () => asApi.countByCenter(appliedKeyword || undefined),
  });

  const overallCount = countQuery.data?.find((r) => r.centerId === null);
  const centerOptions = useMemo(
    () => countQuery.data?.filter((r) => r.centerId !== null) ?? [],
    [countQuery.data],
  );

  // 목록
  const listQuery = useQuery({
    queryKey: ["as", "list", { keyword: appliedKeyword, centerId, statusCd, typeCd, page }],
    queryFn: () =>
      asApi.list({
        searchKeyword: appliedKeyword || undefined,
        centerId: centerId !== "ALL" ? Number(centerId) : undefined,
        requestStatusCd: statusCd !== "ALL" ? statusCd : undefined,
        requestTypeCd: typeCd !== "ALL" ? typeCd : undefined,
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
    setTypeCd("ALL");
    setPage(0);
  };

  return (
    <>
      <PageHeader title="디바이스 AS 관리" description="AS 접수부터 수리/재발송까지 진행 상태를 관리합니다.">
        <Button variant="outline" disabled>
          <Plus className="h-4 w-4" />
          AS 신규 등록
        </Button>
      </PageHeader>

      <div className="space-y-6 p-8">
        {/* 통계 카드 */}
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <StatCard
            label="총 디바이스 (출고)"
            value={(overallCount?.deviceCount ?? 0).toLocaleString()}
            icon={PackageCheck}
            tone="primary"
            loading={countQuery.isLoading}
          />
          <StatCard
            label="AS 총 횟수"
            value={(overallCount?.asTotalCount ?? 0).toLocaleString()}
            icon={Wrench}
            tone="default"
            loading={countQuery.isLoading}
          />
          <StatCard
            label="AS 접수"
            value={(overallCount?.asReceivedCount ?? 0).toLocaleString()}
            icon={Inbox}
            tone="warning"
            loading={countQuery.isLoading}
            onClick={() => {
              setStatusCd("RECEIVED");
              setPage(0);
            }}
            active={statusCd === "RECEIVED"}
          />
          <StatCard
            label="AS 진행"
            value={(overallCount?.asInProgressCount ?? 0).toLocaleString()}
            icon={Clock4}
            tone="success"
            loading={countQuery.isLoading}
            hint="확인/수거/발송/수리/보류 합산"
          />
        </div>

        {/* 필터 영역 */}
        <Card>
          <CardContent className="flex flex-col gap-3 p-4 lg:flex-row lg:items-center">
            <SearchBar
              value={keyword}
              onChange={setKeyword}
              onSubmit={handleSearch}
              placeholder="디바이스ID · 모델명 · 신청자 · 증상으로 검색"
            />

            <div className="flex flex-wrap gap-2">
              <Select
                value={centerId}
                onValueChange={(v) => {
                  setCenterId(v);
                  setPage(0);
                }}
              >
                <SelectTrigger className="w-[160px]">
                  <SelectValue placeholder="지점" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="ALL">전체 지점</SelectItem>
                  {centerOptions.map((c) => (
                    <SelectItem key={c.centerId!} value={String(c.centerId)}>
                      {c.centerName}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>

              <Select
                value={statusCd}
                onValueChange={(v) => {
                  setStatusCd(v);
                  setPage(0);
                }}
              >
                <SelectTrigger className="w-[160px]">
                  <SelectValue placeholder="상태" />
                </SelectTrigger>
                <SelectContent>
                  {STATUS_FILTERS.map((s) => (
                    <SelectItem key={s.value} value={s.value}>
                      {s.label}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>

              <Select
                value={typeCd}
                onValueChange={(v) => {
                  setTypeCd(v);
                  setPage(0);
                }}
              >
                <SelectTrigger className="w-[140px]">
                  <SelectValue placeholder="유형" />
                </SelectTrigger>
                <SelectContent>
                  {TYPE_FILTERS.map((t) => (
                    <SelectItem key={t.value} value={t.value}>
                      {t.label}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>

              <Button variant="ghost" size="sm" onClick={resetFilters}>
                초기화
              </Button>
            </div>
          </CardContent>
        </Card>

        {/* 그리드 */}
        <Card className="overflow-hidden">
          {listQuery.isLoading ? (
            <div className="space-y-2 p-4">
              {Array.from({ length: 8 }).map((_, i) => (
                <Skeleton key={i} className="h-12 w-full" />
              ))}
            </div>
          ) : listQuery.isError ? (
            <div className="flex items-center justify-center gap-2 p-12 text-sm text-destructive">
              <Loader2 className="h-4 w-4" />
              데이터를 불러오지 못했습니다. 백엔드 서버 연결을 확인해 주세요.
            </div>
          ) : listQuery.data && listQuery.data.content.length === 0 ? (
            <EmptyState description="검색 조건에 맞는 AS 요청이 없습니다." />
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead className="w-[100px]">상태</TableHead>
                    <TableHead>디바이스ID</TableHead>
                    <TableHead>모델명</TableHead>
                    <TableHead>유형</TableHead>
                    <TableHead>접수일</TableHead>
                    <TableHead>접수자</TableHead>
                    <TableHead>확인자</TableHead>
                    <TableHead>담당자</TableHead>
                    <TableHead>완료일</TableHead>
                    <TableHead className="text-right">상세</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {listQuery.data?.content.map((row) => (
                    <AsRow key={row.asId} row={row} onClick={() => setDetailId(row.asId)} />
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

      {/* 상세 Dialog */}
      <AsDetailDialog asId={detailId} onClose={() => setDetailId(null)} />
    </>
  );
}

function AsRow({ row, onClick }: { row: AsRequestListItem; onClick: () => void }) {
  const status = codeMap.asStatus(row.requestStatusCd);
  const type = codeMap.asRequestType(row.requestTypeCd);

  return (
    <TableRow className="cursor-pointer" onClick={onClick}>
      <TableCell>
        {status && <Badge variant={status.variant}>{status.label}</Badge>}
      </TableCell>
      <TableCell className="font-medium">{row.deviceNo}</TableCell>
      <TableCell className="text-muted-foreground">
        {row.modelName}
        {row.modelVersion && <span className="ml-1 text-xs">({row.modelVersion})</span>}
      </TableCell>
      <TableCell>{type}</TableCell>
      <TableCell className="tabular-nums text-sm">{formatDateTime(row.receivedAt)}</TableCell>
      <TableCell>{row.userName}</TableCell>
      <TableCell className="text-muted-foreground">{row.checkManagerNameSnapshot ?? "-"}</TableCell>
      <TableCell className="text-muted-foreground">{row.repairManagerNameSnapshot ?? "-"}</TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {formatDateTime(row.completedAt)}
      </TableCell>
      <TableCell className="text-right">
        <Button variant="ghost" size="icon" className="h-8 w-8">
          <FileText className="h-4 w-4" />
        </Button>
      </TableCell>
    </TableRow>
  );
}

function AsDetailDialog({ asId, onClose }: { asId: number | null; onClose: () => void }) {
  const query = useQuery({
    queryKey: ["as", "detail", asId],
    queryFn: () => asApi.detail(asId!),
    enabled: asId !== null,
  });

  const data = query.data;
  const status = codeMap.asStatus(data?.requestStatusCd);

  return (
    <Dialog open={asId !== null} onOpenChange={(open) => !open && onClose()}>
      <DialogContent className="max-w-2xl">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            AS 상세
            {status && <Badge variant={status.variant}>{status.label}</Badge>}
          </DialogTitle>
          <DialogDescription>
            {data ? `AS ID: ${data.asId} · 디바이스 ${data.deviceNo}` : ""}
          </DialogDescription>
        </DialogHeader>

        {query.isLoading ? (
          <div className="space-y-2">
            <Skeleton className="h-5 w-full" />
            <Skeleton className="h-5 w-3/4" />
            <Skeleton className="h-5 w-1/2" />
          </div>
        ) : data ? (
          <div className="grid grid-cols-2 gap-x-6 gap-y-3 text-sm">
            <DetailField label="모델" value={`${data.modelName} (${data.modelVersion})`} />
            <DetailField label="지점" value={data.centerName} />
            <DetailField label="유형" value={codeMap.asRequestType(data.requestTypeCd)} />
            <DetailField label="신청자(접수자)" value={data.userName} />
            <DetailField label="접수일" value={formatDateTime(data.receivedAt)} />
            <DetailField label="지점발송일" value={formatDateTime(data.sentToCenterAt)} />
            <DetailField label="확인자" value={data.checkManagerNameSnapshot ?? "-"} />
            <DetailField label="확인일" value={formatDateTime(data.checkedAt)} />
            <DetailField label="수거일" value={formatDateTime(data.pickedUpAt)} />
            <DetailField label="담당자" value={data.repairManagerNameSnapshot ?? "-"} />
            <DetailField label="완료일" value={formatDateTime(data.completedAt)} />
            <DetailField label="재발송일" value={formatDateTime(data.reshippedAt)} />
            <div className="col-span-2 mt-2 space-y-1">
              <div className="text-xs font-medium text-muted-foreground">증상</div>
              <div className="rounded-md border bg-muted/30 p-3 text-sm">
                {data.symptom ?? "기재되지 않음"}
              </div>
            </div>
          </div>
        ) : null}
      </DialogContent>
    </Dialog>
  );
}

function DetailField({ label, value }: { label: string; value: React.ReactNode }) {
  return (
    <div className="flex flex-col gap-0.5">
      <div className="text-xs font-medium text-muted-foreground">{label}</div>
      <div className="text-sm">{value}</div>
    </div>
  );
}
