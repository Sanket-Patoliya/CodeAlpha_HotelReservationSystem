import apiClient from './apiClient'

export async function getReservations(params = {}) {
  const response = await apiClient.get('/reservations', { params })
  return response.data
}

export async function getReservationsPage(params = {}) {
  const response = await apiClient.get('/reservations', {
    params,
    keepPagination: true,
  })
  return response.data
}

export async function getReservationsByUserId(userId) {
  const response = await apiClient.get(`/reservations/user/${userId}`)
  return response.data
}

export async function getReservationById(id) {
  const response = await apiClient.get(`/reservations/${id}`)
  return response.data
}

export async function getReservationDetails(id) {
  const response = await apiClient.get(`/reservations/${id}/details`)
  return response.data
}

export async function createReservation(userId, roomId, reservationDto) {
  const response = await apiClient.post(
    `/reservations/book/user/${userId}/room/${roomId}`,
    reservationDto,
  )
  return response.data
}

export async function cancelReservation(id) {
  const response = await apiClient.put(`/reservations/${id}/cancel`)
  return response.data
}

export async function updateReservationStatus(id, status) {
  const response = await apiClient.put(`/reservations/${id}/status`, null, {
    params: { status },
  })
  return response.data
}
