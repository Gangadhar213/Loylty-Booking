package com.loylty.booking.service;

import com.loylty.booking.dto.BookingRequest;
import com.loylty.booking.dto.BookingResponse;
import com.loylty.booking.exception.ApiException;
import com.loylty.booking.model.Booking;
import com.loylty.booking.model.BookingItem;
import com.loylty.booking.model.BookingStatus;
import com.loylty.booking.model.RoomType;
import com.loylty.booking.repository.BookingItemRepository;
import com.loylty.booking.repository.BookingRepository;
import com.loylty.booking.repository.InventoryRepository;
import com.loylty.booking.repository.RoomTypeRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class BookingService {

    private final RoomTypeRepository roomTypeRepository;
    private final InventoryRepository inventoryRepository;
    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;

    public BookingService(RoomTypeRepository roomTypeRepository, InventoryRepository inventoryRepository, BookingRepository bookingRepository, BookingItemRepository bookingItemRepository) {
        this.roomTypeRepository = roomTypeRepository;
        this.inventoryRepository = inventoryRepository;
        this.bookingRepository = bookingRepository;
        this.bookingItemRepository = bookingItemRepository;
    }

    @Transactional
    public BookingResponse confirmBooking(BookingRequest request) {
        if (!request.getCheckOut().isAfter(request.getCheckIn())) {
            throw new ApiException("checkOut must be after checkIn");
        }
        if (request.getQuantity() < 1) {
            throw new ApiException("quantity must be at least 1");
        }

        Booking existingBooking = bookingRepository.findByIdempotencyKey(request.getIdempotencyKey())
                .orElse(null);
        if (existingBooking != null) {
            return toResponse(existingBooking);
        }

        RoomType roomType = roomTypeRepository.findById(request.getRoomTypeId())
                .orElseThrow(() -> new ApiException("Room type not found"));

        long expectedNights = ChronoUnit.DAYS.between(request.getCheckIn(), request.getCheckOut());
        int updatedRows = inventoryRepository.reserveRangeIfAvailable(
                roomType.getId(),
                request.getCheckIn(),
                request.getCheckOut(),
                request.getQuantity()
        );

        if (updatedRows != expectedNights) {
            throw new ApiException("Room not available for full date range");
        }

        Booking booking = new Booking();
        booking.setReferenceCode(generateReferenceCode());
        booking.setGuestName(request.getGuestName());
        booking.setGuestEmail(request.getGuestEmail());
        booking.setCheckIn(request.getCheckIn());
        booking.setCheckOut(request.getCheckOut());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setIdempotencyKey(request.getIdempotencyKey());

        BigDecimal total = roomType.getBasePrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()))
                .multiply(BigDecimal.valueOf(expectedNights));
        booking.setTotalPrice(total);

        try {
            bookingRepository.saveAndFlush(booking);
        } catch (DataIntegrityViolationException ex) {
            Booking conflict = bookingRepository.findByIdempotencyKey(request.getIdempotencyKey())
                    .orElseThrow(() -> ex);
            return toResponse(conflict);
        }

        for (LocalDate date = request.getCheckIn(); date.isBefore(request.getCheckOut()); date = date.plusDays(1)) {
            BookingItem item = new BookingItem();
            item.setBooking(booking);
            item.setRoomType(roomType);
            item.setStayDate(date);
            item.setQuantity(request.getQuantity());
            item.setNightlyPrice(roomType.getBasePrice());
            bookingItemRepository.save(item);
        }

        return toResponse(booking);
    }

    private String generateReferenceCode() {
        return "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(booking.getReferenceCode(), booking.getStatus().name(), booking.getTotalPrice());
    }
}
