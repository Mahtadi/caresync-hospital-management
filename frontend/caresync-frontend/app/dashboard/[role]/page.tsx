"use client";

import Link from "next/link";
import { useCallback, useEffect, useState } from "react";
import { useParams, useRouter } from "next/navigation";
import { Activity, CalendarDays, ClipboardList, LogOut, ShieldCheck, Stethoscope, Users, RefreshCw, Database } from "lucide-react";
import { Logo } from "@/components/logo";
import { useAuth } from "@/components/auth-provider";
import { ApiError, dashboardApi } from "@/lib/api";
import type { Appointment, AdminDashboardStats, DoctorDashboardStats, PatientDashboardStats, Role } from "@/lib/api";

const roleLabels: Record<Role, string> = {
  PATIENT: "Patient",
  DOCTOR: "Doctor",
  ADMIN: "Administrator",
};

type DashboardStats = AdminDashboardStats | DoctorDashboardStats | PatientDashboardStats;
type StatCard = { label: string; value: number; icon: typeof Users };

function statsForRole(role: Role, stats: DashboardStats): StatCard[] {
  if (role === "ADMIN") {
    const value = stats as AdminDashboardStats;
    return [
      { label: "Total patients", value: value.totalPatients, icon: Users },
      { label: "Total doctors", value: value.totalDoctors, icon: Stethoscope },
      { label: "Appointments", value: value.totalAppointments, icon: CalendarDays },
      { label: "Departments", value: value.totalDepartments, icon: ClipboardList },
      { label: "Pending appointments", value: value.pendingAppointments, icon: Activity },
      { label: "Completed appointments", value: value.completedAppointments, icon: ShieldCheck },
    ];
  }
  if (role === "DOCTOR") {
    const value = stats as DoctorDashboardStats;
    return [
      { label: "Today's appointments", value: value.todayAppointments, icon: CalendarDays },
      { label: "Assigned patients", value: value.totalAssignedPatients, icon: Users },
      { label: "Pending requests", value: value.pendingAppointmentRequests, icon: Activity },
    ];
  }
  const value = stats as PatientDashboardStats;
  return [
    { label: "Total appointments", value: value.totalAppointments, icon: CalendarDays },
    { label: "Upcoming appointments", value: value.upcomingAppointments, icon: Activity },
    { label: "Prescriptions", value: value.prescriptionCount, icon: ClipboardList },
    { label: "Medical records", value: value.medicalRecordCount, icon: ShieldCheck },
  ];
}

function formatDate(value: string): string {
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString(undefined, {
    dateStyle: "medium",
    timeStyle: "short",
  });
}

function statusClass(status: Appointment["status"]): string {
  switch (status) {
    case "CONFIRMED": return "bg-blue-50 text-blue-700";
    case "COMPLETED": return "bg-emerald-50 text-emerald-700";
    case "CANCELLED":
    case "REJECTED": return "bg-red-50 text-red-700";
    default: return "bg-amber-50 text-amber-700";
  }
}

export default function DashboardPage() {
  const { role } = useParams<{ role: string }>();
  const router = useRouter();
  const { user, loading, logout } = useAuth();
  const expected: Role = role === "admin" ? "ADMIN" : role === "doctor" ? "DOCTOR" : "PATIENT";
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [dataLoading, setDataLoading] = useState(true);
  const [apiError, setApiError] = useState("");

  useEffect(() => {
    if (!loading && !user) router.replace("/login");
    else if (!loading && user && user.role !== expected) router.replace(`/dashboard/${user.role.toLowerCase()}`);
  }, [loading, user, expected, router]);

  const loadDashboard = useCallback(async () => {
    if (!user || user.role !== expected) return;
    setDataLoading(true);
    setApiError("");
    try {
      const [dashboardStats, appointmentRows] = await Promise.all([
        user.role === "ADMIN" ? dashboardApi.admin()
          : user.role === "DOCTOR" ? dashboardApi.doctor()
          : dashboardApi.patient(),
        dashboardApi.appointments(user.role),
      ]);
      setStats(dashboardStats);
      setAppointments(appointmentRows);
    } catch (error) {
      setStats(null);
      setAppointments([]);
      setApiError(error instanceof ApiError ? error.message : "Could not load dashboard data from the server.");
    } finally {
      setDataLoading(false);
    }
  }, [user, expected]);

  useEffect(() => {
    if (!loading && user && user.role === expected) void loadDashboard();
  }, [loading, user, expected, loadDashboard]);

  if (loading || !user || user.role !== expected) {
    return <div className="grid min-h-screen place-items-center text-sm font-semibold text-slate-500">Checking your secure session...</div>;
  }

  const roleName = roleLabels[user.role];
  const cards = stats ? statsForRole(user.role, stats) : [];
  const sortedAppointments = [...appointments].sort((a, b) =>
    new Date(b.appointmentTime).getTime() - new Date(a.appointmentTime).getTime()
  ).slice(0, 6);

  async function handleLogout() {
    await logout();
    router.replace("/login");
  }

  return (
    <main className="min-h-screen bg-care-bg">
      <header className="border-b border-blue-100 bg-white">
        <div className="container-shell flex h-20 items-center justify-between">
          <Link href="/"><Logo /></Link>
          <div className="flex items-center gap-4">
            <div className="hidden text-right sm:block">
              <p className="text-sm font-bold text-care-navy">{user.name}</p>
              <p className="text-xs text-slate-500">{roleName}</p>
            </div>
            <button onClick={handleLogout} className="flex items-center gap-2 rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-bold text-slate-600 hover:border-red-200 hover:text-red-600">
              <LogOut size={16} /> Logout
            </button>
          </div>
        </div>
      </header>

      <div className="container-shell py-10">
        <div className="mb-8 flex flex-wrap items-end justify-between gap-4">
          <div>
            <p className="text-sm font-bold uppercase tracking-[.18em] text-care-blue">{roleName} workspace</p>
            <h1 className="mt-2 text-3xl font-extrabold text-care-navy">Welcome, {user.name.split(" ")[0]}.</h1>
            <p className="mt-2 text-slate-500">Live information from your CareSync hospital database.</p>
          </div>
          <button onClick={() => void loadDashboard()} disabled={dataLoading} className="inline-flex items-center gap-2 rounded-xl border border-blue-200 bg-white px-4 py-2.5 text-sm font-bold text-care-blue hover:bg-blue-50 disabled:opacity-60">
            <RefreshCw size={16} className={dataLoading ? "animate-spin" : ""} /> Refresh data
          </button>
        </div>

        <section className="mb-8 rounded-2xl bg-care-navy p-6 text-white shadow-soft sm:flex sm:items-center sm:justify-between">
          <div>
            <div className="flex items-center gap-2 text-blue-100"><ShieldCheck size={18} className="text-care-cyan" /> Signed in securely</div>
            <p className="mt-2 text-xl font-extrabold">{roleName}</p>
            <p className="mt-1 break-all text-sm text-blue-100/80">{user.email}</p>
          </div>
          <div className="mt-5 flex items-center gap-2 rounded-xl border border-white/15 bg-white/10 px-4 py-3 text-sm text-blue-50 sm:mt-0">
            <Database size={18} className="text-care-cyan" /> Connected to Spring Boot API
          </div>
        </section>

        {apiError && (
          <div role="alert" className="mb-6 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
            <p className="font-bold">Could not load live dashboard data</p>
            <p className="mt-1">{apiError}</p>
            <p className="mt-2 text-xs">Check that the backend and PostgreSQL database are running, then refresh this page.</p>
          </div>
        )}

        <section>
          <div className="mb-4 flex items-center justify-between">
            <h2 className="text-lg font-extrabold text-care-navy">Overview</h2>
            {dataLoading && <span className="text-xs font-semibold text-slate-400">Loading live data...</span>}
          </div>
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {dataLoading && !stats ? Array.from({ length: user.role === "DOCTOR" ? 3 : 4 }).map((_, index) => (
              <div key={index} className="h-28 animate-pulse rounded-2xl border border-blue-100 bg-white" />
            )) : cards.map(({ label, value, icon: Icon }) => (
              <article key={label} className="rounded-2xl border border-blue-100 bg-white p-5 shadow-[0_8px_30px_rgba(16,43,80,.04)]">
                <div className="flex items-center justify-between">
                  <p className="text-sm font-semibold text-slate-500">{label}</p>
                  <span className="grid h-10 w-10 place-items-center rounded-xl bg-care-pale text-care-blue"><Icon size={20} /></span>
                </div>
                <p className="mt-3 text-3xl font-extrabold tabular-nums text-care-navy">{value}</p>
              </article>
            ))}
            {!dataLoading && !stats && !apiError && (
              <div className="rounded-2xl border border-blue-100 bg-white p-5 text-sm text-slate-500">No dashboard summary is available.</div>
            )}
          </div>
        </section>

        <section className="mt-8 overflow-hidden rounded-2xl border border-blue-100 bg-white shadow-[0_8px_30px_rgba(16,43,80,.04)]">
          <div className="flex items-center justify-between border-b border-slate-100 px-6 py-5">
            <div>
              <h2 className="font-extrabold text-care-navy">Recent appointments</h2>
              <p className="mt-1 text-xs text-slate-500">Appointment records retrieved from the backend</p>
            </div>
            <CalendarDays className="text-care-blue" size={20} />
          </div>
          {dataLoading ? (
            <div className="p-6 text-sm text-slate-500">Loading appointments...</div>
          ) : sortedAppointments.length === 0 ? (
            <div className="p-6 text-sm text-slate-500">There are no appointment records to show yet.</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full min-w-[650px] text-left text-sm">
                <thead className="bg-slate-50 text-xs uppercase tracking-wide text-slate-500">
                  <tr>
                    <th className="px-6 py-3 font-bold">{user.role === "PATIENT" ? "Doctor" : "Patient"}</th>
                    <th className="px-6 py-3 font-bold">Specialization</th>
                    <th className="px-6 py-3 font-bold">Date & time</th>
                    <th className="px-6 py-3 font-bold">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {sortedAppointments.map((appointment) => (
                    <tr key={appointment.id}>
                      <td className="px-6 py-4 font-semibold text-care-navy">{user.role === "PATIENT" ? appointment.doctorName : appointment.patientName}</td>
                      <td className="px-6 py-4 text-slate-500">{appointment.specialization}</td>
                      <td className="px-6 py-4 text-slate-500">{formatDate(appointment.appointmentTime)}</td>
                      <td className="px-6 py-4"><span className={`rounded-full px-3 py-1 text-xs font-bold ${statusClass(appointment.status)}`}>{appointment.status}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <p className="mt-6 flex items-center gap-2 text-xs text-slate-400"><Activity size={14} /> Dashboard figures are read from your authorized API endpoints; no sample statistics are hard-coded.</p>
      </div>
    </main>
  );
}
