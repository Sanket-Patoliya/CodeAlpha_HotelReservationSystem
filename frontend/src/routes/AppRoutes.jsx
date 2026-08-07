import { BrowserRouter as Router, Routes, Route } from 'react-router-dom'
import { Toaster } from 'sonner'
import { AuthProvider } from '../context/AuthContext'
import { ProtectedRoute, AdminRoute } from './ProtectedRoute'
import Login from '../pages/Login'
import Register from '../pages/Register'
import Home from '../pages/Home'
import HotelList from '../pages/HotelList'
import HotelDetails from '../pages/HotelDetails'
import Booking from '../pages/Booking'
import BookingDetails from '../pages/BookingDetails'
import Dashboard from '../pages/Dashboard'
import AdminDashboard from '../pages/AdminDashboard'

export default function AppRoutes() {
  return (
    <Router>
      <AuthProvider>
        <div className="min-h-screen bg-background font-sans text-slate-900">
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/hotels" element={<HotelList />} />
            <Route path="/destinations" element={<HotelList />} />
            <Route path="/hotel/:id" element={<HotelDetails />} />
            <Route
              path="/book/:roomId"
              element={
                <ProtectedRoute>
                  <Booking />
                </ProtectedRoute>
              }
            />
            <Route
              path="/bookings/:id"
              element={
                <ProtectedRoute>
                  <BookingDetails />
                </ProtectedRoute>
              }
            />
            <Route
              path="/dashboard"
              element={
                <ProtectedRoute>
                  <Dashboard />
                </ProtectedRoute>
              }
            />
            <Route
              path="/admin"
              element={
                <AdminRoute>
                  <AdminDashboard />
                </AdminRoute>
              }
            />
          </Routes>
        </div>
        <Toaster position="top-center" richColors />
      </AuthProvider>
    </Router>
  )
}
