import { useEffect } from "react";
import { Link, Route, Routes, useLocation } from "react-router-dom";
import Home from "./pages/Home";
import { Knowledge, Resources } from "./pages/Directories";
import Forum from "./pages/Forum";
import { Login, Register, ForgotPassword, ResetPassword } from "./pages/Auth";
import { CreateEvent, Emergency, Membuddy } from "./pages/CompactPages";
import { Fundraising, FundraisingApprovals, RequestFund } from "./pages/Fundraising";
import Dashboard from "./pages/Dashboard";
import { MembuddyRequests, Notifications } from "./pages/Membuddy";
import { Impressum, Privacy, Terms } from "./pages/Legal";
import { config } from "./config/env";
import { Footer } from "./layouts/Layouts";
import { MemberLayout } from "./layouts/MemberLayout";

export default function App() {
  const { pathname } = useLocation();
  useEffect(() => {
    window.scrollTo(0, 0);
  }, [pathname]);
  return (
    <div className="flex min-h-screen flex-col">
      <MemberLayout>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/knowledge" element={<Knowledge />} />
          <Route path="/resources" element={<Resources />} />
          <Route path="/forum" element={<Forum />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/forgot-password" element={<ForgotPassword />} />
          <Route path="/reset-password" element={<ResetPassword />} />
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/events/create" element={<CreateEvent />} />
          <Route path="/emergency" element={<Emergency />} />
          <Route path="/membuddy" element={<Membuddy />} />
          <Route
            path="/membuddy/requests"
            element={config.mode === "api" ? <MembuddyRequests /> : <Membuddy />}
          />
          <Route path="/notifications" element={<Notifications />} />
          <Route path="/fundraising" element={<Fundraising />} />
          <Route path="/fundraising/request" element={<RequestFund />} />
          <Route path="/fundraising/approvals" element={<FundraisingApprovals />} />
          <Route path="/impressum" element={<Impressum />} />
          <Route path="/privacy" element={<Privacy />} />
          <Route path="/terms" element={<Terms />} />
          <Route
            path="*"
            element={
              <main className="p-12">
                <h1 className="text-3xl">Page not found</h1>
                <Link className="small-link" to="/">
                  Back to home
                </Link>
              </main>
            }
          />
        </Routes>
      </MemberLayout>
      <Footer />
    </div>
  );
}
