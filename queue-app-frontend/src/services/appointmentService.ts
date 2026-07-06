import api from './api';
import type { AppointmentDto, AppointmentRequest, ServiceDto } from '../types';

export const appointmentService = {
  async getServices(): Promise<ServiceDto[]> {
    const response = await api.get<ServiceDto[]>('/services');
    return response.data;
  },

  async bookAppointment(data: AppointmentRequest): Promise<AppointmentDto> {
    const response = await api.post<AppointmentDto>('/appointments/booking', data);
    return response.data;
  },

  async getAppointment(queueNumber: string): Promise<AppointmentDto> {
    const response = await api.get<AppointmentDto>(`/appointments/${encodeURIComponent(queueNumber)}`);
    return response.data;
  },
};
