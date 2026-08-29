import axiosClient from '../api/axiosClient.js';

export async function getIncoming() {
  const { data } = await axiosClient.get('/projects/accounts/incoming');
  return data;
}

export async function getPending() {
  const { data } = await axiosClient.get('/projects/accounts/pending-payment');
  return data;
}

export async function getComplete() {
  const { data } = await axiosClient.get('/projects/accounts/complete-payment');
  return data;
}

export async function getPayment(projectId) {
  const { data } = await axiosClient.get(`/projects/${projectId}/payment`);
  return data;
}

export async function setPaymentStatus(projectId, status) {
  const { data } = await axiosClient.put(`/projects/${projectId}/payment-status`, { status });
  return data;
}
