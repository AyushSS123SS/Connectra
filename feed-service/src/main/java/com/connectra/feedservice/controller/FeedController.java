package com.connectra.feedservice.controller;


import com.connectra.feedservice.service.FeedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/feed")
@Slf4j
@RequiredArgsConstructor

public class FeedController {
    private final FeedService feedService;

    //our task is to get a paginated feed for our user
    //whenever our user logs in: the first thing is that our feeds should appear there.
    //if any of my connections posted something, then that recent post should be displayed at the top.


    //here we get paginated feed for a user and return list of postIds
    //client fetches full post details from Post Service
    private ResponseEntity<List<String>> getFeed(@PathVariable String userId,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size){

        return ResponseEntity.ok(
                feedService.getFeed(userId, page, size));
    }
    //clear feed: for testing purpose
    public ResponseEntity<String> clearFeed(@PathVariable String userId){
        feedService.clearFeed(userId);
        return ResponseEntity.ok().body("Feed cache cleared");
    }
}
