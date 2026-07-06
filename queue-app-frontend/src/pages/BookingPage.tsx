import { useState, useEffect, FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { appointmentService } from '../services/appointmentService';
import type { ServiceDto, AppointmentDto } from '../types';

export default function BookingPage() {
  const navigate = useNavigate();
  const [services, setServices] = useState<ServiceDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState<AppointmentDto | null>(null);
  const [error, setError] = useState('');

  const [form, setForm] = useState({
    serviceId: '',
    appointmentDate: new Date().toISOString().split('T')[0],
    appointmentTime: '09:00',
    customerName: '',
    phoneNumber: '',
    email: '',
  });

  useEffect(() => {
    appointmentService.getServices()
      .then(setServices)
      .catch(() => setError('Failed to load services'))
      .finally(() => setLoading(false));
  }, []);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);

    try {
      const appointment = await appointmentService.bookAppointment({
        serviceId: Number(form.serviceId),
        appointmentDate: form.appointmentDate,
        appointmentTime: form.appointmentTime,
        customerName: form.customerName,
        phoneNumber: form.phoneNumber,
        email: form.email,
      });
      setResult(appointment);
      navigate(`/queue/${encodeURIComponent(appointment.queueNumber)}`);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to book appointment');
    } finally {
      setSubmitting(false);
    }
  };

  if (result) {
    return (
      <div className="max-w-md mx-auto mt-8">
        <div className="card-uber p-8 text-center">
          <div className="w-16 h-16 bg-uber-black text-white rounded-full flex items-center justify-center text-title-md mx-auto mb-5">
            &#10003;
          </div>
          <h2 className="text-display-sm mb-2">Appointment Booked!</h2>
          <p className="text-uber-gray mb-2">Your queue number</p>
          <p className="text-display-lg text-uber-black mb-4">{result.queueNumber}</p>
          <p className="text-uber-gray">
            Estimated wait: <strong className="text-uber-black">{result.estimatedWaitTime}</strong>
          </p>
        </div>
      </div>
    );
  }

  if (loading) {
    return <div className="text-center py-12 text-uber-gray">Loading services...</div>;
  }

  return (
    <div className="max-w-lg mx-auto mt-8">
      <h1 className="text-display-sm mb-8">Book an Appointment</h1>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-5 py-3 rounded-pill mb-6 text-sm">
          {error}
        </div>
      )}

      <form onSubmit={handleSubmit} className="card-uber p-8 space-y-5">
        <div>
          <label htmlFor="serviceId" className="block text-sm font-medium text-uber-black mb-1.5">
            Service
          </label>
          <div className="relative">
            <select
              id="serviceId"
              required
              value={form.serviceId}
              onChange={(e) => setForm({ ...form, serviceId: e.target.value })}
              className="select-uber"
            >
              <option value="">Select a service</option>
              {services.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.name} ({s.durationMinutes} min)
                </option>
              ))}
            </select>
          </div>
        </div>

        <div>
          <label htmlFor="appointmentDate" className="block text-sm font-medium text-uber-black mb-1.5">
            Date
          </label>
          <input
            id="appointmentDate"
            type="date"
            required
            value={form.appointmentDate}
            onChange={(e) => setForm({ ...form, appointmentDate: e.target.value })}
            className="input-uber"
          />
        </div>

        <div>
          <label htmlFor="appointmentTime" className="block text-sm font-medium text-uber-black mb-1.5">
            Time
          </label>
          <input
            id="appointmentTime"
            type="time"
            required
            value={form.appointmentTime}
            onChange={(e) => setForm({ ...form, appointmentTime: e.target.value })}
            className="input-uber"
          />
        </div>

        <div>
          <label htmlFor="customerName" className="block text-sm font-medium text-uber-black mb-1.5">
            Your Name
          </label>
          <input
            id="customerName"
            type="text"
            required
            value={form.customerName}
            onChange={(e) => setForm({ ...form, customerName: e.target.value })}
            className="input-uber"
          />
        </div>

        <div>
          <label htmlFor="phoneNumber" className="block text-sm font-medium text-uber-black mb-1.5">
            Phone Number
          </label>
          <input
            id="phoneNumber"
            type="tel"
            required
            value={form.phoneNumber}
            onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })}
            className="input-uber"
          />
        </div>

        <div>
          <label htmlFor="email" className="block text-sm font-medium text-uber-black mb-1.5">
            Email Address
          </label>
          <input
            id="email"
            type="email"
            required
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
            className="input-uber"
          />
        </div>

        <button
          type="submit"
          disabled={submitting}
          className="btn-primary w-full text-base py-3.5"
        >
          {submitting ? 'Booking...' : 'Book Appointment'}
        </button>
      </form>
    </div>
  );
}
