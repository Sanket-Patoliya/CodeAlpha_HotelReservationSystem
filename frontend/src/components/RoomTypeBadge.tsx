import { formatRoomType, roomTypeBadgeClass } from '../lib/roomTypes'

export default function RoomTypeBadge({ type }: { type?: string }) {
  return (
    <span className={`inline-flex px-2.5 py-1 rounded-lg text-xs font-bold uppercase tracking-wide ${roomTypeBadgeClass(type)}`}>
      {formatRoomType(type)}
    </span>
  )
}
