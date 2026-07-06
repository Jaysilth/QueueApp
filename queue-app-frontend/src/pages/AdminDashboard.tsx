import { useState, useEffect, FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { adminService } from '../services/adminService';
import { authService } from '../services/authService';
import type { ServiceDto, UserDto, OperatingHoursDto } from '../types';

type Tab = 'services' | 'users' | 'hours';

export default function AdminDashboard() {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState<Tab>('services');

  const [services, setServices] = useState<ServiceDto[]>([]);
  const [users, setUsers] = useState<UserDto[]>([]);
  const [hours, setHours] = useState<OperatingHoursDto[]>([]);
  const [error, setError] = useState('');

  const [newService, setNewService] = useState<ServiceDto>({ id: 0, name: '', description: '', durationMinutes: 15, maxCapacity: 10, isActive: true });

  const loadData = async () => {
    try {
      const [s, u, h] = await Promise.all([
        adminService.getAllServices(),
        adminService.getAllUsers(),
        adminService.getOperatingHours(),
      ]);
      setServices(s);
      setUsers(u);
      setHours(h);
    } catch {
      setError('Failed to load data');
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleLogout = () => {
    authService.logout();
    navigate('/login');
  };

  const handleCreateService = async (e: FormEvent) => {
    e.preventDefault();
    try {
      await adminService.createService(newService);
      setNewService({ id: 0, name: '', description: '', durationMinutes: 15, maxCapacity: 10, isActive: true });
      await loadData();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to create service');
    }
  };

  const handleToggleService = async (id: number) => {
    await adminService.toggleServiceActive(id);
    await loadData();
  };

  const handleToggleUser = async (id: number) => {
    await adminService.toggleUserActive(id);
    await loadData();
  };

  const tabs: { key: Tab; label: string }[] = [
    { key: 'services', label: 'Services' },
    { key: 'users', label: 'Users' },
    { key: 'hours', label: 'Operating Hours' },
  ];

  return (
    <div className="p-4 max-w-6xl mx-auto">
      <div className="flex justify-between items-center mb-8">
        <h1 className="text-display-sm">Admin Dashboard</h1>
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

      <div className="flex gap-2 mb-8">
        {tabs.map((tab) => (
          <button
            key={tab.key}
            onClick={() => setActiveTab(tab.key)}
            className={`tab-uber ${activeTab === tab.key ? 'tab-uber-active' : 'tab-uber-inactive'}`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {activeTab === 'services' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
          <div className="card-uber p-8">
            <h2 className="text-title-md mb-6">Create Service</h2>
            <form onSubmit={handleCreateService} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-uber-black mb-1.5">Name</label>
                <input
                  type="text"
                  required
                  value={newService.name}
                  onChange={(e) => setNewService({ ...newService, name: e.target.value })}
                  className="input-uber"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-uber-black mb-1.5">Description</label>
                <textarea
                  value={newService.description}
                  onChange={(e) => setNewService({ ...newService, description: e.target.value })}
                  className="input-uber rounded-xl min-h-[80px]"
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-uber-black mb-1.5">Duration (min)</label>
                  <input
                    type="number"
                    required
                    min={5}
                    value={newService.durationMinutes}
                    onChange={(e) => setNewService({ ...newService, durationMinutes: Number(e.target.value) })}
                    className="input-uber"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-uber-black mb-1.5">Max Capacity</label>
                  <input
                    type="number"
                    required
                    min={1}
                    value={newService.maxCapacity}
                    onChange={(e) => setNewService({ ...newService, maxCapacity: Number(e.target.value) })}
                    className="input-uber"
                  />
                </div>
              </div>
              <button type="submit" className="btn-primary w-full text-base py-3">
                Create Service
              </button>
            </form>
          </div>

          <div>
            <h2 className="text-title-md mb-6">Existing Services</h2>
            <div className="space-y-3">
              {services.map((s) => (
                <div key={s.id} className="card-uber p-5 flex justify-between items-center">
                  <div>
                    <p className="font-semibold">{s.name}</p>
                    <p className="text-sm text-uber-gray">{s.durationMinutes} min | Max {s.maxCapacity}</p>
                  </div>
                  <button
                    onClick={() => handleToggleService(s.id)}
                    className={`badge-uber text-xs cursor-pointer ${
                      s.isActive ? 'bg-uber-black text-white' : 'bg-uber-gray-light text-uber-black'
                    }`}
                  >
                    {s.isActive ? 'Active' : 'Inactive'}
                  </button>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {activeTab === 'users' && (
        <div>
          <h2 className="text-title-md mb-6">Users</h2>
          <div className="card-uber overflow-hidden">
            <table className="w-full">
              <thead>
                <tr className="border-b border-uber-canvas">
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Username</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Name</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Email</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Role</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Status</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-uber-canvas">
                {users.map((u) => (
                  <tr key={u.id} className="hover:bg-uber-canvas/50 transition-colors">
                    <td className="px-6 py-4 text-sm font-medium">{u.username}</td>
                    <td className="px-6 py-4 text-sm">{u.fullName}</td>
                    <td className="px-6 py-4 text-sm text-uber-gray">{u.email}</td>
                    <td className="px-6 py-4 text-sm">{u.role}</td>
                    <td className="px-6 py-4">
                      <span className={`badge-uber text-xs ${
                        u.isActive ? 'bg-uber-black text-white' : 'bg-uber-gray-light text-uber-black'
                      }`}>
                        {u.isActive ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                    <td className="px-6 py-4">
                      <button
                        onClick={() => handleToggleUser(u.id)}
                        className="btn-secondary !py-1.5 !px-4 text-xs"
                      >
                        Toggle
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {activeTab === 'hours' && (
        <div>
          <h2 className="text-title-md mb-6">Operating Hours</h2>
          <div className="card-uber overflow-hidden">
            <table className="w-full">
              <thead>
                <tr className="border-b border-uber-canvas">
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Day</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Open</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Opening</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Closing</th>
                  <th className="px-6 py-3 text-left text-xs font-semibold text-uber-gray uppercase tracking-wider">Slot (min)</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-uber-canvas">
                {hours.map((h) => (
                  <tr key={h.id} className="hover:bg-uber-canvas/50 transition-colors">
                    <td className="px-6 py-4 text-sm font-medium">{h.dayOfWeek}</td>
                    <td className="px-6 py-4">
                      <span className={`badge-uber text-xs ${
                        h.open ? 'bg-uber-black text-white' : 'bg-uber-gray-light text-uber-black'
                      }`}>
                        {h.open ? 'Open' : 'Closed'}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-sm">{h.openingTime || '-'}</td>
                    <td className="px-6 py-4 text-sm">{h.closingTime || '-'}</td>
                    <td className="px-6 py-4 text-sm">{h.slotDurationMinutes || '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
