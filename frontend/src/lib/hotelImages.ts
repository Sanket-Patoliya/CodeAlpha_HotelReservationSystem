/** Verified Unsplash hotel/travel images (stable IDs). */
const HOTEL_IMAGES = [
  'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1582719508461-905c673771fd?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1618773928121-c32242e63f39?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1564501049412-61c2a3083791?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1520250497591-112f2f40a3d4?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1555881400-74d7acaacd8b?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1584132915807-be2631ffddf0?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1578683010236-d716f9a3f461?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1551882547-ff40c0d51c1f?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=800&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1611892440504-42a792e24d32?w=800&q=80&auto=format&fit=crop',
] as const

export const CITY_IMAGES: Record<string, string> = {
  Mumbai: 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800&q=80&auto=format&fit=crop',
  Delhi: 'https://images.unsplash.com/photo-1582719508461-905c673771fd?w=800&q=80&auto=format&fit=crop',
  Bengaluru: 'https://images.unsplash.com/photo-1618773928121-c32242e63f39?w=800&q=80&auto=format&fit=crop',
  Chennai: 'https://images.unsplash.com/photo-1555881400-74d7acaacd8b?w=800&q=80&auto=format&fit=crop',
  Hyderabad: 'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=800&q=80&auto=format&fit=crop',
  Kolkata: 'https://images.unsplash.com/photo-1578683010236-d716f9a3f461?w=800&q=80&auto=format&fit=crop',
  Pune: 'https://images.unsplash.com/photo-1564501049412-61c2a3083791?w=800&q=80&auto=format&fit=crop',
  Jaipur: 'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=800&q=80&auto=format&fit=crop',
  Ahmedabad: 'https://images.unsplash.com/photo-1611892440504-42a792e24d32?w=800&q=80&auto=format&fit=crop',
  Goa: 'https://images.unsplash.com/photo-1520250497591-112f2f40a3d4?w=800&q=80&auto=format&fit=crop',
}

function hashIndex(seed: string, length: number): number {
  let hash = 0
  for (let i = 0; i < seed.length; i++) {
    hash = (hash << 5) - hash + seed.charCodeAt(i)
    hash |= 0
  }
  return Math.abs(hash) % length
}

export function getHotelImageUrl(hotel: {
  id?: number
  name?: string
  city?: string
  imageUrl?: string | null
}): string {
  const url = hotel.imageUrl?.trim()
  if (url && url.startsWith('http')) {
    return url
  }
  if (hotel.city && CITY_IMAGES[hotel.city]) {
    return CITY_IMAGES[hotel.city]
  }
  const seed = `${hotel.id ?? ''}-${hotel.name ?? 'hotel'}`
  return HOTEL_IMAGES[hashIndex(seed, HOTEL_IMAGES.length)]
}

export const DEFAULT_HOTEL_IMAGE = HOTEL_IMAGES[0]

/** Gallery thumbnails for hotel detail pages */
export const GALLERY_IMAGES = [
  'https://images.unsplash.com/photo-1582719508461-905c673771fd?w=600&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=600&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1551882547-ff40c0d51c1f?w=600&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1618773928121-c32242e63f39?w=600&q=80&auto=format&fit=crop',
] as const

const ROOM_IMAGES = [
  'https://images.unsplash.com/photo-1566665797739-1674de7a421a?w=400&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=400&q=80&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1590490360182-c33d57733427?w=400&q=80&auto=format&fit=crop',
] as const

export function getRoomImageUrl(roomId?: number): string {
  if (roomId == null) return ROOM_IMAGES[0]
  return ROOM_IMAGES[roomId % ROOM_IMAGES.length]
}
