package com.example.demo.client;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Component
public class AuthClient {
    private final RestTemplate restTemplate;
    public AuthClient(RestTemplate restTemplate) { this.restTemplate = restTemplate; }
    @SuppressWarnings("unchecked")
    public Map<String, Object> getAuthenticatedProfile(Long userId, String bearerToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, bearerToken);
        ResponseEntity<Map> response = restTemplate.exchange("http://auth-service/auth/profile/{userId}",
                HttpMethod.GET, new HttpEntity<>(headers), Map.class, userId);
        return response.getBody();
    }
}
