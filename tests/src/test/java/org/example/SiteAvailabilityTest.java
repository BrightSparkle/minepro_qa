package org.example;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.ConnectException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class SiteAvailabilityTest {

    @Value("${minepro.base-url}")
    private String baseUrl;

    @Test
    void siteShouldBeUnreachableWithoutVpn() {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            fail("Expected connection error, but site is reachable. Response code: " + response.statusCode());
        } catch (ConnectException | java.net.UnknownHostException e) {
            assertTrue(true);
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
}