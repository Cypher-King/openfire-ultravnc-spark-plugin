package io.github.example.spark.ultravnc;

import org.jivesoftware.spark.ui.ChatRoom;
import org.jivesoftware.spark.util.log.Log;

import javax.swing.*;
import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;

public final class VncAction {

    private VncAction() {}

    public static void run(ChatRoom room) {

        Log.debug("UltraVNC: connect clicked");

        CompletableFuture.runAsync(() -> {

            try {
                String user = resolveUser(room);
                if (user == null) {
                    uiWarn(room, "Не удалось определить пользователя");
                    return;
                }

                String ip = OpenfireIpResolver.resolveIp(user);
                if (ip == null || ip.trim().isEmpty()) {
                    uiWarn(room, "IP пользователя не определён");
                    return;
                }

                Log.debug("UltraVNC: IP = " + ip);
                VncLauncher.launch(ip);

            } catch (Exception e) {
                Log.error("UltraVNC error", e);
                uiWarn(room, "Ошибка запуска UltraVNC");
            }
        });
    }

    /**
     * Универсальное извлечение username без зависимости от API Spark
     */
    private static String resolveUser(ChatRoom room) {
        if (room == null) return null;

        // 1️⃣ пробуем getRoomname()
        try {
            Method m = room.getClass().getMethod("getRoomname");
            Object v = m.invoke(room);
            String s = v != null ? v.toString() : null;
            if (s != null && s.contains("@")) {
                return s.split("@")[0];
            }
        } catch (Exception ignored) {}

        // 2️⃣ пробуем getParticipantJID()
        try {
            Method m = room.getClass().getMethod("getParticipantJID");
            Object v = m.invoke(room);
            String s = v != null ? v.toString() : null;
            if (s != null && s.contains("@")) {
                return s.split("@")[0];
            }
        } catch (Exception ignored) {}

        return null;
    }

    private static void uiWarn(ChatRoom room, String msg) {
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(
                        room,
                        msg,
                        "UltraVNC",
                        JOptionPane.WARNING_MESSAGE
                )
        );
    }
}
