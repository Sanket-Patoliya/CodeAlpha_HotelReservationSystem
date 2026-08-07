import apiClient from './apiClient'

export async function getBookingArchive() {
  const response = await apiClient.get('/bookings/archive')
  return response.data
}
