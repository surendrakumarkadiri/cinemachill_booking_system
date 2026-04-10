package com.cinemachill.booking.repository;

import com.cinemachill.booking.model.SeatEntity;
import com.cinemachill.common.dto.SeatStatus;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class SeatRepository {

    private final Map<String, Map<String, SeatEntity>> seatStore = new HashMap<>();

    @PostConstruct
    public void initializeSampleSeats() {
        String showId = "show-1";
        Map<String, SeatEntity> seats = new HashMap<>();
        for (char row = 'A'; row <= 'D'; row++) {
            for (int number = 1; number <= 10; number++) {
                SeatEntity seat = new SeatEntity();
                seat.setShowId(showId);
                seat.setSeatId(row + String.valueOf(number));
                seat.setRow(String.valueOf(row));
                seat.setNumber(number);
                seat.setType(row == 'A' ? "VIP" : row == 'B' ? "PREMIUM" : "REGULAR");
                seat.setStatus(SeatStatus.AVAILABLE);
                seats.put(seat.getSeatId(), seat);
            }
        }
        seatStore.put(showId, seats);
    }

    public List<SeatEntity> findAllByShowId(String showId) {
        return seatStore.getOrDefault(showId, Collections.emptyMap()).values().stream().collect(Collectors.toList());
    }

    public SeatEntity findSeat(String showId, String seatId) {
        return seatStore.getOrDefault(showId, Collections.emptyMap()).get(seatId);
    }

    public void save(String showId, SeatEntity seat) {
        seatStore.computeIfAbsent(showId, id -> new HashMap<>()).put(seat.getSeatId(), seat);
    }

    public void saveAll(String showId, List<SeatEntity> seats) {
        seatStore.computeIfAbsent(showId, id -> new HashMap<>());
        seats.forEach(seat -> seatStore.get(showId).put(seat.getSeatId(), seat));
    }

    public int countAvailableSeats(String showId) {
        return (int) seatStore.getOrDefault(showId, Collections.emptyMap()).values().stream()
                .filter(seat -> seat.getStatus() == SeatStatus.AVAILABLE)
                .count();
    }
}
