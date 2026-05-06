package com.loylty.booking.controller;

import com.loylty.booking.dto.BookingRequest;
import com.loylty.booking.dto.BookingResponse;
import com.loylty.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/confirm")
    public BookingResponse confirm(@Valid @RequestBody BookingRequest request) {
        return bookingService.confirmBooking(request);
    }
}
