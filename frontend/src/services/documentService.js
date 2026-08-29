import axiosClient from '../api/axiosClient.js';

// A plain <a href="/api/documents/{id}/download"> won't carry the auth
// token, so the download goes through axiosClient (which attaches it) as a
// blob, then opens as an object URL. A 403 here means this employee's
// department can't see this project yet - the backend enforces that per
// spec section 38, this just surfaces the resulting error.
export async function viewDocument(documentId) {
  const response = await axiosClient.get(`/documents/${documentId}/download`, {
    responseType: 'blob',
  });
  const contentType = response.headers['content-type'] || 'application/pdf';
  const url = window.URL.createObjectURL(new Blob([response.data], { type: contentType }));
  window.open(url, '_blank', 'noopener,noreferrer');
}
