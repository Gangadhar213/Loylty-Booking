package com.loylty.booking.repository;

import com.loylty.booking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
	Optional<Booking> findByIdempotencyKey(String idempotencyKey);
}
