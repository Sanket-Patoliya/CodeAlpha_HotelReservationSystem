import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Home, User, LogOut, Menu, X } from 'lucide-react';
import { useAuthStore } from '../store/useAuthStore';
import { motion, AnimatePresence } from 'framer-motion';

export default function Navbar() {
  const { user, isAuthenticated, logout } = useAuthStore();
  const navigate = useNavigate();
  const [isScrolled, setIsScrolled] = useState(false);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  useEffect(() => {
    const handleScroll = () => {
      setIsScrolled(window.scrollY > 20);
    };
    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, []);

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <nav className={`fixed top-0 w-full z-50 transition-all duration-300 ${isScrolled ? 'bg-white/90 backdrop-blur-md shadow-sm py-4' : 'bg-transparent py-6'}`}>
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center">
          <Link to="/" className="flex items-center gap-2 group">
            <div className="w-10 h-10 bg-primary rounded-xl flex items-center justify-center text-white transform group-hover:rotate-12 transition-all">
              <Home size={24} strokeWidth={2.5} />
            </div>
            <span className={`text-2xl font-bold tracking-tight ${isScrolled ? 'text-slate-900' : 'text-slate-900'}`}>StayNest</span>
          </Link>

          {/* Desktop Menu */}
          <div className="hidden md:flex items-center space-x-8">
            <Link to="/hotels" className="text-slate-600 hover:text-primary font-medium transition-colors">Hotels</Link>
            <Link to="/destinations" className="text-slate-600 hover:text-primary font-medium transition-colors">Destinations</Link>
            <Link to="/hotels" className="text-slate-600 hover:text-primary font-medium transition-colors">Explore</Link>
            
            {isAuthenticated() ? (
              <div className="flex items-center gap-4 border-l pl-8 border-slate-200">
                <Link to="/dashboard" className="flex items-center gap-2 text-slate-700 hover:text-primary font-medium transition-colors">
                  <div className="w-8 h-8 rounded-full bg-primary/10 text-primary flex items-center justify-center">
                    <User size={18} />
                  </div>
                  <span>{user?.name?.split(' ')[0]}</span>
                </Link>
                <button onClick={handleLogout} className="text-slate-500 hover:text-primary transition-colors p-2">
                  <LogOut size={20} />
                </button>
              </div>
            ) : (
              <div className="flex items-center gap-4 border-l pl-8 border-slate-200">
                <Link to="/login" className="text-slate-900 font-medium hover:text-primary transition-colors">Log In</Link>
                <Link to="/register" className="bg-slate-900 hover:bg-slate-800 text-white px-5 py-2.5 rounded-full font-medium transition-all shadow-md shadow-slate-900/20 hover:shadow-lg hover:-translate-y-0.5">Sign Up</Link>
              </div>
            )}
          </div>

          {/* Mobile Menu Toggle */}
          <button className="md:hidden text-slate-900 p-2" onClick={() => setMobileMenuOpen(!mobileMenuOpen)}>
            {mobileMenuOpen ? <X size={24} /> : <Menu size={24} />}
          </button>
        </div>
      </div>

      {/* Mobile Menu */}
      <AnimatePresence>
        {mobileMenuOpen && (
          <motion.div
            initial={{ opacity: 0, height: 0 }}
            animate={{ opacity: 1, height: 'auto' }}
            exit={{ opacity: 0, height: 0 }}
            className="md:hidden bg-white border-t border-slate-100 px-4 pt-2 pb-6 space-y-1 shadow-lg absolute w-full top-full left-0 overflow-hidden"
          >
            <Link to="/hotels" className="block px-3 py-3 rounded-md text-base font-medium text-slate-900 hover:bg-slate-50">Hotels</Link>
            <Link to="/destinations" className="block px-3 py-3 rounded-md text-base font-medium text-slate-900 hover:bg-slate-50">Destinations</Link>
            
            {isAuthenticated() ? (
              <>
                <div className="border-t border-slate-100 my-2 pt-2">
                  <Link to="/dashboard" className="flex items-center gap-3 px-3 py-3 rounded-md text-base font-medium text-slate-900 hover:bg-slate-50">
                    <User size={20} className="text-primary" /> Profile & Bookings
                  </Link>
                  <button onClick={handleLogout} className="w-full text-left flex items-center gap-3 px-3 py-3 rounded-md text-base font-medium text-red-600 hover:bg-red-50">
                    <LogOut size={20} /> Log Out
                  </button>
                </div>
              </>
            ) : (
              <div className="border-t border-slate-100 my-2 pt-4 flex flex-col gap-3 px-3">
                <Link to="/login" className="w-full text-center border border-slate-200 text-slate-900 py-3 rounded-xl font-medium">Log In</Link>
                <Link to="/register" className="w-full text-center bg-primary text-white py-3 rounded-xl font-medium">Sign Up</Link>
              </div>
            )}
          </motion.div>
        )}
      </AnimatePresence>
    </nav>
  );
}
