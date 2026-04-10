package com.cinemachill.searchservice.repository;

import com.cinemachill.common.dto.EventDto;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class SearchRepository {

    private final Map<String, EventDto> events = new HashMap<>();

    @PostConstruct
    public void init() {
        EventDto sample = new EventDto();
        sample.setId("event-1");
        sample.setName("Cinema Chill Opening Night");
        sample.setVenueId("venue-1");
        sample.setLocation("Bangalore");
        sample.setArtistList(List.of("Star Performer", "Opening Act"));
        sample.setDescription("Big screen premiere with special seat availability.");
        sample.setDuration(120);
        sample.setGenre("Action");
        sample.setPosterUrl("https://example.com/opening-night.png");
        events.put(sample.getId(), sample);
    }

    public List<EventDto> search(String query, String location, OffsetDateTime date) {
        return events.values().stream()
                .filter(event -> query == null || query.isBlank() || event.getName().toLowerCase().contains(query.toLowerCase()) || event.getDescription().toLowerCase().contains(query.toLowerCase()))
                .filter(event -> location == null || location.isBlank() || event.getLocation().equalsIgnoreCase(location))
                .collect(Collectors.toList());
    }

    public void save(EventDto event) {
        events.put(event.getId(), event);
    }
}
