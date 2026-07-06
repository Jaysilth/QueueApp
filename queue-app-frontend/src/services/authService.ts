import api from './api';
import type { AuthRequest, AuthResponse } from '../types';

export const authService = {
  async login(data: AuthRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/login', data);
    return response.data;
  },

  async refresh(refreshToken: string): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/refresh', { refreshToken });
    return response.data;
  },

  logout(): void {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('userRole');
    localStorage.removeItem('username');
  },

  isAuthenticated(): boolean {
    return !!localStorage.getItem('accessToken');
  },

  getRole(): string | null {
    return localStorage.getItem('userRole');
  },

  isStaffOrAdmin(): boolean {
    const role = this.getRole();
    return role === 'ROLE_STAFF' || role === 'ROLE_ADMIN';
  },

  isAdmin(): boolean {
    return this.getRole() === 'ROLE_ADMIN';
  },
};
