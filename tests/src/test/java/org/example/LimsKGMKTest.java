package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.example.model.*;
import org.example.utils.InsecureSSLContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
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
    private String accessToken;
    private AssayDataResponse assayDataResponse;
    private String contentProfile;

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

    private HttpRequest buildPostRequest(String endpoint, String body) {
        return HttpRequest.newBuilder()
                .uri(URI.create(oauthBaseUrl + endpoint))
                .header("Content-Type", JSON_CONTENT_TYPE)
                .header("Content-Profile", contentProfile)
                .header("Authorization", "Bearer " + accessToken)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
    }

    private String extractContentProfile(String oauthUsername) {
        return oauthUsername.substring(0, oauthUsername.lastIndexOf("_"));
    }

    private int processBusinessException(IOException e) {
        log.error(e.getMessage(), e);
        Matcher m = Pattern.compile("\\b(\\d{3})\\b").matcher(e.getMessage());
        int errorCode = 0;
        if (m.find()) {
            errorCode = Integer.parseInt(m.group(1));
        }
        return errorCode;
    }

    private void enrichAssayDataResponse(AssayDataResponse assayDataResponse) {
        String readyDt = ZonedDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"));

        for (AssayDataResponse.AssayOrder assayOrder : assayDataResponse.getData().getAssayOrders()) {
            for (AssayDataResponse.Order order : assayOrder.getOrders()) {
                List<AssayDataResponse.MnproProbe> mnproProbes = new ArrayList<>();
                for (AssayDataResponse.Probe probe : order.getProbes()) {
                    List<AssayDataResponse.MnprResult> results = new ArrayList<>();
                    List<String> elements = order.getElements();
                    for (int i = 0; i < elements.size(); i++) {
                        String element = elements.get(i);
                        element = element.substring(0, 1).toUpperCase() + element.substring(1).toLowerCase();
                        double value = RESULT + i;
                        results.add(new AssayDataResponse.MnprResult(
                                ACTION,
                                element,
                                METHOD,
                                readyDt,
                                value,
                                UNIT
                        ));
                    }

                    mnproProbes.add(new AssayDataResponse.MnproProbe(
                            probe.getPrbasyId(),
                            STATUS,
                            results
                    ));
                }
                assayDataResponse.getMnprOrders().add(new AssayDataResponse.MnprOrder(
                        order.getAsyorId(),
                        mnproProbes
                ));
            }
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
        assertEquals(HttpStatus.OK.value(), response.statusCode(), "OAuth login должен возвращать HTTP 200 OK");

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

        contentProfile = extractContentProfile(oauthUsername);

        HttpRequest request = buildPostRequest(PROBES_ENDPOINT, "{}");
        HttpResponse<String> response = null;
        int errorCode = 0;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            errorCode = processBusinessException(e);
        } finally {
            int statusCode = errorCode == 0 ? response.statusCode() : errorCode;
            switch (statusCode) {
                case 200:
                    assayDataResponse = objectMapper.readValue(response.body(), AssayDataResponse.class);
                    log.info(assayDataResponse.toString());
                    break;
                case 204:
                    assayDataResponse = null;
                    log.info("Данных нет. Дальнейшая работа невозможна");
                    break;
            }
            assertTrue(HttpStatus.valueOf(statusCode).is2xxSuccessful(),
                    "Ожидался успешный код 2xx, получен " + statusCode);
        }
    }

    @Test
    @Order(3)
    @DisplayName("TC-003: Отправка результатов анализов и изменение статуса заказа")
    void testLimsPostAnalyses() throws Exception {
        log.info("Тест 3: Отправка результатов анализов");

        if (assayDataResponse == null || assayDataResponse.getData() == null || assayDataResponse.getData().getAssayOrders() == null) {
            log.warn("Нет данных для отправки анализов. Тест пропускается.");
            return;
        }

        enrichAssayDataResponse(assayDataResponse);

        String jsonRequest = objectMapper.writeValueAsString(assayDataResponse.getMnprOrders());
        log.info("Отправляемый JSON: {}", jsonRequest);

        HttpRequest request = buildPostRequest(POST_ANALYSES_ENDPOINT, jsonRequest);
        HttpResponse<String> response = null;

        int errorCode = 0;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            log.info("Ответ от сервера: {}", response.body());
        } catch (IOException e) {
            errorCode = processBusinessException(e);
        } finally {
            int statusCode = errorCode == 0 ? response.statusCode() : errorCode;
            log.info("Статус-код отправки анализов: {}", statusCode);
            assertTrue(HttpStatus.valueOf(statusCode).is2xxSuccessful(),
                    "Ожидался успешный код 2xx, получен " + statusCode);
        }
    }
}