import { ChevronLeft, ChevronRight } from "lucide-react";
import { Button } from "@/components/ui/button";

interface PaginationProps {
  page: number; // 0-based
  totalPages: number;
  totalElements: number;
  onPageChange: (page: number) => void;
}

export function Pagination({ page, totalPages, totalElements, onPageChange }: PaginationProps) {
  const start = page * 20 + 1;
  const end = Math.min((page + 1) * 20, totalElements);

  const canPrev = page > 0;
  const canNext = page < totalPages - 1;

  return (
    <div className="flex items-center justify-between gap-4 border-t px-4 py-3">
      <div className="text-xs text-muted-foreground">
        {totalElements > 0 ? (
          <>
            <span className="font-medium text-foreground">{start.toLocaleString()}</span>
            {" - "}
            <span className="font-medium text-foreground">{end.toLocaleString()}</span>
            {" / "}
            <span className="font-medium text-foreground">{totalElements.toLocaleString()}</span>
          </>
        ) : (
          "데이터 없음"
        )}
      </div>

      <div className="flex items-center gap-1">
        <Button
          variant="outline"
          size="sm"
          disabled={!canPrev}
          onClick={() => onPageChange(page - 1)}
        >
          <ChevronLeft className="h-4 w-4" />
          이전
        </Button>
        <div className="px-3 text-xs tabular-nums text-muted-foreground">
          {totalPages > 0 ? `${page + 1} / ${totalPages}` : "0 / 0"}
        </div>
        <Button
          variant="outline"
          size="sm"
          disabled={!canNext}
          onClick={() => onPageChange(page + 1)}
        >
          다음
          <ChevronRight className="h-4 w-4" />
        </Button>
      </div>
    </div>
  );
}
