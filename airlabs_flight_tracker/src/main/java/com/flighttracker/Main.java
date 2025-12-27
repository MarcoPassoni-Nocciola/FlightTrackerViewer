package com.flighttracker;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String apiKey = System.getenv("AIRLABS_API_KEY");

        if (apiKey == null || apiKey.isEmpty()) {
            System.out.print("Enter your AirLabs API Key: ");
            apiKey = scanner.nextLine().trim();
        }

        if (apiKey.isEmpty()) {
            System.err.println("API Key is required.");
            return;
        }

        System.out.print("Enter Arrival IATA code (e.g., LHR, JFK): ");
        String arrIata = scanner.nextLine().trim();

        if (arrIata.isEmpty()) {
            System.err.println("Arrival IATA code is required.");
            return;
        }

        FlightService flightService = new FlightService(apiKey);
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        System.out.println("Fetching flights for " + arrIata + "...");

        try {
            List<Flight> flights = flightService.getFlightsByArrIata(arrIata);

            if (flights.isEmpty()) {
                System.out.println("No flights found for " + arrIata);
                scheduler.shutdown();
                return;
            }

            System.out.println("Found " + flights.size() + " flights. Starting cycle...");

            Runnable displayTask = new Runnable() {
                private int index = 0;

                @Override
                public void run() {
                    if (flights.isEmpty())
                        return;

                    Flight flight = flights.get(index);
                    System.out.println(flight);

                    index = (index + 1) % flights.size();
                }
            };

            scheduler.scheduleAtFixedRate(displayTask, 0, 5, TimeUnit.SECONDS);

        } catch (Exception e) {
            System.err.println("Error fetching flights: " + e.getMessage());
            scheduler.shutdown();
        }
    }
}
