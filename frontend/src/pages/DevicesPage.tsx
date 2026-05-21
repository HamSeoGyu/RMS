import { useState, useMemo } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  Smartphone,
  PackageX,
  Battery,
  Wrench,
  RefreshCw,
  Plus,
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
import { Skeleton } from "@/components/ui/skeleton";

import { StatCard } from "@/components/StatCard";
import { Pagination } from "@/components/Pagination";
import { SearchBar } from "@/components/SearchBar";
import { EmptyState } from "@/components/EmptyState";

import { deviceApi } from "@/lib/api/device";
import { formatDateTime } from "@/lib/format";
import { codeMap } from "@/lib/status";
import type { DeviceListItem } from "@/types/api";

const DEVICE_STATUS_FILTERS = [
  { value: "ALL", label: "전체 상태" },
  { value: "NORMAL", label: "정상" },
  { value: "CHECK", label: "점검중" },
  { value: "REPAIR", label: "수리중" },
  { value: "BROKEN", label: "고장" },
  { value: "DISPOSAL", label: "폐기" },
];

const AVAILABILITY_FILTERS = [
  { value: "ALL", label: "임대 상태 전체" },
  { value: "AVAILABLE", label: "임대가능" },
  { value: "RENTED", label: "임대중" },
  { value: "RETURN_WAIT", label: "반납대기" },
  { value: "UNAVAILABLE", label: "임대불가" },
];

export default function DevicesPage() {
  const [keyword, setKeyword] = useState("");
  const [appliedKeyword, setAppliedKeyword] = useState("");
  const [centerId, setCenterId] = useState<string>("ALL");
  const [statusCd, setStatusCd] = useState<string>("ALL");
  const [availabilityCd, setAvailabilityCd] = useState<string>("ALL");
  const [page, setPage] = useState(0);

  const countQuery = useQuery({
    queryKey: ["devices", "count", { keyword: appliedKeyword, centerId, statusCd, availabilityCd }],
    queryFn: () =>
      deviceApi.count({
        centerId: centerId !== "ALL" ? Number(centerId) : undefined,
        deviceStatusCd: statusCd !== "ALL" ? statusCd : undefined,
        rentalAvailabilityCd: availabilityCd !== "ALL" ? availabilityCd : undefined,
        searchKeyword: appliedKeyword || undefined,
      }),
  });

  const centersQuery = useQuery({
    queryKey: ["devices", "count-by-center"],
    queryFn: () => deviceApi.countByCenter(),
  });

  const centerOptions = useMemo(
    () => centersQuery.data?.filter((r) => r.centerId !== null) ?? [],
    [centersQuery.data],
  );

  const listQuery = useQuery({
    queryKey: ["devices", "list", { keyword: appliedKeyword, centerId, statusCd, availabilityCd, page }],
    queryFn: () =>
      deviceApi.list({
        centerId: centerId !== "ALL" ? Number(centerId) : undefined,
        deviceStatusCd: statusCd !== "ALL" ? statusCd : undefined,
        rentalAvailabilityCd: availabilityCd !== "ALL" ? availabilityCd : undefined,
        searchKeyword: appliedKeyword || undefined,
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
    setAvailabilityCd("ALL");
    setPage(0);
  };

  const count = countQuery.data;

  return (
    <>
      <PageHeader title="디바이스 현황" description="지점별 디바이스 보유·발송·임대·AS 상태를 한 화면에서 확인합니다.">
        <Button variant="outline" disabled>
          <Plus className="h-4 w-4" />
          디바이스 등록
        </Button>
      </PageHeader>

      <div className="space-y-6 p-8">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <StatCard
            label="전체 디바이스"
            value={(count?.totalCount ?? 0).toLocaleString()}
            icon={Smartphone}
            tone="primary"
            loading={countQuery.isLoading}
          />
          <StatCard
            label="미발송"
            value={(count?.unshippedCount ?? 0).toLocaleString()}
            icon={PackageX}
            tone="warning"
            loading={countQuery.isLoading}
            hint="출고 대기"
          />
          <StatCard
            label="임대중"
            value={(count?.rentedCount ?? 0).toLocaleString()}
            icon={Battery}
            tone="success"
            loading={countQuery.isLoading}
          />
          <StatCard
            label="AS 진행"
            value={((count?.asReceivedCount ?? 0) + (count?.asInProgressCount ?? 0)).toLocaleString()}
            icon={Wrench}
            tone="destructive"
            loading={countQuery.isLoading}
            hint="AS접수 + AS진행 합산"
          />
        </div>

        <Card>
          <CardContent className="flex flex-col gap-3 p-4 lg:flex-row lg:items-center">
            <SearchBar
              value={keyword}
              onChange={setKeyword}
              onSubmit={handleSearch}
              placeholder="디바이스ID · 모델명 · 지점명으로 검색"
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
                <SelectTrigger className="w-[140px]"><SelectValue placeholder="디바이스 상태" /></SelectTrigger>
                <SelectContent>
                  {DEVICE_STATUS_FILTERS.map((s) => (
                    <SelectItem key={s.value} value={s.value}>{s.label}</SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <Select value={availabilityCd} onValueChange={(v) => { setAvailabilityCd(v); setPage(0); }}>
                <SelectTrigger className="w-[160px]"><SelectValue placeholder="임대 상태" /></SelectTrigger>
                <SelectContent>
                  {AVAILABILITY_FILTERS.map((s) => (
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
            <EmptyState description="검색 조건에 맞는 디바이스가 없습니다." />
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead className="w-[80px]">상태</TableHead>
                    <TableHead className="w-[100px]">임대</TableHead>
                    <TableHead>지점</TableHead>
                    <TableHead>디바이스ID</TableHead>
                    <TableHead>모델명</TableHead>
                    <TableHead className="text-center">배터리</TableHead>
                    <TableHead>입고일</TableHead>
                    <TableHead>최근 임대일</TableHead>
                    <TableHead>최근 AS</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {listQuery.data?.content.map((row) => (
                    <DeviceRow key={row.deviceId} row={row} />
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
    </>
  );
}

function DeviceRow({ row }: { row: DeviceListItem }) {
  const status = codeMap.deviceStatus(row.deviceStatusCd);
  const avail = codeMap.rentalAvailability(row.rentalAvailabilityCd);
  return (
    <TableRow>
      <TableCell>{status && <Badge variant={status.variant}>{status.label}</Badge>}</TableCell>
      <TableCell>{avail && <Badge variant={avail.variant}>{avail.label}</Badge>}</TableCell>
      <TableCell>{row.centerName}</TableCell>
      <TableCell className="font-medium">{row.deviceNo}</TableCell>
      <TableCell className="text-muted-foreground">{row.modelName}</TableCell>
      <TableCell className="text-center">
        <BatteryIndicator level={row.batteryLevel} />
      </TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {formatDateTime(row.warehousedAt, "yyyy-MM-dd")}
      </TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {formatDateTime(row.lastRentedAt, "yyyy-MM-dd")}
      </TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {formatDateTime(row.lastAsAt, "yyyy-MM-dd")}
      </TableCell>
    </TableRow>
  );
}

function BatteryIndicator({ level }: { level: number | null }) {
  if (level === null) return <span className="text-xs text-muted-foreground">-</span>;
  const tone =
    level >= 60 ? "text-success" : level >= 30 ? "text-warning" : "text-destructive";
  return (
    <div className="inline-flex items-center gap-1.5 tabular-nums text-sm">
      <Battery className={`h-3.5 w-3.5 ${tone}`} />
      <span className={tone}>{level}%</span>
    </div>
  );
}
