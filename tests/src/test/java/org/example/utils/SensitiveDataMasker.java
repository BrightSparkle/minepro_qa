package org.example.utils;

/**
 * Утилиты для маскировки чувствительных данных в логах
 */
public final class SensitiveDataMasker {

    private static final String MASK = "****";

    private SensitiveDataMasker() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Маскирует пароль, оставляя первые и последние 2 символа
     */
    public static String maskPassword(String password) {
        if (password == null || password.length() <= 4) {
            return MASK;
        }
        return password.substring(0, 2) + MASK + password.substring(password.length() - 2);
    }

    /**
     * Маскирует username, оставляя первые 2 символа
     */
    public static String maskUsername(String username) {
        if (username == null || username.length() <= 2) {
            return MASK;
        }
        return username.substring(0, 2) + MASK;
    }

    /**
     * Маскирует URL, оставляя схему и домен
     */
    public static String maskUrl(String url) {
        if (url == null) {
            return MASK;
        }
        try {
            java.net.URI uri = java.net.URI.create(url);
            return uri.getScheme() + "://" + uri.getHost() + MASK;
        } catch (Exception e) {
            return MASK;
        }
    }
}
