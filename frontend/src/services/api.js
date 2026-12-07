import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
});

// Attach JWT to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Expired / invalid token -> back to login
api.interceptors.response.use(
  (res) => res,
  (err) => {
    const isAuthCall = err.config?.url?.startsWith('/auth/login') || err.config?.url?.startsWith('/auth/register');
    if (err.response?.status === 401 && !isAuthCall) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

/** Extract a readable message from an Axios error. */
export function errorMessage(err) {
  const d = err.response?.data;
  if (d?.fields) return Object.values(d.fields).join(', ');
  return d?.message || err.message || 'Something went wrong';
}

export const authApi = {
  login: (data) => api.post('/auth/login', data).then((r) => r.data),
  register: (data) => api.post('/auth/register', data).then((r) => r.data),
};

export const jobApi = {
  search: (params) => api.get('/jobs', { params }).then((r) => r.data),
  get: (id) => api.get(`/jobs/${id}`).then((r) => r.data),
  mine: () => api.get('/jobs/mine').then((r) => r.data),
  create: (data) => api.post('/jobs', data).then((r) => r.data),
  update: (id, data) => api.put(`/jobs/${id}`, data).then((r) => r.data),
  close: (id) => api.delete(`/jobs/${id}`).then((r) => r.data),
  reopen: (id) => api.patch(`/jobs/${id}/reopen`).then((r) => r.data),
  apply: (id, resumePath) => api.post(`/jobs/${id}/applications`, { resumePath }).then((r) => r.data),
  applicants: (id) => api.get(`/jobs/${id}/applications`).then((r) => r.data),
};

export const applicationApi = {
  mine: () => api.get('/applications/me').then((r) => r.data),
  setStatus: (id, status) => api.patch(`/applications/${id}/status`, { status }).then((r) => r.data),
  schedule: (id, data) => api.post(`/applications/${id}/interviews`, data).then((r) => r.data),
};

export const interviewApi = { mine: () => api.get('/interviews/me').then((r) => r.data) };

export const profileApi = {
  getStudent: () => api.get('/profile/student').then((r) => r.data),
  saveStudent: (d) => api.put('/profile/student', d).then((r) => r.data),
  getRecruiter: () => api.get('/profile/recruiter').then((r) => r.data),
  saveRecruiter: (d) => api.put('/profile/recruiter', d).then((r) => r.data),
};

export const testApi = {
  list: () => api.get('/tests').then((r) => r.data),
  create: (d) => api.post('/tests', d).then((r) => r.data),
  start: (id) => api.post(`/tests/${id}/attempts`).then((r) => r.data),
  submit: (attemptId, answers) => api.post(`/attempts/${attemptId}/submit`, { answers }).then((r) => r.data),
  attempts: () => api.get('/attempts/me').then((r) => r.data),
  questions: (category) => api.get('/questions', { params: { category } }).then((r) => r.data),
  createQuestion: (d) => api.post('/questions', d).then((r) => r.data),
  deleteQuestion: (id) => api.delete(`/questions/${id}`),
};

export const notificationApi = {
  mine: () => api.get('/notifications/me').then((r) => r.data),
  unread: () => api.get('/notifications/me/unread-count').then((r) => r.data.count),
  read: (id) => api.patch(`/notifications/${id}/read`).then((r) => r.data),
  readAll: () => api.patch('/notifications/read-all'),
};

export const adminApi = {
  dashboard: () => api.get('/dashboard/me').then((r) => r.data),
  users: () => api.get('/admin/users').then((r) => r.data),
  setActive: (id, active) => api.patch(`/admin/users/${id}/active`, { active }).then((r) => r.data),
};

export default api;
