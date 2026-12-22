package com.vku.pulseoj.frontend.ui.client;

import com.vku.pulseoj.backend.client.ClientBackendController;
import com.vku.pulseoj.common.dto.ContestantDTO;
import com.vku.pulseoj.common.dto.ProblemDTO;
import com.vku.pulseoj.common.dto.ScoreboardRowDTO;
import com.vku.pulseoj.common.dto.ScoreboardRowDTO.ProblemScoreDetail;
import com.vku.pulseoj.frontend.ui.theme.PulseComponents;
import com.vku.pulseoj.frontend.ui.theme.PulseIcons;
import com.vku.pulseoj.frontend.ui.theme.PulseTheme;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * [TV3] ACM-ICPC Live Scoreboard View Panel.
 * Synchronized with Master modern FlatLightLaf pastel badges and Vietnamese labels.
 */
public class ScoreboardPanel extends JPanel {

    private static final int FIXED_COLUMN_COUNT = 5;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private record ScoreboardSnapshot(List<String> problemCodes, List<ScoreboardRowDTO> rows) {}

    private final ClientBackendController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PulseComponents.PillLabel lblLastUpdated = new PulseComponents.PillLabel("Bảng Xếp Hạng Trực Tiếp Chuẩn ACM-ICPC (Penalty: +20 phút / lần nộp sai trước khi AC)");
    private final List<String> knownProblemCodes = new ArrayList<>();
    private final List<String> currentHeaders = new ArrayList<>();
    private List<ScoreboardRowDTO> lastScoreboard = Collections.emptyList();

    public ScoreboardPanel(ClientBackendController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(12, 12));
        setBackground(PulseTheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Top Toolbar
        JPanel topBar = new JPanel(new MigLayout("insets 0, fillx", "[grow][]", "[]"));
        topBar.setOpaque(false);
        lblLastUpdated.setIcon(PulseIcons.trophy(14, PulseTheme.WARNING));
        lblLastUpdated.setIconTextGap(7);
        lblLastUpdated.setPillStyle(PulseTheme.BG_SURFACE, PulseTheme.TEXT_SECONDARY, PulseTheme.BORDER_LIGHT);
        lblLastUpdated.setFont(PulseTheme.FONT_LABEL);
        topBar.add(lblLastUpdated, "align left");

        JButton btnRefresh = new JButton("Làm Mới Bảng Xếp Hạng");
        PulseTheme.stylePrimaryButton(btnRefresh);
        PulseTheme.setIcon(btnRefresh, PulseIcons.refresh(13, Color.WHITE));
        btnRefresh.addActionListener(e -> refreshScoreboardAsync());
        topBar.add(btnRefresh, "align right");
        add(topBar, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        PulseTheme.styleTable(table, 38);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        // Custom Modern Rounded Chip Cell Renderer for ACM-ICPC Scoreboard
        table.setDefaultRenderer(Object.class, new ScoreboardCellRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        PulseTheme.styleBorderlessScrollPane(scrollPane);
        PulseComponents.SectionCard boardCard = new PulseComponents.SectionCard(
                "Chi Tiết Thứ Hạng & Kết Quả Từng Bài",
                PulseIcons.trophy(15, PulseTheme.WARNING),
                scrollPane
        );
        add(boardCard, BorderLayout.CENTER);

        refreshScoreboardAsync();
    }

    private class ScoreboardCellRenderer extends DefaultTableCellRenderer {
        private Color chipBg;
        private Color chipFg;
        private Color chipBorder;
        private String chipText;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            chipBg = null;
            chipFg = null;
            chipBorder = null;
            chipText = null;

            ContestantDTO current = controller.getCurrentContestant();
            int modelRow = table.convertRowIndexToModel(row);
            int modelCol = table.convertColumnIndexToModel(column);
            String rowUsername = tableModel.getColumnCount() > 1 && tableModel.getValueAt(modelRow, 1) != null
                    ? tableModel.getValueAt(modelRow, 1).toString()
                    : "";
            boolean isCurrentUserRow = current != null && rowUsername.equalsIgnoreCase(current.getUsername());

            Color rowBg = isSelected
                    ? table.getSelectionBackground()
                    : (isCurrentUserRow ? PulseTheme.PRIMARY_SOFT_BG : table.getBackground());
            setBackground(rowBg);
            setForeground(isSelected ? table.getSelectionForeground() : PulseTheme.TEXT_PRIMARY);
            setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));

            if (modelCol >= FIXED_COLUMN_COUNT) {
                setHorizontalAlignment(SwingConstants.CENTER);
                String str = value != null ? value.toString() : ".";
                if (str.startsWith("+")) {
                    chipText = str;
                    chipBg = PulseTheme.SUCCESS_SOFT_BG;
                    chipFg = PulseTheme.SUCCESS_SOFT_FG;
                    chipBorder = PulseTheme.SUCCESS_SOFT_BORDER;
                } else if (str.startsWith("-")) {
                    chipText = str;
                    chipBg = PulseTheme.DANGER_SOFT_BG;
                    chipFg = PulseTheme.DANGER_SOFT_FG;
                    chipBorder = PulseTheme.DANGER_SOFT_BORDER;
                } else if (str.startsWith("?")) {
                    chipText = str;
                    chipBg = PulseTheme.WARNING_SOFT_BG;
                    chipFg = PulseTheme.WARNING_SOFT_FG;
                    chipBorder = PulseTheme.WARNING_SOFT_BORDER;
                } else {
                    setText("·");
                    setForeground(PulseTheme.TEXT_FAINT);
                    setFont(PulseTheme.FONT_BODY_BOLD);
                }
            } else if (modelCol == 0) {
                setHorizontalAlignment(SwingConstants.CENTER);
                String rankStr = value != null ? value.toString() : "";
                if ("#1".equals(rankStr)) {
                    chipText = rankStr;
                    chipBg = new Color(254, 243, 199);
                    chipFg = new Color(146, 64, 14);
                    chipBorder = new Color(252, 211, 77);
                } else if ("#2".equals(rankStr)) {
                    chipText = rankStr;
                    chipBg = PulseTheme.NEUTRAL_SOFT_BG;
                    chipFg = PulseTheme.TEXT_SECONDARY;
                    chipBorder = PulseTheme.BORDER_STRONG;
                } else if ("#3".equals(rankStr)) {
                    chipText = rankStr;
                    chipBg = new Color(255, 237, 213);
                    chipFg = new Color(154, 52, 18);
                    chipBorder = new Color(253, 186, 116);
                } else {
                    setFont(PulseTheme.FONT_LABEL);
                    setForeground(PulseTheme.TEXT_MUTED);
                }
            } else if (modelCol == 3) {
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(PulseTheme.FONT_BODY_BOLD);
                setForeground(PulseTheme.SUCCESS_SOFT_FG);
            } else if (modelCol == 4) {
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(PulseTheme.FONT_BODY);
                setForeground(PulseTheme.TEXT_SECONDARY);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
                setFont(isCurrentUserRow || modelCol == 1 ? PulseTheme.FONT_BODY_BOLD : PulseTheme.FONT_BODY);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (chipText == null) {
                super.paintComponent(g);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                int w = getWidth();
                int h = getHeight();
                g2.setColor(getBackground());
                g2.fillRect(0, 0, w, h);

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(PulseTheme.FONT_BADGE);

                FontMetrics fm = g2.getFontMetrics();
                int badgeW = Math.min(w - 10, Math.max(42, fm.stringWidth(chipText) + 18));
                int badgeH = Math.min(h - 8, 24);
                int bx = (w - badgeW) / 2;
                int by = (h - badgeH) / 2;

                RoundRectangle2D.Float rect = new RoundRectangle2D.Float(bx, by, badgeW, badgeH, 8, 8);
                g2.setColor(chipBg);
                g2.fill(rect);
                g2.setColor(chipBorder);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(rect);

                g2.setColor(chipFg);
                int tx = bx + (badgeW - fm.stringWidth(chipText)) / 2;
                int ty = by + ((badgeH - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(chipText, tx, ty);
            } finally {
                g2.dispose();
            }
        }
    }

    /**
     * Updates the list of known contest problems so problems with zero submissions
     * are still rendered as columns on the scoreboard.
     */
    public void setContestProblemCodes(List<String> codes) {
        SwingUtilities.invokeLater(() -> {
            List<String> sanitized = new ArrayList<>();
            if (codes != null) {
                for (String code : codes) {
                    if (code != null && !code.isBlank() && !sanitized.contains(code)) {
                        sanitized.add(code);
                    }
                }
            }
            if (!sanitized.equals(knownProblemCodes)) {
                knownProblemCodes.clear();
                knownProblemCodes.addAll(sanitized);
                if (!lastScoreboard.isEmpty() || !knownProblemCodes.isEmpty()) {
                    renderScoreboardOnEdt(lastScoreboard, false);
                }
            }
        });
    }

    public void refreshScoreboardAsync() {
        var problemsFuture = controller.fetchProblemsAsync();
        var boardFuture = controller.fetchScoreboardAsync();

        problemsFuture.thenCombine(boardFuture, (problems, board) -> {
            List<String> codes = new ArrayList<>();
            if (problems != null) {
                for (ProblemDTO p : problems) {
                    if (p != null && p.getCode() != null && !p.getCode().isBlank() && !codes.contains(p.getCode())) {
                        codes.add(p.getCode());
                    }
                }
            }
            return new ScoreboardSnapshot(codes, board != null ? board : Collections.emptyList());
        }).thenAccept(snapshot -> SwingUtilities.invokeLater(() -> {
            if (!snapshot.problemCodes().isEmpty()) {
                knownProblemCodes.clear();
                knownProblemCodes.addAll(snapshot.problemCodes());
            }
            renderScoreboardOnEdt(snapshot.rows(), true);
        })).exceptionally(ex -> {
            SwingUtilities.invokeLater(() ->
                    lblLastUpdated.setText("× Không thể tải bảng xếp hạng: " + ex.getMessage()));
            return null;
        });
    }

    public void updateScoreboard(List<ScoreboardRowDTO> scoreboard) {
        List<ScoreboardRowDTO> safeBoard = scoreboard != null ? scoreboard : Collections.emptyList();
        SwingUtilities.invokeLater(() -> renderScoreboardOnEdt(safeBoard, true));
    }

    private void renderScoreboardOnEdt(List<ScoreboardRowDTO> scoreboard, boolean updateTimestamp) {
        this.lastScoreboard = scoreboard != null ? scoreboard : Collections.emptyList();

        // Preserve selected contestant across refreshes
        String selectedUsername = null;
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0 && tableModel.getColumnCount() > 1) {
            int modelRow = table.convertRowIndexToModel(selectedRow);
            Object val = tableModel.getValueAt(modelRow, 1);
            if (val != null) {
                selectedUsername = val.toString();
            }
        }

        // Preserve known contest problem order, then append any extra problem codes found in submissions
        Set<String> orderedCodes = new LinkedHashSet<>(knownProblemCodes);
        Set<String> extraCodes = new HashSet<>();
        for (ScoreboardRowDTO row : this.lastScoreboard) {
            if (row != null && row.getProblemDetails() != null) {
                extraCodes.addAll(row.getProblemDetails().keySet());
            }
        }
        extraCodes.removeAll(orderedCodes);
        orderedCodes.addAll(extraCodes.stream().sorted().toList());

        List<String> problemCodes = new ArrayList<>(orderedCodes);
        List<String> newHeaders = new ArrayList<>();
        newHeaders.add("Hạng");
        newHeaders.add("Tài Khoản");
        newHeaders.add("Họ và Tên Thí Sinh");
        newHeaders.add("Số Bài Giải (AC)");
        newHeaders.add("Tổng Phạt (Phút)");
        newHeaders.addAll(problemCodes);

        boolean structureChanged = !newHeaders.equals(currentHeaders);
        if (structureChanged) {
            Map<String, Integer> savedWidths = captureColumnWidths();
            currentHeaders.clear();
            currentHeaders.addAll(newHeaders);
            tableModel.setDataVector(new Object[0][0], newHeaders.toArray());
            restoreColumnWidths(savedWidths);
        } else {
            tableModel.setRowCount(0);
        }

        for (ScoreboardRowDTO row : this.lastScoreboard) {
            if (row == null) continue;
            List<Object> rowData = new ArrayList<>();
            rowData.add("#" + row.getRank());
            rowData.add(row.getUsername());
            rowData.add(row.getFullName());
            rowData.add(row.getSolvedCount());
            rowData.add(row.getTotalPenaltyMinutes());

            Map<String, ProblemScoreDetail> details = row.getProblemDetails() != null
                    ? row.getProblemDetails()
                    : Collections.emptyMap();
            for (String code : problemCodes) {
                ProblemScoreDetail detail = details.get(code);
                rowData.add(detail != null ? detail.getDisplayCell() : ".");
            }

            tableModel.addRow(rowData.toArray());
        }

        if (selectedUsername != null) {
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                Object val = tableModel.getValueAt(r, 1);
                if (selectedUsername.equals(val)) {
                    table.setRowSelectionInterval(r, r);
                    break;
                }
            }
        }

        if (updateTimestamp) {
            lblLastUpdated.setText(String.format(
                    "Bảng Xếp Hạng Trực Tiếp Chuẩn ACM-ICPC — Cập nhật lúc %s (%d thí sinh)",
                    LocalTime.now().format(TIME_FMT), this.lastScoreboard.size()
            ));
        }
    }

    private Map<String, Integer> captureColumnWidths() {
        Map<String, Integer> widths = new HashMap<>();
        TableColumnModel colModel = table.getColumnModel();
        for (int i = 0; i < colModel.getColumnCount(); i++) {
            TableColumn col = colModel.getColumn(i);
            Object header = col.getHeaderValue();
            if (header != null) {
                widths.put(header.toString(), col.getWidth() > 0 ? col.getWidth() : col.getPreferredWidth());
            }
        }
        return widths;
    }

    private void restoreColumnWidths(Map<String, Integer> savedWidths) {
        TableColumnModel colModel = table.getColumnModel();
        int[] defaultWidths = {60, 120, 190, 115, 115};
        for (int i = 0; i < colModel.getColumnCount(); i++) {
            TableColumn col = colModel.getColumn(i);
            Object header = col.getHeaderValue();
            Integer saved = header != null ? savedWidths.get(header.toString()) : null;
            if (saved != null && saved > 20) {
                col.setPreferredWidth(saved);
            } else if (i < defaultWidths.length) {
                col.setPreferredWidth(defaultWidths[i]);
            } else {
                col.setPreferredWidth(95);
            }
        }
    }
}
