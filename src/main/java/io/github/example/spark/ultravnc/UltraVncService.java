package io.github.example.spark.ultravnc;

import org.jivesoftware.spark.ui.ChatRoom;
import org.jivesoftware.spark.util.log.Log;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.CompletableFuture;

/**
 * Service layer for UltraVNC plugin.
 * No direct dependency on Spark internal API.
 */
public final class UltraVncService {

    private UltraVncService() {
        // utility
    }

    /**
     * Show information window with IP, groups and network path.
     */
    public static void showInfo(final ChatRoom room) {

        CompletableFuture.runAsync(new Runnable() {
            @Override
            public void run() {

                String user = resolveUser(room);
                if (isEmpty(user)) {
                    showMessage(room, "Не удалось определить пользователя");
                    return;
                }

                String ip = OpenfireIpResolver.resolveIp(user);
                String groups = OpenfireIpResolver.groups(user);

                StringBuilder text = new StringBuilder();
                text.append("Пользователь: ").append(user).append("\n\n");

                if (!isEmpty(ip)) {
                    text.append("IP: ").append(ip).append("\n");
                    text.append("Сетевой путь: \\\\")
                            .append(ip)
                            .append("\\c$")
                            .append("\n\n");
                } else {
                    text.append("IP: не определён (пользователь оффлайн)\n\n");
                }

                text.append("Группы:\n");
                text.append(!isEmpty(groups) ? groups : "—");

                showDialog(room, text.toString());
            }
        });
    }

    /* ================= UI ================= */

    private static void showDialog(final ChatRoom room, final String text) {
        SwingUtilities.invokeLater(() -> {

            JDialog dialog = new JDialog(
                    SwingUtilities.getWindowAncestor(room),
                    "Информация о пользователе",
                    Dialog.ModalityType.APPLICATION_MODAL
            );

            JTextArea area = new JTextArea(text);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setFont(new Font("Segoe UI", Font.PLAIN, 13));

            JScrollPane scroll = new JScrollPane(area);

            JButton ok = new JButton("OK");
            ok.addActionListener(e -> dialog.dispose());

            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bottom.add(ok);

            dialog.getContentPane().setLayout(new BorderLayout(8, 8));
            dialog.getContentPane().add(scroll, BorderLayout.CENTER);
            dialog.getContentPane().add(bottom, BorderLayout.SOUTH);

            dialog.setSize(250, 220);          // ← размер по умолчанию
            dialog.setMinimumSize(new Dimension(250, 220));
            dialog.setLocationRelativeTo(room);
            dialog.setResizable(true);         // ← можно растягивать

            dialog.setVisible(true);
        });
    }


    private static void showMessage(final ChatRoom room, final String msg) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JOptionPane.showMessageDialog(
                        room,
                        msg,
                        "UltraVNC",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });
    }

    /* ================= USER RESOLVE ================= */

    /**
     * Универсальное извлечение username без привязки к API Spark.
     */
    private static String resolveUser(ChatRoom room) {
        if (room == null) {
            return null;
        }

        try {
            // Spark 3: у реализации ChatRoom есть метод getParticipantJID()
            java.lang.reflect.Method m =
                    room.getClass().getMethod("getParticipantJID");

            Object jidObj = m.invoke(room);
            if (jidObj == null) {
                return null;
            }

            String jid = jidObj.toString().trim();
            if (jid.length() == 0) {
                return null;
            }

            // user@domain/resource → user
            int at = jid.indexOf('@');
            if (at <= 0) {
                return null;
            }

            return jid.substring(0, at);

        } catch (Exception e) {
            // если это не приватный чат
            return null;
        }
    }

    /* ================= UTILS ================= */

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
