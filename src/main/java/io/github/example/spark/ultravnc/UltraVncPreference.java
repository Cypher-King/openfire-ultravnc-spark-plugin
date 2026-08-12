package io.github.example.spark.ultravnc;

import org.jivesoftware.spark.preference.Preference;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;

public class UltraVncPreference implements Preference {

    private JPanel panel;

    private JTextField vncPathField;
    private JTextField restUrlField;
    private JTextField restLoginField;
    private JPasswordField restPasswordField;

    private JButton testButton;
    private JLabel testStatus;

    private boolean passwordExists = false;
    private boolean passwordChanged = false;

    private static final String PASSWORD_MASK = "••••••••";
    private String cachedVncPath = "";
    private String cachedRestUrl = "";
    private String cachedRestLogin = "";
    private String cachedRestPassword = "";


    /* ================= META ================= */

    @Override
    public String getTitle() {
        return "UltraVNC";
    }

    @Override
    public String getListName() {
        return "UltraVNC";
    }

    @Override
    public String getNamespace() {
        return "ultravnc";
    }

    @Override
    public String getTooltip() {
        return "Настройки плагина UltraVNC";
    }

    @Override
    public Icon getIcon() {
        return UIManager.getIcon("FileView.computerIcon");
    }

    /* ================= GUI ================= */

    @Override
    public JPanel getGUI() {
        if (panel == null) {
            panel = createPanel();
            applyCachedValues(); // 🔴 ВОТ ЭТО КЛЮЧ
        }
        return panel;
    }


    @Override
    public void load() {
        // Spark может вызвать load() ДО создания GUI
        cachedVncPath = UltraVncSettings.getVncPath();
        cachedRestUrl = UltraVncSettings.getRestUrl();
        cachedRestLogin = UltraVncSettings.getRestLogin();
        cachedRestPassword = UltraVncSettings.getRestPassword();

        applyCachedValues();
    }

    private void applyCachedValues() {
        if (vncPathField == null) return;

        vncPathField.setText(cachedVncPath);
        restUrlField.setText(cachedRestUrl);
        restLoginField.setText(cachedRestLogin);

        if (cachedRestPassword != null && !cachedRestPassword.isEmpty()) {
            restPasswordField.setText(PASSWORD_MASK);
            passwordExists = true;
            passwordChanged = false;
        } else {
            restPasswordField.setText("");
            passwordExists = false;
            passwordChanged = false;
        }
    }

    @Override
    public void commit() {
        UltraVncSettings.setVncPath(vncPathField.getText());
        UltraVncSettings.setRestUrl(restUrlField.getText());
        UltraVncSettings.setRestLogin(restLoginField.getText());

        // Пароль сохраняем ТОЛЬКО если он реально менялся
        if (passwordChanged) {
            String pwd = new String(restPasswordField.getPassword());

            if (PASSWORD_MASK.equals(pwd) && passwordExists) {
                // пользователь не менял пароль — ничего не делаем
                return;
            }

            UltraVncSettings.setRestPassword(pwd);
        }
    }

    @Override public boolean isDataValid() { return true; }
    @Override public Object getData() { return null; }
    @Override public String getErrorMessage() { return null; }
    @Override public void shutdown() {}

    /* ================= PANEL ================= */

    private JPanel createPanel() {

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        vncPathField = new JTextField(30);
        addRow(p, c, row++, "Путь к vncviewer.exe:", vncPathField, this::chooseVncPath);

        restUrlField = new JTextField(30);
        addRow(p, c, row++, "Openfire REST URL:", restUrlField, null);

        restLoginField = new JTextField(30);
        addRow(p, c, row++, "REST логин:", restLoginField, null);

        restPasswordField = new JPasswordField(30);
        addRow(p, c, row++, "REST пароль:", restPasswordField, null);

        restPasswordField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { passwordChanged = true; }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { passwordChanged = true; }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { passwordChanged = true; }
        });

        // ---- Test connection row ----
        testButton = new JButton("Проверить соединение");
        testStatus = new JLabel(" ");

        testButton.addActionListener(e -> testConnection());

        JPanel testPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        testPanel.add(testButton);
        testPanel.add(Box.createHorizontalStrut(10));
        testPanel.add(testStatus);

        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 3;
        p.add(testPanel, c);

        return p;
    }

    /* ================= HELPERS ================= */

    private void addRow(
            JPanel panel,
            GridBagConstraints c,
            int row,
            String label,
            JComponent field,
            Runnable browseAction
    ) {
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel(label), c);

        c.gridx = 1;
        c.weightx = 1.0;
        panel.add(field, c);

        if (browseAction != null) {
            JButton btn = new JButton("...");
            btn.addActionListener(e -> browseAction.run());

            c.gridx = 2;
            c.weightx = 0;
            panel.add(btn, c);
        }
    }

    private void chooseVncPath() {
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);

        String current = UltraVncSettings.getVncPath();
        if (current != null && current.length() > 0) {
            fc.setSelectedFile(new File(current));
        }

        if (fc.showOpenDialog(panel) == JFileChooser.APPROVE_OPTION) {
            vncPathField.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }

    /* ================= CONNECTION TEST ================= */

    private void testConnection() {

        testButton.setEnabled(false);
        testStatus.setText("Проверка...");
        testStatus.setForeground(Color.BLACK);

        new Thread(() -> {

            String result;
            Color color;

            try {
                String base = restUrlField.getText();
                if (base == null || base.trim().isEmpty()) {
                    throw new Exception();
                }

                URL url = new URL(base + "/plugins/restapi/v1/system/properties");
                HttpURLConnection c = (HttpURLConnection) url.openConnection();

                String auth = restLoginField.getText() + ":"
                        + new String(restPasswordField.getPassword());

                String encoded = Base64.getEncoder()
                        .encodeToString(auth.getBytes("UTF-8"));

                c.setRequestProperty("Authorization", "Basic " + encoded);
                c.setConnectTimeout(5000);
                c.setReadTimeout(5000);

                int code = c.getResponseCode();

                if (code == 200) {
                    result = "Соединение успешно";
                    color = new Color(0, 128, 0);
                } else {
                    result = "Ошибка авторизации (HTTP " + code + ")";
                    color = Color.RED;
                }

            } catch (Exception e) {
                result = "Ошибка подключения";
                color = Color.RED;
            }

            final String r = result;
            final Color col = color;

            SwingUtilities.invokeLater(() -> {
                testStatus.setText(r);
                testStatus.setForeground(col);
                testButton.setEnabled(true);
            });

        }).start();
    }
}
