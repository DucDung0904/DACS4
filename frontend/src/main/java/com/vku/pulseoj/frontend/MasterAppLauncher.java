package com.vku.pulseoj.frontend;

import com.vku.pulseoj.backend.master.MasterBackendController;
import com.vku.pulseoj.common.util.NetworkUtils;
import com.vku.pulseoj.frontend.ui.master.MasterMainFrame;
import com.vku.pulseoj.frontend.ui.theme.PulseTheme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * [TV1 & TV4] Master Server & Teacher Console Application Entry Point.
 * Launches the Master Node with a clean, modern, bright FlatLightLaf theme.
 */
public class MasterAppLauncher {

    private static final Logger logger = LoggerFactory.getLogger(MasterAppLauncher.class);

    public static void main(String[] args) {
        // Rule 3: Automatically configure actual LAN IPv4 to avoid 127.0.0.1 loopback error
        NetworkUtils.configureRmiHostname();

        // 1. Setup FlatLightLaf on EDT, initialize backend on main thread (off-EDT), then show UI
        try {
            SwingUtilities.invokeAndWait(MasterAppLauncher::setupTheme);
        } catch (Exception e) {
            logger.warn("Failed to initialize FlatLightLaf on EDT: {}", e.getMessage());
        }

        final MasterBackendController controller;
        try {
            controller = new MasterBackendController();
        } catch (Exception e) {
            logger.error("Error initializing Master Backend Controller: {}", e.getMessage(), e);
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to initialize Master Backend: " + e.getMessage(),
                        "Master Initialization Error",
                        JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            });
            return;
        }

        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    MasterMainFrame frame = new MasterMainFrame(controller);
                    frame.setVisible(true);
                    logger.info("PulseOJ Master Application UI started.");
                } catch (Exception e) {
                    logger.error("Error launching Master Application: {}", e.getMessage(), e);
                    JOptionPane.showMessageDialog(
                            null,
                            "Failed to launch Master UI: " + e.getMessage(),
                            "Master Launch Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    System.exit(1);
                }
            });
        } catch (Exception e) {
            logger.error("Error launching Master Application on EDT: {}", e.getMessage(), e);
            System.exit(1);
        }
    }

    private static void setupTheme() {
        PulseTheme.install();
    }
}
