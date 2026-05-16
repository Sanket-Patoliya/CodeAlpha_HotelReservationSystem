package com.staynest.config;

import java.util.List;
import java.util.Map;

public final class HotelImageCatalog {

    private static final List<String> POOL = List.of(
            "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1582719508461-905c673771fd?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1618773928121-c32242e63f39?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1564501049412-61c2a3083791?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1520250497591-112f2f40a3d4?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1555881400-74d7acaacd8b?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1584132915807-be2631ffddf0?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1578683010236-d716f9a3f461?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1542314831-c6a4d14d837e?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=1200&q=80&auto=format&fit=crop",
            "https://images.unsplash.com/photo-1611892440504-42a792e24d32?w=1200&q=80&auto=format&fit=crop"
    );

    private static final Map<String, String> BY_CITY = Map.ofEntries(
            Map.entry("Mumbai", POOL.get(0)),
            Map.entry("Delhi", POOL.get(1)),
            Map.entry("Bengaluru", POOL.get(3)),
            Map.entry("Chennai", POOL.get(6)),
            Map.entry("Hyderabad", POOL.get(10)),
            Map.entry("Kolkata", POOL.get(8)),
            Map.entry("Pune", POOL.get(4)),
            Map.entry("Jaipur", POOL.get(10)),
            Map.entry("Ahmedabad", POOL.get(11)),
            Map.entry("Goa", POOL.get(5))
    );

    private HotelImageCatalog() {
    }

    public static String resolve(String city, String name, Long id) {
        if (city != null && BY_CITY.containsKey(city)) {
            return BY_CITY.get(city);
        }
        String seed = (id != null ? id.toString() : "") + (name != null ? name : "hotel");
        int index = Math.floorMod(seed.hashCode(), POOL.size());
        return POOL.get(index);
    }

    public static boolean isMissing(String imageUrl) {
        return imageUrl == null || imageUrl.isBlank() || !imageUrl.startsWith("http");
    }
}
