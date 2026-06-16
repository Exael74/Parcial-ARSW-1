import { useEffect, useMemo, useState } from 'react';
import './App.css';

const API_BASE_URL = 'http://localhost:8080/api/tickets';

function App() {
  const [service] = useState('General');
  const [lastCreatedTicket, setLastCreatedTicket] = useState(null);
  const [calledTicket, setCalledTicket] = useState(null);
  const [message, setMessage] = useState('');

  const streamUrl = useMemo(() => `${API_BASE_URL}/stream`, []);

  useEffect(() => {
    const eventSource = new EventSource(streamUrl);

    eventSource.addEventListener('TICKET_CALLED', (event) => {
      const payload = JSON.parse(event.data);
      setCalledTicket(payload);
    });

    eventSource.onerror = () => {
      setMessage('Conexión de eventos interrumpida. Reintentando...');
    };

    return () => {
      eventSource.close();
    };
  }, [streamUrl]);

  const createTicket = async () => {
    setMessage('');
    const response = await fetch(API_BASE_URL, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ service }),
    });

    if (!response.ok) {
      setMessage('No fue posible crear el turno.');
      return;
    }

    const created = await response.json();
    setLastCreatedTicket(created);
    setMessage(`Turno creado: ${created.ticketId}`);
  };

  const callNext = async () => {
    setMessage('');
    const response = await fetch(`${API_BASE_URL}/next`, { method: 'POST' });

    if (response.status === 404) {
      setMessage('No hay turnos en espera.');
      return;
    }

    if (!response.ok) {
      setMessage('No se pudo llamar el siguiente turno.');
      return;
    }

    const called = await response.json();
    setCalledTicket(called);
    setMessage(`Turno llamado: ${called.ticketId}`);
  };

  return (
    <main className="app-container">
      <h1>Sistema de Turnos en Tiempo Real</h1>

      <section className="card">
        <h2>Paciente</h2>
        <p>Servicio seleccionado: <strong>{service}</strong></p>
        <button onClick={createTicket}>Crear turno</button>
        {lastCreatedTicket && (
          <p className="info">Último turno creado: {lastCreatedTicket.ticketId} ({lastCreatedTicket.status})</p>
        )}
      </section>

      <section className="card">
        <h2>Recepción</h2>
        <button onClick={callNext}>Llamar siguiente turno</button>
      </section>

      <section className="card highlight">
        <h2>Turno llamado actualmente</h2>
        {calledTicket ? (
          <p className="called-ticket">{calledTicket.ticketId} - {calledTicket.service}</p>
        ) : (
          <p>Aún no hay turnos llamados.</p>
        )}
      </section>

      {message && <p className="status-message">{message}</p>}
    </main>
  );
}

export default App;
