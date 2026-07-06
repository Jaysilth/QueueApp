import { Link } from 'react-router-dom';

export default function HomePage() {
  return (
    <div>
      <section className="text-center py-promo">
        <h1 className="text-display-lg mb-4">
          Smart Queue<br />Management
        </h1>
        <p className="text-lg text-uber-gray max-w-xl mx-auto mb-8 leading-relaxed">
          Book appointments, skip the wait. Select a service, choose your time,
          and track your queue position in real-time.
        </p>
        <Link to="/booking" className="btn-primary text-base px-8 py-4">
          Book an Appointment
        </Link>
      </section>

      <section className="bg-white py-promo -mx-4 sm:-mx-6 lg:-mx-8 px-4 sm:px-6 lg:px-8">
        <div className="max-w-5xl mx-auto">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            <div className="card-uber p-8 text-center">
              <div className="w-14 h-14 bg-uber-black text-white rounded-full flex items-center justify-center text-title-md mx-auto mb-5">
                1
              </div>
              <h3 className="text-title-sm mb-2">Select Service</h3>
              <p className="text-uber-gray text-sm leading-relaxed">
                Choose from available services and pick your preferred time slot.
              </p>
            </div>
            <div className="card-uber p-8 text-center">
              <div className="w-14 h-14 bg-uber-black text-white rounded-full flex items-center justify-center text-title-md mx-auto mb-5">
                2
              </div>
              <h3 className="text-title-sm mb-2">Get Queue Number</h3>
              <p className="text-uber-gray text-sm leading-relaxed">
                Receive your queue number instantly with estimated wait time.
              </p>
            </div>
            <div className="card-uber p-8 text-center">
              <div className="w-14 h-14 bg-uber-black text-white rounded-full flex items-center justify-center text-title-md mx-auto mb-5">
                3
              </div>
              <h3 className="text-title-sm mb-2">Track in Real-time</h3>
              <p className="text-uber-gray text-sm leading-relaxed">
                Watch your position live as it updates via WebSocket.
              </p>
            </div>
          </div>
        </div>
      </section>

      <section className="promo-band-black -mx-4 sm:-mx-6 lg:-mx-8 px-4 sm:px-6 lg:px-8 py-promo text-center">
        <div className="max-w-3xl mx-auto">
          <h2 className="text-display-sm mb-4">Why QueueApp?</h2>
          <p className="text-uber-gray-light text-lg leading-relaxed mb-8">
            No more waiting in line. We bring the queue to your phone with real-time
            updates, so you know exactly when it&apos;s your turn.
          </p>
          <Link to="/booking" className="btn-primary !bg-white !text-uber-black !px-8 !py-4 text-base hover:!bg-uber-canvas">
            Get Started
          </Link>
        </div>
      </section>

      <section className="bg-white -mx-4 sm:-mx-6 lg:-mx-8 px-4 sm:px-6 lg:px-8 py-8 text-center">
        <p className="text-uber-gray-light text-xs">
          &copy; {new Date().getFullYear()} QueueApp
        </p>
      </section>
    </div>
  );
}
