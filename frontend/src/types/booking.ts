export type RoomType = 'STANDARD' | 'DELUXE' | 'SUITE'

export type ReservationStatus = 'PENDING' | 'CONFIRMED' | 'CANCELLED'

export interface Reservation {
  id: number
  userId: number
  roomId: number
  checkInDate: string
  checkOutDate: string
  totalPrice: number
  status: ReservationStatus
  createdAt?: string
  hotelName?: string
  hotelCity?: string
  roomType?: RoomType
}

export interface ReservationDetail extends Reservation {
  hotelId: number
  hotelAddress: string
  roomCapacity: number
  roomPricePerNight: number
  nights: number
  paid: boolean
  transactionId?: string
  paymentMethod?: string
  paymentStatus?: string
  paymentAmount?: number
  paymentDate?: string
}
