package com.poll.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "options")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Option {

    @Id
    private String id;

    @Column(nullable = false)
    private String text;

    @ElementCollection
    @CollectionTable(name = "option_votes", joinColumns = @JoinColumn(name = "option_id"))
    @Column(name = "fingerprint")
    private List<String> votes = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id")
    private Poll poll;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
    }

    public void addVote(String fingerprint) {
        if (!votes.contains(fingerprint)) {
            votes.add(fingerprint);
        }
    }

    public boolean hasVoted(String fingerprint) {
        return votes.contains(fingerprint);
    }
}
