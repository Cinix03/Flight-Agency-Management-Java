package ro.mpp2025.tests;

import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

public class TestAPI {
    public static void main(String[] args) {
        RestTemplate restTemplate = new RestTemplate();
        String baseUrl = "http://localhost:8080";

        // 1. Login pentru a obține JWT
        Map<String, String> loginPayload = new HashMap<>();
        loginPayload.put("username", "george2");
        loginPayload.put("password", "parola");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> loginRequest = new HttpEntity<>(loginPayload, headers);

        ResponseEntity<Map> loginResponse = restTemplate.postForEntity(
                baseUrl + "/api/auth/login", loginRequest, Map.class);

        if (loginResponse.getStatusCode() != HttpStatus.OK || loginResponse.getBody() == null) {
            System.err.println("Login failed: HTTP " + loginResponse.getStatusCodeValue());
            return;
        }

        String token = (String) loginResponse.getBody().get("token");
        System.out.println("Obtained JWT: " + token);

        // Common headers pentru cererile cu token
        HttpHeaders authHeaders = new HttpHeaders();
        authHeaders.setContentType(MediaType.APPLICATION_JSON);
        authHeaders.setBearerAuth(token);

        // Testuri endpoint-uri
        testGet(restTemplate, baseUrl + "/api/zboruri", authHeaders);
        testGet(restTemplate, baseUrl + "/api/zboruri/filtrate?data=2025-06-01&destinatia=Paris", authHeaders);
        testGet(restTemplate, baseUrl + "/api/zboruri/destinatii", authHeaders);

        // Test fără token (401 așteptat) fără să crape programul
        testGet(restTemplate, baseUrl + "/api/zboruri", new HttpHeaders());
    }

    private static void testGet(RestTemplate restTemplate, String url, HttpHeaders headers) {
        HttpEntity<Void> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            System.out.println("\nGET " + url + " -> HTTP " + response.getStatusCodeValue());
            System.out.println(response.getBody());
        } catch (HttpClientErrorException e) {
            System.out.println("\nGET " + url + " -> HTTP " + e.getStatusCode().value());
            System.out.println("Response body: " + e.getResponseBodyAsString());
        }
    }
}