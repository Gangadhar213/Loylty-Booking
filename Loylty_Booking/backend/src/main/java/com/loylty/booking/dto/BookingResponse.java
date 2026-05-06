package com.loylty.booking.dto;

import java.math.BigDecimal;

public class BookingResponse {

    private String referenceCode;
    private String status;
    private BigDecimal totalPrice;

    public BookingResponse(String referenceCode, String status, BigDecimal totalPrice) {
        this.referenceCode = referenceCode;
        this.status = status;
        this.totalPrice = totalPrice;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
}
