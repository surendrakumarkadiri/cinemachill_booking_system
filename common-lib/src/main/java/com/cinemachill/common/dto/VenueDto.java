package com.cinemachill.common.dto;

import java.util.Map;

public class VenueDto {

    private String id;
    private String name;
    private String location;
    private Integer totalSeats;
    private Integer rows;
    private Integer columnsPerRow;
    private Map<String, Integer> seatLayout;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public Integer getRows() {
        return rows;
    }

    public void setRows(Integer rows) {
        this.rows = rows;
    }

    public Integer getColumnsPerRow() {
        return columnsPerRow;
    }

    public void setColumnsPerRow(Integer columnsPerRow) {
        this.columnsPerRow = columnsPerRow;
    }

    public Map<String, Integer> getSeatLayout() {
        return seatLayout;
    }

    public void setSeatLayout(Map<String, Integer> seatLayout) {
        this.seatLayout = seatLayout;
    }
}
