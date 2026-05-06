package com.loylty.booking.dto;

public class HotelCardResponse {

    private Long id;
    private String name;
    private String city;
    private String address;
    private double latitude;
    private double longitude;
    private double rating;
    private Integer startingPrice;
    private boolean bookable;
    private String source;

    public HotelCardResponse(Long id, String name, String city, String address, double latitude, double longitude, double rating) {
        this(id, name, city, address, latitude, longitude, rating, null, true, "INTERNAL");
    }

    public HotelCardResponse(Long id, String name, String city, String address, double latitude, double longitude, double rating, Integer startingPrice, boolean bookable, String source) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.rating = rating;
        this.startingPrice = startingPrice;
        this.bookable = bookable;
        this.source = source;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getRating() {
        return rating;
    }

    public Integer getStartingPrice() {
        return startingPrice;
    }

    public boolean isBookable() {
        return bookable;
    }

    public String getSource() {
        return source;
    }
}
