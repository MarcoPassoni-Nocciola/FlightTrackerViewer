package com.flighttracker;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FlightService {
    private static final String API_URL = "https://airlabs.co/api/v9/flights";
    private final String apiKey;
    private final HttpClient httpClient;
    private final Gson gson;

    public FlightService(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
    }

    public List<Flight> getFlightsByArrIata(String arrIata) throws IOException, InterruptedException {
        String url = String.format("%s?api_key=%s&arr_iata=%s",
                API_URL,
                URLEncoder.encode(apiKey, StandardCharsets.UTF_8),
                URLEncoder.encode(arrIata, StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("API request failed with status code: " + response.statusCode());
        }

        JsonObject jsonResponse = JsonParser.parseString(response.body()).getAsJsonObject();
        
        if (jsonResponse.has("error")) {
             throw new IOException("API Error: " + jsonResponse.get("error").getAsJsonObject().get("message").getAsString());
        }

        List<Flight> flights = new ArrayList<>();
        if (jsonResponse.has("response")) {
            JsonArray responseArray = jsonResponse.getAsJsonArray("response");
            for (JsonElement element : responseArray) {
                flights.add(gson.fromJson(element, Flight.class));
            }
        }

        return flights;
    }
}
