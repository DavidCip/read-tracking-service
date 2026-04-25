package com.example.readtrackingservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class SlackService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String botToken;
    private final String channelId;

    public SlackService(@Value("${slack.bot.token:}") String botToken,
                        @Value("${slack.channel.id:}") String channelId) {
        this.botToken = botToken;
        this.channelId = channelId;
    }

    public void post(String text) {
        if (botToken == null || botToken.isBlank() || channelId == null || channelId.isBlank()) {
            return;
        }

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(botToken);

        var payload = Map.of(
            "channel", channelId,
            "text", text
        );

        var request = new HttpEntity<>(payload, headers);

        restTemplate.postForEntity(
            "https://slack.com/api/chat.postMessage",
            request,
            String.class
        );
    }
}