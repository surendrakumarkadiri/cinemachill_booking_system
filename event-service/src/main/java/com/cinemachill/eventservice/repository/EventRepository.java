package com.cinemachill.eventservice.repository;

import com.cinemachill.common.dto.AdminEventRequest;
import com.cinemachill.common.dto.AdminShowtimeRequest;
import com.cinemachill.common.dto.EventDto;
import com.cinemachill.common.dto.ShowtimeDto;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class EventRepository {

    private final Map<String, EventDto> events = new HashMap<>();
    private final Map<String, List<ShowtimeDto>> showtimes = new HashMap<>();

    @PostConstruct
    public void initializeSampleData() {
        EventDto sample = new EventDto();
        sample.setId(UUID.randomUUID().toString());
        sample.setName("Cinema Chill Premiere");
        sample.setVenueId("venue-1");
        sample.setLocation("Bangalore");
        sample.setArtistList(List.of("Lead Actor", "Supporting Artist"));
        sample.setDescription("A sample event for the Cinema Chill booking platform.");
        sample.setDuration(140);
        sample.setGenre("Drama");
        sample.setPosterUrl("https://example.com/poster.png");
        events.put(sample.getId(), sample);

        ShowtimeDto preview = new ShowtimeDto();
        preview.setId(UUID.randomUUID().toString());
        preview.setEventId(sample.getId());
        preview.setVenueId(sample.getVenueId());
        preview.setStartTime(OffsetDateTime.now().plusDays(1));
        preview.setEndTime(OffsetDateTime.now().plusDays(1).plusHours(2));
        preview.setTicketPrices(Map.of("REGULAR", 299.0, "PREMIUM", 499.0, "VIP", 799.0));
        preview.setAvailableSeats(180);
        showtimes.put(sample.getId(), new ArrayList<>(List.of(preview)));
    }

    public EventDto saveEvent(AdminEventRequest request) {
        EventDto event = new EventDto();
        event.setId(UUID.randomUUID().toString());
        event.setName(request.getName());
        event.setVenueId(request.getVenueId());
        event.setLocation(request.getLocation());
        event.setArtistList(request.getArtistList());
        event.setDescription(request.getDescription());
        event.setDuration(request.getDuration());
        event.setGenre(request.getGenre());
        event.setPosterUrl(request.getPosterUrl());
        events.put(event.getId(), event);
        return event;
    }

    public ShowtimeDto saveShowtime(AdminShowtimeRequest request) {
        ShowtimeDto showtime = new ShowtimeDto();
        showtime.setId(UUID.randomUUID().toString());
        showtime.setEventId(request.getEventId());
        showtime.setVenueId(request.getVenueId());
        showtime.setStartTime(request.getStartTime());
        showtime.setEndTime(request.getEndTime());
        showtime.setTicketPrices(request.getTicketPrices());
        showtime.setAvailableSeats(0);
        showtimes.computeIfAbsent(request.getEventId(), id -> new ArrayList<>()).add(showtime);
        return showtime;
    }

    public EventDto findEventById(String eventId) {
        return events.get(eventId);
    }

    public List<ShowtimeDto> findShowtimesByEventId(String eventId) {
        return showtimes.getOrDefault(eventId, Collections.emptyList());
    }

    public List<EventDto> searchEvents(String query, String location, OffsetDateTime date) {
        return events.values().stream()
                .filter(event -> query == null || query.isBlank() || event.getName().toLowerCase().contains(query.toLowerCase()))
                .filter(event -> location == null || location.isBlank() || event.getLocation().equalsIgnoreCase(location))
                .filter(event -> date == null || findShowtimesByEventId(event.getId()).stream()
                        .anyMatch(showtime -> showtime.getStartTime().toLocalDate().equals(date.toLocalDate())))
                .collect(Collectors.toList());
    }
}
