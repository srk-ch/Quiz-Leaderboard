package com.bajaj.quiz.service;

import com.bajaj.quiz.model.LeaderboardEntry;
import com.bajaj.quiz.model.PollResponse;
import com.bajaj.quiz.model.QuizEvent;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Core business logic for the Quiz Leaderboard system.
 *
 * Key responsibilities:
 *  1. Deduplicate events using composite key (roundId + participant)
 *  2. Aggregate scores per participant
 *  3. Build a leaderboard sorted by totalScore (descending)
 *  4. Compute total combined score
 */
public class LeaderboardService {

    /**
     * Tracks which (roundId + participant) pairs have already been counted.
     * This is the central deduplication set.
     */
    private final Set<String> seenEventKeys = new HashSet<>();

    /**
     * Accumulates deduplicated scores per participant.
     */
    private final Map<String, Integer> scoreMap = new LinkedHashMap<>();

    /**
     * Processes one poll's response and incorporates non-duplicate events.
     *
     * @param pollResponse the API response from one poll call
     */
    public void processPoll(PollResponse pollResponse) {
        if (pollResponse == null || pollResponse.getEvents() == null) {
            System.out.println("  [WARN] Poll response is null or has no events - skipping.");
            return;
        }

        int accepted = 0;
        int rejected = 0;

        for (QuizEvent event : pollResponse.getEvents()) {
            String key = event.getDeduplicationKey();

            if (seenEventKeys.contains(key)) {
                System.out.printf("  [DUP]  Skipping duplicate: %s%n", event);
                rejected++;
            } else {
                seenEventKeys.add(key);
                scoreMap.merge(event.getParticipant(), event.getScore(), Integer::sum);
                System.out.printf("  [NEW]  Accepted: %s%n", event);
                accepted++;
            }
        }

        System.out.printf("  Poll %d processed: %d accepted, %d duplicates ignored.%n",
                pollResponse.getPollIndex(), accepted, rejected);
    }

    public List<LeaderboardEntry> buildLeaderboard() {
        return scoreMap.entrySet().stream()
                .map(entry -> new LeaderboardEntry(entry.getKey(), entry.getValue()))
                .sorted(Comparator
                        .comparingInt(LeaderboardEntry::getTotalScore).reversed()
                        .thenComparing(LeaderboardEntry::getParticipant))
                .collect(Collectors.toList());
    }

    public int computeTotalScore() {
        return scoreMap.values().stream().mapToInt(Integer::intValue).sum();
    }

    public Map<String, Integer> getScoreSnapshot() {
        return Collections.unmodifiableMap(scoreMap);
    }
}
