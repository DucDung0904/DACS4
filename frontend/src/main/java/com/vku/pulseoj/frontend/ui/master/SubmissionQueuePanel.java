package com.vku.pulseoj.frontend.ui.master;

import com.vku.pulseoj.backend.master.MasterBackendController;
import com.vku.pulseoj.common.dto.JudgeResultDTO;
import com.vku.pulseoj.common.dto.SubmissionDTO;
import com.vku.pulseoj.common.enums.Verdict;
import com.vku.pulseoj.frontend.ui.theme.PulseComponents;
import com.vku.pulseoj.frontend.ui.theme.PulseIcons;
import com.vku.pulseoj.frontend.ui.theme.PulseTheme;
import net.miginfocom.swing.MigLayout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.BadLocationException;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * [TV1] Master Live Submission Queue & Dispatch Monitor Panel.
 */
public class SubmissionQueuePanel extends JPanel {

    private static final Logger logger = LoggerFactory.getLogger(SubmissionQueuePanel.class);
    private static final int MAX_LOG_LENGTH = 120_000;

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    private final MasterBackendController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PulseComponents.PillLabel lblStats = new PulseComponents.PillLabel("Submissions in DB: 0 | Queue: 0");
    private final JTextPane txtDispatcherLog = new JTextPane();

    public SubmissionQueuePanel(MasterBackendController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(12, 12));
        setBackground(PulseTheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Top Stats bar
        JPanel topBar = new JPanel(new MigLayout("insets 0, fillx", "[grow][]", "[]"));
        topBar.setOpaque(false);
        lblStats.setPillStyle(PulseTheme.BG_SURFACE, PulseTheme.TEXT_SECONDARY, PulseTheme.BORDER_LIGHT, PulseTheme.SUCCESS);
        lblStats.setFont(PulseTheme.FONT_LABEL);
        topBar.add(lblStats, "align left");

        JPanel rightControls = new JPanel(new MigLayout("insets 0, gap 12", "[][]", "[]"));
        rightControls.setOpaque(false);
        JLabel lblHint = new JLabel("Nhấp đúp chuột vào bài nộp để xem mã nguồn & chẩn đoán");
        PulseTheme.styleHintLabel(lblHint);
        rightControls.add(lblHint);

        JButton btnRefresh = new JButton("Làm Mới Hàng Đợi");
        PulseTheme.stylePrimaryButton(btnRefresh);
        PulseTheme.setIcon(btnRefresh, PulseIcons.refresh(13, Color.WHITE));
        btnRefresh.addActionListener(e -> refreshSubmissionsAsync());
        rightControls.add(btnRefresh);

        topBar.add(rightControls, "align right");
        add(topBar, BorderLayout.NORTH);

        // Submissions Table
        String[] cols = {"Mã ID", "Thí Sinh", "Đề Bài", "Ngôn Ngữ", "Kết Quả (Verdict)", "Thời Gian (ms)", "Máy Chấm (Worker)", "Thời Điểm Nộp"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        PulseTheme.styleTable(table, 36);
        table.getColumnModel().getColumn(0).setMaxWidth(76);
        table.getColumnModel().getColumn(0).setCellRenderer(
                PulseComponents.createAlignedCellRenderer(SwingConstants.CENTER, true, PulseTheme.TEXT_MUTED));
        table.getColumnModel().getColumn(3).setCellRenderer(
                PulseComponents.createAlignedCellRenderer(SwingConstants.CENTER, true, PulseTheme.TEXT_SECONDARY));
        table.getColumnModel().getColumn(4).setPreferredWidth(145);
        table.getColumnModel().getColumn(4).setCellRenderer(PulseComponents.createVerdictBadgeRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(
                PulseComponents.createAlignedCellRenderer(SwingConstants.RIGHT, false, PulseTheme.TEXT_SECONDARY));
        table.getColumnModel().getColumn(7).setCellRenderer(
                PulseComponents.createAlignedCellRenderer(SwingConstants.CENTER, false, PulseTheme.TEXT_MUTED));

        JScrollPane scrollPane = new JScrollPane(table);
        PulseTheme.styleBorderlessScrollPane(scrollPane);

        PulseComponents.SectionCard queuePanel = new PulseComponents.SectionCard(
                "Hàng Đợi Bài Nộp Thời Gian Thực (Live Queue)",
                PulseIcons.list(15, PulseTheme.PRIMARY),
                scrollPane
        );

        // Bottom Dispatcher & Auto-Failover Log Panel
        txtDispatcherLog.setEditable(false);
        txtDispatcherLog.setFont(PulseTheme.FONT_MONO);
        txtDispatcherLog.setBackground(PulseTheme.BG_SUBTLE);
        txtDispatcherLog.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JScrollPane logScrollPane = new JScrollPane(txtDispatcherLog);
        PulseTheme.styleBorderlessScrollPane(logScrollPane);
        logScrollPane.getViewport().setBackground(PulseTheme.BG_SUBTLE);

        JPanel logHeaderRight = new JPanel(new MigLayout("insets 0, gap 10", "[][]", "[]"));
        logHeaderRight.setOpaque(false);
        JLabel lblLogHint = new JLabel("Theo dõi phân phối bài chấm, lỗi worker & Auto-Failover");
        PulseTheme.styleHintLabel(lblLogHint);
        JButton btnClearLog = new JButton("Xóa Nhật Ký");
        PulseTheme.styleCompactSecondaryButton(btnClearLog);
        PulseTheme.setIcon(btnClearLog, PulseIcons.close(11, PulseTheme.TEXT_SECONDARY));
        btnClearLog.addActionListener(e -> txtDispatcherLog.setText(""));
        logHeaderRight.add(lblLogHint);
        logHeaderRight.add(btnClearLog);

        PulseComponents.SectionCard logPanel = new PulseComponents.SectionCard(
                "Nhật Ký Điều Phối & Auto-Failover (Failover & Dispatcher Log)",
                PulseIcons.terminal(15, PulseTheme.INDIGO),
                logHeaderRight,
                logScrollPane
        );

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, queuePanel, logPanel);
        PulseTheme.styleSplitPane(splitPane);
        splitPane.setResizeWeight(0.68);
        add(splitPane, BorderLayout.CENTER);

        // Double-click to inspect submission details and source code
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = table.getSelectedRow();
                    if (selectedRow >= 0) {
                        int subId = ((Number) tableModel.getValueAt(selectedRow, 0)).intValue();
                        showSubmissionDetailsDialog(subId);
                    }
                }
            }
        });

        refreshSubmissionsAsync();
    }

    private void showSubmissionDetailsDialog(int submissionId) {
        CompletableFuture.runAsync(() -> {
            SubmissionDTO sub;
            try {
                sub = controller.getSubmissionById(submissionId);
            } catch (Exception ex) {
                logger.error("Failed to fetch details for submission #{}: {}", submissionId, ex.getMessage(), ex);
                return;
            }
            if (sub == null) return;
            SwingUtilities.invokeLater(() -> {
                JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                        "Chi Tiết Bài Nộp #" + sub.getId() + " — Thí sinh: " + sub.getContestantUsername() + " [" + sub.getProblemCode() + "]",
                        JDialog.ModalityType.MODELESS);
                dialog.setSize(740, 560);
                dialog.setLocationRelativeTo(this);
                dialog.setLayout(new BorderLayout(0, 0));
                dialog.getContentPane().setBackground(PulseTheme.BG_CANVAS);

                JPanel body = new JPanel(new BorderLayout(10, 10));
                body.setBackground(PulseTheme.BG_CANVAS);
                body.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

                JPanel infoGrid = new JPanel(new MigLayout("insets 12 16 12 16, gap 10", "[right][grow,fill][right][grow,fill][right][grow,fill]", "[][][]"));
                infoGrid.setOpaque(false);

                infoGrid.add(styledMetaKey("Mã Bài Nộp:"));
                infoGrid.add(styledMetaValue("#" + sub.getId()));
                infoGrid.add(styledMetaKey("Thí Sinh:"));
                infoGrid.add(styledMetaValue(sub.getContestantUsername()));
                infoGrid.add(styledMetaKey("Đề Bài:"));
                infoGrid.add(styledMetaValue(sub.getProblemCode()), "wrap");

                infoGrid.add(styledMetaKey("Ngôn Ngữ:"));
                infoGrid.add(styledMetaValue(String.valueOf(sub.getLanguage())));
                infoGrid.add(styledMetaKey("Kết Quả:"));
                String verdictStr = String.valueOf(sub.getVerdict());
                Color[] vc = PulseTheme.resolveVerdictColors(verdictStr);
                PulseComponents.PillLabel lblV = new PulseComponents.PillLabel(verdictStr);
                lblV.setPillStyle(vc[0], vc[1], vc[2], vc[1]);
                lblV.setCompactPadding();
                infoGrid.add(lblV, "growx 0, align left");
                infoGrid.add(styledMetaKey("Trạm Chấm:"));
                infoGrid.add(styledMetaValue(sub.getWorkerId() != null ? sub.getWorkerId() : "---"), "wrap");

                infoGrid.add(styledMetaKey("Thời Gian:"));
                infoGrid.add(styledMetaValue(sub.getExecutionTimeMs() + " ms"));
                infoGrid.add(styledMetaKey("Bộ Nhớ:"));
                infoGrid.add(styledMetaValue(sub.getMemoryUsedKb() + " KB"));
                infoGrid.add(styledMetaKey("Thời Điểm:"));
                infoGrid.add(styledMetaValue(sub.getSubmittedAt() > 0 ? formatEpochTime(sub.getSubmittedAt()) : "N/A"), "wrap");

                PulseComponents.SectionCard infoCard = new PulseComponents.SectionCard(
                        "Thông Tin Bài Nộp",
                        PulseIcons.document(14, PulseTheme.PRIMARY),
                        infoGrid
                );

                JTabbedPane tabs = new JTabbedPane();
                PulseTheme.styleSubTabbedPane(tabs);

                JTextArea txtSource = new JTextArea(sub.getSourceCode() != null ? sub.getSourceCode() : "");
                txtSource.setEditable(false);
                txtSource.setFont(PulseTheme.FONT_CODE);
                txtSource.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
                JScrollPane srcScroll = new JScrollPane(txtSource);
                PulseTheme.styleBorderlessScrollPane(srcScroll);
                tabs.addTab("Mã Nguồn Đã Nộp", srcScroll);

                JTextArea txtOutput = new JTextArea(
                        (sub.getCompilerOutput() != null && !sub.getCompilerOutput().isBlank())
                                ? sub.getCompilerOutput()
                                : "Không có lỗi biên dịch hoặc thông báo lỗi hệ thống."
                );
                txtOutput.setEditable(false);
                txtOutput.setFont(PulseTheme.FONT_MONO);
                txtOutput.setBackground(PulseTheme.BG_SUBTLE);
                txtOutput.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
                JScrollPane outScroll = new JScrollPane(txtOutput);
                PulseTheme.styleBorderlessScrollPane(outScroll);
                outScroll.getViewport().setBackground(PulseTheme.BG_SUBTLE);
                tabs.addTab("Thông Báo Biên Dịch & Chẩn Đoán", outScroll);

                PulseComponents.RoundedPanel tabsCard = new PulseComponents.RoundedPanel(new BorderLayout());
                tabsCard.add(tabs, BorderLayout.CENTER);

                body.add(infoCard, BorderLayout.NORTH);
                body.add(tabsCard, BorderLayout.CENTER);
                dialog.add(body, BorderLayout.CENTER);

                JButton btnClose = new JButton("Đóng");
                PulseTheme.styleSecondaryButton(btnClose);
                btnClose.addActionListener(ev -> dialog.dispose());
                JPanel south = new JPanel(new MigLayout("insets 10 16 12 16, fillx", "push[]", "[]"));
                south.setBackground(PulseTheme.BG_SUBTLE);
                south.setBorder(PulseTheme.subtleMatteTop());
                south.add(btnClose);
                dialog.add(south, BorderLayout.SOUTH);

                dialog.setVisible(true);
            });
        });
    }

    private static JLabel styledMetaKey(String text) {
        JLabel l = new JLabel(text);
        l.setFont(PulseTheme.FONT_LABEL);
        l.setForeground(PulseTheme.TEXT_MUTED);
        return l;
    }

    private static JLabel styledMetaValue(String text) {
        JLabel l = new JLabel(text);
        l.setFont(PulseTheme.FONT_BODY_BOLD);
        l.setForeground(PulseTheme.TEXT_PRIMARY);
        return l;
    }

    public void refreshSubmissionsAsync() {
        CompletableFuture.runAsync(() -> {
            try {
                List<SubmissionDTO> list = controller.getAllSubmissions();
                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);
                    for (SubmissionDTO s : list) {
                        tableModel.addRow(toRowData(s));
                    }
                    updateStatsLabel();
                });
            } catch (Exception ex) {
                logger.error("Failed to refresh submissions queue: {}", ex.getMessage(), ex);
            }
        });
    }

    public void upsertSubmissionRow(SubmissionDTO sub) {
        if (sub == null || sub.getId() == null) {
            return;
        }
        runOnEdt(() -> {
            int row = findRowBySubmissionId(sub.getId());
            Object[] rowData = toRowData(sub);
            if (row >= 0) {
                for (int col = 0; col < rowData.length; col++) {
                    tableModel.setValueAt(rowData[col], row, col);
                }
            } else {
                tableModel.insertRow(0, rowData);
            }
            updateStatsLabel();
        });
    }

    public void markSubmissionDispatched(int submissionId, String workerId) {
        runOnEdt(() -> {
            int row = findRowBySubmissionId(submissionId);
            if (row >= 0) {
                tableModel.setValueAt(Verdict.RUNNING.name(), row, 4);
                tableModel.setValueAt(workerId != null ? workerId : "---", row, 6);
            } else {
                refreshSubmissionsAsync();
            }
            updateStatsLabel();
        });
    }

    public void updateSubmissionProgress(JudgeResultDTO result) {
        if (result == null) {
            return;
        }
        runOnEdt(() -> {
            int row = findRowBySubmissionId(result.getSubmissionId());
            if (row >= 0) {
                String progressStr = "RUNNING (" + result.getCurrentTestIndex() + "/" + result.getTotalTests() + ")";
                tableModel.setValueAt(progressStr, row, 4);
                tableModel.setValueAt(result.getExecutionTimeMs(), row, 5);
                tableModel.setValueAt(result.getWorkerId() != null ? result.getWorkerId() : "---", row, 6);
            }
        });
    }

    public void updateSubmissionFinal(SubmissionDTO sub) {
        if (sub == null || sub.getId() == null) {
            return;
        }
        runOnEdt(() -> {
            int row = findRowBySubmissionId(sub.getId());
            if (row >= 0) {
                tableModel.setValueAt(sub.getVerdict() != null ? sub.getVerdict().name() : "UNKNOWN", row, 4);
                tableModel.setValueAt(sub.getExecutionTimeMs(), row, 5);
                tableModel.setValueAt(sub.getWorkerId() != null ? sub.getWorkerId() : "---", row, 6);
            } else {
                refreshSubmissionsAsync();
            }
            updateStatsLabel();
        });
    }

    private Object[] toRowData(SubmissionDTO sub) {
        return new Object[]{
                sub.getId(),
                sub.getContestantUsername(),
                sub.getProblemCode(),
                sub.getLanguage() != null ? sub.getLanguage().name() : "N/A",
                sub.getVerdict() != null ? sub.getVerdict().name() : "PENDING",
                sub.getExecutionTimeMs(),
                sub.getWorkerId() != null ? sub.getWorkerId() : "---",
                sub.getSubmittedAt() > 0 ? formatEpochTime(sub.getSubmittedAt()) : "N/A"
        };
    }

    private String formatEpochTime(long epochMillis) {
        return TIME_FMT.format(Instant.ofEpochMilli(epochMillis));
    }

    private int findRowBySubmissionId(int submissionId) {
        for (int r = 0; r < tableModel.getRowCount(); r++) {
            Object val = tableModel.getValueAt(r, 0);
            if (val instanceof Number && ((Number) val).intValue() == submissionId) {
                return r;
            }
        }
        return -1;
    }

    private void updateStatsLabel() {
        int activeLoad = (controller.getDispatcher() != null)
                ? controller.getDispatcher().getTotalActiveQueueLoad()
                : 0;
        lblStats.setText("Submissions in DB: " + tableModel.getRowCount() + " | In-Flight/Queue: " + activeLoad);
    }

    private void runOnEdt(Runnable task) {
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    /**
     * Appends a timestamped and color-coded entry to the Failover & Dispatcher log pane.
     *
     * @param message log content
     * @param isAlert true to force red bold alert styling (failover, error, poison pill)
     */
    public void appendDispatcherLog(String message, boolean isAlert) {
        if (message == null || message.isBlank()) {
            return;
        }
        Runnable task = () -> appendDispatcherLogOnEdt(message, isAlert);
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    private void appendDispatcherLogOnEdt(String message, boolean isAlert) {
        StyledDocument doc = txtDispatcherLog.getStyledDocument();
        try {
            if (doc.getLength() > MAX_LOG_LENGTH) {
                doc.remove(0, doc.getLength() - (MAX_LOG_LENGTH / 2));
            }

            String timestamp = "[" + formatEpochTime(System.currentTimeMillis()) + "] ";
            Style tsStyle = doc.addStyle("timestamp", null);
            StyleConstants.setForeground(tsStyle, new Color(100, 116, 139));
            StyleConstants.setBold(tsStyle, false);

            Style msgStyle = resolveMessageStyle(doc, message, isAlert);

            doc.insertString(doc.getLength(), timestamp, tsStyle);
            doc.insertString(doc.getLength(), message + "\n", msgStyle);
            txtDispatcherLog.setCaretPosition(doc.getLength());
        } catch (BadLocationException e) {
            logger.warn("Failed to append dispatcher log entry: {}", e.getMessage());
        }
    }

    private Style resolveMessageStyle(StyledDocument doc, String message, boolean isAlert) {
        Style msgStyle = doc.addStyle("logEntry", null);
        String upper = message.toUpperCase();
        boolean alertDetected = isAlert
                || upper.contains("FAILOVER")
                || upper.contains("POISON")
                || upper.contains("ABORTED")
                || upper.contains("CRASHED")
                || upper.contains("ERROR")
                || upper.contains("DIED")
                || upper.contains("OFFLINE")
                || upper.contains("LỖI");

        if (alertDetected) {
            StyleConstants.setForeground(msgStyle, new Color(220, 38, 38));
            StyleConstants.setBold(msgStyle, true);
        } else if (upper.contains("COMPLETED") || upper.contains("REGISTERED") || upper.contains("THÀNH CÔNG")) {
            StyleConstants.setForeground(msgStyle, new Color(5, 150, 105));
            StyleConstants.setBold(msgStyle, upper.contains("COMPLETED"));
        } else if (upper.contains("DISPATCHED") || upper.contains("QUEUED") || upper.contains("THÔNG BÁO")) {
            StyleConstants.setForeground(msgStyle, new Color(37, 99, 235));
            StyleConstants.setBold(msgStyle, false);
        } else {
            StyleConstants.setForeground(msgStyle, new Color(30, 41, 59));
            StyleConstants.setBold(msgStyle, false);
        }
        return msgStyle;
    }
}
