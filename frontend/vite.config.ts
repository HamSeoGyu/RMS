import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import path from "path";

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "./src"),
    },
  },
  server: {
    port: 5173,
    proxy: {
      "/api": {
        // 기본 8080. 포트 충돌 시 VITE_API_TARGET 로 백엔드 주소 지정 가능
        target: process.env.VITE_API_TARGET ?? "http://localhost:8084",
        changeOrigin: true,
      },
    },
  },
});