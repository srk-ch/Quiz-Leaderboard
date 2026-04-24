package com.bajaj.quiz.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SubmitResponse {

    @JsonProperty("isCorrect")
    private Boolean correct;

    @JsonProperty("isIdempotent")
    private Boolean idempotent;

    @JsonProperty("submittedTotal")
    private Integer submittedTotal;

    @JsonProperty("expectedTotal")
    private Integer expectedTotal;

    @JsonProperty("message")
    private String message;

    @JsonProperty("regNo")
    private String regNo;

    @JsonProperty("totalPollsMade")
    private Integer totalPollsMade;

    @JsonProperty("attemptCount")
    private Integer attemptCount;

    public SubmitResponse() {}

    public Boolean getCorrect() {
        return correct;
    }

    public Boolean getIdempotent() {
        return idempotent;
    }

    public Integer getSubmittedTotal() {
        return submittedTotal;
    }

    public Integer getExpectedTotal() {
        return expectedTotal;
    }

    public String getMessage() {
        return message;
    }

    public String getRegNo() {
        return regNo;
    }

    public Integer getTotalPollsMade() {
        return totalPollsMade;
    }

    public Integer getAttemptCount() {
        return attemptCount;
    }

    public boolean hasPdfStyleFields() {
        return correct != null || idempotent != null || expectedTotal != null || message != null;
    }

    public boolean hasLiveStyleFields() {
        return regNo != null || totalPollsMade != null || attemptCount != null;
    }

    public boolean isSubmissionAccepted(int computedTotal) {
        if (submittedTotal == null || submittedTotal != computedTotal) {
            return false;
        }

        if (Boolean.TRUE.equals(correct)) {
            return true;
        }

        if (expectedTotal != null) {
            return expectedTotal == computedTotal;
        }

        return hasLiveStyleFields();
    }

    @Override
    public String toString() {
        return "SubmitResponse{" +
                "correct=" + correct +
                ", idempotent=" + idempotent +
                ", submittedTotal=" + submittedTotal +
                ", expectedTotal=" + expectedTotal +
                ", message='" + message + '\'' +
                ", regNo='" + regNo + '\'' +
                ", totalPollsMade=" + totalPollsMade +
                ", attemptCount=" + attemptCount +
                '}';
    }
}
