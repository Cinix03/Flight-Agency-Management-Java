import React, { useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';

export default function LoginPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  axios.defaults.baseURL = 'http://localhost:8080/api';

  const handleLogin = async e => {
    e.preventDefault();
    setError(null);

    try {
      const { data: angajat } = await axios.post('/auth/login', {
        "username": username,
        "password": password
      });
      
      localStorage.setItem('angajat', JSON.stringify(angajat));
      navigate('/dashboard');
    } catch (err) {
      if (err.response?.status === 401) {
        setError('Utilizator sau parolă incorecte.');
      } else {
        setError('Eroare de rețea sau server.');
      }
    }
  };

  return (
    <div className="flex items-center justify-center min-h-screen bg-gray-100">
      <div className="w-full max-w-md">
        <div className="bg-white rounded-lg shadow-lg overflow-hidden">
          <div className="h-48 flex items-center justify-center bg-blue-500">
            <img
              src="https://img.freepik.com/premium-vector/alphabet-o-with-aero-plane-travel-icon-aviation-logo-sign-flying-symbol-flight-icon_565585-12949.jpg"
              alt="Banner"
              className="h-32 object-contain"
            />
          </div>
          
          <div className="p-8">
            <h2 className="text-2xl font-bold text-center text-gray-800 mb-6">Autentificare</h2>
            
            {error && (
              <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
                {error}
              </div>
            )}
            
            <form onSubmit={handleLogin}>
              <div className="mb-4">
                <label className="block text-gray-700 text-sm font-bold mb-2" htmlFor="username">
                  Username
                </label>
                <input
                  id="username"
                  type="text"
                  value={username}
                  onChange={e => setUsername(e.target.value)}
                  className="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline"
                  placeholder="Username"
                />
              </div>
              
              <div className="mb-6">
                <label className="block text-gray-700 text-sm font-bold mb-2" htmlFor="password">
                  Password
                </label>
                <input
                  id="password"
                  type="password"
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  className="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline"
                  placeholder="******************"
                />
              </div>
              
              <div className="flex items-center justify-center">
                <button
                  type="submit"
                  className="bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded focus:outline-none focus:shadow-outline w-full"
                >
                  Log In
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}