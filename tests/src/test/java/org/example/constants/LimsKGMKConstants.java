package org.example.constants;

/**
 * Константы для OAuth/RPC взаимодействия с MinePro
 */
public final class LimsKGMKConstants {

    private LimsKGMKConstants() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static final String LOGIN_ENDPOINT = "/pgrest/rpc/pgrest_login";

    public static final String PROBES_ENDPOINT = "/pgrest/rpc/lims_get_probes_and_change_status";

    public static final String JSON_CONTENT_TYPE = "application/json";

    public static final String ACCESS_TOKEN = "access_token";

    public static final String OAUTH_CLIENT_ID = "Clien01";

    public static final String OAUTH_GRANT_TYPE = "Grant01";

    public static final String OAUTH_SCOPE = "Scope01";
}
