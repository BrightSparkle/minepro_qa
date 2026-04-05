package org.example;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MineProLoginTest {

    @Value("${minepro.base-url}")
    private String baseUrl;

    @Value("${minepro.username}")
    private String username;

    @Value("${minepro.password}")
    private String password;

    private static final String LOGIN_ENDPOINT = "/mine-pro/minepro/login";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .build();

    private final String payloadTemplate = "7|0|27|{{BASEURL}}/mine-pro/minepro/" +
            "|99CBB571C716590815FCA016A0E98977|ru.ot.gwt.authorise.client.LoginService" +
            "|login|java.util.HashMap/1797211028|java.lang.String/2004016611" +
            "|userName|{{USERNAME}}|password|{{PASSWORD}}|useCookieToken|false" +
            "|lang|ru|loggingEnabled|true|time|{{TIME}}|connectorClassName" +
            "|com.otoil.ot_932_5_0020.server.connector.PgATOLLConnector" +
            "|system.cleanDelay|system.pingDelay|system.sessionTimeout" +
            "|system.sessionPoolLimit|1|system.loginLockedTimeInMills" +
            "|system.numberOfLoginAttempts|1|2|3|4|1|5|5|13|6|7|6|8|6|9|6|10" +
            "|6|11|6|12|6|13|6|14|6|15|6|16|6|17|6|18|6|19|6|20|6|21|0|6|22" +
            "|0|6|23|0|6|24|6|25|6|26|0|6|27|0|";

    private HttpRequest buildLoginRequest(String uri, String payload) {
        return HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Content-Type", "text/x-gwt-rpc; charset=UTF-8")
                .header("X-GWT-Module-Base", baseUrl + "/mine-pro/minepro/")
                .header("X-GWT-Permutation", "35372E6F354F5661304DA0E6366125A6")
                .header("Accept", "*/*")
                .header("Origin", baseUrl)
                .header("Referer", baseUrl + "/mine-pro/")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();
    }

    private String buildPayload(String username, String password) {
        String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss"));
        return payloadTemplate
                .replace("{{BASEURL}}", baseUrl)
                .replace("{{USERNAME}}", username)
                .replace("{{PASSWORD}}", password)
                .replace("{{TIME}}", time);
    }

    @Test
    @Order(1)
    @DisplayName("TC-001: Главная страница доступна")
    void testMainPageValidOpen() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/mine-pro/"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), "Не удалось загрузить главную страницу");
    }

    @Test
    @Order(2)
    @DisplayName("TC-002: Успешный вход с валидными данными")
    void testValidLogin() throws Exception {
        String payload = buildPayload(username, password);
        HttpRequest request = buildLoginRequest(baseUrl + LOGIN_ENDPOINT, payload);
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        String body = response.body();
        assertTrue(body.startsWith("//OK"), "Успешный вход должен возвращать //OK, получено: " + body);
    }

    @Test
    @Order(3)
    @DisplayName("TC-003: Ошибка входа с неверным паролем")
    void testInvalidLogin() throws Exception {
        HttpClient httpClientWithoutCookies = HttpClient.newBuilder().build();

        String invalidPassword = "wrongPassword";
        String payload = buildPayload(username, invalidPassword);
        HttpRequest request = buildLoginRequest(baseUrl + LOGIN_ENDPOINT, payload);
        HttpResponse<String> response = httpClientWithoutCookies.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        String body = response.body();
        assertTrue(body.startsWith("//EX"), "Неверные данные должны возвращать //EX, получено: " + body);
    }
}