package com.cinemachill.booking.controller;

import com.cinemachill.booking.model.SeatEntity;
import com.cinemachill.booking.service.BookingService;
import com.cinemachill.common.dto.BookingConfirmRequest;
import com.cinemachill.common.dto.BookingHoldResponse;
import com.cinemachill.common.dto.BookingReserveRequest;
import com.cinemachill.common.dto.BookingResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingFlowController {

    private final BookingService bookingService;

    public BookingFlowController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/bookings/user/{userId}")
    public List<BookingResponse> getBookingsByUser(@PathVariable String userId) {
        return bookingService.findBookingsByUser(userId);
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<BookingResponse> getBooking(@PathVariable String bookingId) {
        return bookingService.findBookingById(bookingId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/showtime/{showId}/seats")
    public List<SeatEntity> getSeatMap(@PathVariable String showId) {
        return bookingService.getSeatMap(showId);
    }

    @PostMapping("/booking/reserve")
    public ResponseEntity<BookingHoldResponse> reserveSeats(@Valid @RequestBody BookingReserveRequest request) {
        BookingHoldResponse hold = bookingService.reserveSeats(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(hold);
    }

    @PostMapping("/booking/confirm")
    public ResponseEntity<BookingResponse> confirmBooking(@Valid @RequestBody BookingConfirmRequest request) {
        try {
            return ResponseEntity.ok(bookingService.confirmBooking(request));
        } catch (IllegalStateException | IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/booking/release/{holdId}")
    public ResponseEntity<Void> releaseHold(@PathVariable String holdId) {
        return bookingService.releaseHold(holdId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
