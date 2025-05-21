import React, { useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';

export default function AuthPage() {
  const [isLogin, setIsLogin] = useState(true);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [nume, setNume] = useState('');
  const [prenume, setPrenume] = useState('');
  const [error, setError] = useState(null);
  const navigate = useNavigate();


  const handleLogin = async e => {
    e.preventDefault();
    setError(null);
    try {
      const response = await axios.post('/auth/login', { username, password });
      const token = response.data.token;
      localStorage.setItem('token', token);
      localStorage.setItem('angajat', JSON.stringify(response.data.angajat));
      console.log(token);
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
      if(username === "admin")
        navigate('/admindashboard')
      else
        navigate('/dashboard');
    } catch (err) {
      if (err.response?.status === 401) {
        setError('Utilizator sau parolă incorecte.');
      } else {
        setError('Eroare de rețea sau server.');
      }
    }
  };

  const handleSignup = async e => {
    e.preventDefault();
    setError(null);
    try {
      // adaptează endpoint-ul și payload-ul după API-ul tău
      await axios.post('/auth/register', { username, password, nume, prenume});
      // după signup, dai redirect la login sau direct la dashboard
      setIsLogin(true);
      setUsername('');
      setPassword('');
      setNume('');
      setPrenume('');
      setError('Înregistrare cu succes! Te poți autentifica acum.');
    } catch (err) {
      if (err.response?.status === 400) {
        setError('Date invalide sau utilizator deja existent.');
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
            <h2 className="text-2xl font-bold text-center text-gray-800 mb-6">
              {isLogin ? 'Autentificare' : 'Înregistrare'}
            </h2>

            {error && (
              <div className={`px-4 py-3 rounded mb-4 ${error.startsWith('Înregistrare') ? 'bg-green-100 border-green-400 text-green-700' : 'bg-red-100 border-red-400 text-red-700'}`}>
                {error}
              </div>
            )}

            <form onSubmit={isLogin ? handleLogin : handleSignup}>
              <div className="mb-4">
                <label htmlFor="username" className="block text-gray-700 text-sm font-bold mb-2">
                  Username
                </label>
                <input
                  id="username"
                  type="text"
                  value={username}
                  onChange={e => setUsername(e.target.value)}
                  className="shadow appearance-none border rounded w-full py-2 px-3 leading-tight focus:outline-none focus:shadow-outline"
                  placeholder="Username"
                  required
                />
              </div>

              <div className="mb-4">
                <label htmlFor="password" className="block text-gray-700 text-sm font-bold mb-2">
                  Password
                </label>
                <input
                  id="password"
                  type="password"
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  className="shadow appearance-none border rounded w-full py-2 px-3 leading-tight focus:outline-none focus:shadow-outline"
                  placeholder="********"
                  required
                />
              </div>

              { !isLogin && (
                <>
                  <div className="mb-4">
                    <label htmlFor="nume" className="block text-gray-700 text-sm font-bold mb-2">
                      Nume
                    </label>
                    <input
                      id="nume"
                      type="text"
                      value={nume}
                      onChange={e => setNume(e.target.value)}
                      className="shadow appearance-none border rounded w-full py-2 px-3 leading-tight focus:outline-none focus:shadow-outline"
                      placeholder="Nume"
                      required
                    />
                  </div>

                  <div className="mb-6">
                    <label htmlFor="prenume" className="block text-gray-700 text-sm font-bold mb-2">
                      Prenume
                    </label>
                    <input
                      id="prenume"
                      type="text"
                      value={prenume}
                      onChange={e => setPrenume(e.target.value)}
                      className="shadow appearance-none border rounded w-full py-2 px-3 leading-tight focus:outline-none focus:shadow-outline"
                      placeholder="Prenume"
                      required
                    />
                  </div>
                </>
              )}

              <div className="flex items-center justify-center mb-4">
                <button
                  type="submit"
                  className="bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded focus:outline-none focus:shadow-outline w-full"
                >
                  {isLogin ? 'Log In' : 'Sign Up'}
                </button>
              </div>
            </form>

            <div className="text-center">
              <button
                onClick={() => {
                  setIsLogin(prev => !prev);
                  setError(null);
                }}
                className="text-sm text-blue-500 hover:underline"
              >
                {isLogin ? 'Nu ai cont? Înregistrează‑te' : 'Ai deja cont? Autentifică‑te'}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
