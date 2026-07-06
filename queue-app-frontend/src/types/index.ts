export interface ServiceDto {
  id: number;
  name: string;
  description: string;
  durationMinutes: number;
  maxCapacity: number;
  isActive: boolean;
}

export interface AppointmentRequest {
  serviceId: number;
  appointmentDate: string;
  appointmentTime: string;
  customerName: string;
  phoneNumber?: string;
  email?: string;
}

export interface AppointmentDto {
  id: number;
  appointmentDate: string;
  appointmentTime: string;
  serviceId: number;
  serviceName: string;
  customerName: string;
  phoneNumber?: string;
  email?: string;
  queueNumber: string;
  queuePosition: number;
  estimatedWaitTime: string;
  status: string;
  createdAt: string;
  completedAt?: string;
}

export interface UserDto {
  id: number;
  username: string;
  password?: string;
  email: string;
  fullName: string;
  phoneNumber?: string;
  role: string;
  isActive: boolean;
  createdAt?: string;
}

export interface StaffDashboardDto {
  date: string;
  totalAppointments: number;
  waitingCount: number;
  calledCount: number;
  completedCount: number;
  skippedCount: number;
  appointments: AppointmentDto[];
}

export interface AuthRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  username: string;
  role: string;
}

export interface OperatingHoursDto {
  id: number;
  dayOfWeek: string;
  open: boolean;
  openingTime?: string;
  closingTime?: string;
  slotDurationMinutes?: number;
}

export interface QueueUpdate {
  type: string;
  queueNumber: string;
  queuePosition?: number;
  customerName: string;
  action: string;
  message: string;
  remainingTime?: number;
}
