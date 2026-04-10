package com.cinemachill.booking.repository;

import com.cinemachill.booking.model.SeatHoldEntity;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class SeatHoldRepository {

    private final Map<String, SeatHoldEntity> store = new ConcurrentHashMap<>();

    public SeatHoldEntity save(SeatHoldEntity hold) {
        store.put(hold.getHoldId(), hold);
        return hold;
    }

    public Optional<SeatHoldEntity> findById(String holdId) {
        return Optional.ofNullable(store.get(holdId));
    }

    public List<SeatHoldEntity> findExpiredHolds() {
        return store.values().stream()
                .filter(hold -> hold.getStatus() == null || hold.getStatus().name().equals("PENDING"))
                .collect(Collectors.toList());
    }

    public void delete(String holdId) {
        store.remove(holdId);
    }

    public List<SeatHoldEntity> findAll() {
        return new ArrayList<>(store.values());
    }
}
