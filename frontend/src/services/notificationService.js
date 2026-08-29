import axiosClient from '../api/axiosClient.js';

export async function getNotifications(unreadOnly = false) {
  const { data } = await axiosClient.get('/notifications', { params: { unread: unreadOnly } });
  return data;
}

export async function markRead(id) {
  const { data } = await axiosClient.put(`/notifications/${id}/read`);
  return data;
}
