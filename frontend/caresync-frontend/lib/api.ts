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
  const responseText = await response.text();
  if (!responseText.trim()) return undefined as T;
  const contentType = response.headers.get("content-type") || "";
  if (!contentType.includes("application/json")) return undefined as T;
  return JSON.parse(responseText) as T;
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

export type RegisterPayload = {
  fullName: string; email: string; password: string; phone?: string;
  dateOfBirth?: string; address?: string; bloodGroup?: string;
};

export const authApi = {
  async register(payload: RegisterPayload): Promise<CurrentUser> {
    const response = await api<AuthResponse>("/api/auth/register", {
      method: "POST", body: JSON.stringify(payload),
    });
    saveToken(response.token, true);
    return toCurrentUser(response.user);
  },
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


export type Doctor = {
  id: number; fullName: string; email: string; phone?: string;
  specialization: string; qualification?: string; consultationFee?: number;
  departmentId?: number; departmentName?: string; active: boolean;
};
export type Department = { id: number; name: string; description?: string; active: boolean };
export type Patient = {
  id: number; fullName: string; email: string; phone?: string; dateOfBirth?: string;
  address?: string; bloodGroup?: string; active: boolean; createdAt?: string;
};
export type MedicalRecord = {
  id: number; patientId: number; patientName: string; doctorId: number; doctorName: string;
  title: string; recordType: string; description: string; recordDate: string;
};
export type Prescription = {
  id: number; appointmentId: number; patientId: number; patientName: string;
  doctorId: number; doctorName: string; medication: string; dosage: string;
  instructions?: string; issuedAt: string;
};

export const doctorApi = {
  list: (search?: string, departmentId?: number) => {
    const params = new URLSearchParams();
    if (search) params.set("search", search);
    if (departmentId) params.set("departmentId", String(departmentId));
    const query = params.toString();
    return api<Doctor[]>(`/api/doctors${query ? `?${query}` : ""}`);
  },
  create: (payload: {fullName:string;email:string;password:string;phone?:string;specialization:string;qualification?:string;consultationFee?:number;departmentId?:number}) =>
    api<Doctor>("/api/doctors", {method:"POST", body:JSON.stringify(payload)}),
  update: (id:number, payload: {fullName:string;phone?:string;specialization:string;qualification?:string;consultationFee?:number;departmentId?:number}) =>
    api<Doctor>(`/api/doctors/${id}`, {method:"PUT", body:JSON.stringify(payload)}),
  deactivate: (id:number) => api<void>(`/api/doctors/${id}`, {method:"DELETE"}),
};
export const departmentApi = {
  list: () => api<Department[]>("/api/departments"),
  create: (payload:{name:string;description?:string}) => api<Department>("/api/departments",{method:"POST",body:JSON.stringify(payload)}),
  update: (id:number,payload:{name:string;description?:string}) => api<Department>(`/api/departments/${id}`,{method:"PUT",body:JSON.stringify(payload)}),
  deactivate: (id:number) => api<void>(`/api/departments/${id}`,{method:"DELETE"}),
};
export const patientApi = {
  list: () => api<Patient[]>("/api/patients"),
};
export const appointmentApi = {
  book: (payload:{doctorId:number;appointmentTime:string;reason:string}) => api<Appointment>("/api/appointments",{method:"POST",body:JSON.stringify(payload)}),
  updateStatus: (id:number,status:Appointment["status"]) => api<Appointment>(`/api/appointments/${id}/status`,{method:"PATCH",body:JSON.stringify({status})}),
  cancel: (id:number) => api<Appointment>(`/api/appointments/${id}/cancel`,{method:"PATCH"}),
};
export const medicalRecordApi = {
  list: () => api<MedicalRecord[]>("/api/medical-records/me"),
  create: (payload:{patientId:number;doctorId?:number;title:string;recordType:string;description:string}) => api<MedicalRecord>("/api/medical-records",{method:"POST",body:JSON.stringify(payload)}),
};
export const prescriptionApi = {
  list: () => api<Prescription[]>("/api/prescriptions/me"),
  create: (payload:{appointmentId:number;medication:string;dosage:string;instructions?:string}) => api<Prescription>("/api/prescriptions",{method:"POST",body:JSON.stringify(payload)}),
};
