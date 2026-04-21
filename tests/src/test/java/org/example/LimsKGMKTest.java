package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.example.model.AssayDataResponse;
import org.example.utils.InsecureSSLContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.example.constants.LimsKGMKConstants.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Slf4j
public class LimsKGMKTest {

    @Value("${minepro.oauth.base-url}")
    private String oauthBaseUrl;

    @Value("${minepro.oauth.username}")
    private String oauthUsername;

    @Value("${minepro.oauth.password}")
    private String oauthPassword;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private HttpClient httpClient;
    private String accessToken; // токен, полученный при логине

    @BeforeAll
    void setUp() {
        SSLContext sslContext = InsecureSSLContext.create();
        httpClient = HttpClient.newBuilder()
                .sslContext(sslContext)
                .build();
    }

    private String buildOAuthLoginRequestBody() {
        try {
            return objectMapper.createObjectNode()
                    .put("client_id", OAUTH_CLIENT_ID)
                    .put("grant_type", OAUTH_GRANT_TYPE)
                    .put("password", oauthPassword)
                    .put("scope", OAUTH_SCOPE)
                    .put("username", oauthUsername)
                    .toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to build OAuth login request", e);
        }
    }

    @Test
    @Order(1)
    @DisplayName("TC-001: Успешный ответ и получение токена")
    void testOAuthLoginSuccessAndGetToken() throws Exception {
        log.info("Тест 1: Проверка успешного login и получение access_token");

        String requestBody = buildOAuthLoginRequestBody();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(oauthBaseUrl + LOGIN_ENDPOINT))
                .header("Content-Type", JSON_CONTENT_TYPE)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        log.info("OAuth: Статус-код: {}", response.statusCode());
        assertEquals(200, response.statusCode(), "OAuth login должен возвращать HTTP 200");

        String body = response.body();
        log.info("OAuth: Ответ: {}", body.length() > 200 ? body.substring(0, 200) : body);

        JsonNode json = objectMapper.readTree(body);

        assertTrue(json.has(ACCESS_TOKEN),
                "Ответ должен содержать поле 'access_token'");

        accessToken = json.get(ACCESS_TOKEN).asText();
        assertFalse(accessToken.isEmpty(),
                "access_token не должен быть пустым");

        log.info("OAuth: access_token получен успешно: {}...",
                accessToken.substring(0, Math.min(20, accessToken.length())));

        log.info("OAuth: Тест пройден успешно");
    }

    @Test
    @Order(2)
    @DisplayName("TC-002: Получение проб и изменение их статуса")
    void testLimsGetProbesAndChangeStatus() throws Exception {
        log.info("Тест 2: Получение проб и изменение их статуса");
        log.info("Вызов {}", PROBES_ENDPOINT);

        String contentProfile = oauthUsername.substring(0, oauthUsername.lastIndexOf("_"));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(oauthBaseUrl + PROBES_ENDPOINT))
                .header("Content-Type", JSON_CONTENT_TYPE)
                .header("Content-Profile", contentProfile)
                .header("Authorization", "Bearer " + accessToken)
                .POST(HttpRequest.BodyPublishers.ofString("{}"))
                .build();

        HttpResponse<String> response = null;
        int errorCode = 0;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            Matcher m = Pattern.compile("\\b(\\d{3})\\b").matcher(e.getMessage());
            if (m.find()) {
                errorCode = Integer.parseInt(m.group(1));
            }
        } finally {
            int statusCode = errorCode == 0 ? response.statusCode() : errorCode;
            switch (statusCode) {
                case 200:
                    AssayDataResponse assayDataResponse = objectMapper.readValue(response.body(), AssayDataResponse.class);
                    log.info(assayDataResponse.toString());
                    break;
                case 204:
                    log.info("Данных нет. Дальнейшая работа невозможна");
                    break;
            }
            assertTrue(statusCode >= 200 && statusCode < 300,
                    "Ожидался успешный код 2xx, получен " + statusCode);
        }
    }
}