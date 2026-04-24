package com.bajaj.quiz.client;

import com.bajaj.quiz.model.PollResponse;
import com.bajaj.quiz.model.SubmitRequest;
import com.bajaj.quiz.model.SubmitResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;

import java.io.IOException;

public class QuizApiClient implements AutoCloseable {

    private static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    private static final String POLL_ENDPOINT = BASE_URL + "/quiz/messages";
    private static final String SUBMIT_ENDPOINT = BASE_URL + "/quiz/submit";

    private final CloseableHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String regNo;

    public QuizApiClient(String regNo) {
        this.regNo = regNo;
        this.httpClient = HttpClients.createDefault();
        this.objectMapper = new ObjectMapper();
    }

    public PollResponse fetchPoll(int pollIndex) throws IOException {
        String url = String.format("%s?regNo=%s&poll=%d", POLL_ENDPOINT, regNo, pollIndex);
        HttpGet request = new HttpGet(url);
        request.setHeader("Accept", "application/json");

        return httpClient.execute(request, response -> {
            int statusCode = response.getCode();
            String body = EntityUtils.toString(response.getEntity());

            if (statusCode != 200) {
                throw new IOException(
                        String.format("Poll %d failed - HTTP %d: %s", pollIndex, statusCode, body)
                );
            }
            return objectMapper.readValue(body, PollResponse.class);
        });
    }

    public SubmitResponse submitLeaderboard(SubmitRequest submitRequest) throws IOException {
        String requestBody = objectMapper.writeValueAsString(submitRequest);

        HttpPost request = new HttpPost(SUBMIT_ENDPOINT);
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Accept", "application/json");
        request.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

        return httpClient.execute(request, response -> {
            int statusCode = response.getCode();
            String body = EntityUtils.toString(response.getEntity());

            if (statusCode != 200 && statusCode != 201) {
                throw new IOException(
                        String.format("Submit failed - HTTP %d: %s", statusCode, body)
                );
            }
            return objectMapper.readValue(body, SubmitResponse.class);
        });
    }

    @Override
    public void close() throws IOException {
        httpClient.close();
    }
}
