package com.bajaj.quiz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Request body for POST /quiz/submit.
 */
public class SubmitRequest {

    @JsonProperty("regNo")
    private String regNo;

    @JsonProperty("leaderboard")
    private List<LeaderboardEntry> leaderboard;

    public SubmitRequest() {}

    public SubmitRequest(String regNo, List<LeaderboardEntry> leaderboard) {
        this.regNo = regNo;
        this.leaderboard = leaderboard;
    }

    public String getRegNo() { return regNo; }
    public List<LeaderboardEntry> getLeaderboard() { return leaderboard; }
}
