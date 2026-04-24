# Quiz Leaderboard System

Java solution for the Bajaj Finserv Health internship assignment.

## Overview

This application:

1. Polls the validator API exactly 10 times using `poll=0` through `poll=9`
2. Waits 5 seconds between poll requests
3. Deduplicates repeated quiz events using `roundId + "::" + participant`
4. Aggregates participant scores
5. Builds a leaderboard sorted by total score descending
6. Computes the grand total
7. Submits the leaderboard once

## Assignment Requirement Covered

The implementation follows the problem statement from the question paper:

- 10 polls are executed
- duplicate API response data is ignored correctly
- leaderboard is sorted by score descending with alphabetical tie-break
- total score is computed from deduplicated events only
- leaderboard is submitted once

## Project Structure

```text
src/main/java/com/bajaj/quiz/
|-- QuizLeaderboardApp.java
|-- client/
|   `-- QuizApiClient.java
|-- model/
|   |-- LeaderboardEntry.java
|   |-- PollResponse.java
|   |-- QuizEvent.java
|   |-- SubmitRequest.java
|   `-- SubmitResponse.java
`-- service/
    `-- LeaderboardService.java
```

## Tech Stack

- Java 17
- Maven
- Apache HttpClient 5
- Jackson Databind

## Configuration

Update the registration number in
`src/main/java/com/bajaj/quiz/QuizLeaderboardApp.java`:

```java
private static final String REG_NO = "2024CS101";
```

## Build

```bash
mvn clean package
```

## Run

```bash
java -jar target/quiz-leaderboard.jar
```

## Deduplication Logic

Each quiz event is uniquely identified by:

```text
roundId + "::" + participant
```

If the same participant score for the same round appears again in a later poll, it is treated
as duplicate data and ignored.

## API Details

Base URL:

```text
https://devapigw.vidalhealthtpa.com/srm-quiz-task
```

### Poll API

```http
GET /quiz/messages?regNo={regNo}&poll={0..9}
```

Example response:

```json
{
  "regNo": "2024CS101",
  "setId": "SET_1",
  "pollIndex": 0,
  "events": [
    { "roundId": "R1", "participant": "Alice", "score": 10 },
    { "roundId": "R1", "participant": "Bob", "score": 20 }
  ]
}
```

### Submit API

```http
POST /quiz/submit
```

Request body:

```json
{
  "regNo": "2024CS101",
  "leaderboard": [
    { "participant": "Bob", "totalScore": 295 },
    { "participant": "Alice", "totalScore": 280 },
    { "participant": "Charlie", "totalScore": 260 }
  ]
}
```

The assignment PDF shows a response like:

```json
{
  "isCorrect": true,
  "isIdempotent": true,
  "submittedTotal": 220,
  "expectedTotal": 220,
  "message": "Correct!"
}
```

During live testing, the API also returned a response shape like:

```json
{
  "regNo": "2024CS101",
  "totalPollsMade": 2536,
  "submittedTotal": 835,
  "attemptCount": 198
}
```

The code handles both formats.

## Verified Run Result

A successful live run produced this leaderboard:

```text
1. Bob      295
2. Alice    280
3. Charlie  260

Grand Total = 835
```

The same run was accepted by the live submit API with:

```text
submittedTotal = 835
```

## Notes

- If the validator service returns `503 no available server`, rerun the application later.
- The app does not submit if all 10 required polls do not succeed.
- Manual `java -cp` execution may show an SLF4J warning if the simple logger jar is not included in the runtime classpath.
