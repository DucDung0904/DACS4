package com.vku.pulseoj.frontend.ui.monitor;

import com.vku.pulseoj.common.dto.NetworkPacketLogDTO;
import com.vku.pulseoj.frontend.ui.theme.PulseComponents;
import com.vku.pulseoj.frontend.ui.theme.PulseIcons;
import com.vku.pulseoj.frontend.ui.theme.PulseTheme;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.LinkedList;

/**
 * [TV4] Real-time Network Packet Inspector.
 * Captures and displays UDP Broadcast Discovery, UDP Telemetry Heartbeats, and RMI interactions.
 * Includes Protocol Filter, Pastel Protocol Badges, and Double-click Payload Inspection Modal.
 */
public class NetworkInspectorPanel extends JPanel {

    private static final int MAX_PACKET_HISTORY = 300;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> cbProtocolFilter = new JComboBox<>(new String[]{
            "Tất cả giao thức", "UDP-DISCOVERY", "UDP-HEARTBEAT", "RMI"
    });
    private final JCheckBox chkAutoScroll = new JCheckBox("Tự cuộn dòng mới", true);
    private final JCheckBox chkPause = new JCheckBox("Tạm dừng bắt gói", false);
    private final PulseComponents.PillLabel lblPacketCount = new PulseComponents.PillLabel("Gói tin hiển thị: 0 / 0");

    private final LinkedList<NetworkPacketLogDTO> packetBuffer = new LinkedList<>();
    private volatile boolean capturePaused = false;

    public NetworkInspectorPanel() {
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);

        // Table
        String[] cols = {"Thời Gian", "Giao Thức", "Nguồn (Src)", "Đích (Dst)", "Kích Thước (B)", "Tóm Tắt Bản Tin", "Nội Dung Payload"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        PulseTheme.styleTable(table, 32);
        table.getColumnModel().getColumn(0).setPreferredWidth(85);
        table.getColumnModel().getColumn(0).setCellRenderer(
                PulseComponents.createAlignedCellRenderer(SwingConstants.CENTER, false, PulseTheme.TEXT_MUTED));
        table.getColumnModel().getColumn(1).setPreferredWidth(135);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        table.getColumnModel().getColumn(4).setPreferredWidth(105);
        table.getColumnModel().getColumn(4).setCellRenderer(
                PulseComponents.createAlignedCellRenderer(SwingConstants.RIGHT, false, PulseTheme.TEXT_SECONDARY));
        table.getColumnModel().getColumn(5).setPreferredWidth(190);
        table.getColumnModel().getColumn(6).setPreferredWidth(280);

        // Rounded Pill Badge Cell Renderer for Protocol column (index 1)
        table.getColumnModel().getColumn(1).setCellRenderer(new PulseComponents.BadgeCellRenderer(value -> {
            if (value == null) return null;
            String proto = value.toString();
            if (proto.contains("DISCOVERY")) {
                return new PulseComponents.BadgeCellRenderer.BadgeSpec(
                        proto, PulseTheme.PURPLE_SOFT_BG, PulseTheme.PURPLE_SOFT_FG, PulseTheme.PURPLE_SOFT_BORDER);
            } else if (proto.contains("HEARTBEAT")) {
                return new PulseComponents.BadgeCellRenderer.BadgeSpec(
                        proto, PulseTheme.SUCCESS_SOFT_BG, PulseTheme.SUCCESS_SOFT_FG, PulseTheme.SUCCESS_SOFT_BORDER);
            }
            return new PulseComponents.BadgeCellRenderer.BadgeSpec(
                    proto, PulseTheme.PRIMARY_SOFT_BG, PulseTheme.PRIMARY_SOFT_FG, PulseTheme.PRIMARY_SOFT_BORDER);
        }, SwingConstants.CENTER));

        // Double-click row to inspect packet details
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int r = table.getSelectedRow();
                    if (r >= 0) {
                        showPacketDetailsDialog(r);
                    }
                }
            }
        });

        // Toolbar
        JPanel toolbar = new JPanel(new MigLayout("insets 8 14 8 14, gap 12, fillx", "[][][][][][grow][]", "[]"));
        toolbar.setBackground(PulseTheme.BG_SUBTLE);
        toolbar.setBorder(PulseTheme.subtleMatteBottom());

        lblPacketCount.setPillStyle(PulseTheme.BG_SURFACE, PulseTheme.TEXT_SECONDARY, PulseTheme.BORDER_LIGHT);
        lblPacketCount.setCompactPadding();
        toolbar.add(lblPacketCount);

        JLabel lblFilter = new JLabel("Lọc giao thức:");
        PulseTheme.styleFieldLabel(lblFilter);
        toolbar.add(lblFilter);
        PulseTheme.styleComboBox(cbProtocolFilter);
        cbProtocolFilter.addActionListener(e -> rebuildFilteredTable());
        toolbar.add(cbProtocolFilter);

        chkAutoScroll.setOpaque(false);
        chkPause.setOpaque(false);
        toolbar.add(chkAutoScroll);
        chkPause.addItemListener(e -> capturePaused = chkPause.isSelected());
        toolbar.add(chkPause);

        JButton btnClear = new JButton("Xóa Nhật Ký");
        PulseTheme.styleCompactSecondaryButton(btnClear);
        PulseTheme.setIcon(btnClear, PulseIcons.close(11, PulseTheme.TEXT_SECONDARY));
        btnClear.addActionListener(e -> {
            tableModel.setRowCount(0);
            packetBuffer.clear();
            lblPacketCount.setText("Gói tin hiển thị: 0 / 0");
        });
        toolbar.add(btnClear, "skip 1, align right");

        JScrollPane scrollPane = new JScrollPane(table);
        PulseTheme.styleBorderlessScrollPane(scrollPane);

        JPanel inner = new JPanel(new BorderLayout(0, 0));
        inner.setOpaque(false);
        inner.add(toolbar, BorderLayout.NORTH);
        inner.add(scrollPane, BorderLayout.CENTER);

        PulseComponents.SectionCard card = new PulseComponents.SectionCard(
                "Nhật Ký Gói Tin Mạng & UDP Telemetry Inspector (Nhấp đúp dòng để xem chi tiết Payload)",
                PulseIcons.terminal(15, PulseTheme.PRIMARY),
                inner
        );
        add(card, BorderLayout.CENTER);
    }

    private boolean matchesFilter(NetworkPacketLogDTO pkt) {
        int idx = cbProtocolFilter.getSelectedIndex();
        if (idx <= 0) return true;
        String filter = (String) cbProtocolFilter.getSelectedItem();
        return filter != null && pkt.getProtocol() != null && pkt.getProtocol().toUpperCase().contains(filter.toUpperCase());
    }

    private void rebuildFilteredTable() {
        tableModel.setRowCount(0);
        for (NetworkPacketLogDTO pkt : packetBuffer) {
            if (matchesFilter(pkt)) {
                appendRow(pkt);
            }
        }
        lblPacketCount.setText("Gói tin hiển thị: " + tableModel.getRowCount() + " / " + packetBuffer.size());
    }

    private void appendRow(NetworkPacketLogDTO pkt) {
        tableModel.addRow(new Object[]{
                pkt.getFormattedTime(),
                pkt.getProtocol(),
                pkt.getSource(),
                pkt.getDestination(),
                pkt.getPacketSizeBytes(),
                pkt.getSummary(),
                pkt.getPayloadSnippet()
        });
    }

    private void showPacketDetailsDialog(int row) {
        String time = String.valueOf(tableModel.getValueAt(row, 0));
        String proto = String.valueOf(tableModel.getValueAt(row, 1));
        String src = String.valueOf(tableModel.getValueAt(row, 2));
        String dst = String.valueOf(tableModel.getValueAt(row, 3));
        String bytes = String.valueOf(tableModel.getValueAt(row, 4));
        String summary = String.valueOf(tableModel.getValueAt(row, 5));
        String payload = String.valueOf(tableModel.getValueAt(row, 6));

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Chi Tiết Gói Tin Mạng [" + proto + "] lúc " + time,
                JDialog.ModalityType.MODELESS);
        dialog.setSize(600, 390);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(0, 0));
        dialog.getContentPane().setBackground(PulseTheme.BG_CANVAS);

        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setBackground(PulseTheme.BG_CANVAS);
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        JPanel metaGrid = new JPanel(new MigLayout("insets 10 14 10 14, gap 10", "[right][grow,fill][right][grow,fill]", "[]"));
        metaGrid.setOpaque(false);
        metaGrid.add(styledMetaKey("Thời điểm:"));
        metaGrid.add(styledMetaVal(time));
        metaGrid.add(styledMetaKey("Giao thức:"));
        PulseComponents.PillLabel protoPill = new PulseComponents.PillLabel(proto);
        protoPill.setPillStyle(PulseTheme.PRIMARY_SOFT_BG, PulseTheme.PRIMARY_SOFT_FG, PulseTheme.PRIMARY_SOFT_BORDER);
        protoPill.setCompactPadding();
        metaGrid.add(protoPill, "growx 0, align left, wrap");
        metaGrid.add(styledMetaKey("Địa chỉ Nguồn:"));
        metaGrid.add(styledMetaVal(src));
        metaGrid.add(styledMetaKey("Địa chỉ Đích:"));
        metaGrid.add(styledMetaVal(dst), "wrap");
        metaGrid.add(styledMetaKey("Kích thước:"));
        metaGrid.add(styledMetaVal(bytes + " bytes"));
        metaGrid.add(styledMetaKey("Tóm tắt:"));
        metaGrid.add(styledMetaVal(summary), "wrap");

        PulseComponents.SectionCard metaCard = new PulseComponents.SectionCard(
                "Siêu Dữ Liệu Gói Tin (Packet Header)",
                PulseIcons.activity(14, PulseTheme.PRIMARY),
                metaGrid
        );

        JTextArea txtPayload = new JTextArea(payload);
        txtPayload.setEditable(false);
        txtPayload.setLineWrap(true);
        txtPayload.setWrapStyleWord(true);
        txtPayload.setFont(PulseTheme.FONT_MONO);
        txtPayload.setBackground(PulseTheme.BG_SUBTLE);
        txtPayload.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane scroll = new JScrollPane(txtPayload);
        PulseTheme.styleBorderlessScrollPane(scroll);
        scroll.getViewport().setBackground(PulseTheme.BG_SUBTLE);
        PulseComponents.SectionCard payloadCard = new PulseComponents.SectionCard(
                "Nội Dung Payload Chi Tiết",
                PulseIcons.terminal(14, PulseTheme.INDIGO),
                scroll
        );

        body.add(metaCard, BorderLayout.NORTH);
        body.add(payloadCard, BorderLayout.CENTER);
        dialog.add(body, BorderLayout.CENTER);

        JButton btnClose = new JButton("Đóng");
        PulseTheme.styleSecondaryButton(btnClose);
        btnClose.addActionListener(e -> dialog.dispose());
        JPanel south = new JPanel(new MigLayout("insets 10 16 12 16, fillx", "push[]", "[]"));
        south.setBackground(PulseTheme.BG_SUBTLE);
        south.setBorder(PulseTheme.subtleMatteTop());
        south.add(btnClose);
        dialog.add(south, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private static JLabel styledMetaKey(String text) {
        JLabel l = new JLabel(text);
        l.setFont(PulseTheme.FONT_LABEL);
        l.setForeground(PulseTheme.TEXT_MUTED);
        return l;
    }

    private static JLabel styledMetaVal(String text) {
        JLabel l = new JLabel(text);
        l.setFont(PulseTheme.FONT_BODY_BOLD);
        l.setForeground(PulseTheme.TEXT_PRIMARY);
        return l;
    }

    public void logPacket(NetworkPacketLogDTO pkt) {
        if (pkt == null || capturePaused) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            if (capturePaused) {
                return;
            }
            if (packetBuffer.size() >= MAX_PACKET_HISTORY) {
                packetBuffer.removeFirst();
            }
            packetBuffer.addLast(pkt);

            if (matchesFilter(pkt)) {
                if (tableModel.getRowCount() >= MAX_PACKET_HISTORY) {
                    tableModel.removeRow(0);
                }
                appendRow(pkt);

                if (chkAutoScroll.isSelected() && table.getRowCount() > 0) {
                    table.scrollRectToVisible(table.getCellRect(table.getRowCount() - 1, 0, true));
                }
            }

            lblPacketCount.setText("Gói tin hiển thị: " + tableModel.getRowCount() + " / " + packetBuffer.size());
        });
    }
}
