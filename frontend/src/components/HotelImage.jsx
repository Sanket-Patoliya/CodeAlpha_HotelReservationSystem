import { useState } from 'react'
import { DEFAULT_HOTEL_IMAGE, getHotelImageUrl } from '../utils/hotelImages'

export default function HotelImage({ hotel, alt, className }) {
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
