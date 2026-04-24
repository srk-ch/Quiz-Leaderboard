package com.bajaj.quiz.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Represents the full API response from GET /quiz/messages.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PollResponse {

    @JsonProperty("regNo")
    private String regNo;

    @JsonProperty("setId")
    private String setId;

    @JsonProperty("pollIndex")
    private int pollIndex;

    @JsonProperty("events")
    private List<QuizEvent> events;

    public PollResponse() {}

    public String getRegNo() { return regNo; }
    public String getSetId() { return setId; }
    public int getPollIndex() { return pollIndex; }
    public List<QuizEvent> getEvents() { return events; }

    @Override
    public String toString() {
        return String.format("PollResponse{regNo='%s', setId='%s', pollIndex=%d, events=%s}",
                regNo, setId, pollIndex, events);
    }
}
