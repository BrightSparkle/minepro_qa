package org.example;

import lombok.extern.slf4j.Slf4j;
import org.example.utils.GwtPayloadBuilder;
import org.example.utils.InsecureSSLContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import javax.net.ssl.SSLContext;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.example.constants.GwtConstants.*;
import static org.example.utils.SensitiveDataMasker.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MineProLoginTest {

    @Value("${minepro.base-url}")
    private String baseUrl;

    @Value("${minepro.username}")
    private String username;

    @Value("${minepro.password}")
    private String password;

    private SSLContext sslContext = InsecureSSLContext.create();

    private HttpClient httpClient = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .sslContext(sslContext)
            .build();;

    private HttpRequest buildLoginRequest(String uri, String payload) {
        return HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Content-Type", GWT_CONTENT_TYPE)
                .header("X-GWT-Module-Base", baseUrl + MINEPRO_BASE)
                .header("X-GWT-Permutation", GWT_PERMUTATION)
                .header("Accept", "*/*")
                .header("Origin", baseUrl)
                .header("Referer", baseUrl + "/mine-pro/")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();
    }

    String buildPayload(String username, String password) {
        String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss"));

        return GwtPayloadBuilder.buildLoginPayload(baseUrl, username, password, time);
    }

    @Test
    @Order(1)
    @DisplayName("TC-001: Главная страница доступна")
    void testMainPageValidOpen() throws Exception {
        log.info("TC-001: Проверка доступности главной страницы: {}", maskUrl(baseUrl));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/mine-pro/"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        log.info("TC-001: Получен статус-код: {}", response.statusCode());
        assertEquals(HttpStatus.OK.value(), response.statusCode(), "Не удалось загрузить главную страницу");
        log.info("TC-001: Тест пройден успешно");
    }

    @Test
    @Order(2)
    @DisplayName("TC-002: Успешный вход с валидными данными")
    void testValidLogin() throws Exception {
        log.info("TC-002: Тест успешного входа с username={}", maskUsername(username));

        String payload = buildPayload(username, password);
        HttpRequest request = buildLoginRequest(baseUrl + LOGIN_ENDPOINT, payload);
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        log.info("TC-002: Получен статус-код: {}", response.statusCode());
        assertEquals(HttpStatus.OK.value(), response.statusCode());

        String body = response.body();
        log.info("TC-002: Получен ответ: {}...", body.length() > 50 ? body.substring(0, 50) : body);

        assertTrue(body.startsWith("//OK"),
                "Успешный вход должен возвращать //OK, получено: " + body);
        log.info("TC-002: Тест пройден успешно");
    }

    @Test
    @Order(3)
    @DisplayName("TC-003: Ошибка входа с неверным паролем")
    void testInvalidLogin() throws Exception {
        HttpClient httpClientWithoutCookies = HttpClient.newBuilder()
                .sslContext(sslContext)
                .build();;
        String invalidPassword = "wrongPassword";
        log.info("TC-003: Тест входа с неверным паролем для username={}", maskUsername(username));

        String payload = buildPayload(username, invalidPassword);
        HttpRequest request = buildLoginRequest(baseUrl + LOGIN_ENDPOINT, payload);
        HttpResponse<String> response = httpClientWithoutCookies.send(request, HttpResponse.BodyHandlers.ofString());

        log.info("TC-003: Получен статус-код: {}", response.statusCode());
        assertEquals(HttpStatus.OK.value(), response.statusCode());

        String body = response.body();
        log.info("TC-003: Получен ответ: {}...", body.length() > 50 ? body.substring(0, 50) : body);

        assertTrue(body.startsWith("//EX"),
                "Неверные данные должны возвращать //EX, получено: " + body);
        log.info("TC-003: Тест пройден успешно");
    }
}