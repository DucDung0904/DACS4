package com.vku.pulseoj.frontend;

import com.vku.pulseoj.backend.client.ClientBackendController;
import com.vku.pulseoj.common.util.NetworkUtils;
import com.vku.pulseoj.frontend.ui.client.ClientMainFrame;
import com.vku.pulseoj.frontend.ui.client.LanDiscoveryLoginDialog;
import com.vku.pulseoj.frontend.ui.theme.PulseTheme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.SwingUtilities;
import java.util.concurrent.TimeUnit;

/**
 * [TV3] Contestant Client Application Entry Point.
 * Launches the Contestant Workspace with a modern FlatLightLaf theme
 * synchronized with Master.
 */
public class ClientAppLauncher {

    private static final Logger logger = LoggerFactory.getLogger(ClientAppLauncher.class);

    public static void main(String[] args) {
        // Rule 3: Automatically configure actual LAN IPv4 to avoid 127.0.0.1 loopback
        // error
        NetworkUtils.configureRmiHostname();

        // 1. Initialize Modern FlatLightLaf Theme (Synchronized with MasterAppLauncher)
        PulseTheme.install();

        // 2. Launch Login Dialog on Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                ClientBackendController controller = new ClientBackendController();
                LanDiscoveryLoginDialog loginDialog = new LanDiscoveryLoginDialog(null, controller);
                loginDialog.setVisible(true);

                if (loginDialog.isLoggedIn()) {
                    ClientMainFrame mainFrame = new ClientMainFrame(controller);
                    mainFrame.setVisible(true);
                    logger.info("PulseOJ Contestant Workspace UI started.");
                } else {
                    logger.info("Contestant login cancelled. Exiting.");
                    controller.disconnectAsync()
                            .orTimeout(1500, TimeUnit.MILLISECONDS)
                            .whenComplete((v, ex) -> System.exit(0));
                }
            } catch (Exception e) {
                logger.error("Error launching Client Application: {}", e.getMessage(), e);
            }
        });
    }
}
