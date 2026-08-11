package com.accelerate.coworking.model;

import java.time.LocalDateTime;

public class WifiAccess {

    private int id;
    private Client client;
    private Booking booking;
    private Staff issuedBy;
    private String accessCode;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;

    public WifiAccess() {
    }

    public WifiAccess(int id, Client client, Booking booking, Staff issuedBy, String accessCode,
                       LocalDateTime startTime, LocalDateTime endTime, String status) {
        this.id = id;
        this.client = client;
        this.booking = booking;
        this.issuedBy = issuedBy;
        this.accessCode = accessCode;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }

    public Staff getIssuedBy() { return issuedBy; }
    public void setIssuedBy(Staff issuedBy) { this.issuedBy = issuedBy; }

    public String getAccessCode() { return accessCode; }
    public void setAccessCode(String accessCode) { this.accessCode = accessCode; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
