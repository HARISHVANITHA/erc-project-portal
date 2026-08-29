import axiosClient from '../api/axiosClient.js';

export async function getVisibleProjects() {
  const { data } = await axiosClient.get('/technical/projects');
  return data;
}

export async function getTestTypes() {
  const { data } = await axiosClient.get('/test-types');
  return data;
}

export async function getSamplesForProject(projectId) {
  const { data } = await axiosClient.get(`/projects/${projectId}/samples`);
  return data;
}

export async function getVisibleSamples() {
  const { data } = await axiosClient.get('/technical/samples');
  return data;
}

export async function createSample(projectId, fields) {
  const { data } = await axiosClient.post(`/projects/${projectId}/samples`, fields);
  return data;
}

export async function updateSample(sampleId, fields) {
  const { data } = await axiosClient.put(`/samples/${sampleId}`, fields);
  return data;
}

export async function getTestsForSample(sampleId) {
  const { data } = await axiosClient.get(`/samples/${sampleId}/tests`);
  return data;
}

export async function createTest(sampleId, fields) {
  const { data } = await axiosClient.post(`/samples/${sampleId}/tests`, fields);
  return data;
}

export async function updateTest(testId, fields) {
  const { data } = await axiosClient.put(`/sample-tests/${testId}`, fields);
  return data;
}
