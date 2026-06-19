import { Construction } from "lucide-react";
import { PageHeader } from "@/components/layout/PageHeader";
import { Card, CardContent } from "@/components/ui/card";

interface PlaceholderPageProps {
  title: string;
  pageNo: number;
  description?: string;
  backendStatus?: "ready" | "partial" | "not-implemented";
}

const STATUS_LABEL: Record<NonNullable<PlaceholderPageProps["backendStatus"]>, { label: string; color: string }> = {
  ready: { label: "백엔드 완료 · 다음 응답에서 화면 구현 예정", color: "text-success" },
  partial: { label: "백엔드 일부 누락 · 일부 기능만 동작", color: "text-warning" },
  "not-implemented": { label: "백엔드 미개발 · 추후 작업 예정", color: "text-muted-foreground" },
};

export default function PlaceholderPage({ title, pageNo, description, backendStatus = "ready" }: PlaceholderPageProps) {
  const status = STATUS_LABEL[backendStatus];
  return (
    <>
      <PageHeader title={title} description={description ?? `PDF 화면설계 ${pageNo}페이지`} />
      <div className="p-8">
        <Card className="border-dashed">
          <CardContent className="flex flex-col items-center justify-center gap-3 py-16">
            <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-muted text-muted-foreground">
              <Construction className="h-6 w-6" />
            </div>
            <div className="text-center">
              <div className="text-base font-medium">{title} 화면 준비 중</div>
              <div className={`mt-1 text-sm ${status.color}`}>{status.label}</div>
            </div>
          </CardContent>
        </Card>
      </div>
    </>
  );
}
