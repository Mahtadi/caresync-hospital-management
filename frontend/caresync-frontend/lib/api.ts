const API_URL = (process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080").replace(/\/+$/, "");

export class ApiError extends Error {
  status: number;
  fieldErrors?: Record<string, string>;

  constructor(message: string, status: number, fieldErrors?: Record<string, string>) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

const TOKEN_KEY = "caresync_access_token";

function readToken(): string | null {
  if (typeof window === "undefined") return null;
  return window.localStorage.getItem(TOKEN_KEY) || window.sessionStorage.getItem(TOKEN_KEY);
}

function saveToken(token: string, rememberMe: boolean): void {
  if (typeof window === "undefined") return;
  window.localStorage.removeItem(TOKEN_KEY);
  window.sessionStorage.removeItem(TOKEN_KEY);
  (rememberMe ? window.localStorage : window.sessionStorage).setItem(TOKEN_KEY, token);
}

function clearToken(): void {
  if (typeof window === "undefined") return;
  window.localStorage.removeItem(TOKEN_KEY);
  window.sessionStorage.removeItem(TOKEN_KEY);
}

export async function api<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  if (!headers.has("Content-Type") && init.body !== undefined) {
    headers.set("Content-Type", "application/json");
  }
  if (!headers.has("Accept")) headers.set("Accept", "application/json");

  const token = readToken();
  if (token && !headers.has("Authorization")) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  let response: Response;
  try {
    response = await fetch(`${API_URL}${path.startsWith("/") ? path : `/${path}`}`, {
      ...init,
      headers,
      cache: "no-store",
    });
  } catch {
    throw new ApiError(
      `Cannot reach the CareSync API at ${API_URL}. Make sure the Spring Boot backend is running and NEXT_PUBLIC_API_URL is correct.`,
      0,
    );
  }

  if (!response.ok) {
    let message = `Request failed (${response.status}).`;
    let fieldErrors: Record<string, string> | undefined;
    try {
      const body = await response.json();
      message = body.message || body.error || message;
      fieldErrors = body.fieldErrors;
    } catch {
      // The backend may return an empty or non-JSON error response.
    }
    if (response.status === 401) clearToken();
    throw new ApiError(message, response.status, fieldErrors);
  }

  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

export type Role = "PATIENT" | "DOCTOR" | "ADMIN";
export type CurrentUser = { id: number | string; name: string; email: string; role: Role; phone?: string };
export type LoginPayload = { email: string; password: string; rememberMe: boolean };

type BackendUser = {
  id: number;
  fullName: string;
  email: string;
  phone?: string;
  role: Role;
};

type AuthResponse = {
  token: string;
  tokenType: "Bearer";
  user: BackendUser;
};

function toCurrentUser(user: BackendUser): CurrentUser {
  return { id: user.id, name: user.fullName, email: user.email, phone: user.phone, role: user.role };
}

export const authApi = {
  async login(payload: LoginPayload): Promise<CurrentUser> {
    // rememberMe controls browser storage only; the Spring Boot login DTO accepts email/password.
    const response = await api<AuthResponse>("/api/auth/login", {
      method: "POST",
      body: JSON.stringify({ email: payload.email, password: payload.password }),
    });
    saveToken(response.token, payload.rememberMe);
    return toCurrentUser(response.user);
  },

  async me(): Promise<CurrentUser> {
    const token = readToken();
    if (!token) throw new ApiError("You are not signed in.", 401);
    const user = await api<BackendUser>("/api/auth/me");
    return toCurrentUser(user);
  },

  async logout(): Promise<void> {
    // The API is stateless JWT authentication and has no server-side logout endpoint.
    clearToken();
  },
};

export type Appointment = {
  id: number;
  patientId: number;
  patientName: string;
  doctorId: number;
  doctorName: string;
  specialization: string;
  appointmentTime: string;
  reason: string;
  status: "PENDING" | "CONFIRMED" | "COMPLETED" | "CANCELLED" | "REJECTED";
  createdAt: string;
};

export type AdminDashboardStats = {
  totalPatients: number;
  totalDoctors: number;
  totalAppointments: number;
  totalDepartments: number;
  pendingAppointments: number;
  completedAppointments: number;
};

export type DoctorDashboardStats = {
  todayAppointments: number;
  totalAssignedPatients: number;
  pendingAppointmentRequests: number;
  recentAppointments: Appointment[];
};

export type PatientDashboardStats = {
  totalAppointments: number;
  upcomingAppointments: number;
  prescriptionCount: number;
  medicalRecordCount: number;
};

export const dashboardApi = {
  admin: () => api<AdminDashboardStats>("/api/admin/dashboard"),
  doctor: () => api<DoctorDashboardStats>("/api/doctors/dashboard"),
  patient: () => api<PatientDashboardStats>("/api/patients/dashboard"),
  appointments: (role: Role) => api<Appointment[]>(role === "ADMIN" ? "/api/appointments" : "/api/appointments/me"),
};
