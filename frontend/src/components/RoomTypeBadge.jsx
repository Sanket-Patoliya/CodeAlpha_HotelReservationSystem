import { formatRoomType, roomTypeBadgeClass } from '../constants/roomTypes'

export default function RoomTypeBadge({ type }) {
  return (
    <span className={`inline-flex px-2.5 py-1 rounded-lg text-xs font-bold uppercase tracking-wide ${roomTypeBadgeClass(type)}`}>
      {formatRoomType(type)}
    </span>
  )
}
