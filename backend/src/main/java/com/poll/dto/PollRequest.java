package com.poll.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PollRequest {
    private String question;
    private List<OptionDto> options;
    private String type;
    private String password;
    private Long timeLimitStart;
    private Long timeLimitEnd;
    private String createdBy;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionDto {
        private String text;
    }
}
