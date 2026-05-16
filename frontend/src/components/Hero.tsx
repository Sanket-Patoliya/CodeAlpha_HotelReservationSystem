import React, { useState } from 'react';
import { motion } from 'framer-motion';
import { Search, MapPin } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

export default function Hero() {
  const navigate = useNavigate();
  const [searchQuery, setSearchQuery] = useState('');

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    if (searchQuery.trim()) {
      navigate(`/hotels?city=${encodeURIComponent(searchQuery)}`);
    }
  };

  return (
    <div className="relative pt-32 pb-20 lg:pt-48 lg:pb-32 overflow-hidden min-h-[85vh] flex items-center">
      {/* Background patterns */}
      <div className="absolute top-0 left-0 w-full h-full z-0 overflow-hidden bg-secondary/30">
        <div className="absolute top-[-10%] right-[-5%] w-[600px] h-[600px] bg-primary/10 rounded-full blur-[120px]"></div>
        <div className="absolute bottom-[-10%] left-[-10%] w-[500px] h-[500px] bg-accent/10 rounded-full blur-[100px]"></div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 relative z-10 w-full">
        <div className="grid lg:grid-cols-2 gap-12 lg:gap-8 items-center">
          
          <motion.div 
            initial={{ opacity: 0, x: -30 }}
            animate={{ opacity: 1, x: 0 }}
            transition={{ duration: 0.8, ease: "easeOut" }}
            className="text-center lg:text-left"
          >
            <div className="inline-flex items-center gap-2 px-4 py-2 rounded-full bg-primary/10 text-primary font-medium text-sm mb-6">
              <span className="relative flex h-2.5 w-2.5">
                <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-primary opacity-75"></span>
                <span className="relative inline-flex rounded-full h-2.5 w-2.5 bg-primary"></span>
              </span>
              Over 10,000+ stays across India
            </div>
            
            <h1 className="text-5xl md:text-6xl lg:text-7xl font-extrabold text-slate-900 tracking-tight leading-[1.1] mb-6">
              Find your next <br/>
              <span className="text-transparent bg-clip-text bg-gradient-to-r from-primary to-rose-500">perfect stay.</span>
            </h1>
            
            <p className="text-lg md:text-xl text-slate-600 mb-10 max-w-2xl mx-auto lg:mx-0">
              Discover elegant hotels, cozy resorts, and luxury stays curated just for you. Book instantly with StayNest.
            </p>

            {/* Search Bar */}
            <form onSubmit={handleSearch} className="bg-white p-3 rounded-full shadow-xl shadow-slate-200/50 flex flex-col md:flex-row items-center border border-slate-100 max-w-3xl mx-auto lg:mx-0 gap-3 md:gap-0">
              <div className="flex-1 flex items-center w-full px-4 py-2 md:py-0 border-b md:border-b-0 md:border-r border-slate-100">
                <MapPin className="text-primary mr-3" size={24} />
                <div className="w-full text-left">
                  <label className="block text-xs font-bold text-slate-800 uppercase tracking-wider">Location</label>
                  <input 
                    type="text" 
                    placeholder="Where are you going?" 
                    className="w-full text-slate-600 outline-none placeholder:text-slate-400 bg-transparent"
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                  />
                </div>
              </div>
              
              <button type="submit" className="w-full md:w-auto bg-primary hover:bg-primary/90 text-white p-4 rounded-full flex items-center justify-center transition-all shadow-md shadow-primary/30">
                <Search size={24} />
                <span className="ml-2 md:hidden font-semibold">Search Hotels</span>
              </button>
            </form>
          </motion.div>

          <motion.div 
            initial={{ opacity: 0, scale: 0.9 }}
            animate={{ opacity: 1, scale: 1 }}
            transition={{ duration: 0.8, delay: 0.2, ease: "easeOut" }}
            className="hidden lg:block relative"
          >
            <div className="relative w-full aspect-[4/5] rounded-[2rem] overflow-hidden shadow-2xl">
              <img 
                src="https://images.unsplash.com/photo-1566073771259-6a8506099945?q=80&w=2000&auto=format&fit=crop" 
                alt="Luxury Hotel" 
                className="w-full h-full object-cover"
              />
              <div className="absolute inset-0 bg-gradient-to-t from-black/50 to-transparent"></div>
              
              <div className="absolute bottom-8 left-8 right-8 bg-white/90 backdrop-blur-md p-6 rounded-2xl flex items-center justify-between shadow-xl">
                <div>
                  <h3 className="font-bold text-slate-900 text-lg">Grand Resort</h3>
                  <p className="text-slate-500 text-sm flex items-center mt-1"><MapPin size={14} className="mr-1" /> Kerala, India</p>
                </div>
                <div className="bg-primary text-white font-bold px-4 py-2 rounded-xl">
                  ₹4,500 <span className="text-sm font-normal opacity-80">/night</span>
                </div>
              </div>
            </div>
          </motion.div>
        </div>
      </div>
    </div>
  );
}
