package com.cinemachill.booking.service;

import com.cinemachill.booking.model.BookingEntity;
import com.cinemachill.booking.model.SeatEntity;
import com.cinemachill.booking.model.SeatHoldEntity;
import com.cinemachill.booking.repository.BookingRepository;
import com.cinemachill.booking.repository.SeatHoldRepository;
import com.cinemachill.booking.repository.SeatRepository;
import com.cinemachill.common.dto.BookingConfirmRequest;
import com.cinemachill.common.dto.BookingHoldResponse;
import com.cinemachill.common.dto.BookingReserveRequest;
import com.cinemachill.common.dto.BookingResponse;
import com.cinemachill.common.dto.BookingStatus;
import com.cinemachill.common.dto.SeatStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final SeatHoldRepository seatHoldRepository;
    private final KafkaProducerService kafkaProducerService;
    private final ConcurrentMap<String, Object> showLocks = new ConcurrentHashMap<>();

    public BookingService(BookingRepository bookingRepository,
                          SeatRepository seatRepository,
                          SeatHoldRepository seatHoldRepository,
                          KafkaProducerService kafkaProducerService) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.seatHoldRepository = seatHoldRepository;
        this.kafkaProducerService = kafkaProducerService;
    }

    public BookingHoldResponse reserveSeats(BookingReserveRequest request) {
        String showId = request.getShowId();
        Object lock = showLocks.computeIfAbsent(showId, key -> new Object());
        synchronized (lock) {
            List<SeatEntity> selectedSeats = request.getSeatIds().stream()
                    .map(id -> seatRepository.findSeat(showId, id))
                    .collect(Collectors.toList());
            if (selectedSeats.contains(null)) {
                throw new IllegalArgumentException("One or more seats do not exist for show " + showId);
            }
            boolean anyUnavailable = selectedSeats.stream()
                    .anyMatch(seat -> seat.getStatus() != SeatStatus.AVAILABLE);
            if (anyUnavailable) {
                throw new IllegalStateException("One or more selected seats are not available");
            }
            String holdId = UUID.randomUUID().toString();
            OffsetDateTime expiresAt = OffsetDateTime.now().plusMinutes(15);
            selectedSeats.forEach(seat -> {
                seat.setStatus(SeatStatus.HELD);
                seat.setHeldBy(holdId);
                seatRepository.save(showId, seat);
            });
            SeatHoldEntity hold = new SeatHoldEntity();
            hold.setHoldId(holdId);
            hold.setShowId(showId);
            hold.setUserId(request.getUserId());
            hold.setSeatIds(new ArrayList<>(request.getSeatIds()));
            hold.setCreatedAt(OffsetDateTime.now());
            hold.setExpiresAt(expiresAt);
            hold.setStatus(BookingStatus.CREATED);
            seatHoldRepository.save(hold);
            BookingHoldResponse response = new BookingHoldResponse();
            response.setHoldId(holdId);
            response.setShowId(showId);
            response.setUserId(request.getUserId());
            response.setSeatIds(request.getSeatIds());
            response.setExpiresAt(expiresAt);
            response.setTotalAmount(calculateTotalAmount(selectedSeats));
            return response;
        }
    }

    public BookingResponse confirmBooking(BookingConfirmRequest request) {
        SeatHoldEntity hold = seatHoldRepository.findById(request.getHoldId())
                .orElseThrow(() -> new IllegalArgumentException("Hold not found"));

        if (hold.getExpiresAt().isBefore(OffsetDateTime.now())) {
            releaseHold(hold.getHoldId());
            throw new IllegalStateException("Hold has expired");
        }
        if (hold.getStatus() != BookingStatus.CREATED) {
            throw new IllegalStateException("Hold is not pending confirmation");
        }
        if (bookingRepository.findByPaymentId(request.getIdempotencyKey()).isPresent()) {
            return bookingRepository.findByPaymentId(request.getIdempotencyKey())
                    .map(this::map)
                    .orElseThrow();
        }

        String bookingId = UUID.randomUUID().toString();
        String showId = hold.getShowId();
        Object lock = showLocks.computeIfAbsent(showId, key -> new Object());
        synchronized (lock) {
            List<SeatEntity> selectedSeats = hold.getSeatIds().stream()
                    .map(id -> seatRepository.findSeat(showId, id))
                    .collect(Collectors.toList());
            selectedSeats.forEach(seat -> {
                seat.setStatus(SeatStatus.BOOKED);
                seat.setBookingId(bookingId);
                seat.setBookedBy(hold.getUserId());
                seat.setHeldBy(null);
                seatRepository.save(showId, seat);
            });
            BookingEntity booking = new BookingEntity();
            booking.setId(bookingId);
            booking.setHoldId(hold.getHoldId());
            booking.setShowId(showId);
            booking.setUserId(hold.getUserId());
            booking.setSeatIds(new ArrayList<>(hold.getSeatIds()));
            booking.setPaymentId(request.getIdempotencyKey());
            booking.setTotalAmount(calculateTotalAmount(selectedSeats));
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setCreatedAt(hold.getCreatedAt());
            booking.setConfirmedAt(OffsetDateTime.now());
            bookingRepository.save(booking);
            hold.setStatus(BookingStatus.CONFIRMED);
            seatHoldRepository.save(hold);
            kafkaProducerService.sendBookingConfirmed(map(booking));
            return map(booking);
        }
    }

    public boolean releaseHold(String holdId) {
        Optional<SeatHoldEntity> holdOpt = seatHoldRepository.findById(holdId);
        if (holdOpt.isEmpty()) {
            return false;
        }
        SeatHoldEntity hold = holdOpt.get();
        String showId = hold.getShowId();
        Object lock = showLocks.computeIfAbsent(showId, key -> new Object());
        synchronized (lock) {
            if (hold.getStatus() == BookingStatus.CONFIRMED) {
                return false;
            }
            hold.setStatus(BookingStatus.CANCELLED);
            seatHoldRepository.save(hold);
            hold.getSeatIds().forEach(seatId -> {
                SeatEntity seat = seatRepository.findSeat(showId, seatId);
                if (seat != null && seat.getStatus() == SeatStatus.HELD && holdId.equals(seat.getHeldBy())) {
                    seat.setStatus(SeatStatus.AVAILABLE);
                    seat.setHeldBy(null);
                    seatRepository.save(showId, seat);
                }
            });
            return true;
        }
    }

    public Optional<BookingResponse> findBookingById(String bookingId) {
        return bookingRepository.findById(bookingId).map(this::map);
    }

    public List<BookingResponse> findBookingsByUser(String userId) {
        if ("*".equals(userId)) {
            return bookingRepository.findAll().stream().map(this::map).collect(Collectors.toList());
        }
        return bookingRepository.findByUserId(userId).stream().map(this::map).collect(Collectors.toList());
    }

    public List<BookingResponse> findAll() {
        return bookingRepository.findAll().stream().map(this::map).collect(Collectors.toList());
    }

    public boolean cancel(String bookingId) {
        Optional<BookingEntity> existing = bookingRepository.findById(bookingId);
        if (existing.isEmpty()) {
            return false;
        }
        bookingRepository.delete(bookingId);
        return true;
    }

    public List<SeatEntity> getSeatMap(String showId) {
        return seatRepository.findAllByShowId(showId);
    }

    @Scheduled(fixedDelayString = "60000")
    public void expirePendingHolds() {
        List<SeatHoldEntity> expiredHolds = seatHoldRepository.findAll().stream()
                .filter(hold -> hold.getStatus() == BookingStatus.CREATED && hold.getExpiresAt().isBefore(OffsetDateTime.now()))
                .collect(Collectors.toList());
        expiredHolds.forEach(hold -> releaseHold(hold.getHoldId()));
    }

    private double calculateTotalAmount(List<SeatEntity> seats) {
        return seats.stream()
                .mapToDouble(seat -> switch (seat.getType()) {
                    case "VIP" -> 799.0;
                    case "PREMIUM" -> 499.0;
                    default -> 299.0;
                })
                .sum();
    }

    private BookingResponse map(BookingEntity entity) {
        BookingResponse response = new BookingResponse();
        response.setBookingId(entity.getId());
        response.setHoldId(entity.getHoldId());
        response.setShowId(entity.getShowId());
        response.setPaymentId(entity.getPaymentId());
        response.setSeatIds(entity.getSeatIds());
        response.setTotalAmount(entity.getTotalAmount());
        response.setConfirmedAt(entity.getConfirmedAt());
        return response;
    }
}
