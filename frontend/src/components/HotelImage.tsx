import { useState } from 'react'
import { DEFAULT_HOTEL_IMAGE, getHotelImageUrl } from '../lib/hotelImages'

type HotelImageProps = {
  hotel: {
    id?: number
    name?: string
    city?: string
    imageUrl?: string | null
  }
  alt: string
  className?: string
}

export default function HotelImage({ hotel, alt, className }: HotelImageProps) {
  const [src, setSrc] = useState(() => getHotelImageUrl(hotel))

  return (
    <img
      src={src}
      alt={alt}
      className={className}
      loading="lazy"
      onError={() => {
        if (src !== DEFAULT_HOTEL_IMAGE) {
          setSrc(DEFAULT_HOTEL_IMAGE)
        }
      }}
    />
  )
}
