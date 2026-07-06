import { Outlet, Link } from 'react-router-dom';

export default function PublicLayout() {
  return (
    <div className="min-h-screen bg-uber-canvas flex flex-col">
      <nav className="bg-uber-black">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16 items-center">
            <Link to="/" className="text-white font-display font-bold text-xl tracking-tight">
              QueueApp
            </Link>
            <Link
              to="/booking"
              className="bg-white text-uber-black px-5 py-2 rounded-pill font-semibold text-sm hover:bg-uber-canvas transition-colors duration-200"
            >
              Book Appointment
            </Link>
          </div>
        </div>
      </nav>
      <main className="max-w-7xl mx-auto py-8 px-4 sm:px-6 lg:px-8 flex-1">
        <Outlet />
      </main>
      <footer className="py-6 text-center">
        <Link to="/login" className="text-uber-gray-light text-xs hover:text-uber-gray transition-colors">
          Staff access
        </Link>
      </footer>
    </div>
  );
}
