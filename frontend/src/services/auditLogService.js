import axiosClient from '../api/axiosClient.js';

export async function getAuditLog(projectId) {
  const { data } = await axiosClient.get(`/projects/${projectId}/audit-log`);
  return data;
}

// Turns a raw audit row into one readable line. Falls back to a generic
// "action: prev -> new" shape when there's no free-text description.
export function formatAuditEntry(entry) {
  if (entry.description) return entry.description;
  const action = entry.action.replaceAll('_', ' ').toLowerCase();
  if (entry.previousValue && entry.newValue) {
    return `${action}: ${entry.previousValue} → ${entry.newValue}`;
  }
  if (entry.newValue) return `${action}: ${entry.newValue}`;
  return action;
}
