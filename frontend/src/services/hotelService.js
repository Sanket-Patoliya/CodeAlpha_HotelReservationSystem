import apiClient from './apiClient'

export async function getHotels(params = {}) {
  const response = await apiClient.get('/hotels', { params })
  return response.data
}

export async function getHotelsPage(params = {}) {
  const response = await apiClient.get('/hotels', {
    params,
    keepPagination: true,
  })
  return response.data
}

export async function searchHotelsByAvailability(params = {}) {
  const response = await apiClient.get('/hotels/search', { params })
  return response.data
}

export async function getHotelById(id) {
  const response = await apiClient.get(`/hotels/${id}`)
  return response.data
}

export async function createHotel(hotelDto) {
  const response = await apiClient.post('/hotels', hotelDto)
  return response.data
}

export async function updateHotel(id, hotelDto) {
  const response = await apiClient.put(`/hotels/${id}`, hotelDto)
  return response.data
}

export async function deleteHotel(id) {
  const response = await apiClient.delete(`/hotels/${id}`)
  return response.data
}
