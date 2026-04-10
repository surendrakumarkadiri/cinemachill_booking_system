package com.cinemachill.searchservice.service;

import com.cinemachill.common.dto.EventDto;
import com.cinemachill.searchservice.repository.SearchRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class SearchService {

    private final SearchRepository repository;

    public SearchService(SearchRepository repository) {
        this.repository = repository;
    }

    public List<EventDto> searchEvents(String query, String location, OffsetDateTime date) {
        return repository.search(query, location, date);
    }

    public void indexEvent(EventDto event) {
        repository.save(event);
    }
}
