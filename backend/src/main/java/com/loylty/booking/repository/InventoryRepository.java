package com.loylty.booking.repository;

import com.loylty.booking.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByRoomTypeIdAndStayDateBetween(Long roomTypeId, LocalDate from, LocalDate to);

        @Modifying(flushAutomatically = true, clearAutomatically = true)
        @Query("""
                        update Inventory i
                             set i.reservedRooms = i.reservedRooms + :quantity
                         where i.roomType.id = :roomTypeId
                             and i.stayDate >= :from
                             and i.stayDate < :toExclusive
                             and (i.totalRooms - i.reservedRooms) >= :quantity
                        """)
        int reserveRangeIfAvailable(@Param("roomTypeId") Long roomTypeId,
                                                                @Param("from") LocalDate from,
                                                                @Param("toExclusive") LocalDate toExclusive,
                                                                @Param("quantity") int quantity);
}
