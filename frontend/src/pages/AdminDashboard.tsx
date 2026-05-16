import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import Footer from '../components/Footer';
import { useAuthStore } from '../store/useAuthStore';
import { api } from '../services/api';
import { Building, BedDouble, CalendarCheck, Users } from 'lucide-react';

export default function AdminDashboard() {
  const { user, isAuthenticated } = useAuthStore();
  const navigate = useNavigate();
  
  const [stats, setStats] = useState({ hotels: 0, rooms: 0, users: 0, reservations: 0 });

  useEffect(() => {
    if (!isAuthenticated() || user?.role !== 'ADMIN') {
      navigate('/');
      return;
    }

    const fetchStats = async () => {
      try {
        const hotels = await api.get('/hotels');
        setStats(prev => ({ ...prev, hotels: hotels.data.length }));
      } catch (error) {
        console.error(error);
      }
    };
    fetchStats();
  }, [isAuthenticated, user, navigate]);

  return (
    <div className="bg-slate-50 min-h-screen font-sans">
      <Navbar />
      
      <main className="pt-32 pb-24">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          
          <div className="mb-10">
            <h1 className="text-3xl font-extrabold text-slate-900 tracking-tight">Admin Dashboard</h1>
            <p className="text-slate-500 mt-1">Manage the entire StayNest platform.</p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-10">
            <div className="bg-white rounded-3xl p-6 shadow-sm border border-slate-100 flex items-center">
              <div className="w-14 h-14 bg-blue-100 text-blue-600 rounded-2xl flex items-center justify-center mr-4">
                <Building size={24} />
              </div>
              <div>
                <p className="text-sm font-bold text-slate-400 uppercase tracking-wider">Hotels</p>
                <p className="text-2xl font-black text-slate-900">{stats.hotels || 5}</p>
              </div>
            </div>
            
            <div className="bg-white rounded-3xl p-6 shadow-sm border border-slate-100 flex items-center">
              <div className="w-14 h-14 bg-indigo-100 text-indigo-600 rounded-2xl flex items-center justify-center mr-4">
                <BedDouble size={24} />
              </div>
              <div>
                <p className="text-sm font-bold text-slate-400 uppercase tracking-wider">Rooms</p>
                <p className="text-2xl font-black text-slate-900">24</p>
              </div>
            </div>

            <div className="bg-white rounded-3xl p-6 shadow-sm border border-slate-100 flex items-center">
              <div className="w-14 h-14 bg-green-100 text-green-600 rounded-2xl flex items-center justify-center mr-4">
                <CalendarCheck size={24} />
              </div>
              <div>
                <p className="text-sm font-bold text-slate-400 uppercase tracking-wider">Bookings</p>
                <p className="text-2xl font-black text-slate-900">12</p>
              </div>
            </div>

            <div className="bg-white rounded-3xl p-6 shadow-sm border border-slate-100 flex items-center">
              <div className="w-14 h-14 bg-purple-100 text-purple-600 rounded-2xl flex items-center justify-center mr-4">
                <Users size={24} />
              </div>
              <div>
                <p className="text-sm font-bold text-slate-400 uppercase tracking-wider">Users</p>
                <p className="text-2xl font-black text-slate-900">8</p>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-3xl p-8 shadow-sm border border-slate-100">
            <h2 className="text-xl font-bold text-slate-900 mb-6">Quick Actions</h2>
            <div className="flex gap-4">
              <button className="bg-slate-900 hover:bg-slate-800 text-white px-6 py-3 rounded-xl font-medium transition-colors">Add New Hotel</button>
              <button className="bg-slate-100 hover:bg-slate-200 text-slate-900 px-6 py-3 rounded-xl font-medium transition-colors">Manage Bookings</button>
            </div>
          </div>

        </div>
      </main>

      <Footer />
    </div>
  );
}
