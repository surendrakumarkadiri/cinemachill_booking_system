package com.cinemachill.searchservice.controller;

import com.cinemachill.common.dto.EventDto;
import com.cinemachill.searchservice.service.SearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "search-service running");
    }

    @GetMapping
    public List<EventDto> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String date
    ) {
        OffsetDateTime parsedDate = null;
        if (date != null && !date.isBlank()) {
            parsedDate = OffsetDateTime.parse(date + "T00:00:00Z");
        }
        return searchService.searchEvents(q, location, parsedDate);
    }
}
