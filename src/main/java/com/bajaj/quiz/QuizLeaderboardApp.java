package com.bajaj.quiz;

import com.bajaj.quiz.client.QuizApiClient;
import com.bajaj.quiz.model.LeaderboardEntry;
import com.bajaj.quiz.model.PollResponse;
import com.bajaj.quiz.model.SubmitRequest;
import com.bajaj.quiz.model.SubmitResponse;
import com.bajaj.quiz.service.LeaderboardService;

import java.util.List;
import java.util.Map;

public class QuizLeaderboardApp {

    private static final String REG_NO = "2024CS101";
    private static final int TOTAL_POLLS = 10;
    private static final long POLL_DELAY_MS = 5_000L;

    public static void main(String[] args) throws Exception {
        System.out.println("=============================================================");
        System.out.println("         QUIZ LEADERBOARD SYSTEM - Bajaj Finserv Health      ");
        System.out.println("=============================================================");
        System.out.println("Registration Number : " + REG_NO);
        System.out.println("Total polls planned : " + TOTAL_POLLS);
        System.out.println("Inter-poll delay    : " + POLL_DELAY_MS + " ms");
        System.out.println("-------------------------------------------------------------\n");

        LeaderboardService leaderboardService = new LeaderboardService();
        int successfulPolls = 0;
        int failedPolls = 0;

        try (QuizApiClient apiClient = new QuizApiClient(REG_NO)) {
            for (int pollIndex = 0; pollIndex < TOTAL_POLLS; pollIndex++) {
                System.out.printf("[POLL %d/%d] Fetching...%n", pollIndex + 1, TOTAL_POLLS);

                try {
                    PollResponse response = apiClient.fetchPoll(pollIndex);
                    System.out.printf("  setId=%s  pollIndex=%d  events=%d%n",
                            response.getSetId(),
                            response.getPollIndex(),
                            response.getEvents() != null ? response.getEvents().size() : 0);

                    leaderboardService.processPoll(response);
                    successfulPolls++;
                } catch (Exception e) {
                    failedPolls++;
                    System.out.printf("  [ERROR] Poll %d failed: %s%n", pollIndex, e.getMessage());
                    System.out.println("  Continuing to next poll...");
                }

                if (pollIndex < TOTAL_POLLS - 1) {
                    System.out.printf("  Waiting %d seconds before next poll...%n%n", POLL_DELAY_MS / 1000);
                    Thread.sleep(POLL_DELAY_MS);
                }
            }

            printLeaderboardSummary(leaderboardService, successfulPolls, failedPolls);

            if (successfulPolls != TOTAL_POLLS) {
                System.out.println("\n=== SUBMISSION SKIPPED ===");
                System.out.println("  The leaderboard was not submitted because all 10 required polls did not succeed.");
                System.out.println("  Please rerun the app when the remote API is stable.");
                printRunComplete();
                return;
            }

            List<LeaderboardEntry> leaderboard = leaderboardService.buildLeaderboard();
            int totalScore = leaderboardService.computeTotalScore();

            System.out.println("\n=== SUBMITTING LEADERBOARD ===");
            try {
                SubmitRequest submitRequest = new SubmitRequest(REG_NO, leaderboard);
                SubmitResponse submitResponse = apiClient.submitLeaderboard(submitRequest);

                System.out.println("\n=== SUBMISSION RESULT ===");
                if (submitResponse.hasPdfStyleFields()) {
                    System.out.println("  isCorrect      : " + submitResponse.getCorrect());
                    System.out.println("  isIdempotent   : " + submitResponse.getIdempotent());
                    System.out.println("  submittedTotal : " + submitResponse.getSubmittedTotal());
                    System.out.println("  expectedTotal  : " + submitResponse.getExpectedTotal());
                    System.out.println("  message        : " + submitResponse.getMessage());
                }

                if (submitResponse.hasLiveStyleFields()) {
                    System.out.println("  regNo          : " + submitResponse.getRegNo());
                    System.out.println("  totalPollsMade : " + submitResponse.getTotalPollsMade());
                    System.out.println("  attemptCount   : " + submitResponse.getAttemptCount());
                    if (!submitResponse.hasPdfStyleFields()) {
                        System.out.println("  submittedTotal : " + submitResponse.getSubmittedTotal());
                    }
                }

                if (submitResponse.isSubmissionAccepted(totalScore)) {
                    System.out.println("\n[SUCCESS] Leaderboard submitted. Total: " + totalScore);
                } else {
                    System.out.println("\n[WARN] Submission response indicates a mismatch or an unexpected response shape.");
                    System.out.println("       submitted=" + submitResponse.getSubmittedTotal()
                            + " expected=" + submitResponse.getExpectedTotal()
                            + " computed=" + totalScore);
                }
            } catch (Exception e) {
                System.out.println("\n=== SUBMISSION FAILED ===");
                System.out.println("  " + e.getMessage());
                System.out.println("  Poll processing completed successfully, but the final submit step did not.");
            }
        }

        printRunComplete();
    }

    private static void printLeaderboardSummary(LeaderboardService leaderboardService,
                                                int successfulPolls,
                                                int failedPolls) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("All polls completed.");
        System.out.println("Successful polls    : " + successfulPolls);
        System.out.println("Failed polls        : " + failedPolls);

        System.out.println("\n=== SCORE SUMMARY (before sorting) ===");
        Map<String, Integer> scoreSnapshot = leaderboardService.getScoreSnapshot();
        if (scoreSnapshot.isEmpty()) {
            System.out.println("  No participant scores collected.");
        } else {
            scoreSnapshot.forEach((participant, score) ->
                    System.out.printf("  %-20s : %d%n", participant, score));
        }

        List<LeaderboardEntry> leaderboard = leaderboardService.buildLeaderboard();
        int totalScore = leaderboardService.computeTotalScore();

        System.out.println("\n=== FINAL LEADERBOARD (sorted by score desc) ===");
        System.out.printf("  %-5s  %-20s  %s%n", "Rank", "Participant", "Total Score");
        System.out.println("  " + "-".repeat(40));
        for (int i = 0; i < leaderboard.size(); i++) {
            LeaderboardEntry entry = leaderboard.get(i);
            System.out.printf("  %-5d  %-20s  %d%n",
                    i + 1, entry.getParticipant(), entry.getTotalScore());
        }
        System.out.println("  " + "-".repeat(40));
        System.out.printf("  %-5s  %-20s  %d%n", "", "GRAND TOTAL", totalScore);
    }

    private static void printRunComplete() {
        System.out.println("\n=============================================================");
        System.out.println("                        RUN COMPLETE                         ");
        System.out.println("=============================================================");
    }
}
