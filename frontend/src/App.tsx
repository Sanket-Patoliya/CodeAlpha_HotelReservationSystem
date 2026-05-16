import { BrowserRouter as Router, Routes, Route } from 'react-router-dom'
import { Toaster } from 'sonner'
import Login from './pages/Login'
import Register from './pages/Register'
import Home from './pages/Home'
import HotelList from './pages/HotelList'
import HotelDetails from './pages/HotelDetails'
import Booking from './pages/Booking'
import BookingDetails from './pages/BookingDetails'
import Dashboard from './pages/Dashboard'
import AdminDashboard from './pages/AdminDashboard'

function App() {
  return (
    <Router>
      <div className="min-h-screen bg-background font-sans text-slate-900">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/hotels" element={<HotelList />} />
          <Route path="/destinations" element={<HotelList />} />
          <Route path="/hotel/:id" element={<HotelDetails />} />
          <Route path="/book/:roomId" element={<Booking />} />
          <Route path="/bookings/:id" element={<BookingDetails />} />
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/admin" element={<AdminDashboard />} />
        </Routes>
      </div>
      <Toaster position="top-center" richColors />
    </Router>
  )
}

export default App
