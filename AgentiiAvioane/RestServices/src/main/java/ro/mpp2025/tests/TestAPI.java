package ro.mpp2025.tests;

import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestAPI {
    public static void main(String[] args) {
        RestTemplate restTemplate = new RestTemplate();
        String baseUrl = "http://localhost:8080";

        // 1. Autentificare pentru JWT
        String token = obtainToken(restTemplate, baseUrl);
        if (token == null) return;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        // 2. Test CRUD pentru zboruri
        testGetAll(restTemplate, baseUrl, headers);
        Long newZborId = testCreate(restTemplate, baseUrl, headers);
        if (newZborId != null) {
            testGetById(restTemplate, baseUrl, headers, newZborId);
            testUpdate(restTemplate, baseUrl, headers, newZborId);
            testGetFiltered(restTemplate, baseUrl, headers);
            testGetDestinations(restTemplate, baseUrl, headers);
            testDelete(restTemplate, baseUrl, headers, newZborId);
            testGetByIdNotFound(restTemplate, baseUrl, headers, newZborId);
        }

        // 3. Test acces fără token
        testUnauthorized(restTemplate, baseUrl + "/api/zboruri");
    }

    private static String obtainToken(RestTemplate restTemplate, String baseUrl) {
        Map<String, String> loginPayload = new HashMap<>();
        loginPayload.put("username", "george2");
        loginPayload.put("password", "parola");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> loginRequest = new HttpEntity<>(loginPayload, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    baseUrl + "/api/auth/login", loginRequest, Map.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String token = (String) response.getBody().get("token");
                System.out.println("Obtained JWT: " + token);
                return token;
            }
        } catch (Exception e) {
            System.err.println("Login failed: " + e.getMessage());
        }
        return null;
    }

    private static void testGetAll(RestTemplate rt, String baseUrl, HttpHeaders headers) {
        System.out.println("\n=== GET All Zboruri ===");
        makeGet(rt, baseUrl + "/api/zboruri", headers);
    }

    private static void testGetById(RestTemplate rt, String baseUrl, HttpHeaders headers, Long id) {
        System.out.println("\n=== GET Zbor by ID " + id + " ===");
        makeGet(rt, baseUrl + "/api/zboruri/" + id, headers);
    }

    private static void testGetByIdNotFound(RestTemplate rt, String baseUrl, HttpHeaders headers, Long id) {
        System.out.println("\n=== GET Zbor by ID (not found) " + id + " ===");
        makeGet(rt, baseUrl + "/api/zboruri/" + id, headers);
    }

    private static void testGetFiltered(RestTemplate rt, String baseUrl, HttpHeaders headers) {
        System.out.println("\n=== GET Filtered (2025-06-01, Paris) ===");
        makeGet(rt, baseUrl + "/api/zboruri/filtrate?data=2025-06-01&destinatia=Paris", headers);
    }

    private static void testGetDestinations(RestTemplate rt, String baseUrl, HttpHeaders headers) {
        System.out.println("\n=== GET Destinations ===");
        makeGet(rt, baseUrl + "/api/zboruri/destinatii", headers);
    }

    private static Long testCreate(RestTemplate rt, String baseUrl, HttpHeaders headers) {
        System.out.println("\n=== POST Create Zbor ===");
        String url = baseUrl + "/api/zboruri";
        Map<String, Object> payload = new HashMap<>();
        payload.put("destinatia", "TestCity");
        payload.put("dataSiOraPlecarii", "2025-07-15T10:00:00");
        payload.put("aeroport", "TST");
        payload.put("numarLocuriDisponibile", 50);
        payload.put("pret", 123.45);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
        try {
            ResponseEntity<Zbor> response = rt.postForEntity(url, request, Zbor.class);
            System.out.println("POST -> HTTP " + response.getStatusCodeValue());
            Zbor created = response.getBody();
            System.out.println(created);
            return (created != null) ? created.getId() : null;
        } catch (HttpClientErrorException e) {
            System.err.println("POST failed: " + e.getStatusCode());
            return null;
        }
    }

    private static void testUpdate(RestTemplate rt, String baseUrl, HttpHeaders headers, Long id) {
        System.out.println("\n=== PUT Update Zbor " + id + " ===");
        String url = baseUrl + "/api/zboruri/" + id;
        Map<String, Object> payload = new HashMap<>();
        payload.put("destinatia", "UpdatedCity");
        payload.put("dataSiOraPlecarii", "2025-07-15T12:00:00");
        payload.put("aeroport", "UPD");
        payload.put("numarLocuriDisponibile", 45);
        payload.put("pret", 150.00);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
        try {
            ResponseEntity<Zbor> response = rt.exchange(url, HttpMethod.PUT, request, Zbor.class);
            System.out.println("PUT -> HTTP " + response.getStatusCodeValue());
            System.out.println(response.getBody());
        } catch (HttpClientErrorException e) {
            System.err.println("PUT failed: " + e.getStatusCode());
        }
    }

    private static void testDelete(RestTemplate rt, String baseUrl, HttpHeaders headers, Long id) {
        System.out.println("\n=== DELETE Zbor " + id + " ===");
        String url = baseUrl + "/api/zboruri/" + id;
        HttpEntity<Void> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<Void> response = rt.exchange(url, HttpMethod.DELETE, request, Void.class);
            System.out.println("DELETE -> HTTP " + response.getStatusCodeValue());
        } catch (HttpClientErrorException e) {
            System.err.println("DELETE failed: " + e.getStatusCode());
        }
    }

    private static void testUnauthorized(RestTemplate rt, String url) {
        System.out.println("\n=== GET without token ===");
        try {
            rt.getForEntity(url, String.class);
        } catch (HttpClientErrorException e) {
            System.out.println("Expected 401 -> HTTP " + e.getStatusCode().value());
        }
    }

    /**
     * Metodă comună pentru GET cu headers
     */
    private static void makeGet(RestTemplate rt, String url, HttpHeaders headers) {
        HttpEntity<Void> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<String> response = rt.exchange(url, HttpMethod.GET, request, String.class);
            System.out.println("GET -> HTTP " + response.getStatusCodeValue());
            System.out.println(response.getBody());
        } catch (HttpClientErrorException e) {
            System.out.println("GET -> HTTP " + e.getStatusCode().value());
            System.out.println("Response body: " + e.getResponseBodyAsString());
        }
    }

    // DTO class pentru deserializare răspuns
    public static class Zbor {
        private Long id;
        private String destinatia;
        private String dataSiOraPlecarii;
        private String aeroport;
        private Integer numarLocuriDisponibile;
        private double pret;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getDestinatia() { return destinatia; }
        public void setDestinatia(String destinatia) { this.destinatia = destinatia; }
        public String getDataSiOraPlecarii() { return dataSiOraPlecarii; }
        public void setDataSiOraPlecarii(String dataSiOraPlecarii) { this.dataSiOraPlecarii = dataSiOraPlecarii; }
        public String getAeroport() { return aeroport; }
        public void setAeroport(String aeroport) { this.aeroport = aeroport; }
        public Integer getNumarLocuriDisponibile() { return numarLocuriDisponibile; }
        public void setNumarLocuriDisponibile(Integer numarLocuriDisponibile) { this.numarLocuriDisponibile = numarLocuriDisponibile; }
        public double getPret() { return pret; }
        public void setPret(double pret) { this.pret = pret; }
        @Override
        public String toString() {
            return "Zbor{id=" + id + ", destinatia='" + destinatia + '\'' +
                    ", dataSiOraPlecarii='" + dataSiOraPlecarii + '\'' +
                    ", aeroport='" + aeroport + '\'' +
                    ", numarLocuriDisponibile=" + numarLocuriDisponibile +
                    ", pret=" + pret + '}';
        }
    }
}