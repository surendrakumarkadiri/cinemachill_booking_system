package com.cinemachill.booking.repository;

import com.cinemachill.booking.model.BookingEntity;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class BookingRepository {

    private final Map<String, BookingEntity> store = new ConcurrentHashMap<>();

    public BookingEntity save(BookingEntity entity) {
        store.put(entity.getId(), entity);
        return entity;
    }

    public Optional<BookingEntity> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public Optional<BookingEntity> findByHoldId(String holdId) {
        return store.values().stream()
                .filter(entity -> holdId.equals(entity.getHoldId()))
                .findFirst();
    }

    public Optional<BookingEntity> findByPaymentId(String paymentId) {
        return store.values().stream()
                .filter(entity -> paymentId != null && paymentId.equals(entity.getPaymentId()))
                .findFirst();
    }

    public List<BookingEntity> findByUserId(String userId) {
        return store.values().stream()
                .filter(entity -> userId.equals(entity.getUserId()))
                .collect(Collectors.toList());
    }

    public List<BookingEntity> findAll() {
        return new ArrayList<>(store.values());
    }

    public void delete(String id) {
        store.remove(id);
    }
}
