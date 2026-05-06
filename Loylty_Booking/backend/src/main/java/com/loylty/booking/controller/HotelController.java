package com.loylty.booking.controller;

import com.loylty.booking.dto.HotelCardResponse;
import com.loylty.booking.dto.RoomAvailabilityResponse;
import com.loylty.booking.service.HotelService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping
    public List<HotelCardResponse> searchHotels(@RequestParam(required = false) String city) {
        return hotelService.searchByCity(city);
    }

    @GetMapping("/map")
    public List<HotelCardResponse> mapHotels(@RequestParam double minLon,
                                             @RequestParam double minLat,
                                             @RequestParam double maxLon,
                                             @RequestParam double maxLat) {
        return hotelService.searchByBounds(minLon, minLat, maxLon, maxLat);
    }

    @GetMapping("/{hotelId}/availability")
    public List<RoomAvailabilityResponse> availability(@PathVariable Long hotelId,
                                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                                                       @RequestParam(defaultValue = "1") int guests) {
        return hotelService.getAvailability(hotelId, checkIn, checkOut, guests);
    }
}
