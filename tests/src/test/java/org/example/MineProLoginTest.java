package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.CookieManager;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class MineProLoginTest {

    @Value("${minepro.base-url}")
    private String baseUrl;

    @Value("${minepro.username}")
    private String username;

    @Value("${minepro.password}")
    private String password;

    private static final String LOGIN_ENDPOINT = "/mine-pro/minepro/login";

    private HttpClient httpClient;
    private String payloadTemplate;

    @BeforeEach
    void setUp() throws IOException, InterruptedException {
        CookieManager cookieManager = new CookieManager();
        httpClient = HttpClient.newBuilder()
                .cookieHandler(cookieManager)
                .build();

        HttpRequest getMainPage = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/mine-pro/"))
                .GET()
                .build();
        HttpResponse<String> mainPageResponse = httpClient.send(getMainPage, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, mainPageResponse.statusCode(), "Не удалось загрузить главную страницу");

        payloadTemplate = loadPayloadTemplate();
    }

    private String loadPayloadTemplate() throws IOException {
        ClassPathResource resource = new ClassPathResource("login-payload.txt");
        return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }

    private String buildPayload(String username, String password) {
        String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss"));
        return payloadTemplate
                .replace("{{USERNAME}}", username)
                .replace("{{PASSWORD}}", password)
                .replace("{{TIME}}", time);
    }

    @Test
    void testValidLogin() throws Exception {
        String payload = buildPayload(username, password);

        HttpRequest loginRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + LOGIN_ENDPOINT))
                .header("Content-Type", "text/x-gwt-rpc; charset=UTF-8")
                .header("X-GWT-Module-Base", baseUrl + "/mine-pro/minepro/")
                .header("X-GWT-Permutation", "35372E6F354F5661304DA0E6366125A6")
                .header("Accept", "*/*")
                .header("Origin", baseUrl)
                .header("Referer", baseUrl + "/mine-pro/")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = httpClient.send(loginRequest, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode(), "Статус ответа должен быть 200");
        String body = response.body();
        assertTrue(body.startsWith("//OK"), "Успешный вход должен возвращать //OK, получено: " + body);
    }

    @Test
    void testInvalidLogin() throws Exception {
        String invalidPassword = "wrongPassword";
        String payload = buildPayload(username, invalidPassword);

        HttpRequest loginRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + LOGIN_ENDPOINT))
                .header("Content-Type", "text/x-gwt-rpc; charset=UTF-8")
                .header("X-GWT-Module-Base", baseUrl + "/mine-pro/minepro/")
                .header("X-GWT-Permutation", "35372E6F354F5661304DA0E6366125A6")
                .header("Accept", "*/*")
                .header("Origin", baseUrl)
                .header("Referer", baseUrl + "/mine-pro/")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = httpClient.send(loginRequest, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode(), "Статус ответа должен быть 200");
        String body = response.body();
        assertTrue(body.startsWith("//EX"), "Неверные данные должны возвращать //EX, получено: " + body);
    }
}