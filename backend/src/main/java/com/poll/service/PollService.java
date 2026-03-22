package com.poll.service;

import com.poll.dto.*;
import com.poll.entity.Admin;
import com.poll.entity.Option;
import com.poll.entity.Poll;
import com.poll.repository.PollRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PollService {

    private final PollRepository pollRepository;
    private final AuthService authService;

    public PollService(PollRepository pollRepository, AuthService authService) {
        this.pollRepository = pollRepository;
        this.authService = authService;
    }

    public List<PollResponse> getAllPolls() {
        return pollRepository.findAll().stream()
                .map(this::toPollResponse)
                .collect(Collectors.toList());
    }

    public PollResponse getPollById(String id) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poll not found"));
        return toPollResponse(poll);
    }

    @Transactional
    public PollResponse createPoll(PollRequest request) {
        Poll poll = new Poll();
        poll.setQuestion(request.getQuestion());
        poll.setType(request.getType());
        poll.setPassword(request.getPassword());
        poll.setTimeLimitStart(request.getTimeLimitStart());
        poll.setTimeLimitEnd(request.getTimeLimitEnd());
        poll.setHasVoted(false);
        poll.setCreatedBy(request.getCreatedBy());

        for (PollRequest.OptionDto optionDto : request.getOptions()) {
            Option option = new Option();
            option.setText(optionDto.getText());
            poll.addOption(option);
        }

        Poll saved = pollRepository.save(poll);
        return toPollResponse(saved);
    }

    @Transactional
    public PollResponse updatePoll(String id, PollRequest request) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        Admin currentAdmin = authService.getCurrentAdmin();
        if (currentAdmin == null) {
            throw new RuntimeException("Not authenticated");
        }

        boolean isSuperAdmin = currentAdmin.getRole() == Admin.Role.SUPER_ADMIN;
        boolean isCreator = poll.getCreatedBy() != null && poll.getCreatedBy().equals(currentAdmin.getUsername());

        if (!isSuperAdmin && !isCreator) {
            throw new RuntimeException("You do not have permission to edit this poll");
        }

        if (poll.getHasVoted()) {
            throw new RuntimeException("Cannot update poll after voting has started");
        }

        poll.setQuestion(request.getQuestion());
        poll.setType(request.getType());
        poll.setPassword(request.getPassword());
        poll.setTimeLimitStart(request.getTimeLimitStart());
        poll.setTimeLimitEnd(request.getTimeLimitEnd());
        poll.setUpdatedAt(System.currentTimeMillis());

        poll.clearOptions();
        for (PollRequest.OptionDto optionDto : request.getOptions()) {
            Option option = new Option();
            option.setText(optionDto.getText());
            poll.addOption(option);
        }

        Poll updated = pollRepository.save(poll);
        return toPollResponse(updated);
    }

    @Transactional
    public void deletePoll(String id) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        Admin currentAdmin = authService.getCurrentAdmin();
        if (currentAdmin == null) {
            throw new RuntimeException("Not authenticated");
        }

        boolean isSuperAdmin = currentAdmin.getRole() == Admin.Role.SUPER_ADMIN;
        boolean isCreator = poll.getCreatedBy() != null && poll.getCreatedBy().equals(currentAdmin.getUsername());

        if (!isSuperAdmin && !isCreator) {
            throw new RuntimeException("You do not have permission to delete this poll");
        }

        pollRepository.deleteById(id);
    }

    @Transactional
    public PollResponse vote(String id, VoteRequest request) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        if (poll.getHasVoted()) {
            throw new RuntimeException("Poll voting has ended");
        }

        if ("single".equals(poll.getType()) && request.getOptionIds().size() > 1) {
            throw new RuntimeException("單選投票只能選擇一個選項");
        }

        for (String optionId : request.getOptionIds()) {
            Option option = poll.getOptions().stream()
                    .filter(o -> o.getId().equals(optionId))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Option not found"));

            if (option.hasVoted(request.getFingerprint())) {
                throw new RuntimeException("You have already voted for this option");
            }

            option.addVote(request.getFingerprint());
        }

        poll.setHasVoted(true);
        poll.setUpdatedAt(System.currentTimeMillis());

        Poll updated = pollRepository.save(poll);
        return toPollResponse(updated);
    }

    public PollResponse.ResultsResponse getResults(String id) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        PollResponse pollResponse = toPollResponse(poll);

        int totalVotes = poll.getOptions().stream()
                .mapToInt(opt -> opt.getVotes().size())
                .sum();

        PollResponse.Statistics statistics = new PollResponse.Statistics(totalVotes);

        return new PollResponse.ResultsResponse(pollResponse, statistics);
    }

    public boolean verifyPassword(String id, String password) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        if (poll.getPassword() == null || poll.getPassword().isEmpty()) {
            return true;
        }

        return poll.getPassword().equals(password);
    }

    private PollResponse toPollResponse(Poll poll) {
        List<PollResponse.OptionResponse> optionResponses = poll.getOptions().stream()
                .map(opt -> new PollResponse.OptionResponse(
                        opt.getId(),
                        opt.getText(),
                        opt.getVotes().size()
                ))
                .collect(Collectors.toList());

        return new PollResponse(
                poll.getId(),
                poll.getQuestion(),
                optionResponses,
                poll.getType(),
                poll.getPassword() != null && !poll.getPassword().isEmpty(),
                poll.getTimeLimitStart(),
                poll.getTimeLimitEnd(),
                poll.getHasVoted(),
                poll.getCreatedAt(),
                poll.getUpdatedAt(),
                poll.getCreatedBy()
        );
    }
}
