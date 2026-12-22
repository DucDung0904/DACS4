package com.vku.pulseoj.frontend.ui.worker;

import com.vku.pulseoj.backend.worker.WorkerBackendController;
import com.vku.pulseoj.backend.worker.WorkerUiListener;
import com.vku.pulseoj.common.dto.JudgeResultDTO;
import com.vku.pulseoj.common.dto.SubmissionDTO;
import com.vku.pulseoj.common.enums.Verdict;
import com.vku.pulseoj.common.enums.WorkerStatus;
import com.vku.pulseoj.frontend.ui.theme.PulseComponents;
import com.vku.pulseoj.frontend.ui.theme.PulseIcons;
import com.vku.pulseoj.frontend.ui.theme.PulseTheme;
import net.miginfocom.swing.MigLayout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * [TV2] Judge Worker Application Window.
 * Synchronized with Master modern FlatLightLaf design, Vietnamese labels,
 * Demo Slow Mode (400ms/test) toggle, and Abrupt Crash Simulation.
 */
public final class WorkerMainFrame extends JFrame implements WorkerUiListener {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(WorkerMainFrame.class);
    private static final int MAX_CONSOLE_CHARS = 100_000;

    private final transient WorkerBackendController controller;
    private final transient ExecutorService networkExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "WorkerUI-Network");
        t.setDaemon(true);
        return t;
    });
    private final AtomicBoolean shuttingDown = new AtomicBoolean(false);

    private final JTextField txtMasterHost = new JTextField("127.0.0.1", 14);
    private final JTextField txtMasterPort = new JTextField("1099", 6);
    private final JButton btnDiscover = new JButton("Tự Tìm Master (UDP :8888)");
    private final JButton btnConnect = new JButton("Kết Nối Cụm Master");
    private final JCheckBox chkSlowMode = new JCheckBox("Chế Độ Demo Chậm (400ms / test case)", true);
    private final JButton btnCrash = new JButton("Giả Lập Sập Máy Chấm (Kill Node)");

    private final PulseComponents.PillLabel lblWorkerIdChip = new PulseComponents.PillLabel();
    private final PulseComponents.PillLabel lblStatusChip = new PulseComponents.PillLabel("OFFLINE (CHƯA KẾT NỐI)");
    private final JLabel lblCurrentTask = new JLabel("Đang chờ nhận bài nộp từ Master Server...");
    private final JProgressBar pbTestProgress = new JProgressBar(0, 100);
    private final JTextArea txtConsole = new JTextArea();

    public WorkerMainFrame(WorkerBackendController controller) {
        super("PulseOJ - Trạm Chấm Bài Phân Tán [" + controller.getWorkerId() + "]");
        this.controller = controller;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdownGracefully();
            }
        });
        setSize(980, 700);
        setMinimumSize(new Dimension(860, 540));
        setLocationRelativeTo(null);

        chkSlowMode.setSelected(controller.isDemoSlowMode());

        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(PulseTheme.BG_CANVAS);

        // 1. Top Header Banner (Synchronized with MasterMainFrame)
        JPanel chipsPanel = new JPanel(new MigLayout("insets 0, gap 8", "[][]", "[]"));
        chipsPanel.setOpaque(false);

        lblWorkerIdChip.setText("Node: " + controller.getWorkerId());
        lblWorkerIdChip.setIcon(PulseIcons.server(13, PulseTheme.NEUTRAL_SOFT_FG));
        lblWorkerIdChip.setIconTextGap(6);
        lblWorkerIdChip.setPillStyle(PulseTheme.NEUTRAL_SOFT_BG, PulseTheme.NEUTRAL_SOFT_FG, PulseTheme.NEUTRAL_SOFT_BORDER);
        lblWorkerIdChip.setFont(PulseTheme.FONT_BADGE);

        styleStatusChip(WorkerStatus.OFFLINE);

        chipsPanel.add(lblWorkerIdChip);
        chipsPanel.add(lblStatusChip);

        JPanel headerBanner = PulseComponents.createHeaderBanner(
                "PulseOJ",
                "JUDGE WORKER",
                PulseTheme.SUCCESS_SOFT_BG,
                PulseTheme.SUCCESS_SOFT_FG,
                PulseTheme.SUCCESS_SOFT_BORDER,
                "Trạm Chấm Bài Phân Tán • Cô Lập Tiến Trình Đa Ngôn Ngữ (Java / C++ / Python) • UDP Heartbeat :8889",
                PulseTheme.SUCCESS,
                PulseTheme.PRIMARY,
                chipsPanel
        );

        add(headerBanner, BorderLayout.NORTH);

        // 2. Main Body Container
        JPanel bodyPanel = new JPanel(new BorderLayout(12, 12));
        bodyPanel.setBackground(PulseTheme.BG_CANVAS);
        bodyPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // 2a. Cluster Connection & Demo Controls Bar (2 balanced rows - zero clipping)
        JPanel topBarBody = new JPanel(new MigLayout("insets 12 14 12 14, gap 10, fillx", "[][grow,fill][][][][]", "[][]"));
        topBarBody.setOpaque(false);

        PulseTheme.styleTextField(txtMasterHost, "127.0.0.1");
        PulseTheme.styleTextField(txtMasterPort, "1099");

        JLabel lblHostTag = new JLabel("Master IP:");
        PulseTheme.styleFieldLabel(lblHostTag);
        JLabel lblPortTag = new JLabel("Cổng RMI:");
        PulseTheme.styleFieldLabel(lblPortTag);

        topBarBody.add(lblHostTag);
        topBarBody.add(txtMasterHost, "growx, wmin 150");
        topBarBody.add(lblPortTag);
        topBarBody.add(txtMasterPort, "w 80!");

        PulseTheme.styleSecondaryButton(btnDiscover);
        PulseTheme.setIcon(btnDiscover, PulseIcons.search(13, PulseTheme.TEXT_SECONDARY));
        topBarBody.add(btnDiscover);

        PulseTheme.stylePrimaryButton(btnConnect);
        PulseTheme.setIcon(btnConnect, PulseIcons.play(11, Color.WHITE));
        topBarBody.add(btnConnect, "wrap");

        JPanel row2 = new JPanel(new MigLayout("insets 6 0 0 0, fillx", "[grow][]", "[]"));
        row2.setOpaque(false);
        row2.setBorder(PulseTheme.subtleMatteTop());
        chkSlowMode.setOpaque(false);
        chkSlowMode.setFont(PulseTheme.FONT_LABEL);
        chkSlowMode.setForeground(PulseTheme.WARNING_SOFT_FG);
        chkSlowMode.setToolTipText("Nghỉ 400ms giữa mỗi test case để kịp quan sát tiến trình thực thi và thử nghiệm rút cáp/sập nguồn giữa chừng");
        row2.add(chkSlowMode, "align left");

        PulseTheme.styleDangerButton(btnCrash);
        PulseTheme.setIcon(btnCrash, PulseIcons.powerOff(13, Color.WHITE));
        btnCrash.setEnabled(false);
        row2.add(btnCrash, "align right");
        topBarBody.add(row2, "span 6, growx");

        PulseComponents.SectionCard topBarCard = new PulseComponents.SectionCard(
                "Cấu Hình Kết Nối Cụm Master & Điều Khiển Kịch Bản Bảo Vệ",
                PulseIcons.server(15, PulseTheme.PRIMARY),
                topBarBody
        );

        bodyPanel.add(topBarCard, BorderLayout.NORTH);

        // 2b. Center Panel (Active Judging Task + Sandbox Console)
        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setOpaque(false);

        JButton btnClearConsole = new JButton("Xóa Nhật Ký");
        PulseTheme.styleCompactSecondaryButton(btnClearConsole);
        PulseTheme.setIcon(btnClearConsole, PulseIcons.close(11, PulseTheme.TEXT_SECONDARY));
        btnClearConsole.addActionListener(e -> txtConsole.setText(""));

        JPanel progressBody = new JPanel(new MigLayout("insets 12 14 12 14, gap 8, fillx", "[grow]", "[]"));
        progressBody.setOpaque(false);

        lblCurrentTask.setFont(PulseTheme.FONT_BODY_BOLD);
        lblCurrentTask.setForeground(PulseTheme.TEXT_PRIMARY);
        progressBody.add(lblCurrentTask, "growx, wmin 0, wrap");

        pbTestProgress.setStringPainted(true);
        pbTestProgress.setString("Chưa có tác vụ (Idle)");
        pbTestProgress.setPreferredSize(new Dimension(400, 24));
        PulseTheme.styleProgressBar(pbTestProgress, PulseTheme.PRIMARY);
        progressBody.add(pbTestProgress, "growx");

        PulseComponents.SectionCard progressCard = new PulseComponents.SectionCard(
                "Tiến Trình Chấm Bài Hiện Tại (Live Sandbox Execution)",
                PulseIcons.activity(15, PulseTheme.SUCCESS),
                btnClearConsole,
                progressBody
        );

        centerPanel.add(progressCard, BorderLayout.NORTH);

        // Sleek dark terminal console card
        JScrollPane consoleScroll = new JScrollPane(txtConsole);
        PulseTheme.styleDarkConsole(txtConsole, consoleScroll);

        PulseComponents.RoundedPanel terminalCard = new PulseComponents.RoundedPanel(new BorderLayout());
        terminalCard.withCardBackground(PulseTheme.BG_TERMINAL);
        terminalCard.withCardBorderColor(new Color(30, 41, 59));

        JPanel terminalHeader = new JPanel(new MigLayout("insets 9 14 9 14, gap 8, fillx", "[][][][grow]", "[]")) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                try {
                    g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(PulseTheme.BG_TERMINAL_HEADER);
                    int w = getWidth();
                    int h = getHeight();
                    g2.fill(new java.awt.geom.RoundRectangle2D.Float(1f, 1f, w - 2f, h + 10f, 11f, 11f));
                } finally {
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        terminalHeader.setOpaque(false);
        terminalHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        terminalHeader.add(new JLabel(PulseIcons.dot(10, new Color(239, 68, 68))));
        terminalHeader.add(new JLabel(PulseIcons.dot(10, new Color(245, 158, 11))));
        terminalHeader.add(new JLabel(PulseIcons.dot(10, new Color(34, 197, 94))));
        JLabel lblTerminalTitle = new JLabel(
                "Nhật Ký Thực Thi Hộp Cát (ProcessBuilder Sandbox Console Output)",
                PulseIcons.terminal(14, PulseTheme.TEXT_FAINT),
                JLabel.LEFT
        );
        lblTerminalTitle.setIconTextGap(7);
        lblTerminalTitle.setFont(PulseTheme.FONT_LABEL);
        lblTerminalTitle.setForeground(new Color(203, 213, 225));
        terminalHeader.add(lblTerminalTitle, "gapleft 6");

        terminalCard.add(terminalHeader, BorderLayout.NORTH);
        terminalCard.add(consoleScroll, BorderLayout.CENTER);
        centerPanel.add(terminalCard, BorderLayout.CENTER);

        bodyPanel.add(centerPanel, BorderLayout.CENTER);
        add(bodyPanel, BorderLayout.CENTER);

        // Register listener after all UI components are initialized
        controller.setUiListener(this);

        // Event Listeners
        btnDiscover.addActionListener(e -> autoDiscoverMaster());
        btnConnect.addActionListener(e -> toggleConnection());
        chkSlowMode.addActionListener(e -> controller.setDemoSlowMode(chkSlowMode.isSelected()));
        btnCrash.addActionListener(e -> simulateCrash());
    }

    private void styleStatusChip(WorkerStatus status) {
        lblStatusChip.setFont(PulseTheme.FONT_BADGE);
        if (status == WorkerStatus.IDLE) {
            lblStatusChip.setText("IDLE (SẴN SÀNG)");
            lblStatusChip.setPillStyle(PulseTheme.SUCCESS_SOFT_BG, PulseTheme.SUCCESS_SOFT_FG, PulseTheme.SUCCESS_SOFT_BORDER, PulseTheme.SUCCESS);
        } else if (status == WorkerStatus.BUSY) {
            lblStatusChip.setText("BUSY (ĐANG CHẤM)");
            lblStatusChip.setPillStyle(PulseTheme.PRIMARY_SOFT_BG, PulseTheme.PRIMARY_SOFT_FG, PulseTheme.PRIMARY_SOFT_BORDER, PulseTheme.PRIMARY);
        } else {
            lblStatusChip.setText("OFFLINE (NGẮT KẾT NỐI)");
            lblStatusChip.setPillStyle(PulseTheme.DANGER_SOFT_BG, PulseTheme.DANGER_SOFT_FG, PulseTheme.DANGER_SOFT_BORDER, PulseTheme.DANGER);
        }
    }

    private void autoDiscoverMaster() {
        btnDiscover.setEnabled(false);
        appendConsoleLine(">>> Đang phát sóng UDP Broadcast tìm Master trên cổng 8888 (timeout 2000 ms)...");

        CompletableFuture.supplyAsync(() -> controller.discoverMaster(2000), networkExecutor)
                .whenComplete((result, ex) -> SwingUtilities.invokeLater(() -> {
                    if (shuttingDown.get()) {
                        return;
                    }
                    btnDiscover.setEnabled(!controller.isConnected() && btnConnect.isEnabled());
                    if (ex != null) {
                        String err = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                        appendConsoleLine(">>> Lỗi tìm kiếm Master: " + err);
                        JOptionPane.showMessageDialog(this, "Lỗi tìm kiếm Master: " + err,
                                "Tự Động Tìm Kiếm LAN", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (result.found()) {
                        txtMasterHost.setText(result.masterHost());
                        txtMasterPort.setText(String.valueOf(result.masterRmiPort()));
                        appendConsoleLine(">>> Đã tìm thấy Master Server tại: " + result.masterHost() + ":" + result.masterRmiPort());
                    } else {
                        appendConsoleLine(">>> Không tìm thấy Master: " + result.message());
                        JOptionPane.showMessageDialog(this, result.message(), "Tự Động Tìm Kiếm LAN", JOptionPane.INFORMATION_MESSAGE);
                    }
                }));
    }

    private void toggleConnection() {
        if (!controller.isConnected()) {
            String host = txtMasterHost.getText().trim();
            if (host.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập địa chỉ IP hoặc hostname của Master Server.",
                        "Thông Tin Không Hợp Lệ", JOptionPane.WARNING_MESSAGE);
                txtMasterHost.requestFocusInWindow();
                return;
            }

            int port;
            try {
                port = Integer.parseInt(txtMasterPort.getText().trim());
                if (port < 1 || port > 65535) {
                    throw new NumberFormatException("Port out of range");
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this,
                        "Cổng RMI phải là số nguyên hợp lệ từ 1 đến 65535.",
                        "Cổng RMI Không Hợp Lệ", JOptionPane.WARNING_MESSAGE);
                txtMasterPort.requestFocusInWindow();
                return;
            }

            btnConnect.setEnabled(false);
            btnDiscover.setEnabled(false);
            txtMasterHost.setEnabled(false);
            txtMasterPort.setEnabled(false);
            appendConsoleLine(">>> Đang đăng ký Worker với Master tại " + host + ":" + port + "...");

            CompletableFuture.supplyAsync(() -> controller.connectToMaster(host, port), networkExecutor)
                    .whenComplete((ok, ex) -> SwingUtilities.invokeLater(() -> {
                        btnConnect.setEnabled(true);
                        if (ex == null && Boolean.TRUE.equals(ok)) {
                            btnConnect.setText("Ngắt Kết Nối");
                            PulseTheme.styleMutedSolidButton(btnConnect);
                            PulseTheme.setIcon(btnConnect, PulseIcons.close(12, Color.WHITE));
                            btnCrash.setEnabled(true);
                        } else {
                            txtMasterHost.setEnabled(true);
                            txtMasterPort.setEnabled(true);
                            btnDiscover.setEnabled(true);
                            String msg = (ex != null && ex.getCause() != null)
                                    ? ex.getCause().getMessage()
                                    : "Không thể kết nối tới Master RMI Server tại " + host + ":" + port;
                            JOptionPane.showMessageDialog(this, msg, "Lỗi Kết Nối", JOptionPane.ERROR_MESSAGE);
                        }
                    }));
        } else {
            btnConnect.setEnabled(false);
            btnCrash.setEnabled(false);
            appendConsoleLine(">>> Đang ngắt kết nối khỏi cụm Master...");

            CompletableFuture.runAsync(controller::disconnect, networkExecutor)
                    .whenComplete((v, ex) -> SwingUtilities.invokeLater(() -> {
                        if (ex != null) {
                            logger.warn("Error while disconnecting worker: {}", ex.getMessage());
                        }
                        resetDisconnectedUi("Đã ngắt kết nối khỏi cụm Master.");
                    }));
        }
    }

    private void simulateCrash() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn giả lập sự cố sập nguồn / đứt cáp đột ngột (Kill Node)?\n" +
                "- Dừng ngay lập tức luồng phát nhịp tim UDP Heartbeat (:8889).\n" +
                "- Hủy đối tượng RMI Stub mà không gửi thông báo unregister.\n" +
                "- Master Watchdog sẽ phát hiện quá hạn (>6 giây) và tự động thu hồi bài đang chấm sang máy khác!",
                "Xác Nhận Giả Lập Sập Máy Chấm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            btnConnect.setEnabled(false);
            btnCrash.setEnabled(false);
            CompletableFuture.runAsync(controller::simulateCrash, networkExecutor)
                    .whenComplete((v, ex) -> SwingUtilities.invokeLater(() -> {
                        if (ex != null) {
                            logger.warn("Error during crash simulation: {}", ex.getMessage());
                        }
                        resetDisconnectedUi("Đã giả lập sập máy chấm (Offline).");
                    }));
        }
    }

    private void resetDisconnectedUi(String taskMessage) {
        btnConnect.setText("Kết Nối Cụm Master");
        PulseTheme.stylePrimaryButton(btnConnect);
        PulseTheme.setIcon(btnConnect, PulseIcons.play(11, Color.WHITE));
        btnConnect.setEnabled(true);
        btnCrash.setEnabled(false);
        txtMasterHost.setEnabled(true);
        txtMasterPort.setEnabled(true);
        btnDiscover.setEnabled(true);
        styleStatusChip(WorkerStatus.OFFLINE);
        pbTestProgress.setValue(0);
        pbTestProgress.setString("Ngoại tuyến (Offline)");
        lblCurrentTask.setText(taskMessage);
    }

    private void shutdownGracefully() {
        if (!shuttingDown.compareAndSet(false, true)) {
            return;
        }
        btnConnect.setEnabled(false);
        btnDiscover.setEnabled(false);
        btnCrash.setEnabled(false);
        appendConsoleLine(">>> Đang đóng trạm chấm và ngắt kết nối khỏi Master...");

        CompletableFuture.runAsync(controller::disconnect, networkExecutor)
                .orTimeout(2, TimeUnit.SECONDS)
                .whenComplete((v, ex) -> SwingUtilities.invokeLater(() -> {
                    networkExecutor.shutdownNow();
                    dispose();
                    System.exit(0);
                }));
    }

    private void appendConsoleLine(String line) {
        txtConsole.append(line + "\n");
        int len = txtConsole.getDocument().getLength();
        if (len > MAX_CONSOLE_CHARS) {
            try {
                txtConsole.getDocument().remove(0, len - MAX_CONSOLE_CHARS);
            } catch (Exception e) {
                logger.trace("Console trim skipped: {}", e.getMessage());
            }
        }
        txtConsole.setCaretPosition(txtConsole.getDocument().getLength());
    }

    // =========================================================================
    // WorkerUiListener Implementation (Dispatched safely on Swing EDT)
    // =========================================================================

    @Override
    public void onWorkerStatusChanged(WorkerStatus status) {
        SwingUtilities.invokeLater(() -> {
            styleStatusChip(status);
            if (status == WorkerStatus.IDLE) {
                pbTestProgress.setString("Sẵn sàng nhận bài (Idle)");
            } else if (status == WorkerStatus.OFFLINE) {
                pbTestProgress.setString("Ngoại tuyến (Offline)");
            }
        });
    }

    @Override
    public void onJobReceived(SubmissionDTO submission) {
        SwingUtilities.invokeLater(() -> {
            lblCurrentTask.setText(String.format("► Đang chấm Bài nộp #%d | Đề: %s | Ngôn ngữ: %s | Thí sinh: %s",
                    submission.getId(), submission.getProblemCode(), submission.getLanguage(), submission.getContestantUsername()));
            pbTestProgress.setValue(0);
            pbTestProgress.setString("Đang biên dịch mã nguồn (Compiling)...");
        });
    }

    @Override
    public void onTestExecuting(int currentTest, int totalTests) {
        SwingUtilities.invokeLater(() -> {
            int percent = totalTests > 0 ? (int) (((double) currentTest / totalTests) * 100) : 0;
            pbTestProgress.setValue(Math.min(100, Math.max(0, percent)));
            pbTestProgress.setString(String.format("Đang chạy Test %d / %d (%d%%)", currentTest, totalTests, percent));
        });
    }

    @Override
    public void onTestFinished(JudgeResultDTO result) {
        SwingUtilities.invokeLater(() -> {
            if (result.getVerdict() == Verdict.CE || result.getCurrentTestIndex() <= 0) {
                pbTestProgress.setValue(0);
                pbTestProgress.setString("Lỗi biên dịch (CE)");
                return;
            }
            int total = result.getTotalTests();
            int percent = total > 0 ? (int) (((double) result.getCurrentTestIndex() / total) * 100) : 0;
            pbTestProgress.setValue(Math.min(100, Math.max(0, percent)));
            pbTestProgress.setString(String.format("Test %d/%d -> %s (%d ms)",
                    result.getCurrentTestIndex(), total, result.getVerdict(), result.getExecutionTimeMs()));
        });
    }

    @Override
    public void onJobFinished(SubmissionDTO submission) {
        SwingUtilities.invokeLater(() -> {
            String verdictName = submission.getVerdict() != null ? submission.getVerdict().name() : "UNKNOWN";
            lblCurrentTask.setText(String.format("[OK] Hoàn tất Bài nộp #%d → Kết quả: %s (Thời gian max: %d ms)",
                    submission.getId(), verdictName, submission.getExecutionTimeMs()));
            pbTestProgress.setValue(100);
            pbTestProgress.setString("Hoàn tất: " + verdictName);
        });
    }

    @Override
    public void onSandboxConsoleOutput(String line) {
        SwingUtilities.invokeLater(() -> appendConsoleLine(line));
    }
}
