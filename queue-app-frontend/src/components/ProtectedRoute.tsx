import { Navigate } from 'react-router-dom';
import { authService } from '../services/authService';
import type { ReactNode } from 'react';

interface Props {
  children: ReactNode;
  roles: string[];
}

export default function ProtectedRoute({ children, roles }: Props) {
  if (!authService.isAuthenticated()) {
    return <Navigate to="/login" replace />;
  }

  const userRole = authService.getRole();
  if (!userRole || !roles.includes(userRole)) {
    return <Navigate to="/" replace />;
  }

  return <>{children}</>;
}
