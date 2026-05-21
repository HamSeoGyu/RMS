import { Routes, Route, Navigate } from "react-router-dom";
import { AppLayout } from "@/components/layout/AppLayout";
import { ProtectedRoute } from "@/components/layout/ProtectedRoute";

import LoginPage from "@/pages/LoginPage";
import DevicesPage from "@/pages/DevicesPage";
import RentalsPage from "@/pages/RentalsPage";
import BiometricPage from "@/pages/BiometricPage";
import AsPage from "@/pages/AsPage";
import CentersPage from "@/pages/CentersPage";
import CenterInfoPage from "@/pages/CenterInfoPage";
import DepartmentsPage from "@/pages/DepartmentsPage";
import EmployeesPage from "@/pages/EmployeesPage";

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Navigate to="/devices" replace />} />
        <Route path="/devices" element={<DevicesPage />} />
        <Route path="/rentals" element={<RentalsPage />} />
        <Route path="/biometric" element={<BiometricPage />} />
        <Route path="/as" element={<AsPage />} />
        <Route path="/centers" element={<CentersPage />} />
        <Route path="/center-info" element={<CenterInfoPage />} />
        <Route path="/departments" element={<DepartmentsPage />} />
        <Route path="/employees" element={<EmployeesPage />} />
      </Route>

      <Route path="*" element={<Navigate to="/devices" replace />} />
    </Routes>
  );
}
