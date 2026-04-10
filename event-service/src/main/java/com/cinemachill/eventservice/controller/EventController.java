package com.cinemachill.eventservice.controller;

import com.cinemachill.common.dto.AdminEventRequest;
import com.cinemachill.common.dto.AdminShowtimeRequest;
import com.cinemachill.common.dto.EventDto;
import com.cinemachill.common.dto.ShowtimeDto;
import com.cinemachill.eventservice.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "event-service running");
    }

    @GetMapping
    public List<EventDto> searchEvents(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String date
    ) {
        OffsetDateTime parsedDate = null;
        if (date != null && !date.isBlank()) {
            parsedDate = OffsetDateTime.parse(date + "T00:00:00Z");
        }
        return eventService.searchEvents(q, location, parsedDate);
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<EventDto> getEvent(@PathVariable String eventId) {
        EventDto event = eventService.getEvent(eventId);
        return event != null ? ResponseEntity.ok(event) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{eventId}/showtimes")
    public List<ShowtimeDto> getShowtimes(@PathVariable String eventId) {
        return eventService.getShowtimes(eventId);
    }

    @PostMapping("/admin/events")
    public ResponseEntity<EventDto> createEvent(@Valid @RequestBody AdminEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createEvent(request));
    }

    @PostMapping("/admin/showtimes")
    public ResponseEntity<ShowtimeDto> createShowtime(@Valid @RequestBody AdminShowtimeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createShowtime(request));
    }
}
