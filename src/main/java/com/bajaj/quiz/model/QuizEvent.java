package com.bajaj.quiz.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a single quiz event (one participant's score in one round).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuizEvent {

    @JsonProperty("roundId")
    private String roundId;

    @JsonProperty("participant")
    private String participant;

    @JsonProperty("score")
    private int score;

    public QuizEvent() {}

    public QuizEvent(String roundId, String participant, int score) {
        this.roundId = roundId;
        this.participant = participant;
        this.score = score;
    }

    public String getRoundId() { return roundId; }
    public String getParticipant() { return participant; }
    public int getScore() { return score; }

    /**
     * Unique deduplication key: combination of roundId + participant.
     * Two events with the same key are considered duplicates.
     */
    public String getDeduplicationKey() {
        return roundId + "::" + participant;
    }

    @Override
    public String toString() {
        return String.format("QuizEvent{roundId='%s', participant='%s', score=%d}", roundId, participant, score);
    }
}
