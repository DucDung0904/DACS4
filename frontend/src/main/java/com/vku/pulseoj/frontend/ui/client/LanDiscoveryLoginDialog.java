package com.vku.pulseoj.frontend.ui.client;

import com.vku.pulseoj.backend.client.ClientBackendController;
import com.vku.pulseoj.frontend.ui.theme.PulseComponents;
import com.vku.pulseoj.frontend.ui.theme.PulseIcons;
import com.vku.pulseoj.frontend.ui.theme.PulseTheme;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

/**
 * [TV3] UDP Auto-Discovery & Contestant Authentication Dialog.
 * Synchronized with Master modern FlatLightLaf design and Vietnamese UI.
 */
public class LanDiscoveryLoginDialog extends JDialog {

    private final ClientBackendController controller;
    private boolean loggedIn = false;

    private final JTextField txtHost = new JTextField("127.0.0.1", 14);
    private final JTextField txtPort = new JTextField("1099", 6);
    private final JButton btnDiscover = new JButton("Tự Động Tìm Máy Chủ LAN (UDP :8888)");

    private final JTextField txtUsername = new JTextField("student01", 14);
    private final JPasswordField txtPassword = new JPasswordField("password123", 14);
    private final JButton btnLogin = new JButton("Kết Nối & Vào Phòng Thi");
    private final JLabel lblStatus = new JLabel("Nhấn 'Tự Động Tìm Máy Chủ LAN' hoặc 'Kết Nối' để bắt đầu.");

    public LanDiscoveryLoginDialog(JFrame parent, ClientBackendController controller) {
        super(parent, "PulseOJ — Đăng Nhập Thí Sinh Dự Thi", true);
        this.controller = controller;

        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(PulseTheme.BG_CANVAS);
        setSize(540, 495);
        setResizable(false);
        setLocationRelativeTo(parent);

        // 1. Modern Header Banner
        JPanel headerBanner = PulseComponents.createHeaderBanner(
                "PulseOJ",
                "CONTESTANT",
                PulseTheme.PRIMARY_SOFT_BG,
                PulseTheme.PRIMARY_SOFT_FG,
                PulseTheme.PRIMARY_SOFT_BORDER,
                "Cổng Đăng Nhập Thí Sinh • Tự Động Khám Phá LAN (UDP :8888)",
                PulseTheme.PRIMARY,
                PulseTheme.INDIGO,
                null
        );
        add(headerBanner, BorderLayout.NORTH);

        // 2. Body Form
        JPanel bodyPanel = new JPanel(new MigLayout("insets 16 22 18 22, gap 12, fillx", "[grow]", "[]"));
        bodyPanel.setBackground(PulseTheme.BG_CANVAS);

        // Server Connection Section
        JPanel serverInner = new JPanel(new MigLayout("insets 12 14 12 14, gap 10 8, fillx", "[][grow][][]", "[]"));
        serverInner.setOpaque(false);
        PulseTheme.styleTextField(txtHost, "127.0.0.1");
        PulseTheme.styleTextField(txtPort, "1099");

        JLabel lblIp = new JLabel("IP Máy chủ:");
        PulseTheme.styleFieldLabel(lblIp);
        JLabel lblPort = new JLabel("Cổng RMI:");
        PulseTheme.styleFieldLabel(lblPort);

        serverInner.add(lblIp);
        serverInner.add(txtHost, "growx, h 34!");
        serverInner.add(lblPort);
        serverInner.add(txtPort, "w 76!, h 34!, wrap");

        PulseTheme.styleSoftButton(btnDiscover, PulseTheme.PRIMARY_SOFT_BG, PulseTheme.PRIMARY_SOFT_FG, PulseTheme.PRIMARY_SOFT_BORDER);
        PulseTheme.setIcon(btnDiscover, PulseIcons.search(14, PulseTheme.PRIMARY_SOFT_FG));
        serverInner.add(btnDiscover, "span 4, growx, h 34!");

        PulseComponents.SectionCard serverCard = new PulseComponents.SectionCard(
                "Kết Nối Máy Chủ Chấm (Master Server)",
                PulseIcons.server(14, PulseTheme.PRIMARY),
                serverInner
        );
        bodyPanel.add(serverCard, "growx, wrap");

        // Credentials Section
        JPanel credInner = new JPanel(new MigLayout("insets 12 14 12 14, gap 10 8, fillx", "[right][grow]", "[]"));
        credInner.setOpaque(false);
        PulseTheme.styleTextField(txtUsername, "Nhập tên đăng nhập...");
        PulseTheme.stylePasswordField(txtPassword, "Nhập mật khẩu...");

        JLabel lblUser = new JLabel("Tài khoản:");
        PulseTheme.styleFieldLabel(lblUser);
        JLabel lblPass = new JLabel("Mật khẩu:");
        PulseTheme.styleFieldLabel(lblPass);

        credInner.add(lblUser);
        credInner.add(txtUsername, "growx, h 34!, wrap");
        credInner.add(lblPass);
        credInner.add(txtPassword, "growx, h 34!, wrap");

        PulseComponents.SectionCard credCard = new PulseComponents.SectionCard(
                "Tài Khoản Thí Sinh Dự Thi",
                PulseIcons.users(14, PulseTheme.INDIGO),
                credInner
        );
        bodyPanel.add(credCard, "growx, wrap");

        // Status & Action
        lblStatus.setFont(PulseTheme.FONT_SUBTITLE);
        lblStatus.setForeground(PulseTheme.TEXT_MUTED);
        bodyPanel.add(lblStatus, "growx, wrap");

        PulseTheme.stylePrimaryButton(btnLogin);
        btnLogin.setFont(new Font(PulseTheme.UI_FONT_FAMILY, Font.BOLD, 13));
        PulseTheme.setIcon(btnLogin, PulseIcons.play(12, Color.WHITE));
        bodyPanel.add(btnLogin, "growx, h 42!, gaptop 2");

        add(bodyPanel, BorderLayout.CENTER);

        // Event Handlers
        btnDiscover.addActionListener(e -> autoDiscover());
        btnLogin.addActionListener(e -> performLogin());
        getRootPane().setDefaultButton(btnLogin);
    }

    private void autoDiscover() {
        btnDiscover.setEnabled(false);
        lblStatus.setText("► Đang phát sóng UDP Broadcast tìm Master trên cổng 8888...");
        lblStatus.setForeground(new Color(37, 99, 235));

        controller.autoDiscoverMaster(2000).thenAccept(result -> {
            SwingUtilities.invokeLater(() -> {
                btnDiscover.setEnabled(true);
                if (result != null && result.found()) {
                    txtHost.setText(result.masterHost());
                    txtPort.setText(String.valueOf(result.masterRmiPort()));
                    lblStatus.setText("[OK] Đã tìm thấy Master tại: " + result.masterHost() + ":" + result.masterRmiPort());
                    lblStatus.setForeground(new Color(5, 150, 105));
                } else {
                    lblStatus.setText("[!] Không tìm thấy Master Server nào phản hồi trên mạng LAN.");
                    lblStatus.setForeground(new Color(220, 38, 38));
                }
            });
        }).exceptionally(ex -> {
            String errMsg = unwrapMessage(ex);
            SwingUtilities.invokeLater(() -> {
                btnDiscover.setEnabled(true);
                lblStatus.setText("× Lỗi quét LAN: " + errMsg);
                lblStatus.setForeground(new Color(220, 38, 38));
            });
            return null;
        });
    }

    private void performLogin() {
        String host = txtHost.getText().trim();
        String portStr = txtPort.getText().trim();
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (host.isEmpty()) {
            showValidationError("Vui lòng nhập địa chỉ IP máy chủ Master.");
            txtHost.requestFocusInWindow();
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portStr);
        } catch (NumberFormatException ex) {
            showValidationError("Cổng RMI không hợp lệ. Vui lòng nhập số từ 1 đến 65535.");
            txtPort.requestFocusInWindow();
            return;
        }
        if (port < 1 || port > 65535) {
            showValidationError("Cổng RMI phải nằm trong khoảng 1 đến 65535.");
            txtPort.requestFocusInWindow();
            return;
        }

        if (user.isEmpty()) {
            showValidationError("Vui lòng nhập tên tài khoản thí sinh.");
            txtUsername.requestFocusInWindow();
            return;
        }
        if (pass.isEmpty()) {
            showValidationError("Vui lòng nhập mật khẩu.");
            txtPassword.requestFocusInWindow();
            return;
        }

        btnLogin.setEnabled(false);
        btnDiscover.setEnabled(false);
        lblStatus.setText("► Đang kết nối tới Master RMI Server...");
        lblStatus.setForeground(new Color(37, 99, 235));

        controller.connectToMaster(host, port)
                .thenCompose(connected -> {
                    if (!Boolean.TRUE.equals(connected)) {
                        throw new RuntimeException("Không thể kết nối tới Master RMI Server tại " + host + ":" + port);
                    }
                    SwingUtilities.invokeLater(() -> lblStatus.setText("► Đang xác thực tài khoản thí sinh..."));
                    return controller.loginAsync(user, pass);
                })
                .thenAccept(loginResp -> {
                    if (loginResp != null && loginResp.isSuccess()) {
                        SwingUtilities.invokeLater(() -> {
                            btnLogin.setEnabled(true);
                            btnDiscover.setEnabled(true);
                            loggedIn = true;
                            dispose();
                        });
                    } else {
                        String msg = loginResp != null ? loginResp.getMessage() : "Đăng nhập thất bại.";
                        controller.disconnectAsync().whenComplete((v, ignore) -> SwingUtilities.invokeLater(() -> {
                            btnLogin.setEnabled(true);
                            btnDiscover.setEnabled(true);
                            lblStatus.setText("× " + msg);
                            lblStatus.setForeground(new Color(220, 38, 38));
                            JOptionPane.showMessageDialog(this, msg, "Đăng Nhập Thất Bại", JOptionPane.ERROR_MESSAGE);
                        }));
                    }
                })
                .exceptionally(ex -> {
                    String errMsg = unwrapMessage(ex);
                    controller.disconnectAsync().whenComplete((v, ignore) -> SwingUtilities.invokeLater(() -> {
                        btnLogin.setEnabled(true);
                        btnDiscover.setEnabled(true);
                        lblStatus.setText("× Lỗi kết nối: " + errMsg);
                        lblStatus.setForeground(new Color(220, 38, 38));
                        JOptionPane.showMessageDialog(this, errMsg, "Lỗi Mạng", JOptionPane.ERROR_MESSAGE);
                    }));
                    return null;
                });
    }

    private void showValidationError(String message) {
        lblStatus.setText("[!] " + message);
        lblStatus.setForeground(new Color(220, 38, 38));
        JOptionPane.showMessageDialog(this, message, "Thông Tin Không Hợp Lệ", JOptionPane.WARNING_MESSAGE);
    }

    private static String unwrapMessage(Throwable ex) {
        Throwable curr = ex;
        while ((curr instanceof CompletionException || curr instanceof ExecutionException) && curr.getCause() != null) {
            curr = curr.getCause();
        }
        return curr != null && curr.getMessage() != null ? curr.getMessage() : "Lỗi không xác định.";
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }
}
