import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import DatePicker from 'react-datepicker';
import 'react-datepicker/dist/react-datepicker.css';

export default function DashboardPage() {
  const [flights, setFlights] = useState([]);
  const [searchedFlights, setSearchedFlights] = useState([]);
  const [destinationFilter, setDestinationFilter] = useState('');
  const [airportFilter, setAirportFilter] = useState('');
  const [dateFilter, setDateFilter] = useState(null);
  const [numSeats, setNumSeats] = useState(1);
  const navigate = useNavigate();

  // Load all flights
  const loadFlights = async () => {
    try {
      const token = localStorage.getItem('token');
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
      const { data } = await axios.get('/zboruri');
      setFlights(data);
    } catch (err) {
      console.error('Error fetching flights', err);
    }
  };

  useEffect(() => {
    loadFlights();

    const es = new EventSource(`http://localhost:8080/api/tichete/stream?token=${localStorage.getItem('token')}`);
    es.onmessage = e => {
      loadFlights();
    };
    es.onerror = err => {
      console.error('SSE error', err);
      es.close();
    };

    return () => es.close();
  }, []);

  const handleRefresh = () => loadFlights();

  const handleLogout = () => {
    localStorage.removeItem('angajat');
    localStorage.removeItem('token');
    navigate('/');
  };

  const handleSearch = async () => {
  try {
    const params = {};
    if (destinationFilter)    params.destinatia = destinationFilter;
    if (dateFilter) {
      // extrage doar ZZZZ-MM-DD din JS Date
      // 1. Clonezi obiectul Date
      const nextDay = new Date(dateFilter);

      // 2. Adaugi o zi
      nextDay.setDate(nextDay.getDate() + 1);

      // 3. Formatezi la “YYYY‑MM‑DD”
      params.data = nextDay.toISOString().slice(0,10);
    }

    const response = await axios.get('/zboruri/filtrate', { params });
    setSearchedFlights(response.data);
  } catch (err) {
    console.error('Error searching flights', err);
  }
};


  const handleBook = async (flightId) => {
    try {
      const angajat = JSON.parse(localStorage.getItem('angajat' || '{}'));
      await axios.post(`/tichete`, { "idAngajat": angajat.id,
        "idZbor": flightId,
        "numarLocuri": numSeats
       });
      alert('Rezervare efectuată!');
      loadFlights();
      setSearchedFlights([]);
    } catch (err) {
      console.error('Booking error', err);
      alert('Nu s-a putut efectua rezervarea.');
    }
  };

  const user = JSON.parse(localStorage.getItem('angajat') || '{}');

  return (
    <div className="flex h-screen bg-gray-100">
      {/* Left Sidebar */}
      <aside className="w-1/5 bg-gray-800 text-white p-4 flex flex-col">
        <button
          className="mb-2 p-2 bg-blue-600 rounded text-white"
          onClick={() => navigate('/dashboard')}
        >
          Acasă
        </button>
        <button
          className="mb-2 p-2 bg-blue-500 rounded text-white"
          onClick={() => navigate('/reservations')}
        >
          Rezervările mele
        </button>
        <button
          className="mb-4 p-2 bg-blue-500 rounded text-white"
          onClick={() => navigate('/profile')}
        >
          Profil
        </button>
        <hr className="border-gray-600 mb-4" />
        <div>
          <p className="font-bold">Informații</p>
          <p>Utilizator: {user.username}</p>
          <p>Data: {new Date().toLocaleString()}</p>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex-1 flex flex-col">
        {/* Header */}
        <header className="bg-blue-500 text-white p-4 flex justify-between items-center">
          <h1 className="text-2xl font-bold">Sistem de Rezervare Zboruri</h1>
          <div className="space-x-2">
            <button
              onClick={handleRefresh}
              className="px-3 py-1 bg-blue-600 rounded"
            >
              Reîmprospătare
            </button>
            <button
              onClick={handleLogout}
              className="px-3 py-1 bg-red-600 rounded"
            >
              Deconectare
            </button>
          </div>
        </header>

        {/* Flights Tables */}
        <main className="p-4 flex-1 overflow-auto">
          <h2 className="text-xl font-semibold mb-4">Zboruri disponibile:</h2>
          <div className="flex space-x-4 mb-4">
            {/* All flights */}
            <table className="min-w-full bg-white shadow rounded">
              <thead>
                <tr>
                  <th className="p-2">Destinație</th>
                  <th className="p-2">Data și ora plecării</th>
                  <th className="p-2">Aeroport</th>
                  <th className="p-2">Locuri disponibile</th>
                  <th className="p-2">Preț</th>
                  <th className="p-2">Acțiuni</th>
                </tr>
              </thead>
              <tbody>
                {flights.map(f => (
                  <tr key={f.id} className="border-t">
                    <td className="p-2">{f.destinatia}</td>
                    <td className="p-2">{new Date(f.dataSiOraPlecarii).toLocaleString()}</td>
                    <td className="p-2">{f.aeroport}</td>
                    <td className="p-2">{f.numarLocuriDisponibile}</td>
                    <td className="p-2">{f.pret}</td>
                    <td className="p-2">
                      <button
                        onClick={() => handleBook(f.id)}
                        className="px-2 py-1 bg-green-500 text-white rounded"
                      >
                        Rezervă
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>

            {/* Searched flights */}
            {searchedFlights.length > 0 && (
              <table className="min-w-full bg-white shadow rounded">
                <thead>
                  <tr>
                    <th className="p-2">Destinație</th>
                    <th className="p-2">Data și ora plecării</th>
                    <th className="p-2">Aeroport</th>
                    <th className="p-2">Locuri disponibile</th>
                    <th className="p-2">Preț</th>
                    <th className="p-2">Acțiuni</th>
                  </tr>
                </thead>
                <tbody>
                  {searchedFlights.map(f => (
                    <tr key={f.id} className="border-t">
                      <td className="p-2">{f.destinatia}</td>
                      <td className="p-2">{new Date(f.dataSiOraPlecarii).toLocaleString()}</td>
                      <td className="p-2">{f.aeroport}</td>
                      <td className="p-2">{f.numarLocuriDisponibile}</td>
                      <td className="p-2">{f.pret}</td>
                      <td className="p-2">
                        <button
                          onClick={() => handleBook(f.id)}
                          className="px-2 py-1 bg-green-500 text-white rounded"
                        >
                          Rezervă
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>

          {/* Number of seats */}
          <div className="mb-4">
            <label className="block mb-1">Numărul de locuri dorite:</label>
            <input
              type="number"
              min="1"
              value={numSeats}
              onChange={e => setNumSeats(Number(e.target.value))}
              className="border p-2 rounded w-24"
            />
          </div>
        </main>

        {/* Search & Filter */}
        <footer className="bg-gray-200 border-t p-4">
          <h3 className="font-semibold mb-2">Căutare și filtrare:</h3>
          <div className="flex space-x-4 items-center">
            <select
              value={destinationFilter}
              onChange={e => setDestinationFilter(e.target.value)}
              className="border p-2 rounded"
            >
              <option value="">Destinație</option>
              {/* populate dynamically */}
              {Array.from(new Set(flights.map(f => f.destinatia))).map(dest => (
                <option key={dest} value={dest}>{dest}</option>
              ))}
            </select>
            <select
              value={airportFilter}
              onChange={e => setAirportFilter(e.target.value)}
              className="border p-2 rounded"
            >
              <option value="">Aeroport</option>
              {Array.from(new Set(flights.map(f => f.aeroport))).map(ap => (
                <option key={ap} value={ap}>{ap}</option>
              ))}
            </select>
            <DatePicker
              selected={dateFilter}
              onChange={date => setDateFilter(date)}
              placeholderText="Data plecării"
              className="border p-2 rounded"
            />
            <button
              onClick={handleSearch}
              className="px-4 py-2 bg-blue-500 text-white rounded"
            >
              Caută
            </button>
          </div>
        </footer>
      </div>
    </div>
  );
}