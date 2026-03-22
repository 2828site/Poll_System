package com.poll.controller;

import com.poll.dto.*;
import com.poll.service.AuthService;
import com.poll.service.PollService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/polls")
public class PollController {

    private final PollService pollService;
    private final AuthService authService;

    public PollController(PollService pollService, AuthService authService) {
        this.pollService = pollService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<PollResponse>> getAllPolls() {
        return ResponseEntity.ok(pollService.getAllPolls());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PollResponse> getPoll(@PathVariable String id) {
        return ResponseEntity.ok(pollService.getPollById(id));
    }

    @PostMapping
    public ResponseEntity<PollResponse> createPoll(@RequestBody PollRequest request) {
        String currentUsername = getCurrentUsername();
        request.setCreatedBy(currentUsername);
        return ResponseEntity.ok(pollService.createPoll(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PollResponse> updatePoll(@PathVariable String id, @RequestBody PollRequest request) {
        return ResponseEntity.ok(pollService.updatePoll(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Boolean>> deletePoll(@PathVariable String id) {
        pollService.deletePoll(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/{id}/vote")
    public ResponseEntity<PollResponse> vote(@PathVariable String id, @RequestBody VoteRequest request) {
        return ResponseEntity.ok(pollService.vote(id, request));
    }

    @GetMapping("/{id}/results")
    public ResponseEntity<PollResponse.ResultsResponse> getResults(@PathVariable String id) {
        return ResponseEntity.ok(pollService.getResults(id));
    }

    @PostMapping("/{id}/verify-password")
    public ResponseEntity<Map<String, Boolean>> verifyPassword(@PathVariable String id, @RequestBody PasswordVerifyRequest request) {
        boolean valid = pollService.verifyPassword(id, request.getPassword());
        return ResponseEntity.ok(Map.of("valid", valid));
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "unknown";
    }
}
