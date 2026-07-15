import { useMemo, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  HeartPulse,
  Activity,
  AlertTriangle,
  Footprints,
  MapPin,
  RefreshCw,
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

import { biometricApi } from "@/lib/api/biometric";
import { formatDateTime, formatNumber } from "@/lib/format";
import type { BiometricDashboardItem } from "@/types/api";

export default function BiometricPage() {
  const [keyword, setKeyword] = useState("");
  const [appliedKeyword, setAppliedKeyword] = useState("");
  const [modelId, setModelId] = useState<string>("ALL");
  const [wearingYn, setWearingYn] = useState<string>("ALL");
  const [page, setPage] = useState(0);

  const modelQuery = useQuery({
    queryKey: ["biometric", "count-by-model", appliedKeyword],
    queryFn: () => biometricApi.countByModel(appliedKeyword || undefined),
  });

  const totalDevices = useMemo(
    () => modelQuery.data?.reduce((sum, m) => sum + (m.totalCount ?? 0), 0) ?? 0,
    [modelQuery.data],
  );
  const usingDevices = useMemo(
    () => modelQuery.data?.reduce((sum, m) => sum + (m.usingCount ?? 0), 0) ?? 0,
    [modelQuery.data],
  );

  const listQuery = useQuery({
    queryKey: ["biometric", "dashboard", { keyword: appliedKeyword, modelId, wearingYn, page }],
    queryFn: () =>
      biometricApi.dashboardList({
        searchKeyword: appliedKeyword || undefined,
        modelId: modelId !== "ALL" ? Number(modelId) : undefined,
        wearingYn: wearingYn !== "ALL" ? wearingYn : undefined,
        page,
        size: 20,
      }),
  });

  const emergencyCount = useMemo(
    () => listQuery.data?.content.filter((r) => r.emergencyTypeCd).length ?? 0,
    [listQuery.data],
  );

  const handleSearch = () => {
    setAppliedKeyword(keyword.trim());
    setPage(0);
  };
  const resetFilters = () => {
    setKeyword("");
    setAppliedKeyword("");
    setModelId("ALL");
    setWearingYn("ALL");
    setPage(0);
  };

  return (
    <>
      <PageHeader
        title="생체 모니터링"
        description="디바이스로부터 수신된 생체 데이터와 응급 상태를 실시간으로 확인합니다."
      />

      <div className="space-y-6 p-8">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <StatCard
            label="총 디바이스"
            value={formatNumber(totalDevices)}
            icon={HeartPulse}
            tone="primary"
            loading={modelQuery.isLoading}
          />
          <StatCard
            label="사용중"
            value={formatNumber(usingDevices)}
            icon={Activity}
            tone="success"
            loading={modelQuery.isLoading}
            hint={
              totalDevices > 0
                ? `${Math.round((usingDevices / totalDevices) * 100)}% 가동`
                : undefined
            }
          />
          <StatCard
            label="응급 발생 (현 페이지)"
            value={formatNumber(emergencyCount)}
            icon={AlertTriangle}
            tone={emergencyCount > 0 ? "destructive" : "default"}
            loading={listQuery.isLoading}
            hint="응급 코드 존재 행 합산"
          />
          <StatCard
            label="등록 모델 수"
            value={formatNumber(modelQuery.data?.length ?? 0)}
            icon={Footprints}
            tone="default"
            loading={modelQuery.isLoading}
          />
        </div>

        <Card>
          <CardContent className="flex flex-col gap-3 p-4 lg:flex-row lg:items-center">
            <SearchBar
              value={keyword}
              onChange={setKeyword}
              onSubmit={handleSearch}
              placeholder="디바이스ID · 사용자명 · 모델명 · 지점명으로 검색"
            />
            <div className="flex flex-wrap gap-2">
              <Select value={modelId} onValueChange={(v) => { setModelId(v); setPage(0); }}>
                <SelectTrigger className="w-[180px]"><SelectValue placeholder="모델" /></SelectTrigger>
                <SelectContent>
                  <SelectItem value="ALL">전체 모델</SelectItem>
                  {modelQuery.data?.map((m) => (
                    <SelectItem key={m.modelId} value={String(m.modelId)}>
                      {m.modelName}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <Select value={wearingYn} onValueChange={(v) => { setWearingYn(v); setPage(0); }}>
                <SelectTrigger className="w-[140px]"><SelectValue placeholder="착용 여부" /></SelectTrigger>
                <SelectContent>
                  <SelectItem value="ALL">착용 무관</SelectItem>
                  <SelectItem value="Y">착용중</SelectItem>
                  <SelectItem value="N">미착용</SelectItem>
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
            <EmptyState description="조건에 맞는 데이터가 없습니다." />
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>지점</TableHead>
                    <TableHead>디바이스ID</TableHead>
                    <TableHead>모델</TableHead>
                    <TableHead>사용자</TableHead>
                    <TableHead className="text-right">배터리</TableHead>
                    <TableHead>최근 사용</TableHead>
                    <TableHead className="text-right">일일 사용시간(분)</TableHead>
                    <TableHead className="text-right">평균 호흡수(회/분)</TableHead>
                    <TableHead className="text-right">일일 걸음수</TableHead>
                    <TableHead>응급</TableHead>
                    <TableHead>최근 위치</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {listQuery.data?.content.map((row) => (
                    <BiometricRow key={row.deviceId} row={row} />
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

function BiometricRow({ row }: { row: BiometricDashboardItem }) {
  return (
    <TableRow>
      <TableCell>{row.centerName ?? "-"}</TableCell>
      <TableCell className="font-medium">{row.deviceNo}</TableCell>
      <TableCell className="text-sm text-muted-foreground">
        {row.modelName}
        {row.modelVersion && <span className="ml-1 text-xs">({row.modelVersion})</span>}
      </TableCell>
      <TableCell>{row.userName ?? <span className="text-xs text-muted-foreground">-</span>}</TableCell>
      <TableCell className="text-right tabular-nums">
        {row.batteryLevel !== null ? `${row.batteryLevel}%` : "-"}
      </TableCell>
      <TableCell className="tabular-nums text-sm text-muted-foreground">
        {row.recentUseDate ? (
          <>
            {row.recentUseDate}
            {row.recentUseTime && <span className="ml-1 text-xs">{row.recentUseTime}</span>}
          </>
        ) : (
          formatDateTime(row.lastReceivedAt)
        )}
      </TableCell>
      <TableCell className="text-right tabular-nums text-sm">
        {row.dailyUsageMins !== null ? `${row.dailyUsageMins}분` : "-"}
      </TableCell>
      <TableCell className="text-right tabular-nums text-sm">
        {row.avgRespRate !== null ? Number(row.avgRespRate).toFixed(1) : "-"}
      </TableCell>
      <TableCell className="text-right tabular-nums text-sm">{formatNumber(row.dailySteps)}</TableCell>
      <TableCell>
        {row.emergencyTypeCd ? (
          <div className="flex flex-col gap-0.5">
            <Badge variant="destructive" className="w-fit">
              <AlertTriangle className="h-3 w-3 mr-1" />
              {row.emergencyTypeName ?? row.emergencyTypeCd}
            </Badge>
            {row.emergencyOccurredAt && (
              <span className="text-[10px] text-muted-foreground">
                {formatDateTime(row.emergencyOccurredAt, "MM-dd HH:mm")}
              </span>
            )}
          </div>
        ) : (
          <span className="text-xs text-muted-foreground">없음</span>
        )}
      </TableCell>
      <TableCell className="max-w-[220px]">
        {row.locationAddress ? (
          <div className="flex items-start gap-1 text-xs text-muted-foreground">
            <MapPin className="h-3 w-3 shrink-0 mt-0.5" />
            <span className="line-clamp-2">{row.locationAddress}</span>
          </div>
        ) : (
          <span className="text-xs text-muted-foreground">-</span>
        )}
      </TableCell>
    </TableRow>
  );
}
