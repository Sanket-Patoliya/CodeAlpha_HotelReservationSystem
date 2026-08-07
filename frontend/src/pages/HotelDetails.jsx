import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import Footer from '../components/Footer';
import { MapPin, Star, Users, Check, ArrowLeft } from 'lucide-react';
import * as hotelService from '../services/hotelService';
import * as roomService from '../services/roomService';
import { useAuth } from '../context/AuthContext';
import { toast } from 'sonner';
import { motion } from 'framer-motion';
import HotelImage from '../components/HotelImage';
import SafeImage from '../components/SafeImage';
import RoomTypeBadge from '../components/RoomTypeBadge';
import { GALLERY_IMAGES, getRoomImageUrl } from '../utils/hotelImages';
import { ROOM_CATEGORIES } from '../constants/roomTypes';
import { getApiErrorMessage } from '../utils/apiError';

export default function HotelDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();

  const [hotel, setHotel] = useState(null);
  const [rooms, setRooms] = useState([]);
  const [roomTypeFilter, setRoomTypeFilter] = useState('');
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const fetchDetails = async () => {
      setIsLoading(true);
      try {
        const hotelData = await hotelService.getHotelById(id);
        setHotel(hotelData);
        const params = roomTypeFilter ? { type: roomTypeFilter } : {};
        const roomsData = await roomService.getAvailableRoomsByHotelId(id, params);
        setRooms(Array.isArray(roomsData) ? roomsData : []);
      } catch (error) {
        console.error('Failed to fetch details', error);
        toast.error(getApiErrorMessage(error, 'Could not load hotel details'));
      } finally {
        setIsLoading(false);
      }
    };
    if (id) fetchDetails();
  }, [id, roomTypeFilter]);

  if (isLoading) {
    return (
      <div className="min-h-screen bg-secondary/20 flex flex-col">
        <Navbar />
        <div className="flex-1 flex justify-center items-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary" />
        </div>
      </div>
    );
  }

  if (!hotel) return <motion.div className="text-center py-20">Hotel not found</motion.div>;

  return (
    <motion.div className="bg-slate-50 min-h-screen font-sans">
      <Navbar />

      <main className="pt-24 pb-24">
        <motion.div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">

          <button type="button" onClick={() => navigate(-1)} className="flex items-center text-slate-500 hover:text-primary mb-6 transition-colors font-medium">
            <ArrowLeft size={18} className="mr-2" /> Back to search
          </button>

          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-10 h-[50vh] min-h-[400px] rounded-[2rem] overflow-hidden"
          >
            <motion.div className="md:col-span-2 md:row-span-2 h-full">
              <HotelImage hotel={hotel} className="w-full h-full object-cover hover:scale-105 transition-transform duration-700" alt={hotel.name} />
            </motion.div>
            {GALLERY_IMAGES.map((src, index) => (
              <motion.div
                key={src}
                className={`hidden md:block h-full${index === GALLERY_IMAGES.length - 1 ? ' relative' : ''}`}
              >
                <SafeImage
                  src={src}
                  className="w-full h-full object-cover hover:scale-105 transition-transform duration-700"
                  alt={`${hotel.name} gallery ${index + 1}`}
                />
                {index === GALLERY_IMAGES.length - 1 && (
                  <motion.div className="absolute inset-0 bg-black/40 flex items-center justify-center cursor-pointer hover:bg-black/50 transition-colors">
                    <span className="text-white font-bold text-lg">View all photos</span>
                  </motion.div>
                )}
              </motion.div>
            ))}
          </motion.div>

          <motion.div className="grid grid-cols-1 lg:grid-cols-3 gap-10">
            <motion.div className="lg:col-span-2 space-y-10">
              <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} transition={{ delay: 0.2 }}>
                <motion.div className="flex justify-between items-start mb-4">
                  <motion.div>
                    <h1 className="text-4xl font-extrabold text-slate-900 tracking-tight">{hotel.name}</h1>
                    <motion.div className="flex items-center text-slate-500 mt-2 text-lg">
                      <MapPin size={18} className="mr-1 text-primary" />
                      {hotel.address}, {hotel.city}
                    </motion.div>
                  </motion.div>
                  <motion.div className="flex flex-col items-end">
                    <motion.div className="flex items-center gap-1 bg-amber-50 text-amber-600 px-3 py-1.5 rounded-xl font-bold text-lg border border-amber-100">
                      <Star fill="currentColor" size={20} />
                      {hotel.rating || '5.0'}
                    </motion.div>
                  </motion.div>
                </motion.div>

                <motion.div className="prose prose-slate max-w-none mt-6 text-slate-600 text-lg leading-relaxed">
                  <p>{hotel.description || 'Experience unparalleled luxury and comfort at our exquisite property. Perfectly located for exploring the city while providing a peaceful retreat.'}</p>
                </motion.div>
              </motion.div>

              <motion.div>
                <motion.div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
                  <h3 className="text-2xl font-bold text-slate-900">Available Rooms</h3>
                  <motion.div className="flex flex-wrap gap-2">
                    {ROOM_CATEGORIES.map((cat) => (
                      <button
                        key={cat.label}
                        type="button"
                        onClick={() => setRoomTypeFilter(cat.value)}
                        className={`px-4 py-2 rounded-full text-sm font-semibold transition-colors ${
                          roomTypeFilter === cat.value
                            ? 'bg-primary text-white'
                            : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
                        }`}
                      >
                        {cat.label}
                      </button>
                    ))}
                  </motion.div>
                </motion.div>
                {rooms.length === 0 ? (
                  <motion.div className="bg-slate-100 rounded-2xl p-6 text-center text-slate-500">No rooms currently available</motion.div>
                ) : (
                  <motion.div className="space-y-4">
                    {rooms.map((room) => (
                      <motion.div key={room.id} className="bg-white border border-slate-100 rounded-3xl p-6 flex flex-col sm:flex-row gap-6 items-center shadow-sm hover:shadow-md transition-shadow">
                        <motion.div className="w-full sm:w-48 h-32 bg-slate-100 rounded-2xl overflow-hidden shrink-0">
                          <SafeImage src={getRoomImageUrl(room.id)} className="w-full h-full object-cover" alt={`${room.type} room`} />
                        </motion.div>
                        <motion.div className="flex-1 w-full">
                          <motion.div className="flex items-center gap-2 mb-1">
                            <h4 className="text-xl font-bold text-slate-900 capitalize">{room.type.toLowerCase()} Room</h4>
                            <RoomTypeBadge type={room.type} />
                          </motion.div>
                          <motion.div className="flex gap-4 mt-2 text-sm text-slate-500">
                            <span className="flex items-center"><Users size={16} className="mr-1" /> Max {room.capacity} Guests</span>
                            <span className="flex items-center"><Check size={16} className="mr-1 text-green-500" /> Free Wifi</span>
                          </motion.div>
                        </motion.div>
                        <motion.div className="w-full sm:w-auto text-right border-t sm:border-t-0 sm:border-l border-slate-100 pt-4 sm:pt-0 sm:pl-6 shrink-0 flex flex-row sm:flex-col items-center sm:items-end justify-between">
                          <motion.div className="text-2xl font-bold text-slate-900 mb-2">
                            ₹{room.price}<span className="text-sm text-slate-500 font-normal">/night</span>
                          </motion.div>
                          <button
                            type="button"
                            onClick={() => {
                              if (!isAuthenticated()) {
                                toast.error('Please login to book a room');
                                navigate('/login', { state: { from: `/book/${room.id}` } });
                              } else {
                                navigate(`/book/${room.id}`);
                              }
                            }}
                            className="bg-slate-900 hover:bg-slate-800 text-white px-6 py-2.5 rounded-xl font-medium transition-colors"
                          >
                            Book Now
                          </button>
                        </motion.div>
                      </motion.div>
                    ))}
                  </motion.div>
                )}
              </motion.div>
            </motion.div>

            <motion.div className="lg:col-span-1">
              <motion.div className="bg-white border border-slate-100 rounded-3xl p-8 sticky top-32 shadow-sm">
                <h3 className="text-xl font-bold text-slate-900 mb-6">Property Highlights</h3>
                <ul className="space-y-4">
                  {[
                    'Excellent Location',
                    'Free Cancellation available',
                    '24/7 Front Desk',
                    'Swimming Pool',
                    'Spa & Wellness Center',
                    'Airport Shuttle',
                  ].map((highlight) => (
                    <li key={highlight} className="flex items-start text-slate-600">
                      <Check size={20} className="mr-3 text-primary shrink-0 mt-0.5" />
                      <span>{highlight}</span>
                    </li>
                  ))}
                </ul>

                <motion.div className="mt-8 pt-8 border-t border-slate-100">
                  <p className="text-sm text-slate-500 mb-4">Need help with booking?</p>
                  <button type="button" className="w-full border-2 border-slate-200 text-slate-900 font-bold py-3 rounded-xl hover:border-slate-900 transition-colors">
                    Contact Host
                  </button>
                </motion.div>
              </motion.div>
            </motion.div>
          </motion.div>
        </motion.div>
      </main>

      <Footer />
    </motion.div>
  );
}
