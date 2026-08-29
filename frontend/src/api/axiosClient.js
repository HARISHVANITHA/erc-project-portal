import axios from 'axios';

const axiosClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
});

axiosClient.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// A 401 means the access token is missing/expired/invalid - the backend has
// already rejected the request (spec section 27: enforcement lives there,
// this is just UX). Clear the stale session and send the user back to login
// rather than leaving them looking at a broken authenticated page.
// A 403 means the token is valid but the role isn't permitted for this
// action - that's a real authorization outcome, not a session problem, so
// it's left for the calling component to handle/display, not treated as a
// logout trigger.
axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      sessionStorage.removeItem('accessToken');
      sessionStorage.removeItem('refreshToken');
      sessionStorage.removeItem('employeeCode');
      sessionStorage.removeItem('fullName');
      sessionStorage.removeItem('role');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default axiosClient;
