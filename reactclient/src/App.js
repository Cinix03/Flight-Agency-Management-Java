// src/App.js
import React from 'react';
import {
  BrowserRouter,
  Routes,
  Route,
  useNavigate,
  Navigate
} from 'react-router-dom';
import LoginPage from './LoginPage';
import Dashboard from './Dashboard';
import AdmindashboardPage from './Admindashboard';

// wrapper ca să injectezi useNavigate în LoginPage
function LoginWrapper() {
  const navigate = useNavigate();
  return <LoginPage onSuccess={() => navigate('/dashboard')} />;
}

// componentă simplă de protecție a rutelor
function PrivateRoute({ children }) {
  const token = localStorage.getItem('token');
  return token
    ? children
    : <Navigate to="/" replace />;
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* pagina de login / signup */}
        <Route path="/" element={<LoginWrapper />} />

        {/* dashboard protejat */}
        <Route
          path="/dashboard"
          element={
            <PrivateRoute>
              <Dashboard/>
            </PrivateRoute>
          }
        />

        <Route
          path="/admindashboard"
          element={
            <PrivateRoute>
              <AdmindashboardPage/>
            </PrivateRoute>
          }
        />
      </Routes>
    </BrowserRouter>
  );
}
