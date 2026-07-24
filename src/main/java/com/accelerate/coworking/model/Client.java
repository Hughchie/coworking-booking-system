package com.accelerate.coworking.model;

import java.time.LocalDate;

public class Client {

    private int id;
    private String name;
    private String contactInfo;
    private String company;
    private LocalDate registeredDate;

    public Client() {
    }

    public Client(int id, String name, String contactInfo, String company, LocalDate registeredDate) {
        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
        this.company = company;
        this.registeredDate = registeredDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public LocalDate getRegisteredDate() { return registeredDate; }
    public void setRegisteredDate(LocalDate registeredDate) { this.registeredDate = registeredDate; }
}
