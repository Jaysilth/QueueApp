import { useState, useEffect, useRef } from 'react';
import { useParams, Link } from 'react-router-dom';
import { appointmentService } from '../services/appointmentService';
import { wsService } from '../services/websocketService';
import type { AppointmentDto, QueueUpdate } from '../types';

export default function QueueStatusPage() {
  const { queueNumber } = useParams<{ queueNumber: string }>();
  const [appointment, setAppointment] = useState<AppointmentDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const prevStatus = useRef<string | null>(null);
  const [animKey, setAnimKey] = useState(0);
  const [statusAnim, setStatusAnim] = useState('');

  useEffect(() => {
    const decoded = queueNumber ? decodeURIComponent(queueNumber) : '';
    if (!decoded) return;

    appointmentService.getAppointment(decoded)
      .then((data) => {
        setAppointment(data);
        prevStatus.current = data.status;
        setLoading(false);
      })
      .catch(() => {
        setError('Failed to load appointment');
        setLoading(false);
      });

    wsService.connect();

    const handleUpdate = (update: QueueUpdate) => {
      if (update.queueNumber === decoded) {
        setAppointment((prev) => {
          if (!prev) return prev;
          const newStatus = update.action === 'RECALCULATED' ? prev.status : update.action;
          if (newStatus !== prev.status) {
            setAnimKey((k) => k + 1);
            if (newStatus === 'CALLED') setStatusAnim('animate-call-pulse');
            else if (newStatus === 'COMPLETED') setStatusAnim('animate-flash-green');
            else setStatusAnim('animate-status-enter');
            setTimeout(() => setStatusAnim(''), 1500);
          }
          return {
            ...prev,
            queuePosition: update.queuePosition ?? prev.queuePosition,
            status: newStatus,
          };
        });
      }
    };

    wsService.on('queue', handleUpdate);

    return () => {
      wsService.off('queue', handleUpdate);
    };
  }, [queueNumber]);

  if (loading) {
    return <div className="text-center py-12 text-uber-gray">Loading appointment...</div>;
  }

  if (error || !appointment) {
    return (
      <div className="max-w-md mx-auto mt-8 text-center">
        <div className="bg-red-50 text-red-700 px-5 py-3 rounded-pill text-sm mb-4">
          {error || 'Appointment not found'}
        </div>
        <Link to="/booking" className="btn-primary inline-block">
          Book a new appointment
        </Link>
      </div>
    );
  }

  const statusStyles: Record<string, string> = {
    WAITING: 'bg-uber-black text-white',
    CALLED: 'bg-uber-black text-white',
    COMPLETED: 'bg-uber-black text-white',
    SKIPPED: 'bg-uber-gray-light text-white',
  };

  return (
    <div className="max-w-lg mx-auto mt-8">
      <div className={`card-uber p-8 text-center transition-all duration-500 ${statusAnim}`}>
        <h1 className="text-display-sm mb-1">Queue Status</h1>
        <p className="text-uber-gray text-sm mb-8">{appointment.serviceName}</p>

        <div key={`number-${animKey}`} className="bg-uber-black rounded-xl px-6 py-8 mb-8 text-white animate-status-enter">
          <p className="text-uber-gray-light text-sm mb-2">Your Queue Number</p>
          <p className="text-display-md break-words">{appointment.queueNumber}</p>
        </div>

        <div className="grid grid-cols-2 gap-4 mb-8">
          <div key={`pos-${appointment.queuePosition}`} className="bg-uber-canvas rounded-xl p-5 animate-status-enter">
            <p className="text-uber-gray text-sm mb-1">Position</p>
            <p className="text-display-sm text-uber-black">{appointment.queuePosition}</p>
          </div>
          <div className="bg-uber-canvas rounded-xl p-5">
            <p className="text-uber-gray text-sm mb-1">Est. Wait</p>
            <p className="text-display-sm text-uber-black">{appointment.estimatedWaitTime}</p>
          </div>
        </div>

        <div className="mb-6">
          <span
            key={`status-${appointment.status}-${animKey}`}
            className={`badge-uber transition-all duration-500 animate-status-enter ${statusStyles[appointment.status] || 'bg-uber-canvas text-uber-gray'}`}
          >
            {appointment.status}
          </span>
        </div>

        <div className="text-sm text-uber-gray mt-6 space-y-1">
          <p>Date: {new Date(appointment.appointmentDate).toLocaleDateString()}</p>
          <p>Time: {appointment.appointmentTime}</p>
        </div>
      </div>
    </div>
  );
}
