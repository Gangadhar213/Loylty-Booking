package com.loylty.booking.config;

import com.loylty.booking.model.Hotel;
import com.loylty.booking.model.Inventory;
import com.loylty.booking.model.RoomType;
import com.loylty.booking.repository.HotelRepository;
import com.loylty.booking.repository.InventoryRepository;
import com.loylty.booking.repository.RoomTypeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(HotelRepository hotelRepository,
                               RoomTypeRepository roomTypeRepository,
                               InventoryRepository inventoryRepository) {
        return args -> {
            if (hotelRepository.count() > 0) {
                return;
            }

            List<Hotel> hotels = new ArrayList<>();
            List<HotelSeed> seeds = List.of(
                    new HotelSeed("Blue Harbor Hotel", "Goa", "Calangute Beach Road", 15.5449, 73.7553, 4.4),
                    new HotelSeed("Palm Tide Retreat", "Goa", "Baga Main Road", 15.5602, 73.7511, 4.1),
                    new HotelSeed("Sunset Bay Residency", "Goa", "Candolim Coastal Lane", 15.5188, 73.7686, 4.3),
                    new HotelSeed("Urban Nest Suites", "Bengaluru", "Indiranagar 100 ft Road", 12.9719, 77.6412, 4.2),
                    new HotelSeed("Silk Board Stay", "Bengaluru", "HSR Ring Road", 12.9116, 77.6439, 4.0),
                    new HotelSeed("Garden City Grand", "Bengaluru", "MG Road", 12.9756, 77.6050, 4.5),
                    new HotelSeed("Pine Crest Stay", "Manali", "Old Manali Road", 32.2432, 77.1892, 4.6),
                    new HotelSeed("Snowline Lodge", "Manali", "Hadimba Road", 32.2477, 77.1828, 4.2),
                    new HotelSeed("Mountain Echo Inn", "Manali", "Vashisht Route", 32.2390, 77.1964, 4.3),
                    new HotelSeed("Marina View Hotel", "Mumbai", "Colaba Causeway", 18.9220, 72.8347, 4.4),
                    new HotelSeed("Cityline Residency", "Mumbai", "BKC Connector", 19.0660, 72.8697, 4.1),
                    new HotelSeed("Harbor Pearl Suites", "Mumbai", "Marine Drive", 18.9430, 72.8238, 4.5),
                    new HotelSeed("Heritage Courtyard", "Delhi", "Connaught Place", 28.6315, 77.2167, 4.3),
                    new HotelSeed("Capital Lane Hotel", "Delhi", "Karol Bagh Central", 28.6518, 77.1909, 4.0),
                    new HotelSeed("Metro Crest Inn", "Delhi", "Saket District Center", 28.5245, 77.2066, 4.2),
                    new HotelSeed("Lakeview Palace", "Udaipur", "Fateh Sagar Road", 24.5854, 73.6822, 4.7),
                    new HotelSeed("Aravalli Retreat", "Udaipur", "Shilpgram Circle", 24.6208, 73.6798, 4.4),
                    new HotelSeed("City of Lakes Suites", "Udaipur", "Lake Palace Road", 24.5761, 73.6867, 4.3),
                    new HotelSeed("Cyber Stay Hub", "Hyderabad", "Hitech City Main", 17.4478, 78.3762, 4.1),
                    new HotelSeed("Golconda Grand", "Hyderabad", "Banjara Hills Road 12", 17.4239, 78.4483, 4.3),
                    new HotelSeed("Nizam Courtyard", "Hyderabad", "Gachibowli Junction", 17.4435, 78.3772, 4.0),
                    new HotelSeed("Riverside Plaza", "Pune", "Koregaon Park Lane", 18.5362, 73.8940, 4.2),
                    new HotelSeed("Deccan Crest", "Pune", "FC Road", 18.5204, 73.8567, 4.0),
                    new HotelSeed("West End Boutique", "Pune", "Aundh Link", 18.5600, 73.8070, 4.1),
                    new HotelSeed("Bayline Residency", "Chennai", "Marina Loop", 13.0550, 80.2824, 4.1),
                    new HotelSeed("Southern Star Inn", "Chennai", "T Nagar Main", 13.0421, 80.2337, 4.0),
                    new HotelSeed("Coromandel Stay", "Chennai", "OMR Service Road", 12.9091, 80.2279, 4.2),
                    new HotelSeed("Howrah Bridge Suites", "Kolkata", "Esplanade North", 22.5726, 88.3639, 4.2),
                    new HotelSeed("Hooghly View Hotel", "Kolkata", "Park Street", 22.5522, 88.3525, 4.1),
                    new HotelSeed("Bengal Heritage Stay", "Kolkata", "Salt Lake Sector V", 22.5797, 88.4335, 4.0),
                    new HotelSeed("Pink City Residency", "Jaipur", "MI Road", 26.9165, 75.8190, 4.3),
                    new HotelSeed("Amber Fort Retreat", "Jaipur", "Amer Road", 26.9855, 75.8513, 4.4),
                    new HotelSeed("Desert Courtyard", "Jaipur", "Bani Park", 26.9299, 75.7895, 4.1),
                    new HotelSeed("Backwater Bay", "Kochi", "Marine Drive", 9.9816, 76.2757, 4.4),
                    new HotelSeed("Spice Route Hotel", "Kochi", "Fort Kochi Pier", 9.9660, 76.2425, 4.2),
                    new HotelSeed("Malabar Pearl", "Kochi", "Kadavanthra Junction", 9.9656, 76.2999, 4.1)
            );

            for (HotelSeed seed : seeds) {
                Hotel hotel = new Hotel();
                hotel.setName(seed.name());
                hotel.setCity(seed.city());
                hotel.setAddress(seed.address() + ", " + seed.city());
                hotel.setLatitude(seed.latitude());
                hotel.setLongitude(seed.longitude());
                hotel.setRating(seed.rating());
                hotels.add(hotel);
            }

            hotelRepository.saveAll(hotels);

            List<RoomType> roomTypes = new ArrayList<>();
            int index = 0;
            for (Hotel hotel : hotels) {
                int base = 3200 + (index % 8) * 450;
                roomTypes.add(buildRoomType(hotel, "Standard", 2, base));
                roomTypes.add(buildRoomType(hotel, "Deluxe", 3, base + 1600));
                roomTypes.add(buildRoomType(hotel, "Family Suite", 4, base + 3200));
                index++;
            }
            roomTypeRepository.saveAll(roomTypes);

            LocalDate start = LocalDate.now().plusDays(1);
            LocalDate end = start.plusDays(120);

            List<Inventory> inventoryRows = new ArrayList<>();
            int roomTypeIndex = 0;
            for (RoomType roomType : roomTypes) {
                int totalRooms = 8 + (roomTypeIndex % 10);
                for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {
                    Inventory inv = new Inventory();
                    inv.setRoomType(roomType);
                    inv.setStayDate(date);
                    inv.setTotalRooms(totalRooms);
                    inv.setReservedRooms(0);
                    inventoryRows.add(inv);
                }
                roomTypeIndex++;
            }
            inventoryRepository.saveAll(inventoryRows);
        };
    }

    private record HotelSeed(String name, String city, String address, double latitude, double longitude, double rating) {
    }

    private RoomType buildRoomType(Hotel hotel, String name, int capacity, int price) {
        RoomType roomType = new RoomType();
        roomType.setHotel(hotel);
        roomType.setName(name);
        roomType.setCapacity(capacity);
        roomType.setBasePrice(BigDecimal.valueOf(price));
        return roomType;
    }
}
