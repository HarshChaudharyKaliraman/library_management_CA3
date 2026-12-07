package com.library.borrow.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final RestTemplate restTemplate;
    private final String userServiceUrl;

    public NotificationService(
            RestTemplate restTemplate,
            @Value("${services.user.url:http://localhost:8082}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }

    // Asynchronous call: runs in a separate background thread
    @Async
    public void sendNotification(Long userId, String message) {
        try {
            String url = userServiceUrl + "/users/" + userId + "/notify";
            restTemplate.postForObject(url, Map.of("message", message), String.class);
            log.info("Async notification sent to user {}", userId);
        } catch (Exception ex) {
            log.warn("Failed to send async notification to user {}: {}", userId, ex.getMessage());
        }
    }
}
