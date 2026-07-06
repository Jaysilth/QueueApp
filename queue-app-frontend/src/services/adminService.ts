import api from './api';
import type { OperatingHoursDto, ServiceDto, UserDto } from '../types';

export const adminService = {
  async createUser(data: UserDto): Promise<UserDto> {
    const response = await api.post<UserDto>('/admin/users', data);
    return response.data;
  },

  async getAllUsers(): Promise<UserDto[]> {
    const response = await api.get<UserDto[]>('/admin/users');
    return response.data;
  },

  async getStaffUsers(): Promise<UserDto[]> {
    const response = await api.get<UserDto[]>('/admin/users/staff');
    return response.data;
  },

  async updateUser(id: number, data: UserDto): Promise<UserDto> {
    const response = await api.put<UserDto>(`/admin/users/${id}`, data);
    return response.data;
  },

  async toggleUserActive(id: number): Promise<UserDto> {
    const response = await api.patch<UserDto>(`/admin/users/${id}/toggle-active`);
    return response.data;
  },

  async createService(data: ServiceDto): Promise<ServiceDto> {
    const response = await api.post<ServiceDto>('/admin/services', data);
    return response.data;
  },

  async getAllServices(): Promise<ServiceDto[]> {
    const response = await api.get<ServiceDto[]>('/admin/services');
    return response.data;
  },

  async updateService(id: number, data: ServiceDto): Promise<ServiceDto> {
    const response = await api.put<ServiceDto>(`/admin/services/${id}`, data);
    return response.data;
  },

  async toggleServiceActive(id: number): Promise<ServiceDto> {
    const response = await api.patch<ServiceDto>(`/admin/services/${id}/toggle-active`);
    return response.data;
  },

  async setOperatingHours(data: OperatingHoursDto): Promise<OperatingHoursDto> {
    const response = await api.post<OperatingHoursDto>('/admin/operating-hours', data);
    return response.data;
  },

  async getOperatingHours(): Promise<OperatingHoursDto[]> {
    const response = await api.get<OperatingHoursDto[]>('/admin/operating-hours');
    return response.data;
  },
};
