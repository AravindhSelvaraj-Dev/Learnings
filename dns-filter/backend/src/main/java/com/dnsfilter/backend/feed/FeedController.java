package com.dnsfilter.backend.feed;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/feeds")
public class FeedController {

    private final FeedRepository repository;

    public FeedController(FeedRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Feed> getAll() {
        return repository.findAll();
    }
}
