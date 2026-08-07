import apiClient from './apiClient'

export async function processPayment(paymentDto) {
  const response = await apiClient.post('/payments', paymentDto)
  return response.data
}

export async function getPaymentByReservationId(reservationId) {
  const response = await apiClient.get(`/payments/reservation/${reservationId}`)
  return response.data
}
