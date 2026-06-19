import { useState } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { LayoutDashboard, Loader2 } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Card, CardContent } from "@/components/ui/card";
import { ThemeToggle } from "@/components/theme-toggle";

import { api, extractErrorMessage, unwrap } from "@/lib/api";
import { useAuthStore } from "@/lib/auth";
import type { ApiResponse, LoginRequest, LoginResponse } from "@/types/api";

const loginSchema = z.object({
  loginId: z.string().min(1, "아이디를 입력해 주세요"),
  password: z.string().min(1, "비밀번호를 입력해 주세요"),
});

type LoginForm = z.infer<typeof loginSchema>;

export default function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const login = useAuthStore((s) => s.login);

  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
    defaultValues: { loginId: "", password: "" },
  });

  const onSubmit = async (values: LoginForm) => {
    setErrorMessage(null);
    setLoading(true);
    try {
      const payload: LoginRequest = values;
      const data = await unwrap<LoginResponse>(api.post<ApiResponse<LoginResponse>>("/auth/login", payload));
      login(data);
      const from = (location.state as { from?: string } | null)?.from ?? "/devices";
      navigate(from, { replace: true });
    } catch (e) {
      setErrorMessage(extractErrorMessage(e, "로그인에 실패했습니다."));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen relative grid place-items-center bg-background overflow-hidden">
      {/* 배경 그라데이션 블롭 */}
      <div className="pointer-events-none absolute inset-0 -z-10">
        <div className="absolute -left-32 -top-32 h-[28rem] w-[28rem] rounded-full bg-primary/20 blur-3xl" />
        <div className="absolute -right-32 -bottom-32 h-[28rem] w-[28rem] rounded-full bg-primary/10 blur-3xl" />
      </div>

      <div className="absolute top-4 right-4">
        <ThemeToggle />
      </div>

      <div className="w-full max-w-md px-4">
        <div className="mb-8 flex flex-col items-center gap-3">
          <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-primary text-primary-foreground shadow-lg shadow-primary/20">
            <LayoutDashboard className="h-6 w-6" />
          </div>
          <div className="text-center">
            <h1 className="text-2xl font-bold tracking-tight">RMS 로그인</h1>
            <p className="mt-1 text-sm text-muted-foreground">임대 관리 시스템에 로그인하세요</p>
          </div>
        </div>

        <Card className="border-border/60 shadow-xl shadow-black/5">
          <CardContent className="p-6">
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
              <div className="space-y-2">
                <Label htmlFor="loginId">아이디</Label>
                <Input
                  id="loginId"
                  autoComplete="username"
                  placeholder="admin01"
                  {...register("loginId")}
                  aria-invalid={!!errors.loginId}
                />
                {errors.loginId && (
                  <p className="text-xs text-destructive">{errors.loginId.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="password">비밀번호</Label>
                <Input
                  id="password"
                  type="password"
                  autoComplete="current-password"
                  placeholder="••••"
                  {...register("password")}
                  aria-invalid={!!errors.password}
                />
                {errors.password && (
                  <p className="text-xs text-destructive">{errors.password.message}</p>
                )}
              </div>

              {errorMessage && (
                <div className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
                  {errorMessage}
                </div>
              )}

              <Button type="submit" className="w-full" disabled={loading}>
                {loading && <Loader2 className="h-4 w-4 animate-spin" />}
                {loading ? "로그인 중..." : "로그인"}
              </Button>
            </form>

            <div className="mt-6 rounded-lg border border-dashed bg-muted/30 p-3 text-xs text-muted-foreground">
              <div className="font-medium text-foreground mb-1">테스트 계정 (비밀번호 1234)</div>
              <div className="grid grid-cols-2 gap-x-3 gap-y-0.5">
                <span>admin01</span><span className="text-muted-foreground/70">관리자</span>
                <span>rental01</span><span className="text-muted-foreground/70">임대업체</span>
                <span>center01</span><span className="text-muted-foreground/70">센터 담당자</span>
                <span>viewer01</span><span className="text-muted-foreground/70">조회 전용</span>
              </div>
            </div>
          </CardContent>
        </Card>

        <p className="mt-6 text-center text-xs text-muted-foreground">
          © 2026 RMS · 임대 관리 시스템
        </p>
      </div>
    </div>
  );
}
