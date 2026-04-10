package com.cinemachill.common.dto;

import java.time.OffsetDateTime;
import java.util.Map;

public class ShowtimeDto {

    private String id;
    private String eventId;
    private String venueId;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;
    private Map<String, Double> ticketPrices;
    private Integer availableSeats;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getVenueId() {
        return venueId;
    }

    public void setVenueId(String venueId) {
        this.venueId = venueId;
    }

    public OffsetDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(OffsetDateTime startTime) {
        this.startTime = startTime;
    }

    public OffsetDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(OffsetDateTime endTime) {
        this.endTime = endTime;
    }

    public Map<String, Double> getTicketPrices() {
        return ticketPrices;
    }

    public void setTicketPrices(Map<String, Double> ticketPrices) {
        this.ticketPrices = ticketPrices;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }
}
