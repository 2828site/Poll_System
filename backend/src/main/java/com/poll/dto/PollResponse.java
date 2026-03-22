package com.poll.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PollResponse {
    private String id;
    private String question;
    private List<OptionResponse> options;
    private String type;
    private boolean hasPassword;
    private Long timeLimitStart;
    private Long timeLimitEnd;
    private Boolean hasVoted;
    private Long createdAt;
    private Long updatedAt;
    private String createdBy;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionResponse {
        private String id;
        private String text;
        private int votes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResultsResponse {
        private PollResponse poll;
        private Statistics statistics;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Statistics {
        private int totalVotes;
    }
}
