// src/index.js
import React from 'react';
import ReactDOM from 'react-dom/client';
import './index.css';
import App from './App';
import reportWebVitals from './reportWebVitals';
import axios from 'axios';

// 1. baza API-ului
axios.defaults.baseURL = 'http://localhost:8080/api';

// 2. interceptor care adaugă mereu Authorization din localStorage
axios.interceptors.request.use(config => {
  if (config.url?.endsWith('/auth/login') || config.url?.endsWith('/auth/register')) {
    return config;
  }
  const t = localStorage.getItem('token');
  if (t) {
    config.headers.Authorization = `Bearer ${t}`;
  }
  return config;
});

const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
reportWebVitals();
