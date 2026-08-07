import { useEffect, useState } from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import Navbar from '../components/Navbar';
import Footer from '../components/Footer';
import { MapPin, Star, Filter, Loader2 } from 'lucide-react';
import * as hotelService from '../services/hotelService';
import { motion } from 'framer-motion';
import { toast } from 'sonner';
import HotelImage from '../components/HotelImage';
import { ROOM_CATEGORIES } from '../constants/roomTypes';
import { getApiErrorMessage } from '../utils/apiError';

export default function HotelList() {
  const [searchParams, setSearchParams] = useSearchParams();
  const cityQuery = searchParams.get('city') || '';
  const roomTypeQuery = searchParams.get('roomType') || '';
  const minPriceQuery = searchParams.get('minPrice') || '';
  const maxPriceQuery = searchParams.get('maxPrice') || '';
  const minRatingQuery = searchParams.get('minRating') || '';

  const [hotels, setHotels] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [priceMin, setPriceMin] = useState(minPriceQuery);
  const [priceMax, setPriceMax] = useState(maxPriceQuery);

  useEffect(() => {
    setPriceMin(minPriceQuery);
    setPriceMax(maxPriceQuery);
  }, [minPriceQuery, maxPriceQuery]);

  useEffect(() => {
    const fetchHotels = async () => {
      setIsLoading(true);
      try {
        const hasPriceOrRating = minPriceQuery || maxPriceQuery || minRatingQuery;
        let list;

        if (roomTypeQuery && !hasPriceOrRating) {
          const params = {};
          if (cityQuery) params.city = cityQuery;
          if (roomTypeQuery) params.roomType = roomTypeQuery;
          list = await hotelService.searchHotelsByAvailability(params);
        } else {
          const params = { size: 100, sort: 'id' };
          if (cityQuery) params.city = cityQuery;
          if (minPriceQuery) params.minPrice = minPriceQuery;
          if (maxPriceQuery) params.maxPrice = maxPriceQuery;
          if (minRatingQuery) params.minRating = minRatingQuery;
          list = await hotelService.getHotels(params);
        }

        setHotels(Array.isArray(list) ? list : []);
      } catch (error) {
        console.error('Failed to fetch hotels', error);
        toast.error(getApiErrorMessage(error, 'Could not load hotels. Make sure the backend is running.'));
      } finally {
        setIsLoading(false);
      }
    };
    fetchHotels();
  }, [cityQuery, roomTypeQuery, minPriceQuery, maxPriceQuery, minRatingQuery]);

  const handleSearch = (e) => {
    e.preventDefault();
    const formData = new FormData(e.currentTarget);
    const city = formData.get('city')?.trim();
    const next = new URLSearchParams();
    if (city) next.set('city', city);
    if (roomTypeQuery) next.set('roomType', roomTypeQuery);
    if (minPriceQuery) next.set('minPrice', minPriceQuery);
    if (maxPriceQuery) next.set('maxPrice', maxPriceQuery);
    if (minRatingQuery) next.set('minRating', minRatingQuery);
    setSearchParams(next);
  };

  const setRoomTypeFilter = (type) => {
    const next = new URLSearchParams();
    if (cityQuery) next.set('city', cityQuery);
    if (type) next.set('roomType', type);
    if (minPriceQuery) next.set('minPrice', minPriceQuery);
    if (maxPriceQuery) next.set('maxPrice', maxPriceQuery);
    if (minRatingQuery) next.set('minRating', minRatingQuery);
    setSearchParams(next);
  };

  const applyPriceFilter = () => {
    const next = new URLSearchParams();
    if (cityQuery) next.set('city', cityQuery);
    if (roomTypeQuery) next.set('roomType', roomTypeQuery);
    if (priceMin) next.set('minPrice', priceMin);
    if (priceMax) next.set('maxPrice', priceMax);
    if (minRatingQuery) next.set('minRating', minRatingQuery);
    setSearchParams(next);
  };

  return (
    <div className="bg-secondary/20 min-h-screen font-sans">
      <Navbar />
      
      <main className="pt-32 pb-24">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          
          <div className="bg-white rounded-3xl shadow-sm border border-slate-100 p-6 mb-10 flex flex-col md:flex-row items-center justify-between gap-4">
            <div>
              <h1 className="text-2xl font-bold text-slate-900">
                {cityQuery ? `Hotels in ${cityQuery}` : 'All Hotels'}
              </h1>
              <p className="text-slate-500 text-sm mt-1">{hotels.length} properties found</p>
            </div>
            
            <form onSubmit={handleSearch} className="flex w-full md:w-auto gap-2">
              <div className="relative flex-1 md:w-64">
                <MapPin className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input 
                  type="text" 
                  name="city"
                  defaultValue={cityQuery}
                  placeholder="Search by city..." 
                  className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-slate-200 focus:border-primary focus:ring-2 focus:ring-primary/20 outline-none"
                />
              </div>
              <button type="submit" className="bg-primary hover:bg-primary/90 text-white px-6 py-2.5 rounded-xl font-medium transition-colors">
                Search
              </button>
            </form>
          </div>

          <div className="flex flex-col lg:flex-row gap-8">
            <div className="w-full lg:w-64 shrink-0">
              <div className="bg-white rounded-3xl shadow-sm border border-slate-100 p-6 sticky top-32">
                <div className="flex items-center gap-2 mb-6 pb-4 border-b border-slate-100">
                  <Filter size={20} className="text-primary" />
                  <h3 className="font-bold text-slate-900">Filters</h3>
                </div>
                
                <div className="space-y-6">
                  <div>
                    <h4 className="font-medium text-slate-900 mb-3 text-sm">Price Range (₹/night)</h4>
                    <div className="flex gap-2 items-center mb-2">
                      <input
                        type="number"
                        min="0"
                        placeholder="Min"
                        value={priceMin}
                        onChange={(e) => setPriceMin(e.target.value)}
                        className="w-full px-3 py-2 rounded-lg border border-slate-200 text-sm outline-none focus:border-primary"
                      />
                      <span className="text-slate-400">-</span>
                      <input
                        type="number"
                        min="0"
                        placeholder="Max"
                        value={priceMax}
                        onChange={(e) => setPriceMax(e.target.value)}
                        className="w-full px-3 py-2 rounded-lg border border-slate-200 text-sm outline-none focus:border-primary"
                      />
                    </div>
                    <button
                      type="button"
                      onClick={applyPriceFilter}
                      className="w-full text-sm font-semibold text-primary hover:underline"
                    >
                      Apply price filter
                    </button>
                  </div>

                  <div>
                    <h4 className="font-medium text-slate-900 mb-3 text-sm">Room category</h4>
                    <div className="space-y-2">
                      {ROOM_CATEGORIES.map((cat) => (
                        <button
                          key={cat.label}
                          type="button"
                          onClick={() => setRoomTypeFilter(cat.value)}
                          className={`w-full text-left px-3 py-2 rounded-xl text-sm font-medium transition-colors ${
                            roomTypeQuery === cat.value
                              ? 'bg-primary text-white'
                              : 'bg-slate-50 text-slate-700 hover:bg-slate-100'
                          }`}
                        >
                          {cat.label}
                        </button>
                      ))}
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div className="flex-1">
              {isLoading ? (
                <div className="flex justify-center items-center h-64">
                  <Loader2 className="animate-spin text-primary" size={40} />
                </div>
              ) : hotels.length === 0 ? (
                <div className="bg-white rounded-3xl p-12 text-center border border-slate-100">
                  <div className="w-20 h-20 bg-slate-50 rounded-full flex items-center justify-center mx-auto mb-4">
                    <MapPin size={32} className="text-slate-400" />
                  </div>
                  <h3 className="text-xl font-bold text-slate-900 mb-2">No hotels found</h3>
                  <p className="text-slate-500">Try adjusting your search criteria or looking in a different city.</p>
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-6">
                  {hotels.map((hotel, index) => (
                    <motion.div 
                      key={hotel.id}
                      initial={{ opacity: 0, y: 20 }}
                      animate={{ opacity: 1, y: 0 }}
                      transition={{ duration: 0.4, delay: index * 0.1 }}
                    >
                      <Link to={`/hotel/${hotel.id}`} className="block bg-white rounded-3xl overflow-hidden border border-slate-100 hover:shadow-xl hover:-translate-y-1 transition-all duration-300 group">
                        <div className="relative aspect-[4/3] overflow-hidden">
                          <HotelImage
                            hotel={hotel}
                            alt={hotel.name}
                            className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                          />
                          <div className="absolute top-4 right-4 bg-white/90 backdrop-blur-sm px-2 py-1 rounded-lg flex items-center gap-1 text-sm font-bold shadow-sm">
                            <Star size={14} className="text-amber-400 fill-amber-400" />
                            {hotel.rating || 'New'}
                          </div>
                        </div>
                        <div className="p-5">
                          <div className="flex items-start justify-between mb-2">
                            <h3 className="font-bold text-lg text-slate-900 line-clamp-1">{hotel.name}</h3>
                          </div>
                          <div className="flex items-center text-slate-500 text-sm mb-4">
                            <MapPin size={14} className="mr-1 shrink-0" />
                            <span className="line-clamp-1">{hotel.address}, {hotel.city}</span>
                          </div>
                          <div className="pt-4 border-t border-slate-100 flex items-center justify-between">
                            <span className="text-sm font-medium text-primary hover:underline">View details</span>
                          </div>
                        </div>
                      </Link>
                    </motion.div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      </main>

      <Footer />
    </div>
  );
}
