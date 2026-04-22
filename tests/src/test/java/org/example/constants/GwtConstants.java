package org.example.constants;

/**
 * Константы для GWT-RPC взаимодействия с MinePro
 */
public final class GwtConstants {

    private GwtConstants() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static final String GWT_STRONG_NAME = "99CBB571C716590815FCA016A0E98977";
    public static final String GWT_PERMUTATION = "35372E6F354F5661304DA0E6366125A6";

    public static final String LOGIN_ENDPOINT = "/mine-pro/minepro/login";
    public static final String MINEPRO_BASE = "/mine-pro/minepro/";

    public static final String GWT_CONTENT_TYPE = "text/x-gwt-rpc; charset=UTF-8";

    public static final String LOGIN_SERVICE = "ru.ot.gwt.authorise.client.LoginService";
    public static final String CONNECTOR_CLASS = "com.otoil.ot_932_5_0020.server.connector.PgATOLLConnector";
}
