import { useState } from 'react'
import { DEFAULT_HOTEL_IMAGE } from '../lib/hotelImages'

type SafeImageProps = {
  src: string
  alt: string
  className?: string
  fallback?: string
}

export default function SafeImage({
  src,
  alt,
  className,
  fallback = DEFAULT_HOTEL_IMAGE,
}: SafeImageProps) {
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
