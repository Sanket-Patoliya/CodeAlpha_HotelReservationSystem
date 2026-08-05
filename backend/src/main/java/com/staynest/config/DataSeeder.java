package com.staynest.config;

import com.staynest.entity.Hotel;
import com.staynest.entity.Room;
import com.staynest.entity.User;
import com.staynest.enums.Role;
import com.staynest.enums.RoomStatus;
import com.staynest.enums.RoomType;
import com.staynest.util.HotelImageCatalog;
import com.staynest.repository.HotelRepository;
import com.staynest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void run(String... args) {
        seedUsers();

        if (hotelRepository.count() == 0) {
            log.info("Seeding hotels across major Indian cities...");
            hotelRepository.saveAll(buildIndianHotels());
            log.info("Seeded {} hotels successfully", hotelRepository.count());
        } else {
            log.info("Hotels already present — skipping initial seed");
        }

        backfillMissingImages();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            return;
        }
        log.info("Seeding demo users (password: password123)...");
        userRepository.save(User.builder()
                .name("Demo User")
                .email("user@staynest.com")
                .password(passwordEncoder.encode("password123"))
                .role(Role.USER)
                .build());
        userRepository.save(User.builder()
                .name("Admin")
                .email("admin@staynest.com")
                .password(passwordEncoder.encode("password123"))
                .role(Role.ADMIN)
                .build());
    }

    private void backfillMissingImages() {
        List<Hotel> hotels = hotelRepository.findAll();
        boolean updated = false;

        for (Hotel hotel : hotels) {
            String imageUrl = hotel.getImageUrl();
            boolean broken = imageUrl != null && imageUrl.contains("1602002418089");
            if (HotelImageCatalog.isMissing(imageUrl) || broken) {
                hotel.setImageUrl(HotelImageCatalog.resolve(hotel.getCity(), hotel.getName(), hotel.getId()));
                updated = true;
            }
            if (imageUrl != null && imageUrl.contains("1542314831-c6a4d14d837e")) {
                hotel.setImageUrl("https://images.unsplash.com/photo-1551882547-ff40c0d51c1f?q=80&w=1200&auto=format&fit=crop");
                updated = true;
            }
            
            if (hotel.getRooms() != null) {
                for (Room room : hotel.getRooms()) {
                    int currentPrice = room.getPrice().intValue();
                    int normalizedUsd = currentPrice;
                    if (currentPrice > 1000) {
                        normalizedUsd = currentPrice / 80;
                    }
                    
                    int newPrice = currentPrice;
                    if (room.getType() == RoomType.STANDARD) {
                        newPrice = 2000 + ((normalizedUsd - 69) * 1000 / 130);
                        newPrice = Math.max(2000, Math.min(3000, newPrice));
                    } else if (room.getType() == RoomType.DELUXE) {
                        newPrice = 3000 + ((normalizedUsd - 129) * 1000 / 220);
                        newPrice = Math.max(3000, Math.min(4000, newPrice));
                    } else if (room.getType() == RoomType.SUITE) {
                        newPrice = 4000 + ((normalizedUsd - 279) * 1000 / 620);
                        newPrice = Math.max(4000, Math.min(5000, newPrice));
                    }

                    if (currentPrice != newPrice) {
                        room.setPrice(BigDecimal.valueOf(newPrice));
                        updated = true;
                    }
                }
            }
        }

        if (updated) {
            hotelRepository.saveAll(hotels);
            log.info("Assigned images and updated prices to INR scale");
        }
    }

    private List<Hotel> buildIndianHotels() {
        List<Hotel> hotels = new ArrayList<>();

        // Mumbai
        hotels.add(hotel(
                "The Taj Mahal Palace",
                "Mumbai",
                "Apollo Bunder, Colaba",
                4.9,
                "Iconic heritage hotel overlooking the Gateway of India and Arabian Sea.",
                "https://images.unsplash.com/photo-1566073771259-6a8506099945?q=80&w=1200&auto=format&fit=crop",
                rooms(149, 249, 599)
        ));
        hotels.add(hotel(
                "Trident Nariman Point",
                "Mumbai",
                "Nariman Point, Marine Drive",
                4.7,
                "Luxury business hotel with stunning sea views along Marine Drive.",
                "https://images.unsplash.com/photo-1582719508461-905c673771fd?q=80&w=1200&auto=format&fit=crop",
                rooms(129, 219, 479)
        ));
        hotels.add(hotel(
                "ITC Maratha",
                "Mumbai",
                "Sahar, Andheri East",
                4.6,
                "Five-star airport hotel blending Maratha heritage with modern luxury.",
                "https://images.unsplash.com/photo-1551882547-ff40c0d51c1f?q=80&w=1200&auto=format&fit=crop",
                rooms(119, 199, 429)
        ));

        // Delhi
        hotels.add(hotel(
                "The Leela Palace New Delhi",
                "Delhi",
                "Diplomatic Enclave, Chanakyapuri",
                4.8,
                "Opulent palace-style hotel in the heart of Lutyens' Delhi.",
                "https://images.unsplash.com/photo-1551882547-ff40c0d51c1f?q=80&w=1200&auto=format&fit=crop",
                rooms(139, 229, 549)
        ));
        hotels.add(hotel(
                "Taj Palace New Delhi",
                "Delhi",
                "Sardar Patel Marg, Diplomatic Enclave",
                4.7,
                "Grand luxury hotel with lush gardens and world-class dining.",
                "https://images.unsplash.com/photo-1520250497591-112f2f40a3d4?q=80&w=1200&auto=format&fit=crop",
                rooms(129, 209, 499)
        ));
        hotels.add(hotel(
                "Hyatt Regency Delhi",
                "Delhi",
                "Bhikaji Cama Place, Ring Road",
                4.5,
                "Contemporary five-star hotel near Connaught Place and India Gate.",
                "https://images.unsplash.com/photo-1571896349842-33c89424de2d?q=80&w=1200&auto=format&fit=crop",
                rooms(99, 179, 389)
        ));

        // Bengaluru
        hotels.add(hotel(
                "ITC Gardenia Bengaluru",
                "Bengaluru",
                "Residency Road, Ashok Nagar",
                4.7,
                "Eco-luxury hotel with vertical gardens in the Garden City.",
                "https://images.unsplash.com/photo-1618773928121-c32242e63f39?q=80&w=1200&auto=format&fit=crop",
                rooms(109, 189, 419)
        ));
        hotels.add(hotel(
                "The Oberoi Bengaluru",
                "Bengaluru",
                "37-39, Mahatma Gandhi Road",
                4.8,
                "Urban oasis with serene courtyards in the heart of MG Road.",
                "https://images.unsplash.com/photo-1564501049412-61c2a3083791?q=80&w=1200&auto=format&fit=crop",
                rooms(139, 239, 529)
        ));
        hotels.add(hotel(
                "Taj West End",
                "Bengaluru",
                "Race Course Road, High Grounds",
                4.6,
                "Heritage property set in 20 acres of tropical gardens since 1887.",
                "https://images.unsplash.com/photo-1584132915807-be2631ffddf0?w=1200&q=80&auto=format&fit=crop",
                rooms(119, 199, 449)
        ));

        // Chennai
        hotels.add(hotel(
                "ITC Grand Chola",
                "Chennai",
                "63, Mount Road, Guindy",
                4.8,
                "Dravidian-inspired luxury landmark and one of India's largest hotels.",
                "https://images.unsplash.com/photo-1520250497591-112f2f40a3d4?q=80&w=1200&auto=format&fit=crop",
                rooms(99, 179, 399)
        ));
        hotels.add(hotel(
                "Park Hyatt Chennai",
                "Chennai",
                "39, Velachery Road, Guindy",
                4.6,
                "Sleek waterfront-inspired design hotel near the IT corridor.",
                "https://images.unsplash.com/photo-1555881400-74d7acaacd8b?q=80&w=1200&auto=format&fit=crop",
                rooms(109, 189, 429)
        ));
        hotels.add(hotel(
                "Taj Coromandel",
                "Chennai",
                "37, Mahatma Gandhi Road, Nungambakkam",
                4.7,
                "Chennai's premier luxury address with legendary hospitality.",
                "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=1200&q=80&auto=format&fit=crop",
                rooms(119, 209, 469)
        ));

        // Hyderabad
        hotels.add(hotel(
                "Taj Falaknuma Palace",
                "Hyderabad",
                "Engine Bowli, Falaknuma",
                4.9,
                "Former Nizam's palace perched on a hill with panoramic city views.",
                "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?q=80&w=1200&auto=format&fit=crop",
                rooms(199, 349, 899)
        ));
        hotels.add(hotel(
                "Novotel Hyderabad Convention Centre",
                "Hyderabad",
                "HITEC City, Madhapur",
                4.4,
                "Modern hotel ideal for business travellers in Hyderabad's tech hub.",
                "https://images.unsplash.com/photo-1611892440504-42a792e24d32?q=80&w=1200&auto=format&fit=crop",
                rooms(79, 139, 299)
        ));
        hotels.add(hotel(
                "Hyderabad Marriott Hotel & Convention Centre",
                "Hyderabad",
                "Tank Bund Road, Necklace Road",
                4.5,
                "Lakeside hotel with convention facilities near Hussain Sagar.",
                "https://images.unsplash.com/photo-1566665797739-1674de7a421a?q=80&w=1200&auto=format&fit=crop",
                rooms(89, 159, 349)
        ));

        // Kolkata
        hotels.add(hotel(
                "The Oberoi Grand Kolkata",
                "Kolkata",
                "15, Jawaharlal Nehru Road",
                4.7,
                "Colonial-era grande dame of Chowringhee, the 'Grande Dame of the East'.",
                "https://images.unsplash.com/photo-1520250497591-112f2f40a3d4?q=80&w=1200&auto=format&fit=crop",
                rooms(99, 169, 379)
        ));
        hotels.add(hotel(
                "ITC Sonar Kolkata",
                "Kolkata",
                "1, JBS Haldane Avenue, EM Bypass",
                4.6,
                "Award-winning luxury hotel inspired by Bengal's art and culture.",
                "https://images.unsplash.com/photo-1578683010236-d716f9a3f461?q=80&w=1200&auto=format&fit=crop",
                rooms(109, 189, 419)
        ));
        hotels.add(hotel(
                "Taj Bengal Kolkata",
                "Kolkata",
                "34B, Belvedere Road, Alipore",
                4.7,
                "Elegant hotel in Alipore with lush gardens and refined Bengali charm.",
                "https://images.unsplash.com/photo-1584132915807-be2631ffddf0?q=80&w=1200&auto=format&fit=crop",
                rooms(119, 199, 449)
        ));

        // Pune
        hotels.add(hotel(
                "Conrad Pune",
                "Pune",
                "7, Koregaon Park",
                4.6,
                "Contemporary luxury in Pune's vibrant Koregaon Park neighbourhood.",
                "https://images.unsplash.com/photo-1618773928121-c32242e63f39?q=80&w=1200&auto=format&fit=crop",
                rooms(99, 179, 399)
        ));
        hotels.add(hotel(
                "JW Marriott Pune",
                "Pune",
                "Senapati Bapat Road, Shivajinagar",
                4.5,
                "Premium business hotel with excellent dining and spa facilities.",
                "https://images.unsplash.com/photo-1566073771259-6a8506099945?q=80&w=1200&auto=format&fit=crop",
                rooms(89, 159, 359)
        ));
        hotels.add(hotel(
                "Hyatt Regency Pune",
                "Pune",
                "Weikfield IT Park, Nagar Road",
                4.4,
                "Upscale hotel near Pune Airport and the city's IT parks.",
                "https://images.unsplash.com/photo-1571896349842-33c89424de2d?q=80&w=1200&auto=format&fit=crop",
                rooms(79, 149, 329)
        ));

        // Jaipur
        hotels.add(hotel(
                "Rambagh Palace Jaipur",
                "Jaipur",
                "Bhawani Singh Road",
                4.9,
                "Former royal residence turned palace hotel, the 'Jewel of Jaipur'.",
                "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?q=80&w=1200&auto=format&fit=crop",
                rooms(179, 299, 699)
        ));
        hotels.add(hotel(
                "ITC Rajputana Jaipur",
                "Jaipur",
                "Palace Road, Station Road",
                4.6,
                "Rajasthani architecture meets modern luxury near the Pink City centre.",
                "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=1200&q=80&auto=format&fit=crop",
                rooms(99, 169, 389)
        ));
        hotels.add(hotel(
                "Trident Jaipur",
                "Jaipur",
                "Amber Fort Road, Opposite Jal Mahal",
                4.5,
                "Elegant hotel with views of Mansagar Lake and the Aravalli hills.",
                "https://images.unsplash.com/photo-1582719508461-905c673771fd?q=80&w=1200&auto=format&fit=crop",
                rooms(89, 159, 369)
        ));

        // Ahmedabad
        hotels.add(hotel(
                "Hyatt Regency Ahmedabad",
                "Ahmedabad",
                "17, Ashram Road, Usmanpura",
                4.5,
                "Landmark hotel on the Sabarmati Riverfront in Gujarat's largest city.",
                "https://images.unsplash.com/photo-1555881400-74d7acaacd8b?q=80&w=1200&auto=format&fit=crop",
                rooms(79, 139, 319)
        ));
        hotels.add(hotel(
                "Courtyard by Marriott Ahmedabad",
                "Ahmedabad",
                "Ramdev Nagar, Satellite",
                4.4,
                "Modern hotel in Ahmedabad's commercial Satellite district.",
                "https://images.unsplash.com/photo-1611892440504-42a792e24d32?q=80&w=1200&auto=format&fit=crop",
                rooms(69, 129, 279)
        ));

        // Goa (popular destination)
        hotels.add(hotel(
                "Taj Exotica Resort & Spa Goa",
                "Goa",
                "Calwaddo, Benaulim, South Goa",
                4.8,
                "Beachfront resort on the Arabian Sea with Indo-Portuguese charm.",
                "https://images.unsplash.com/photo-1520250497591-112f2f40a3d4?q=80&w=1200&auto=format&fit=crop",
                rooms(129, 219, 499)
        ));
        hotels.add(hotel(
                "W Goa",
                "Goa",
                "Vagator Beach, Bardez",
                4.7,
                "Trendy beach resort on Vagator cliffs with vibrant nightlife nearby.",
                "https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=1200&q=80&auto=format&fit=crop",
                rooms(149, 249, 549)
        ));

        return hotels;
    }

    private Hotel hotel(
            String name,
            String city,
            String address,
            double rating,
            String description,
            String imageUrl,
            List<Room> rooms
    ) {
        Hotel hotel = Hotel.builder()
                .name(name)
                .city(city)
                .address(address)
                .rating(rating)
                .description(description)
                .imageUrl(imageUrl)
                .build();

        rooms.forEach(room -> room.setHotel(hotel));
        hotel.setRooms(rooms);
        return hotel;
    }

    /** Standard, Deluxe, and Suite nightly prices (INR 2000-5000 range). */
    private List<Room> rooms(int standardPrice, int deluxePrice, int suitePrice) {
        int mappedStandard = 2000 + ((standardPrice - 69) * 1000 / 130);
        int mappedDeluxe = 3000 + ((deluxePrice - 129) * 1000 / 220);
        int mappedSuite = 4000 + ((suitePrice - 279) * 1000 / 620);
        
        mappedStandard = Math.max(2000, Math.min(3000, mappedStandard));
        mappedDeluxe = Math.max(3000, Math.min(4000, mappedDeluxe));
        mappedSuite = Math.max(4000, Math.min(5000, mappedSuite));

        return new ArrayList<>(List.of(
                room(RoomType.STANDARD, mappedStandard, 2),
                room(RoomType.DELUXE, mappedDeluxe, 3),
                room(RoomType.SUITE, mappedSuite, 4)
        ));
    }

    private Room room(RoomType type, int price, int capacity) {
        return Room.builder()
                .type(type)
                .price(BigDecimal.valueOf(price))
                .capacity(capacity)
                .status(RoomStatus.AVAILABLE)
                .build();
    }
}
