import { useNavigate } from "react-router-dom";
import { LogOut, User } from "lucide-react";
import { Avatar, AvatarFallback } from "@/components/ui/avatar";
import { Button } from "@/components/ui/button";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { ThemeToggle } from "@/components/theme-toggle";
import { useAuthStore } from "@/lib/auth";

const ROLE_LABEL: Record<string, string> = {
  ROLE_ADMIN: "관리자",
  ROLE_MANAGEMENT_MANAGER: "관리업체 담당자",
  ROLE_RENTAL_MANAGER: "임대업체 담당자",
  ROLE_CENTER_MANAGER: "센터 담당자",
  ROLE_VIEWER: "조회 전용",
};

export function Header() {
  const account = useAuthStore((s) => s.account);
  const logout = useAuthStore((s) => s.logout);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login", { replace: true });
  };

  const initial = account?.accountName?.slice(0, 1) ?? "U";

  return (
    <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b bg-background/70 backdrop-blur px-6">
      <div className="flex items-center gap-2 text-sm text-muted-foreground">
        {/* breadcrumb 자리 — 각 페이지에서 PageHeader로 처리 */}
      </div>

      <div className="flex items-center gap-2">
        <ThemeToggle />

        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button variant="ghost" className="gap-2 h-9 pl-2 pr-3">
              <Avatar className="h-7 w-7">
                <AvatarFallback className="bg-primary/10 text-primary text-xs">{initial}</AvatarFallback>
              </Avatar>
              <div className="hidden sm:flex flex-col text-left leading-tight">
                <span className="text-sm font-medium">{account?.accountName ?? "익명"}</span>
                <span className="text-[11px] text-muted-foreground">
                  {ROLE_LABEL[account?.roleCd ?? ""] ?? "권한 없음"}
                </span>
              </div>
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end" className="w-56">
            <DropdownMenuLabel className="flex flex-col gap-0.5">
              <span>{account?.accountName ?? "익명"}</span>
              <span className="text-xs font-normal text-muted-foreground">
                {account?.loginId} · {ROLE_LABEL[account?.roleCd ?? ""]}
              </span>
            </DropdownMenuLabel>
            <DropdownMenuSeparator />
            <DropdownMenuItem disabled>
              <User className="h-4 w-4" />
              내 계정
            </DropdownMenuItem>
            <DropdownMenuItem onClick={handleLogout}>
              <LogOut className="h-4 w-4" />
              로그아웃
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </div>
    </header>
  );
}
