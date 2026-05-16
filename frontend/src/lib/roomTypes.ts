import type { RoomType } from '../types/booking'

export const ROOM_CATEGORIES: { value: RoomType | ''; label: string; description: string }[] = [
  { value: '', label: 'All rooms', description: 'Every category' },
  { value: 'STANDARD', label: 'Standard', description: 'Comfortable essentials' },
  { value: 'DELUXE', label: 'Deluxe', description: 'Extra space & amenities' },
  { value: 'SUITE', label: 'Suite', description: 'Premium luxury stay' },
]

export function formatRoomType(type?: string): string {
  if (!type) return 'Room'
  return type.charAt(0) + type.slice(1).toLowerCase()
}

export function roomTypeBadgeClass(type?: string): string {
  switch (type) {
    case 'STANDARD':
      return 'bg-slate-100 text-slate-700'
    case 'DELUXE':
      return 'bg-blue-100 text-blue-700'
    case 'SUITE':
      return 'bg-amber-100 text-amber-800'
    default:
      return 'bg-slate-100 text-slate-600'
  }
}
