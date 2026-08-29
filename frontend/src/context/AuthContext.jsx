import { createContext, useContext, useState, useCallback } from 'react';
import * as authService from '../services/authService.js';

const AuthContext = createContext(null);

function readStoredEmployee() {
  const accessToken = sessionStorage.getItem('accessToken');
  const employeeCode = sessionStorage.getItem('employeeCode');
  const fullName = sessionStorage.getItem('fullName');
  const role = sessionStorage.getItem('role');

  if (!accessToken || !employeeCode || !role) return null;
  return { employeeCode, fullName, role };
}

function persistSession(loginResponse) {
  sessionStorage.setItem('accessToken', loginResponse.accessToken);
  sessionStorage.setItem('refreshToken', loginResponse.refreshToken);
  sessionStorage.setItem('employeeCode', loginResponse.employeeCode);
  sessionStorage.setItem('fullName', loginResponse.fullName);
  sessionStorage.setItem('role', loginResponse.role);
}

function clearSession() {
  sessionStorage.removeItem('accessToken');
  sessionStorage.removeItem('refreshToken');
  sessionStorage.removeItem('employeeCode');
  sessionStorage.removeItem('fullName');
  sessionStorage.removeItem('role');
}

export function AuthProvider({ children }) {
  const [employee, setEmployee] = useState(readStoredEmployee);

  // Note: the backend re-validates the role on every request via
  // @PreAuthorize (spec section 27) - this context only drives frontend UX
  // (which nav items/routes to show), never an actual authorization decision.
  const login = useCallback(async (employeeCode, password) => {
    const response = await authService.login(employeeCode, password);
    persistSession(response);
    const nextEmployee = {
      employeeCode: response.employeeCode,
      fullName: response.fullName,
      role: response.role,
    };
    setEmployee(nextEmployee);
    return nextEmployee;
  }, []);

  const logout = useCallback(() => {
    clearSession();
    setEmployee(null);
  }, []);

  return (
    <AuthContext.Provider value={{ employee, login, logout, isAuthenticated: Boolean(employee) }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within an AuthProvider');
  return ctx;
}
