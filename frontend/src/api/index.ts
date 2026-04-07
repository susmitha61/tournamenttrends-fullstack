import axios from 'axios';
import type {
  LoginRequest, RegisterRequest, UpdateProfileRequest,
  AddRecommendationRequest, UpdateRecommendationRequest
} from '../types';

const BASE = process.env.REACT_APP_API_BASE_URL || 'http://localhost:8087';

const publicApi = axios.create({ baseURL: BASE });

const api = axios.create({ baseURL: BASE });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('tt_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const authApi = {
  login: (data: LoginRequest) =>
    publicApi.post('/api/auth/login', data),

  logout: (username: string) =>
    api.post(`/api/auth/logout/${username}`),
};

export const userApi = {
  register: (data: RegisterRequest) =>
    publicApi.post('/api/users/adduser', data),

  viewProfile: (username: string) =>
    api.get(`/api/users/viewProfile/${username}`),

  updateProfile: (username: string, data: UpdateProfileRequest) =>
    api.put(`/api/users/updateProfile/${username}`, data),

  deleteProfile: (username: string) =>
    api.delete(`/api/users/deleteProfile/${username}`),

  getAll: () =>
    api.get('/api/users/getAll'),
};

export const performanceApi = {
  sync: () =>
    api.post('/api/performance/sync'),

  getPlayerById: (playerId: string) =>
    api.get(`/api/performance/getPlayerById/${playerId}`),

  getPlayerByUuid: (playerUuid: string) =>
    api.get(`/api/performance/getPlayerByUuid/${playerUuid}`),

  getPlayerByName: (name: string) =>
    api.get('/api/performance/getPlayerByName', { params: { name } }),

  getPlayers: () =>
    api.get('/api/performance/getPlayers'),

  filter: (property: string, value: string) =>
    api.get('/api/performance/player/filter', { params: { property, value } }),

  search: (query: string) =>
    api.get('/api/performance/search', { params: { query } }),
};

export const recommendApi = {
  add: (data: AddRecommendationRequest, username: string, userId: string) =>
    api.post('/api/recommend/add', data, {
      headers: { 'X-User-Name': username, 'X-User-Id': userId },
    }),

  update: (id: string, data: UpdateRecommendationRequest, username: string, userId: string) =>
    api.put(`/api/recommend/update/${id}`, data, {
      headers: { 'X-User-Name': username, 'X-User-Id': userId },
    }),

  getAll: () =>
    api.get('/api/recommend/all'),

  getByUserId: (userId: string) =>
    api.get(`/api/recommend/user/${userId}`),

  getByPlayerId: (playerId: string) =>
    api.get(`/api/recommend/player/${playerId}`),

  getById: (id: string) =>
    api.get(`/api/recommend/recommendedid/${id}`),

  delete: (id: string) =>
    api.delete(`/api/recommend/delete/${id}`),
};