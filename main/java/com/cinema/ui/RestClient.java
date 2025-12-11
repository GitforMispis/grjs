package com.cinema.ui;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Component
public class RestClient {

    private static final String BASE_URL = "http://localhost:8099/api";
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public RestClient() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public boolean checkConnection() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(BASE_URL + "/health", String.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            return false;
        }
    }

    // ========== КИНОТЕАТРЫ ==========

    public List<Map<String, Object>> getCinemas() {
        try {
            ResponseEntity<List> response = restTemplate.getForEntity(BASE_URL + "/cinemas", List.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public Map<String, Object> createCinema(Map<String, String> cinemaData) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(cinemaData, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                BASE_URL + "/cinemas", request, Map.class);

        return response.getBody();
    }

    // ========== ФИЛЬМЫ ==========

    public List<Map<String, Object>> getMovies() {
        try {
            ResponseEntity<List> response = restTemplate.getForEntity(
                    BASE_URL + "/cinemas/movies", List.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public Map<String, Object> createMovie(Map<String, Object> movieData) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(movieData, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                BASE_URL + "/cinemas/movies", request, Map.class);

        return response.getBody();
    }

    // ========== РАСПИСАНИЕ ==========

    public List<Map<String, Object>> getSchedules(Date date) {
        try {
            String url = BASE_URL + "/cinemas/schedules/date";
            if (date != null) {
                // Форматируем дату для API
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd'T'00:00:00");
                url += "?date=" + sdf.format(date);
            }

            ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public Map<String, Object> createSchedule(Map<String, Object> scheduleData) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(scheduleData, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                BASE_URL + "/cinemas/schedules", request, Map.class);

        return response.getBody();
    }

    // ========== ЗАЛЫ ==========

    public List<Map<String, Object>> getHalls(Long cinemaId) {
        try {
            ResponseEntity<List> response = restTemplate.getForEntity(
                    BASE_URL + "/cinemas/" + cinemaId + "/halls", List.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public Map<String, Object> createHall(Long cinemaId, Map<String, Object> hallData) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(hallData, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                BASE_URL + "/cinemas/" + cinemaId + "/halls", request, Map.class);

        return response.getBody();
    }

    // ========== МЕСТА ==========

    public List<Map<String, Object>> getSeats(Long hallId) {
        try {
            ResponseEntity<List> response = restTemplate.getForEntity(
                    BASE_URL + "/cinemas/halls/" + hallId + "/seats", List.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    // ========== БРОНИРОВАНИЕ ==========

    public Map<String, Object> reserveSeat(Long scheduleId, Long seatId, String userPhone) {
        Map<String, Object> requestData = new HashMap<>();
        requestData.put("scheduleId", scheduleId);
        requestData.put("seatId", seatId);
        requestData.put("userPhone", userPhone);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestData, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                BASE_URL + "/bookings/reserve", request, Map.class);

        return response.getBody();
    }

    public Map<String, Object> confirmBooking(Long bookingId, String userPhone) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        String url = BASE_URL + "/bookings/" + bookingId + "/confirm?userPhone=" + userPhone;

        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        return response.getBody();
    }

    // ========== БИЛЕТЫ ==========

    public Map<String, Object> purchaseTicket(Long bookingId, String pricingStrategy) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        String url = BASE_URL + "/tickets/purchase/" + bookingId;
        if (pricingStrategy != null) {
            url += "?pricingStrategy=" + pricingStrategy;
        }

        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        return response.getBody();
    }

    public Map<String, Object> getTicketByCode(String ticketCode) {
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(
                    BASE_URL + "/tickets/code/" + ticketCode, Map.class);
            return response.getBody();
        } catch (Exception e) {
            return null;
        }
    }
}