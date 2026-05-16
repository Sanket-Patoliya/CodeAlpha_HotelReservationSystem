import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import Footer from '../components/Footer';
import { useAuthStore } from '../store/useAuthStore';
import { api } from '../services/api';
import { toast } from 'sonner';
import { ArrowLeft, Calendar, CreditCard, CheckCircle, Loader2 } from 'lucide-react';
import SafeImage from '../components/SafeImage';
import { getRoomImageUrl } from '../lib/hotelImages';

export default function Booking() {
  const { roomId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  
  const [room, setRoom] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isProcessing, setIsProcessing] = useState(false);
  const [isSuccess, setIsSuccess] = useState(false);
  
  const [checkIn, setCheckIn] = useState('');
  const [checkOut, setCheckOut] = useState('');
  const [paymentMethod, setPaymentMethod] = useState<'CREDIT_CARD' | 'DEBIT_CARD' | 'UPI' | 'NET_BANKING'>('CREDIT_CARD');

  useEffect(() => {
    const fetchRoom = async () => {
      try {
        const response = await api.get(`/rooms/${roomId}`);
        setRoom(response.data);
      } catch (error) {
        toast.error("Could not load room details");
        navigate(-1);
      } finally {
        setIsLoading(false);
      }
    };
    if (roomId) fetchRoom();
  }, [roomId, navigate]);

  const calculateTotal = () => {
    if (!checkIn || !checkOut || !room) return 0;
    const start = new Date(checkIn);
    const end = new Date(checkOut);
    const nights = Math.ceil((end.getTime() - start.getTime()) / (1000 * 3600 * 24));
    return nights > 0 ? nights * room.price : 0;
  };

  const handleBooking = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!checkIn || !checkOut) {
      toast.error("Please select check-in and check-out dates");
      return;
    }
    
    if (new Date(checkIn) >= new Date(checkOut)) {
      toast.error("Check-out date must be after check-in date");
      return;
    }

    setIsProcessing(true);
    try {
      // Step 1: Create Reservation
      const resPayload = {
        checkInDate: checkIn,
        checkOutDate: checkOut,
      };
      const resResponse = await api.post(
        `/reservations/book/user/${user?.id}/room/${roomId}`,
        resPayload
      );
      const reservationId = resResponse.data.id;

      // Step 2: Process Payment
      const payPayload = {
        reservationId,
        method: paymentMethod
      };
      await api.post('/payments', payPayload);

      setIsSuccess(true);
      toast.success("Booking confirmed successfully!");
    } catch (error: any) {
      toast.error(error.response?.data?.message || "Failed to process booking");
    } finally {
      setIsProcessing(false);
    }
  };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-secondary/20 flex flex-col">
        <Navbar />
        <div className="flex-1 flex justify-center items-center">
          <Loader2 className="animate-spin text-primary" size={40} />
        </div>
      </div>
    );
  }

  if (isSuccess) {
    return (
      <div className="min-h-screen bg-secondary/20 flex flex-col">
        <Navbar />
        <div className="flex-1 flex flex-col justify-center items-center p-4">
          <div className="bg-white rounded-3xl p-10 max-w-md w-full text-center shadow-xl border border-slate-100">
            <div className="w-24 h-24 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-6">
              <CheckCircle size={48} className="text-green-500" />
            </div>
            <h2 className="text-3xl font-bold text-slate-900 mb-4">Payment Successful!</h2>
            <p className="text-slate-500 mb-8">Your reservation has been confirmed. A confirmation email has been sent to {user?.email}.</p>
            <button onClick={() => navigate('/dashboard')} className="w-full bg-primary hover:bg-primary/90 text-white font-bold py-3.5 rounded-xl transition-all">
              View My Bookings
            </button>
          </div>
        </div>
        <Footer />
      </div>
    );
  }

  return (
    <div className="bg-slate-50 min-h-screen font-sans">
      <Navbar />
      
      <main className="pt-32 pb-24">
        <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
          
          <button onClick={() => navigate(-1)} className="flex items-center text-slate-500 hover:text-primary mb-8 transition-colors font-medium">
            <ArrowLeft size={18} className="mr-2" /> Back to hotel
          </button>

          <h1 className="text-3xl font-extrabold text-slate-900 mb-8">Confirm your booking</h1>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            <div className="md:col-span-2 space-y-8">
              {/* Dates */}
              <div className="bg-white rounded-3xl p-8 shadow-sm border border-slate-100">
                <h3 className="text-xl font-bold text-slate-900 mb-6 flex items-center"><Calendar className="mr-2 text-primary" /> Select Dates</h3>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm font-medium text-slate-700 mb-2">Check-in</label>
                    <input 
                      type="date" 
                      className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:border-primary outline-none"
                      value={checkIn}
                      onChange={(e) => setCheckIn(e.target.value)}
                      min={new Date().toISOString().split('T')[0]}
                    />
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-slate-700 mb-2">Check-out</label>
                    <input 
                      type="date" 
                      className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:border-primary outline-none"
                      value={checkOut}
                      onChange={(e) => setCheckOut(e.target.value)}
                      min={checkIn || new Date().toISOString().split('T')[0]}
                    />
                  </div>
                </div>
              </div>

              {/* Payment Info */}
              <div className="bg-white rounded-3xl p-8 shadow-sm border border-slate-100">
                <h3 className="text-xl font-bold text-slate-900 mb-6 flex items-center"><CreditCard className="mr-2 text-primary" /> Payment Method</h3>
                <div className="space-y-4">
                  <label className={`flex items-center p-4 rounded-xl border cursor-pointer transition-all ${paymentMethod === 'CREDIT_CARD' ? 'border-primary bg-primary/5 ring-1 ring-primary' : 'border-slate-200 hover:border-primary/50'}`}>
                    <input type="radio" name="payment" value="CREDIT_CARD" checked={paymentMethod === 'CREDIT_CARD'} onChange={(e) => setPaymentMethod(e.target.value as typeof paymentMethod)} className="w-4 h-4 text-primary focus:ring-primary" />
                    <span className="ml-3 font-medium text-slate-900">Credit Card</span>
                  </label>
                  <label className={`flex items-center p-4 rounded-xl border cursor-pointer transition-all ${paymentMethod === 'UPI' ? 'border-primary bg-primary/5 ring-1 ring-primary' : 'border-slate-200 hover:border-primary/50'}`}>
                    <input type="radio" name="payment" value="UPI" checked={paymentMethod === 'UPI'} onChange={(e) => setPaymentMethod(e.target.value as typeof paymentMethod)} className="w-4 h-4 text-primary focus:ring-primary" />
                    <span className="ml-3 font-medium text-slate-900">UPI</span>
                  </label>
                </div>
                
                {paymentMethod === 'CREDIT_CARD' && (
                  <div className="mt-6 space-y-4">
                    <input type="text" placeholder="Card Number (Simulated)" className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:border-primary outline-none" defaultValue="4111 1111 1111 1111" />
                    <div className="grid grid-cols-2 gap-4">
                      <input type="text" placeholder="MM/YY" className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:border-primary outline-none" defaultValue="12/26" />
                      <input type="text" placeholder="CVC" className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:border-primary outline-none" defaultValue="123" />
                    </div>
                  </div>
                )}
              </div>
            </div>

            {/* Price Summary */}
            <div className="md:col-span-1">
              <div className="bg-white rounded-3xl p-8 shadow-sm border border-slate-100 sticky top-32">
                <div className="flex gap-4 mb-6 pb-6 border-b border-slate-100">
                  <div className="w-20 h-20 bg-slate-100 rounded-xl overflow-hidden shrink-0">
                    <SafeImage src={getRoomImageUrl(room?.id)} className="w-full h-full object-cover" alt="Room" />
                  </div>
                  <div>
                    <h4 className="font-bold text-slate-900 capitalize text-lg">{room?.type?.toLowerCase()} Room</h4>
                    <p className="text-slate-500 text-sm">{room?.capacity} Guests</p>
                  </div>
                </div>

                <h3 className="text-xl font-bold text-slate-900 mb-6">Price Details</h3>
                
                <div className="space-y-4 mb-6">
                  <div className="flex justify-between text-slate-600">
                    <span>₹{room?.price} x {checkIn && checkOut ? Math.ceil((new Date(checkOut).getTime() - new Date(checkIn).getTime()) / (1000 * 3600 * 24)) : 0} nights</span>
                    <span>₹{calculateTotal()}</span>
                  </div>
                  <div className="flex justify-between text-slate-600">
                    <span>Taxes & Fees</span>
                    <span>₹{calculateTotal() > 0 ? 45 : 0}</span>
                  </div>
                </div>
                
                <div className="pt-6 border-t border-slate-100 mb-8 flex justify-between items-center">
                  <span className="text-lg font-bold text-slate-900">Total (INR)</span>
                  <span className="text-2xl font-black text-slate-900">₹{calculateTotal() > 0 ? calculateTotal() + 45 : 0}</span>
                </div>

                <button 
                  onClick={handleBooking}
                  disabled={isProcessing || calculateTotal() === 0}
                  className="w-full bg-primary hover:bg-primary/90 text-white font-bold py-4 rounded-xl transition-all disabled:opacity-50 disabled:cursor-not-allowed flex justify-center items-center shadow-lg shadow-primary/30"
                >
                  {isProcessing ? <Loader2 className="animate-spin" size={24} /> : 'Confirm & Pay'}
                </button>
              </div>
            </div>
          </div>
        </div>
      </main>

      <Footer />
    </div>
  );
}
