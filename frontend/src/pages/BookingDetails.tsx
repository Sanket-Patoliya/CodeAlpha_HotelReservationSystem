import { useEffect, useState } from 'react'
import { useNavigate, useParams, Link } from 'react-router-dom'
import Navbar from '../components/Navbar'
import Footer from '../components/Footer'
import RoomTypeBadge from '../components/RoomTypeBadge'
import { useAuthStore } from '../store/useAuthStore'
import { api } from '../services/api'
import { getApiErrorMessage } from '../lib/apiError'
import type { ReservationDetail } from '../types/booking'
import { format } from 'date-fns'
import { toast } from 'sonner'
import {
  ArrowLeft,
  Calendar,
  MapPin,
  CreditCard,
  Loader2,
  XCircle,
  CheckCircle2,
  Building2,
} from 'lucide-react'

export default function BookingDetails() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { isAuthenticated } = useAuthStore()
  const [booking, setBooking] = useState<ReservationDetail | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [isCancelling, setIsCancelling] = useState(false)

  useEffect(() => {
    if (!isAuthenticated()) {
      navigate('/login')
      return
    }

    const load = async () => {
      try {
        const res = await api.get<ReservationDetail>(`/reservations/${id}/details`)
        setBooking(res.data)
      } catch (error) {
        toast.error(getApiErrorMessage(error, 'Could not load booking details'))
        navigate('/dashboard')
      } finally {
        setIsLoading(false)
      }
    }
    if (id) load()
  }, [id, isAuthenticated, navigate])

  const handleCancel = async () => {
    if (!booking || !confirm('Cancel this reservation? The room will become available again.')) return
    setIsCancelling(true)
    try {
      const res = await api.put<ReservationDetail>(`/reservations/${booking.id}/cancel`)
      setBooking(res.data)
      toast.success('Booking cancelled successfully')
    } catch (error) {
      toast.error(getApiErrorMessage(error, 'Failed to cancel booking'))
    } finally {
      setIsCancelling(false)
    }
  }

  if (isLoading) {
    return (
      <div className="min-h-screen bg-slate-50 flex flex-col">
        <Navbar />
        <div className="flex-1 flex justify-center items-center">
          <Loader2 className="animate-spin text-primary" size={40} />
        </div>
      </div>
    )
  }

  if (!booking) return null

  const canCancel = booking.status === 'PENDING' || booking.status === 'CONFIRMED'

  return (
    <div className="bg-slate-50 min-h-screen font-sans">
      <Navbar />

      <main className="pt-32 pb-24">
        <div className="max-w-3xl mx-auto px-4 sm:px-6 lg:px-8">
          <Link
            to="/dashboard"
            className="inline-flex items-center text-slate-500 hover:text-primary mb-8 font-medium transition-colors"
          >
            <ArrowLeft size={18} className="mr-2" /> Back to my bookings
          </Link>

          <div className="bg-white rounded-3xl shadow-sm border border-slate-100 overflow-hidden">
            <div className="bg-gradient-to-r from-primary to-rose-500 px-8 py-6 text-white">
              <div className="flex justify-between items-start gap-4">
                <div>
                  <p className="text-white/80 text-sm font-medium mb-1">Booking confirmation</p>
                  <h1 className="text-2xl md:text-3xl font-bold">#{booking.id}</h1>
                </div>
                <span
                  className={`px-4 py-1.5 rounded-full text-sm font-bold ${
                    booking.status === 'CONFIRMED'
                      ? 'bg-white/20 text-white'
                      : booking.status === 'CANCELLED'
                        ? 'bg-red-500/30 text-white'
                        : 'bg-amber-400/30 text-white'
                  }`}
                >
                  {booking.status}
                </span>
              </div>
            </div>

            <div className="p-8 space-y-8">
              <section>
                <div className="flex items-center gap-2 text-slate-400 text-xs font-bold uppercase mb-3">
                  <Building2 size={16} /> Hotel
                </div>
                <h2 className="text-xl font-bold text-slate-900">{booking.hotelName}</h2>
                <p className="text-slate-500 flex items-center mt-1">
                  <MapPin size={16} className="mr-1 shrink-0 text-primary" />
                  {booking.hotelAddress}, {booking.hotelCity}
                </p>
              </section>

              <section className="flex flex-wrap items-center gap-3">
                <RoomTypeBadge type={booking.roomType} />
                <span className="text-slate-500 text-sm">
                  ₹{booking.roomPricePerNight}/night · up to {booking.roomCapacity} guests
                </span>
              </section>

              <div className="grid sm:grid-cols-2 gap-4">
                <div className="bg-slate-50 rounded-2xl p-5">
                  <p className="text-xs font-bold text-slate-400 uppercase mb-2">Check-in</p>
                  <p className="font-bold text-slate-900 flex items-center gap-2">
                    <Calendar size={18} className="text-primary" />
                    {format(new Date(booking.checkInDate), 'EEEE, MMM d, yyyy')}
                  </p>
                </div>
                <div className="bg-slate-50 rounded-2xl p-5">
                  <p className="text-xs font-bold text-slate-400 uppercase mb-2">Check-out</p>
                  <p className="font-bold text-slate-900 flex items-center gap-2">
                    <Calendar size={18} className="text-primary" />
                    {format(new Date(booking.checkOutDate), 'EEEE, MMM d, yyyy')}
                  </p>
                </div>
              </div>

              <section className="border-t border-slate-100 pt-6">
                <h3 className="font-bold text-slate-900 mb-4 flex items-center gap-2">
                  <CreditCard size={20} className="text-primary" /> Payment (simulated)
                </h3>
                {booking.paid ? (
                  <div className={`border rounded-2xl p-5 space-y-2 ${booking.paymentStatus === 'REFUNDED' ? 'bg-slate-50 border-slate-200' : 'bg-green-50 border-green-100'}`}>
                    <div className={`flex items-center gap-2 font-bold ${booking.paymentStatus === 'REFUNDED' ? 'text-slate-700' : 'text-green-700'}`}>
                      {booking.paymentStatus === 'REFUNDED' ? (
                        <><XCircle size={20} /> Payment refunded</>
                      ) : (
                        <><CheckCircle2 size={20} /> Payment successful</>
                      )}
                    </div>
                    <p className="text-sm text-slate-600">
                      Transaction ID: <span className="font-mono">{booking.transactionId}</span>
                    </p>
                    <p className="text-sm text-slate-600">
                      Method: {booking.paymentMethod?.replace('_', ' ')} · ₹{booking.paymentAmount}
                    </p>
                    {booking.paymentDate && (
                      <p className="text-sm text-slate-500">
                        Paid on {format(new Date(booking.paymentDate), 'MMM d, yyyy h:mm a')}
                      </p>
                    )}
                  </div>
                ) : (
                  <div className="bg-amber-50 border border-amber-100 rounded-2xl p-5">
                    <p className="text-amber-800 font-medium">Payment pending</p>
                    <p className="text-sm text-slate-600 mt-1">Complete payment to confirm your stay.</p>
                    {booking.status === 'PENDING' && (
                      <button
                        type="button"
                        onClick={() => navigate(`/book/${booking.roomId}`)}
                        className="mt-4 text-sm font-bold text-primary hover:underline"
                      >
                        Pay now →
                      </button>
                    )}
                  </div>
                )}
              </section>

              <div className="flex justify-between items-center border-t border-slate-100 pt-6">
                <div>
                  <p className="text-sm text-slate-500">
                    {booking.nights} night{booking.nights !== 1 ? 's' : ''} total
                  </p>
                  <p className="text-3xl font-black text-slate-900">₹{booking.totalPrice}</p>
                </div>
                {canCancel && (
                  <button
                    type="button"
                    onClick={handleCancel}
                    disabled={isCancelling}
                    className="flex items-center gap-2 px-5 py-3 rounded-xl border-2 border-red-200 text-red-600 font-semibold hover:bg-red-50 transition-colors disabled:opacity-50"
                  >
                    {isCancelling ? (
                      <Loader2 className="animate-spin" size={18} />
                    ) : (
                      <XCircle size={18} />
                    )}
                    Cancel booking
                  </button>
                )}
              </div>
            </div>
          </div>
        </div>
      </main>

      <Footer />
    </div>
  )
}
