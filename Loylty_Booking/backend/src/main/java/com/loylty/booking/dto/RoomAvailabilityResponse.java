package com.loylty.booking.dto;

import java.math.BigDecimal;

public class RoomAvailabilityResponse {

    private Long roomTypeId;
    private String roomTypeName;
    private int capacity;
    private BigDecimal pricePerNight;
    private int minAvailableRooms;

    public RoomAvailabilityResponse(Long roomTypeId, String roomTypeName, int capacity, BigDecimal pricePerNight, int minAvailableRooms) {
        this.roomTypeId = roomTypeId;
        this.roomTypeName = roomTypeName;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
        this.minAvailableRooms = minAvailableRooms;
    }

    public Long getRoomTypeId() {
        return roomTypeId;
    }

    public String getRoomTypeName() {
        return roomTypeName;
    }

    public int getCapacity() {
        return capacity;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public int getMinAvailableRooms() {
        return minAvailableRooms;
    }
}
