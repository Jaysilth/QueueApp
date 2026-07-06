import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { staffService } from '../services/staffService';
import { wsService } from '../services/websocketService';
import { authService } from '../services/authService';
import type { AppointmentDto } from '../types';

export default function StaffDashboard() {
  const navigate = useNavigate();
  const [appointments, setAppointments] = useState<AppointmentDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadQueue = async () => {
    try {
      const data = await staffService.getQueue();
      setAppointments(data);
    } catch {
      setError('Failed to load queue');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadQueue();
    wsService.connect();

    const handleUpdate = () => {
      loadQueue();
    };

    wsService.on('queue', handleUpdate);

    return () => wsService.off('queue', handleUpdate);
  }, []);

  const handleAction = async (id: number, action: 'call' | 'complete' | 'skip') => {
    try {
      if (action === 'call') await staffService.callNext(id);
      else if (action === 'complete') await staffService.completeAppointment(id);
      else await staffService.skipAppointment(id);
      await loadQueue();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Action failed');
    }
  };

  const handleLogout = () => {
    authService.logout();
    navigate('/login');
  };

  const waitingAppt = appointments.find((a) => a.status === 'WAITING');

  return (
    <div className="p-4 max-w-6xl mx-auto">
      <div className="flex justify-between items-center mb-8">
        <h1 className="text-display-sm">Staff Dashboard</h1>
        <div className="flex items-center gap-4">
          <span className="text-sm text-uber-gray">{localStorage.getItem('username')}</span>
          <button onClick={handleLogout} className="btn-ghost text-sm !text-red-500 hover:!bg-red-50">
            Logout
          </button>
        </div>
      </div>

      {error && (
        <div className="bg-red-50 text-red-700 px-5 py-3 rounded-pill text-sm mb-6">
          {error}
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
        <div className="card-uber p-5">
          <p className="text-uber-gray text-sm mb-1">Total Today</p>
          <p className="text-display-sm">{appointments.length}</p>
        </div>
        <div className="card-uber p-5">
          <p className="text-uber-gray text-sm mb-1">Waiting</p>
          <p className="text-display-sm">{appointments.filter((a) => a.status === 'WAITING').length}</p>
        </div>
        <div className="card-uber p-5">
          <p className="text-uber-gray text-sm mb-1">Completed</p>
          <p className="text-display-sm">{appointments.filter((a) => a.status === 'COMPLETED').length}</p>
        </div>
        <div className="card-uber p-5">
          <p className="text-uber-gray text-sm mb-1">Skipped</p>
          <p className="text-display-sm">{appointments.filter((a) => a.status === 'SKIPPED').length}</p>
        </div>
      </div>

      <div className="card-uber overflow-hidden">
        <div className="px-6 py-4 flex justify-between items-center border-b border-uber-canvas">
          <h2 className="text-title-md">Today&apos;s Queue</h2>
          {waitingAppt && (
            <button
              onClick={() => handleAction(waitingAppt.id, 'call')}
              className="btn-primary !py-2 !px-5 text-sm"
            >
              Call Next
            </button>
          )}
        </div>

        {loading ? (
          <div className="p-8 text-center text-uber-gray">Loading...</div>
        ) : appointments.length === 0 ? (
          <div className="p-8 text-center text-uber-gray">No appointments today</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-uber-canvas">
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">#</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Queue #</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Customer</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Service</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Time</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Status</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-uber-canvas">
                {appointments.map((appt) => (
                  <tr key={appt.id} className="hover:bg-uber-canvas/50 transition-colors">
                    <td className="px-6 py-4 text-sm font-medium">{appt.queuePosition}</td>
                    <td className="px-6 py-4 text-sm font-semibold">{appt.queueNumber}</td>
                    <td className="px-6 py-4 text-sm">{appt.customerName}</td>
                    <td className="px-6 py-4 text-sm text-uber-gray">{appt.serviceName}</td>
                    <td className="px-6 py-4 text-sm">{appt.appointmentTime}</td>
                    <td className="px-6 py-4">
                      <span className={`badge-uber ${
                        appt.status === 'WAITING' ? 'bg-uber-black text-white' :
                        appt.status === 'CALLED' ? 'bg-uber-black text-white' :
                        appt.status === 'COMPLETED' ? 'bg-uber-black text-white' :
                        'bg-uber-gray-light text-uber-black'
                      }`}>
                        {appt.status}
                      </span>
                    </td>
                    <td className="px-6 py-4">
                      {appt.status === 'WAITING' && (
                        <div className="flex gap-2">
                          <button
                            onClick={() => handleAction(appt.id, 'call')}
                            className="btn-primary !py-1.5 !px-4 text-xs"
                          >
                            Call
                          </button>
                          <button
                            onClick={() => handleAction(appt.id, 'skip')}
                            className="btn-secondary !py-1.5 !px-4 text-xs"
                          >
                            Skip
                          </button>
                        </div>
                      )}
                      {appt.status === 'CALLED' && (
                        <button
                          onClick={() => handleAction(appt.id, 'complete')}
                          className="btn-primary !py-1.5 !px-4 text-xs"
                        >
                          Complete
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
