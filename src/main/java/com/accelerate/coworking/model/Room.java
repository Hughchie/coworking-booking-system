package com.accelerate.coworking.model;

public class Room {

    private int id;
    private String roomType;
    private int capacity;
    private String amenities;
    private String status;

    public Room() {
    }

    public Room(int id, String roomType, int capacity, String amenities, String status) {
        this.id = id;
        this.roomType = roomType;
        this.capacity = capacity;
        this.amenities = amenities;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
