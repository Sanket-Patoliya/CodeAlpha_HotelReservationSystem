import apiClient from './apiClient'

export async function getRooms(params = {}) {
  const response = await apiClient.get('/rooms', { params })
  return response.data
}

export async function getRoomsPage(params = {}) {
  const response = await apiClient.get('/rooms', {
    params,
    keepPagination: true,
  })
  return response.data
}

export async function getRoomsByHotelId(hotelId) {
  const response = await apiClient.get(`/rooms/hotel/${hotelId}`)
  return response.data
}

export async function getAvailableRoomsByHotelId(hotelId, params = {}) {
  const response = await apiClient.get(`/rooms/hotel/${hotelId}/available`, { params })
  return response.data
}

export async function getRoomById(id) {
  const response = await apiClient.get(`/rooms/${id}`)
  return response.data
}

export async function createRoom(hotelId, roomDto) {
  const response = await apiClient.post(`/rooms/hotel/${hotelId}`, roomDto)
  return response.data
}

export async function updateRoom(id, roomDto) {
  const response = await apiClient.put(`/rooms/${id}`, roomDto)
  return response.data
}

export async function deleteRoom(id) {
  const response = await apiClient.delete(`/rooms/${id}`)
  return response.data
}
