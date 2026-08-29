import axiosClient from '../api/axiosClient.js';

export async function getFollowing() {
  const { data } = await axiosClient.get('/projects/following');
  return data;
}

export async function getForConfirmation() {
  const { data } = await axiosClient.get('/projects/for-confirmation');
  return data;
}

export async function getCurrent() {
  const { data } = await axiosClient.get('/projects/current');
  return data;
}

export async function getProjectDetail(id) {
  const { data } = await axiosClient.get(`/projects/${id}`);
  return data;
}

export async function getFollowUps(id) {
  const { data } = await axiosClient.get(`/projects/${id}/follow-ups`);
  return data;
}

export async function getStatusHistory(id) {
  const { data } = await axiosClient.get(`/projects/${id}/status-history`);
  return data;
}

export async function addFollowUp(id, followUpDate, reason) {
  const { data } = await axiosClient.put(`/projects/${id}/follow-up`, { followUpDate, reason });
  return data;
}

export async function changeStatus(id, status) {
  const { data } = await axiosClient.put(`/projects/${id}/status`, { status });
  return data;
}

export async function activateProject(id) {
  const { data } = await axiosClient.put(`/projects/${id}/activate`);
  return data;
}
