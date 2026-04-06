import axios from 'axios';

const BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: BASE_URL,
});

api.interceptors.request.use((config) => {
  const authHeader = localStorage.getItem('basicAuth');
  if (authHeader) {
    config.headers.Authorization = authHeader;
  }
  return config;
});

export const registerUser = (payload) => api.post('/auth/register', payload);

export const loginUser = (payload) => api.post('/auth/login', payload);

export const getNotes = () => api.get('/notes');

export const createNote = (note) => api.post('/notes', note);

export const updateNote = (id, note) => api.put(`/notes/${id}`, note);

export const deleteNote = (id) => api.delete(`/notes/${id}`);

export const getFolders = () => api.get('/folders');

export const createFolder = (folder) => api.post('/folders', folder);

export const deleteFolder = (id) => api.delete(`/folders/${id}`);
