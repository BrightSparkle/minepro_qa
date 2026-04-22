package org.example.utils;

import static org.example.constants.GwtConstants.*;

/**
 * Построитель GWT-RPC payload для login запросов
 * 
 * Документация: docs/GWT_PAYLOAD.md
 */
public final class GwtPayloadBuilder {

    private GwtPayloadBuilder() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Строит GWT-RPC payload для метода login
     * 
     * @param baseUrl базовый URL приложения
     * @param username имя пользователя
     * @param password пароль
     * @param time текущее время в формате yyyy.MM.dd HH:mm:ss
     * @return GWT-RPC serialized string
     */
    public static String buildLoginPayload(String baseUrl, String username, String password, String time) {
        return "7|0|27|" + baseUrl + MINEPRO_BASE +
                "|" + GWT_STRONG_NAME + "|" + LOGIN_SERVICE +
                "|login|java.util.HashMap/1797211028|java.lang.String/2004016611" +
                "|userName|" + username + "|password|" + password + "|useCookieToken|false" +
                "|lang|ru|loggingEnabled|true|time|" + time + "|connectorClassName" +
                "|" + CONNECTOR_CLASS +
                "|system.cleanDelay|system.pingDelay|system.sessionTimeout" +
                "|system.sessionPoolLimit|1|system.loginLockedTimeInMills" +
                "|system.numberOfLoginAttempts|1|2|3|4|1|5|5|13|6|7|6|8|6|9|6|10" +
                "|6|11|6|12|6|13|6|14|6|15|6|16|6|17|6|18|6|19|6|20|6|21|0|6|22" +
                "|0|6|23|0|6|24|6|25|6|26|0|6|27|0|";
    }
}
