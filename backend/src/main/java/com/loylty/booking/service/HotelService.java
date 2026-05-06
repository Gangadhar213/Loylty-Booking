package com.loylty.booking.service;

import com.loylty.booking.dto.HotelCardResponse;
import com.loylty.booking.dto.RoomAvailabilityResponse;
import com.loylty.booking.exception.ApiException;
import com.loylty.booking.model.Hotel;
import com.loylty.booking.model.Inventory;
import com.loylty.booking.model.RoomType;
import com.loylty.booking.repository.HotelRepository;
import com.loylty.booking.repository.InventoryRepository;
import com.loylty.booking.repository.RoomTypeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final InventoryRepository inventoryRepository;
    private final ExternalHotelProvider externalHotelProvider;

    public HotelService(HotelRepository hotelRepository,
                        RoomTypeRepository roomTypeRepository,
                        InventoryRepository inventoryRepository,
                        ExternalHotelProvider externalHotelProvider) {
        this.hotelRepository = hotelRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.inventoryRepository = inventoryRepository;
        this.externalHotelProvider = externalHotelProvider;
    }

    public List<HotelCardResponse> searchByCity(String city) {
        List<Hotel> hotels = city == null || city.isBlank()
                ? hotelRepository.findAll()
                : hotelRepository.findByCityContainingIgnoreCase(city);

        List<HotelCardResponse> internal = hotels.stream()
                .map(this::toInternalCard)
                .toList();

        if (city == null || city.isBlank()) {
            return internal;
        }

        List<HotelCardResponse> external = externalHotelProvider.searchByCity(city);
        return mergeHotels(internal, external);
    }

    public List<HotelCardResponse> searchByBounds(double minLon, double minLat, double maxLon, double maxLat) {
        List<HotelCardResponse> internal = hotelRepository.findByLatitudeBetweenAndLongitudeBetween(minLat, maxLat, minLon, maxLon).stream()
                .map(this::toInternalCard)
                .toList();

        List<HotelCardResponse> external = externalHotelProvider.searchByBounds(minLon, minLat, maxLon, maxLat);
        return mergeHotels(internal, external);
    }

    public List<RoomAvailabilityResponse> getAvailability(Long hotelId, LocalDate checkIn, LocalDate checkOut, int guests) {
        if (!checkOut.isAfter(checkIn)) {
            throw new ApiException("checkOut must be after checkIn");
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights > 30) {
            throw new ApiException("Max stay is 30 nights in this demo");
        }

        List<RoomType> roomTypes = roomTypeRepository.findByHotelId(hotelId);
        List<RoomAvailabilityResponse> result = new ArrayList<>();

        for (RoomType roomType : roomTypes) {
            if (roomType.getCapacity() < guests) {
                continue;
            }

            List<Inventory> slices = inventoryRepository.findByRoomTypeIdAndStayDateBetween(roomType.getId(), checkIn, checkOut.minusDays(1));
            int minAvailable = slices.stream()
                    .map(inv -> inv.getTotalRooms() - inv.getReservedRooms())
                    .min(Comparator.naturalOrder())
                    .orElse(0);

            result.add(new RoomAvailabilityResponse(
                    roomType.getId(),
                    roomType.getName(),
                    roomType.getCapacity(),
                    roomType.getBasePrice(),
                    minAvailable
            ));
        }

        return result;
    }

    private HotelCardResponse toInternalCard(Hotel hotel) {
        Integer startingPrice = roomTypeRepository.findByHotelId(hotel.getId()).stream()
                .map(roomType -> roomType.getBasePrice().intValue())
                .min(Integer::compareTo)
                .orElse(null);

        return new HotelCardResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getCity(),
                hotel.getAddress(),
                hotel.getLatitude(),
                hotel.getLongitude(),
                hotel.getRating(),
                startingPrice,
                true,
                "INTERNAL"
        );
    }

    private List<HotelCardResponse> mergeHotels(List<HotelCardResponse> internal, List<HotelCardResponse> external) {
        List<HotelCardResponse> merged = new ArrayList<>(internal);
        for (HotelCardResponse ext : external) {
            boolean duplicate = internal.stream().anyMatch(in ->
                    Math.abs(in.getLatitude() - ext.getLatitude()) < 0.0005
                            && Math.abs(in.getLongitude() - ext.getLongitude()) < 0.0005
                            && in.getName().equalsIgnoreCase(ext.getName()));
            if (!duplicate) {
                merged.add(ext);
            }
        }
        return merged;
    }
}
