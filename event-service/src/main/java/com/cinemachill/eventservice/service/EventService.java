package com.cinemachill.eventservice.service;

import com.cinemachill.common.dto.AdminEventRequest;
import com.cinemachill.common.dto.AdminShowtimeRequest;
import com.cinemachill.common.dto.EventDto;
import com.cinemachill.common.dto.ShowtimeDto;
import com.cinemachill.eventservice.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public EventDto createEvent(AdminEventRequest request) {
        return repository.saveEvent(request);
    }

    public ShowtimeDto createShowtime(AdminShowtimeRequest request) {
        return repository.saveShowtime(request);
    }

    public EventDto getEvent(String eventId) {
        return repository.findEventById(eventId);
    }

    public List<ShowtimeDto> getShowtimes(String eventId) {
        return repository.findShowtimesByEventId(eventId);
    }

    public List<EventDto> searchEvents(String query, String location, OffsetDateTime date) {
        return repository.searchEvents(query, location, date);
    }
}
