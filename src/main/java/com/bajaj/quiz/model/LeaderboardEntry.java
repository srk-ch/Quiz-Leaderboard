package com.bajaj.quiz.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents one entry in the final leaderboard submission.
 */
public class LeaderboardEntry {

    @JsonProperty("participant")
    private String participant;

    @JsonProperty("totalScore")
    private int totalScore;

    public LeaderboardEntry() {}

    public LeaderboardEntry(String participant, int totalScore) {
        this.participant = participant;
        this.totalScore = totalScore;
    }

    public String getParticipant() { return participant; }
    public int getTotalScore() { return totalScore; }

    @Override
    public String toString() {
        return String.format("LeaderboardEntry{participant='%s', totalScore=%d}", participant, totalScore);
    }
}
