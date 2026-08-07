import { useState } from 'react'
import { DEFAULT_HOTEL_IMAGE } from '../utils/hotelImages'

export default function SafeImage({
  src,
  alt,
  className,
  fallback = DEFAULT_HOTEL_IMAGE,
}) {
  const [currentSrc, setCurrentSrc] = useState(src)

  return (
    <img
      src={currentSrc}
      alt={alt}
      className={className}
      loading="lazy"
      onError={() => {
        if (currentSrc !== fallback) {
          setCurrentSrc(fallback)
        }
      }}
    />
  )
}
