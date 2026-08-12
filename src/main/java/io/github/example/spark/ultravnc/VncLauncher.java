package io.github.example.spark.ultravnc;

import org.jivesoftware.spark.util.log.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Launches UltraVNC Viewer process.
 * Compatible with Java 8 and Spark 3.x.
 */
public final class VncLauncher {

    private VncLauncher() {
        // utility class
    }

    /**
     * Launch UltraVNC viewer for specified IP.
     *
     * @param ip user IP (must not be empty)
     */
    public static void launch(String ip) {

        if (isEmpty(ip)) {
            Log.debug("UltraVNC: launch aborted - IP is empty");
            return;
        }

        String vncPath = UltraVncSettings.getVncPath();
        if (isEmpty(vncPath)) {
            Log.debug("UltraVNC: launch aborted - VNC path is not configured");
            return;
        }

        File exe = new File(vncPath);
        if (!exe.exists() || !exe.isFile()) {
            Log.debug("UltraVNC: launch aborted - VNC executable not found: " + vncPath);
            return;
        }

        try {
            List<String> cmd = new ArrayList<String>();
            cmd.add(exe.getAbsolutePath());

            // Обычно UltraVNC Viewer принимает IP как первый аргумент
            cmd.add(ip.trim());

            Log.debug("UltraVNC: launching: " + cmd);

            ProcessBuilder pb = new ProcessBuilder(cmd);

            // Рабочая директория — папка с exe (иногда важна для dll/ini)
            File dir = exe.getParentFile();
            if (dir != null && dir.exists()) {
                pb.directory(dir);
            }

            // Объединяем stdout+stderr (для диагностики)
            pb.redirectErrorStream(true);

            pb.start();

        } catch (Exception e) {
            Log.error("UltraVNC: failed to start VNC viewer", e);
        }
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
