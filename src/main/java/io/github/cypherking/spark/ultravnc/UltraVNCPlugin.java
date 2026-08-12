package io.github.example.spark.ultravnc;

import org.jivesoftware.spark.SparkManager;
import org.jivesoftware.spark.plugin.Plugin;
import org.jivesoftware.spark.preference.PreferenceManager;
import org.jivesoftware.spark.ui.ChatRoom;
import org.jivesoftware.spark.ui.ChatRoomListener;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * UltraVNC Plugin for Spark 3.x
 * UI only. All heavy logic delegated to services/actions.
 */
public class UltraVNCPlugin implements Plugin {

    /* ================= UI CONSTANTS ================= */

    private static final Dimension ICON_SIZE = new Dimension(18, 18);

    private static final Border EMPTY_BORDER =
            BorderFactory.createEmptyBorder(1, 1, 1, 1);

    private static final Border HOVER_BORDER =
            BorderFactory.createLineBorder(new Color(140, 140, 140), 1);

    /* ================= PLUGIN LIFECYCLE ================= */

    @Override
    public void initialize() {

        // preferences
        PreferenceManager pm = SparkManager.getPreferenceManager();
        pm.addPreference(new UltraVncPreference());

        // chat hook
        SparkManager.getChatManager()
                .getChatContainer()
                .addChatRoomListener(new ChatRoomListener() {

                    @Override
                    public void chatRoomOpened(ChatRoom room) {
                        SwingUtilities.invokeLater(() ->
                                installBottomRightUI(room)
                        );
                    }

                    @Override public void chatRoomClosed(ChatRoom room) {}
                    @Override public void chatRoomLeft(ChatRoom room) {}
                    @Override public void chatRoomActivated(ChatRoom room) {}
                    @Override public void userHasJoined(ChatRoom room, String s) {}
                    @Override public void userHasLeft(ChatRoom room, String s) {}
                });
    }

    @Override public void shutdown() {}
    @Override public void uninstall() {}
    @Override public boolean canShutDown() { return true; }

    /* ================= UI INSTALL ================= */

    private void installBottomRightUI(ChatRoom room) {

        JPanel bottom = room.getBottomPanel();
        if (bottom == null) return;

        // защита от повторной установки
        if (bottom.getClientProperty("ultravnc-ui") != null) return;
        bottom.putClientProperty("ultravnc-ui", Boolean.TRUE);

        // кнопка подключения
        JButton connectBtn = createIconButton(
                UIManager.getIcon("FileView.computerIcon"),
                "Подключиться по UltraVNC",
                () -> VncAction.run(room)
        );

        // кнопка информации
        JButton infoBtn = createIconButton(
                UIManager.getIcon("OptionPane.informationIcon"),
                "Информация о пользователе",
                () -> UltraVncService.showInfo(room)
        );

        // вертикальный контейнер
        JPanel vertical = new JPanel();
        vertical.setLayout(new BoxLayout(vertical, BoxLayout.Y_AXIS));
        vertical.setOpaque(false);
        vertical.add(connectBtn);
        vertical.add(Box.createVerticalStrut(4));
        vertical.add(infoBtn);

        // прижимаем вправо
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
        right.setOpaque(false);
        right.add(vertical);

        bottom.add(right, BorderLayout.EAST);
        bottom.revalidate();
        bottom.repaint();
    }

    /* ================= BUTTON FACTORY ================= */

    private JButton createIconButton(Icon icon, String tooltip, Runnable action) {

        Icon scaled = scaleIcon(icon, 16, 16);

        JButton btn = new JButton(scaled);
        btn.setToolTipText(tooltip);
        btn.setFocusable(false);
        btn.setContentAreaFilled(false);
        btn.setBorder(EMPTY_BORDER);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(ICON_SIZE);
        btn.setMinimumSize(ICON_SIZE);
        btn.setMaximumSize(ICON_SIZE);
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // hover effect
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBorder(HOVER_BORDER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBorder(EMPTY_BORDER);
            }
        });

        // ⚠️ Spark 3: всегда через EDT
        btn.addActionListener(e ->
                SwingUtilities.invokeLater(action)
        );

        return btn;
    }

    private Icon scaleIcon(Icon icon, int w, int h) {
        if (!(icon instanceof ImageIcon)) return icon;
        Image img = ((ImageIcon) icon).getImage();
        return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }
}
