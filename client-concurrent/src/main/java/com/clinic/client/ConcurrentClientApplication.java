package com.clinic.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ConcurrentClientApplication {

    public static void main(String[] args) throws InterruptedException {
        Map<String, String> options = parseArgs(args);
        int threads = Integer.parseInt(options.getOrDefault("threads", "20"));
        int requests = Integer.parseInt(options.getOrDefault("requests", "200"));
        String service = options.getOrDefault("service", "General");
        String baseUrl = options.getOrDefault("baseUrl", "http://localhost:8080");

        String endpoint = baseUrl + "/api/tickets";
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        AtomicInteger created = new AtomicInteger();
        AtomicInteger errors = new AtomicInteger();
        AtomicLong totalNanos = new AtomicLong();

        for (int i = 0; i < requests; i++) {
            executor.submit(() -> {
                long start = System.nanoTime();
                try {
                    String payload = "{\"service\":\"" + service + "\"}";
                    HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                            .timeout(Duration.ofSeconds(10))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(payload))
                            .build();

                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    if (response.statusCode() == 201) {
                        created.incrementAndGet();
                    } else {
                        errors.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    errors.incrementAndGet();
                    Thread.currentThread().interrupt();
                } catch (IOException e) {
                    errors.incrementAndGet();
                } finally {
                    totalNanos.addAndGet(System.nanoTime() - start);
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.MINUTES);

        double avgMs = requests == 0 ? 0 : (totalNanos.get() / 1_000_000.0) / requests;

        System.out.println("=== Resultado Cliente Concurrente ===");
        System.out.println("Solicitudes totales: " + requests);
        System.out.println("Tickets creados: " + created.get());
        System.out.println("Errores: " + errors.get());
        System.out.printf("Tiempo promedio por solicitud (ms): %.2f%n", avgMs);
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> options = new HashMap<>();
        for (String arg : args) {
            if (arg.startsWith("--") && arg.contains("=")) {
                String[] parts = arg.substring(2).split("=", 2);
                options.put(parts[0], parts[1]);
            }
        }
        return options;
    }
}
