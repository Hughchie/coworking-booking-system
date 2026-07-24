package com.accelerate.coworking.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Booking {

    private int id;
    private Client client;
    private Room room;
    private Staff staff;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int noOfParticipants;
    private String status;

    public Booking() {
    }

    public Booking(int id, Client client, Room room, Staff staff, LocalDate bookingDate,
                    LocalTime startTime, LocalTime endTime, int noOfParticipants, String status) {
        this.id = id;
        this.client = client;
        this.room = room;
        this.staff = staff;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.noOfParticipants = noOfParticipants;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public Staff getStaff() { return staff; }
    public void setStaff(Staff staff) { this.staff = staff; }

    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public int getNoOfParticipants() { return noOfParticipants; }
    public void setNoOfParticipants(int noOfParticipants) { this.noOfParticipants = noOfParticipants; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
