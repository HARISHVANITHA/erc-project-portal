import axiosClient from '../api/axiosClient.js';

export async function getJobDescriptions() {
  const { data } = await axiosClient.get('/job-descriptions');
  return data;
}

export async function createQuotation(fields, file) {
  const formData = new FormData();
  Object.entries(fields).forEach(([key, value]) => formData.append(key, value));
  formData.append('file', file);

  const { data } = await axiosClient.post('/quotations', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
  return data;
}
