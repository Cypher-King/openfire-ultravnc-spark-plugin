package io.github.example.spark.ultravnc;

import java.util.prefs.Preferences;

/**
 * Persistent settings for UltraVNC plugin.
 * Spark 3 compatible (does NOT use PreferenceManager).
 */
public final class UltraVncSettings {

    private static final Preferences PREFS =
            Preferences.userRoot().node("io/github/example/spark/ultravnc");

    private static final String KEY_VNC_PATH = "vnc.path";
    private static final String KEY_REST_URL = "rest.url";
    private static final String KEY_REST_LOGIN = "rest.login";
    private static final String KEY_REST_PASSWORD = "rest.password";

    private UltraVncSettings() {
    }

    /* ================= VNC ================= */

    public static String getVncPath() {
        return PREFS.get(KEY_VNC_PATH, "");
    }

    public static void setVncPath(String path) {
        PREFS.put(KEY_VNC_PATH, safe(path));
    }

    /* ================= REST ================= */

    public static String getRestUrl() {
        return PREFS.get(KEY_REST_URL, "");
    }

    public static void setRestUrl(String url) {
        PREFS.put(KEY_REST_URL, safe(url));
    }

    public static String getRestLogin() {
        return PREFS.get(KEY_REST_LOGIN, "");
    }

    public static void setRestLogin(String login) {
        PREFS.put(KEY_REST_LOGIN, safe(login));
    }

    public static String getRestPassword() {
        return PREFS.get(KEY_REST_PASSWORD, "");
    }

    public static void setRestPassword(String password) {
        PREFS.put(KEY_REST_PASSWORD, safe(password));
    }

    /* ================= UTILS ================= */

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
