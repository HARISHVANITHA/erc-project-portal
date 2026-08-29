import axiosClient from '../api/axiosClient.js';

export async function login(employeeCode, password) {
  const { data } = await axiosClient.post('/auth/login', { employeeCode, password });
  return data;
}

export async function refresh(refreshToken) {
  const { data } = await axiosClient.post('/auth/refresh', { refreshToken });
  return data;
}
