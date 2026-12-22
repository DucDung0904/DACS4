package com.vku.pulseoj.frontend;

import com.vku.pulseoj.backend.worker.WorkerBackendController;
import com.vku.pulseoj.common.util.NetworkUtils;
import com.vku.pulseoj.frontend.ui.theme.PulseTheme;
import com.vku.pulseoj.frontend.ui.worker.WorkerMainFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.SwingUtilities;

/**
 * [TV2] Judge Worker Node Application Entry Point.
 * Launches the Worker Node with a clean, modern FlatLightLaf theme synchronized with Master.
 */
public class WorkerAppLauncher {

    private static final Logger logger = LoggerFactory.getLogger(WorkerAppLauncher.class);

    public static void main(String[] args) {
        // Rule 3: Automatically configure actual LAN IPv4 to avoid 127.0.0.1 loopback error
        NetworkUtils.configureRmiHostname();

        // 1. Initialize Modern FlatLightLaf Theme (Synchronized with MasterAppLauncher)
        PulseTheme.install();

        // 2. Launch UI on Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                WorkerBackendController controller = new WorkerBackendController();
                WorkerMainFrame frame = new WorkerMainFrame(controller);
                frame.setVisible(true);
                logger.info("PulseOJ Judge Worker UI started.");
            } catch (Exception e) {
                logger.error("Error launching Worker Application: {}", e.getMessage(), e);
            }
        });
    }
}
