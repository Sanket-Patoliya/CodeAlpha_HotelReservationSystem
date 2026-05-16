import { useEffect, useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import Navbar from '../components/Navbar';
import Footer from '../components/Footer';
import RoomTypeBadge from '../components/RoomTypeBadge';
import { useAuthStore } from '../store/useAuthStore';
import { api } from '../services/api';
import { getApiErrorMessage } from '../lib/apiError';
import type { Reservation } from '../types/booking';
import { Calendar, Loader2, Eye, XCircle } from 'lucide-react';
import { format } from 'date-fns';
import { toast } from 'sonner';

export default function Dashboard() {
  const { user, isAuthenticated } = useAuthStore();
  const navigate = useNavigate();
  const [reservations, setReservations] = useState<Reservation[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [cancellingId, setCancellingId] = useState<number | null>(null);

  const loadReservations = async () => {
    try {
      const response = await api.get<Reservation[]>(`/reservations/user/${user?.id}`);
      setReservations(response.data);
    } catch (error) {
      console.error('Failed to fetch reservations', error);
      toast.error(getApiErrorMessage(error, 'Could not load your bookings'));
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }
    loadReservations();
  }, [isAuthenticated, navigate, user?.id]);

  const handleCancel = async (id: number) => {
    if (!confirm('Cancel this reservation?')) return;
    setCancellingId(id);
    try {
      await api.put(`/reservations/${id}/cancel`);
      toast.success('Booking cancelled');
      await loadReservations();
    } catch (error) {
      toast.error(getApiErrorMessage(error, 'Failed to cancel'));
    } finally {
      setCancellingId(null);
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'CONFIRMED': return 'bg-green-100 text-green-700';
      case 'PENDING': return 'bg-amber-100 text-amber-700';
      case 'CANCELLED': return 'bg-red-100 text-red-700';
      default: return 'bg-slate-100 text-slate-700';
    }
  };

  return (
    <div className="bg-slate-50 min-h-screen font-sans">
      <Navbar />

      <main className="pt-32 pb-24">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-10 gap-4">
            <div>
              <h1 className="text-3xl font-extrabold text-slate-900 tracking-tight">Welcome, {user?.name}</h1>
              <p className="text-slate-500 mt-1">Search, book, and manage your hotel reservations.</p>
            </div>
            <div className="flex gap-3">
              <button
                type="button"
                onClick={() => navigate('/hotels')}
                className="bg-primary text-white px-6 py-2.5 rounded-xl font-medium shadow-md shadow-primary/20"
              >
                Find hotels
              </button>
              {user?.role === 'ADMIN' && (
                <button
                  type="button"
                  onClick={() => navigate('/admin')}
                  className="bg-slate-900 text-white px-6 py-2.5 rounded-xl font-medium"
                >
                  Admin
                </button>
              )}
            </div>
          </div>

          <div className="bg-white rounded-3xl p-8 shadow-sm border border-slate-100">
            <h2 className="text-2xl font-bold text-slate-900 mb-8 border-b border-slate-100 pb-4">My Bookings</h2>

            {isLoading ? (
              <div className="flex justify-center py-12">
                <Loader2 className="animate-spin text-primary" size={40} />
              </div>
            ) : reservations.length === 0 ? (
              <div className="text-center py-12">
                <div className="w-20 h-20 bg-slate-50 rounded-full flex items-center justify-center mx-auto mb-4">
                  <Calendar size={32} className="text-slate-400" />
                </div>
                <h3 className="text-xl font-bold text-slate-900 mb-2">No bookings yet</h3>
                <p className="text-slate-500 mb-6">Browse hotels by city or room category to book your stay.</p>
                <button
                  type="button"
                  onClick={() => navigate('/hotels')}
                  className="bg-primary text-white px-6 py-2.5 rounded-xl font-medium"
                >
                  Explore Hotels
                </button>
              </div>
            ) : (
              <div className="space-y-6">
                {reservations.map((res) => (
                  <div
                    key={res.id}
                    className="border border-slate-200 rounded-2xl p-6 flex flex-col lg:flex-row justify-between gap-6 hover:shadow-md transition-shadow"
                  >
                    <div className="flex-1">
                      <div className="flex flex-wrap items-center gap-3 mb-2">
                        <h3 className="text-lg font-bold text-slate-900">
                          {res.hotelName || `Booking #${res.id}`}
                        </h3>
                        <span className={`px-3 py-1 rounded-full text-xs font-bold ${getStatusColor(res.status)}`}>
                          {res.status}
                        </span>
                        {res.roomType && <RoomTypeBadge type={res.roomType} />}
                      </div>
                      {res.hotelCity && (
                        <p className="text-sm text-slate-500 mb-4">{res.hotelCity}</p>
                      )}
                      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div className="flex items-center text-slate-600">
                          <Calendar size={18} className="mr-2 text-primary shrink-0" />
                          <div>
                            <p className="text-xs text-slate-400 font-bold uppercase">Check In</p>
                            <p className="font-medium text-slate-900">
                              {format(new Date(res.checkInDate), 'MMM dd, yyyy')}
                            </p>
                          </div>
                        </div>
                        <div className="flex items-center text-slate-600">
                          <Calendar size={18} className="mr-2 text-primary shrink-0" />
                          <div>
                            <p className="text-xs text-slate-400 font-bold uppercase">Check Out</p>
                            <p className="font-medium text-slate-900">
                              {format(new Date(res.checkOutDate), 'MMM dd, yyyy')}
                            </p>
                          </div>
                        </div>
                      </div>
                    </div>

                    <div className="flex flex-col sm:flex-row lg:flex-col justify-between gap-4 border-t lg:border-t-0 lg:border-l border-slate-100 pt-4 lg:pt-0 lg:pl-6">
                      <div>
                        <p className="text-sm text-slate-500">Total</p>
                        <p className="text-2xl font-bold text-slate-900">₹{res.totalPrice}</p>
                      </div>
                      <div className="flex flex-wrap gap-2">
                        <Link
                          to={`/bookings/${res.id}`}
                          className="inline-flex items-center gap-1 px-4 py-2 rounded-xl bg-slate-100 text-slate-900 text-sm font-semibold hover:bg-slate-200 transition-colors"
                        >
                          <Eye size={16} /> Details
                        </Link>
                        {(res.status === 'PENDING' || res.status === 'CONFIRMED') && (
                          <button
                            type="button"
                            onClick={() => handleCancel(res.id)}
                            disabled={cancellingId === res.id}
                            className="inline-flex items-center gap-1 px-4 py-2 rounded-xl border border-red-200 text-red-600 text-sm font-semibold hover:bg-red-50 disabled:opacity-50"
                          >
                            {cancellingId === res.id ? (
                              <Loader2 className="animate-spin" size={16} />
                            ) : (
                              <XCircle size={16} />
                            )}
                            Cancel
                          </button>
                        )}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </main>

      <Footer />
    </div>
  );
}
