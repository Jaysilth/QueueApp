import api from './api';
import type { AppointmentDto, StaffDashboardDto } from '../types';

export const staffService = {
  async getDashboard(date?: string): Promise<StaffDashboardDto> {
    const params = date ? { date } : {};
    const response = await api.get<StaffDashboardDto>('/staff/dashboard', { params });
    return response.data;
  },

  async getQueue(date?: string): Promise<AppointmentDto[]> {
    const params = date ? { date } : {};
    const response = await api.get<AppointmentDto[]>('/staff/queue', { params });
    return response.data;
  },

  async callNext(appointmentId: number): Promise<AppointmentDto> {
    const response = await api.post<AppointmentDto>(`/staff/queue/call/${appointmentId}`);
    return response.data;
  },

  async completeAppointment(appointmentId: number): Promise<AppointmentDto> {
    const response = await api.post<AppointmentDto>(`/staff/queue/complete/${appointmentId}`);
    return response.data;
  },

  async skipAppointment(appointmentId: number): Promise<AppointmentDto> {
    const response = await api.post<AppointmentDto>(`/staff/queue/skip/${appointmentId}`);
    return response.data;
  },
};
