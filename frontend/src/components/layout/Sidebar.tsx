import { NavLink } from "react-router-dom";
import {
  LayoutDashboard,
  Smartphone,
  ClipboardList,
  HeartPulse,
  Wrench,
  Building2,
  Building,
  Users2,
  UserSquare2,
} from "lucide-react";
import { cn } from "@/lib/utils";

interface NavItem {
  to: string;
  label: string;
  icon: React.ComponentType<{ className?: string }>;
  page: number;
  badge?: string;
}

const NAV_ITEMS: NavItem[] = [
  { to: "/devices", label: "디바이스 현황", icon: Smartphone, page: 1 },
  { to: "/rentals", label: "임대 현황", icon: ClipboardList, page: 2 },
  { to: "/biometric", label: "생체 모니터링", icon: HeartPulse, page: 3 },
  { to: "/as", label: "AS 관리", icon: Wrench, page: 4 },
  { to: "/centers", label: "지점 관리", icon: Building2, page: 5 },
  { to: "/center-info", label: "센터 정보", icon: Building, page: 6, badge: "예정" },
  { to: "/departments", label: "부서·팀", icon: Users2, page: 7, badge: "예정" },
  { to: "/employees", label: "센터 직원", icon: UserSquare2, page: 8, badge: "예정" },
];

export function Sidebar() {
  return (
    <aside className="hidden lg:flex w-64 shrink-0 flex-col border-r bg-card/40 backdrop-blur">
      <div className="flex h-16 items-center gap-3 border-b px-6">
        <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-primary text-primary-foreground">
          <LayoutDashboard className="h-5 w-5" />
        </div>
        <div className="flex flex-col">
          <span className="text-sm font-semibold leading-tight">RMS</span>
          <span className="text-[11px] text-muted-foreground leading-tight">임대 관리 시스템</span>
        </div>
      </div>

      <nav className="flex-1 overflow-y-auto p-3">
        <div className="px-3 pb-2 pt-1 text-[10px] font-medium uppercase tracking-wider text-muted-foreground">
          Management
        </div>
        <ul className="space-y-0.5">
          {NAV_ITEMS.map((item) => (
            <li key={item.to}>
              <NavLink
                to={item.to}
                className={({ isActive }) =>
                  cn(
                    "group flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition-colors",
                    isActive
                      ? "bg-primary text-primary-foreground shadow-sm"
                      : "text-muted-foreground hover:bg-accent hover:text-accent-foreground",
                  )
                }
              >
                <item.icon className="h-4 w-4" />
                <span className="flex-1">{item.label}</span>
                {item.badge && (
                  <span className="rounded-md bg-muted px-1.5 py-0.5 text-[10px] font-medium text-muted-foreground group-data-[active=true]:bg-primary-foreground/20">
                    {item.badge}
                  </span>
                )}
              </NavLink>
            </li>
          ))}
        </ul>
      </nav>

      <div className="border-t p-4 text-[11px] text-muted-foreground">
        <div>v0.0.1 · 2026-05-21</div>
      </div>
    </aside>
  );
}
