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

    public static final String POST_ANALYSES_ENDPOINT = "/pgrest/rpc/lims_post_analyses";

    public static final String JSON_CONTENT_TYPE = "application/json";

    public static final String ACCESS_TOKEN = "access_token";

    public static final String OAUTH_CLIENT_ID = "Clien01";

    public static final String OAUTH_GRANT_TYPE = "Grant01";

    public static final String OAUTH_SCOPE = "Scope01";

    public static final Double RESULT = 2.254;

    public static final String ACTION = "I";

    public static final String UNIT = "0566";

    public static final String STATUS = "ПОДТВЕРЖДЁН";

    public static final String METHOD = "СТП_241_118";
}
