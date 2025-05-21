import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import DatePicker from 'react-datepicker';
import 'react-datepicker/dist/react-datepicker.css';

export default function Admindashboard() {
  const [flights, setFlights] = useState([]);
  const [searchedFlights, setSearchedFlights] = useState([]);
  const [destinationFilter, setDestinationFilter] = useState('');
  const [airportFilter, setAirportFilter] = useState('');
  const [dateFilter, setDateFilter] = useState(null);
  const [numSeats, setNumSeats] = useState(1);

  // Form state for add/edit
  const emptyForm = {
    destinatia: '',
    dataSiOraPlecarii: new Date(),
    aeroport: '',
    numarLocuriDisponibile: 0,
    pret: 0
  };
  const [formData, setFormData] = useState(emptyForm);
  const [isEditing, setIsEditing] = useState(false);
  const [editingFlightId, setEditingFlightId] = useState(null);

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

    const es = new EventSource(
      `http://localhost:8080/api/tichete/stream?token=${localStorage.getItem('token')}`
    );
    es.onmessage = () => loadFlights();
    es.onerror = err => { console.error('SSE error', err); es.close(); };

    return () => es.close();
  }, []);

  // Search handler
  const handleSearch = async () => {
    try {
      const params = {};
      if (destinationFilter) params.destinatia = destinationFilter;
      if (dateFilter) {
        const nextDay = new Date(dateFilter);
        nextDay.setDate(nextDay.getDate() + 1);
        params.data = nextDay.toISOString().slice(0, 10);
      }
      const response = await axios.get('/zboruri/filtrate', { params });
      setSearchedFlights(response.data);
    } catch (err) {
      console.error('Error searching flights', err);
    }
  };

  // Booking handler (unchanged)
  const handleBook = async (flightId) => {
    try {
      const angajat = JSON.parse(localStorage.getItem('angajat') || '{}');
      await axios.post(`/tichete`, {
        idAngajat: angajat.id,
        idZbor: flightId,
        numarLocuri: numSeats
      });
      alert('Rezervare efectuată!');
      loadFlights();
      setSearchedFlights([]);
    } catch (err) {
      console.error('Booking error', err);
      alert('Nu s-a putut efectua rezervarea.');
    }
  };

  // Stub functions to connect to backend later
  const handleAddFlight = async () => {
    // TODO: map to backend POST /zboruri
    console.log('Adding flight', formData);
    const params = {};
    params.id=5;
    params.destinatia = formData.destinatia;
    params.dataSiOraPlecarii = formData.dataSiOraPlecarii;
    params.aeroport = formData.aeroport;
    params.numarLocuriDisponibile = formData.numarLocuriDisponibile;
    params.pret = formData.pret;
    const response = await axios.post("/zboruri", params);
    if(response.status === 201)
        alert("Zbor adaugat");
    else
        alert("Eroare la adaugarea zborului");
    // Reset form
    setFormData(emptyForm);
    loadFlights();
  };

  const handleEditClick = (flight) => {
    setIsEditing(true);
    setEditingFlightId(flight.id);
    setFormData({
      destinatia: flight.destinatia,
      dataSiOraPlecarii: new Date(flight.dataSiOraPlecarii),
      aeroport: flight.aeroport,
      numarLocuriDisponibile: flight.numarLocuriDisponibile,
      pret: flight.pret
    });
  };

  const handleUpdateFlight = async () => {
    // TODO: map to backend PUT /zboruri/{editingFlightId}
    console.log('Updating flight', editingFlightId, formData);
    const params = {};
    const res = await axios.get(`/zboruri/${editingFlightId}`);

    const flight = res.data;
     
    params.id = editingFlightId;
    if(formData.destinatia==="")
        params.destinatia = flight.destinatia;
    else
        params.destinatia = formData.destinatia;
    params.dataSiOraPlecarii = formData.dataSiOraPlecarii;
    if(formData.aeroport==="")
        params.aeroport = flight.aeroport;
    else
        params.aeroport = formData.aeroport;
    params.numarLocuriDisponibile = flight.numarLocuriDisponibile;
    if(formData.pret===0)
        params.pret = flight.pret;
    else
        params.pret = formData.pret;
    setIsEditing(true);
    const response = await axios.put(`/zboruri/${editingFlightId}`, params);
    setIsEditing(false);
    setEditingFlightId(null);
    setFormData(emptyForm);
    loadFlights();
  };

  const handleDeleteFlight = async (id) => {
    // TODO: map to backend DELETE /zboruri/{id}
    const response = await axios.delete(`/zboruri/${id}`);
    alert("Zborul a fost sters");
    console.log('Deleting flight', id);
    loadFlights();
  };

  const handleFormChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleDateChange = (date) => {
    setFormData(prev => ({ ...prev, dataSiOraPlecarii: date }));
  };

  const user = JSON.parse(localStorage.getItem('angajat') || '{}');

  return (
    <div className="flex h-screen bg-gray-100">
      {/* Left Sidebar */}
      <aside className="w-1/5 bg-gray-800 text-white p-4 flex flex-col">
        <button onClick={() => navigate('/dashboard')} className="mb-2 p-2 bg-blue-600 rounded">Acasă</button>
        <button onClick={() => navigate('/reservations')} className="mb-2 p-2 bg-blue-500 rounded">Rezervările mele</button>
        <button onClick={() => navigate('/profile')} className="mb-4 p-2 bg-blue-500 rounded">Profil</button>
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
            <button onClick={loadFlights} className="px-3 py-1 bg-blue-600 rounded">Reîmprospătare</button>
            <button onClick={() => { localStorage.removeItem('angajat'); localStorage.removeItem('token'); navigate('/'); }} className="px-3 py-1 bg-red-600 rounded">Deconectare</button>
          </div>
        </header>

        {/* Add/Edit Form */}
        <main className="p-4 flex-1 overflow-auto">
          <div className="mb-6 bg-white p-4 shadow rounded">
            <h2 className="text-xl font-semibold mb-4">{isEditing ? 'Modificare Zbor' : 'Adaugă Zbor'}</h2>
            <div className="grid grid-cols-2 gap-4">
              <input
                name="destinatia"
                value={formData.destinatia}
                onChange={handleFormChange}
                placeholder="Destinație"
                className="border p-2 rounded"
              />
              <DatePicker
                selected={formData.dataSiOraPlecarii}
                onChange={handleDateChange}
                showTimeSelect
                dateFormat="Pp"
                className="border p-2 rounded"
              />
              <input
                name="aeroport"
                value={formData.aeroport}
                onChange={handleFormChange}
                placeholder="Aeroport"
                className="border p-2 rounded"
              />
              <input
                name="numarLocuriDisponibile"
                type="number"
                min="0"
                value={formData.numarLocuriDisponibile}
                onChange={handleFormChange}
                placeholder="Locuri disponibile"
                className="border p-2 rounded"
              />
              <input
                name="pret"
                type="number"
                min="0"
                value={formData.pret}
                onChange={handleFormChange}
                placeholder="Preț"
                className="border p-2 rounded"
              />
            </div>
            <div className="mt-4">
              {isEditing ? (
                <>
                  <button onClick={handleUpdateFlight} className="px-4 py-2 bg-yellow-500 text-white rounded mr-2">
                    Actualizează
                  </button>
                  <button onClick={() => { setIsEditing(false); setEditingFlightId(null); setFormData(emptyForm); }} className="px-4 py-2 bg-gray-500 text-white rounded">
                    Anulează
                  </button>
                </>
              ) : (
                <button onClick={handleAddFlight} className="px-4 py-2 bg-green-500 text-white rounded">
                  Adaugă Zbor
                </button>
              )}
            </div>
          </div>

          {/* Flights Tables */}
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
                    <td className="p-2 space-x-1">
                      <button onClick={() => handleBook(f.id)} className="px-2 py-1 bg-green-500 text-white rounded">Rezervă</button>
                      <button onClick={() => handleEditClick(f)} className="px-2 py-1 bg-yellow-500 text-white rounded">Editează</button>
                      <button onClick={() => handleDeleteFlight(f.id)} className="px-2 py-1 bg-red-500 text-white rounded">Șterge</button>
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
                      <td className="p-2 space-x-1">
                        <button onClick={() => handleBook(f.id)} className="px-2 py-1 bg-green-500 text-white rounded">Rezervă</button>
                        <button onClick={() => handleEditClick(f)} className="px-2 py-1 bg-yellow-500 text-white rounded">Editează</button>
                        <button onClick={() => handleDeleteFlight(f.id)} className="px-2 py-1 bg-red-500 text-white rounded">Șterge</button>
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
            <button onClick={handleSearch} className="px-4 py-2 bg-blue-500 text-white rounded">Caută</button>
          </div>
        </footer>
      </div>
    </div>
  );
}