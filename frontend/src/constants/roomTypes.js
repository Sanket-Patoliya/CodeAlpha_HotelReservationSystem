export const ROOM_CATEGORIES = [
  { value: '', label: 'All rooms', description: 'Every category' },
  { value: 'STANDARD', label: 'Standard', description: 'Comfortable essentials' },
  { value: 'DELUXE', label: 'Deluxe', description: 'Extra space & amenities' },
  { value: 'SUITE', label: 'Suite', description: 'Premium luxury stay' },
]

export const PAYMENT_METHODS = ['UPI', 'CREDIT_CARD', 'DEBIT_CARD', 'NET_BANKING']

export function formatRoomType(type) {
  if (!type) return 'Room'
  return type.charAt(0) + type.slice(1).toLowerCase()
}

export function roomTypeBadgeClass(type) {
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
