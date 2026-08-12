package io.github.example.spark.ultravnc;

import org.jivesoftware.spark.util.log.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;

/**
 * Openfire REST resolver.
 * Compatible with Java 8 and Spark 3.x.
 */
public final class OpenfireIpResolver {

    private OpenfireIpResolver() {
    }

    /**
     * Основной метод получения IP пользователя
     */
    public static String resolve(String username) {
        if (isEmpty(username)) {
            return null;
        }

        try {
            String base = UltraVncSettings.getRestUrl();
            if (isEmpty(base)) {
                Log.debug("UltraVNC: REST URL not configured");
                return null;
            }

            String url = base + "/plugins/restapi/v1/sessions/" + username;
            HttpURLConnection c = open(url);

            if (c.getResponseCode() != 200) {
                Log.debug("UltraVNC: sessions HTTP " + c.getResponseCode());
                return null;
            }

            String xml = read(c);
            return extract(xml, "hostAddress");

        } catch (Exception e) {
            Log.error("UltraVNC: resolve IP failed", e);
            return null;
        }
    }

    /**
     * Совместимый API для VncAction
     */
    public static String resolveIp(String username) {
        return resolve(username);
    }

    /**
     * Получение групп пользователя
     */
    public static String groups(String username) {
        if (isEmpty(username)) {
            return "—";
        }

        try {
            String base = UltraVncSettings.getRestUrl();
            if (isEmpty(base)) {
                return "—";
            }

            String url = base + "/plugins/restapi/v1/users/" + username + "/groups";
            HttpURLConnection c = open(url);

            if (c.getResponseCode() != 200) {
                return "—";
            }

            return parseGroups(read(c));

        } catch (Exception e) {
            Log.error("UltraVNC: resolve groups failed", e);
            return "—";
        }
    }

    /* ================= HTTP ================= */

    private static HttpURLConnection open(String urlStr) throws Exception {

        URL url = new URL(urlStr);
        HttpURLConnection c = (HttpURLConnection) url.openConnection();

        String auth = UltraVncSettings.getRestLogin() + ":"
                + UltraVncSettings.getRestPassword();

        String encoded = Base64.getEncoder()
                .encodeToString(auth.getBytes("UTF-8"));

        c.setRequestProperty("Authorization", "Basic " + encoded);
        c.setRequestProperty("Accept", "application/xml");
        c.setConnectTimeout(5000);
        c.setReadTimeout(5000);

        return c;
    }

    private static String read(HttpURLConnection c) throws Exception {
        BufferedReader r = new BufferedReader(
                new InputStreamReader(c.getInputStream(), "UTF-8")
        );

        String line;
        StringBuilder out = new StringBuilder();
        while ((line = r.readLine()) != null) {
            out.append(line);
        }
        return out.toString();
    }

    /* ================= XML ================= */

    private static String extract(String xml, String tag) {
        if (xml == null) return null;

        String open = "<" + tag + ">";
        String close = "</" + tag + ">";

        int s = xml.indexOf(open);
        int e = xml.indexOf(close);

        if (s < 0 || e < 0) return null;

        return xml.substring(s + open.length(), e).trim();
    }

    private static String parseGroups(String xml) {
        if (xml == null) return "—";

        StringBuilder out = new StringBuilder();
        int pos = 0;

        while (true) {
            int s = xml.indexOf("<groupname>", pos);
            if (s < 0) break;

            int e = xml.indexOf("</groupname>", s);
            if (e < 0) break;

            out.append("- ")
                    .append(xml.substring(s + 11, e).trim())
                    .append("\n");

            pos = e + 1;
        }

        return out.length() > 0 ? out.toString() : "—";
    }

    /* ================= UTILS ================= */

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
