package com.vku.pulseoj.frontend.ui.monitor;

import com.vku.pulseoj.common.dto.WorkerMetricsDTO;
import com.vku.pulseoj.common.enums.WorkerStatus;
import com.vku.pulseoj.frontend.ui.theme.PulseComponents;
import com.vku.pulseoj.frontend.ui.theme.PulseIcons;
import com.vku.pulseoj.frontend.ui.theme.PulseTheme;
import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/**
 * [TV4] Visual Card displaying CPU, RAM, and health status for an individual Worker node.
 * Synchronized with Master modern FlatLightLaf design and 100% Vietnamese UI.
 */
public class WorkerCardPanel extends PulseComponents.RoundedPanel {

    private final String workerId;
    private final JLabel lblTitle = new JLabel();
    private final JLabel lblHostPort = new JLabel();
    private final PulseComponents.PillLabel lblStatus = new PulseComponents.PillLabel();
    private final JLabel lblCpuValue = new JLabel("0%");
    private final JLabel lblRamValue = new JLabel("0 / 0 MB (0%)");
    private final JProgressBar pbCpu = new JProgressBar(0, 100);
    private final JProgressBar pbRam = new JProgressBar(0, 100);
    private final JLabel lblJobs = new JLabel("Đang chấm: 0  •  Đã hoàn tất: 0 bài");

    public WorkerCardPanel(String workerId) {
        super(new MigLayout("insets 14 14 12 14, gap 4, fillx", "[grow]", "[]"));
        this.workerId = workerId;
        withArc(14);
        withElevation(true);
        withCardBackground(PulseTheme.BG_SURFACE);
        withCardBorderColor(PulseTheme.BORDER_LIGHT);
        withTopAccentColor(PulseTheme.BORDER_STRONG);
        setPreferredSize(new Dimension(296, 206));

        // Header row: Worker ID + Status Pill
        JPanel headerRow = new JPanel(new MigLayout("insets 0, gap 8, fillx", "[grow,min:0][]", "[]"));
        headerRow.setOpaque(false);

        lblTitle.setText(workerId);
        lblTitle.setIcon(PulseIcons.server(15, PulseTheme.PRIMARY));
        lblTitle.setIconTextGap(7);
        lblTitle.setFont(new Font(PulseTheme.UI_FONT_FAMILY, Font.BOLD, 14));
        lblTitle.setForeground(PulseTheme.TEXT_PRIMARY);

        lblStatus.setText("OFFLINE");
        lblStatus.setPillStyle(PulseTheme.NEUTRAL_SOFT_BG, PulseTheme.NEUTRAL_SOFT_FG, PulseTheme.NEUTRAL_SOFT_BORDER, PulseTheme.TEXT_MUTED);
        lblStatus.setCompactPadding();
        lblStatus.setFont(new Font(PulseTheme.UI_FONT_FAMILY, Font.BOLD, 10));

        headerRow.add(lblTitle, "wmin 0, growx");
        headerRow.add(lblStatus, "align right");
        add(headerRow, "growx, wrap");

        lblHostPort.setFont(PulseTheme.FONT_SMALL);
        lblHostPort.setForeground(PulseTheme.TEXT_MUTED);
        lblHostPort.setText("Đang chờ gói tin telemetry...");
        add(lblHostPort, "growx, wrap, gapbottom 6");

        // CPU row
        JPanel cpuHeader = new JPanel(new MigLayout("insets 0, gap 8, fillx", "[grow][]", "[]"));
        cpuHeader.setOpaque(false);
        JLabel lblCpuTag = new JLabel("Tải CPU (CPU Usage)");
        lblCpuTag.setFont(PulseTheme.FONT_SMALL);
        lblCpuTag.setForeground(PulseTheme.TEXT_SECONDARY);
        lblCpuTag.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        lblCpuValue.setFont(new Font(PulseTheme.UI_FONT_FAMILY, Font.BOLD, 11));
        lblCpuValue.setForeground(PulseTheme.TEXT_PRIMARY);
        cpuHeader.add(lblCpuTag, "align left");
        cpuHeader.add(lblCpuValue, "align right");
        add(cpuHeader, "growx, wrap");

        pbCpu.setStringPainted(false);
        PulseTheme.styleProgressBar(pbCpu, PulseTheme.SUCCESS);
        add(pbCpu, "growx, h 10!, wrap, gapbottom 4");

        // RAM row
        JPanel ramHeader = new JPanel(new MigLayout("insets 0, gap 8, fillx", "[grow][]", "[]"));
        ramHeader.setOpaque(false);
        JLabel lblRamTag = new JLabel("Bộ Nhớ RAM");
        lblRamTag.setFont(PulseTheme.FONT_SMALL);
        lblRamTag.setForeground(PulseTheme.TEXT_SECONDARY);
        lblRamTag.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        lblRamValue.setFont(new Font(PulseTheme.UI_FONT_FAMILY, Font.BOLD, 11));
        lblRamValue.setForeground(PulseTheme.TEXT_PRIMARY);
        ramHeader.add(lblRamTag, "align left");
        ramHeader.add(lblRamValue, "align right");
        add(ramHeader, "growx, wrap");

        pbRam.setStringPainted(false);
        PulseTheme.styleProgressBar(pbRam, PulseTheme.PRIMARY);
        add(pbRam, "growx, h 10!, wrap, gapbottom 8");

        // Jobs footer bar
        PulseComponents.RoundedPanel footer = new PulseComponents.RoundedPanel(
                new MigLayout("insets 7 10 7 10, fillx", "[grow]", "[]")
        );
        footer.withArc(8);
        footer.withCardBackground(PulseTheme.BG_SUBTLE);
        footer.withCardBorderColor(PulseTheme.BORDER_SUBTLE);
        lblJobs.setFont(new Font(PulseTheme.UI_FONT_FAMILY, Font.BOLD, 11));
        lblJobs.setForeground(PulseTheme.TEXT_SECONDARY);
        footer.add(lblJobs, "growx");
        add(footer, "growx, pushy, aligny bottom");
    }

    public void updateMetrics(WorkerMetricsDTO metrics) {
        lblHostPort.setText("IP: " + metrics.getWorkerHost() + "  •  Cổng RMI: " + metrics.getWorkerRmiPort());

        WorkerStatus status = metrics.getStatus();
        if (status == WorkerStatus.IDLE) {
            lblStatus.setText("IDLE");
            lblStatus.setPillStyle(PulseTheme.SUCCESS_SOFT_BG, PulseTheme.SUCCESS_SOFT_FG, PulseTheme.SUCCESS_SOFT_BORDER, PulseTheme.SUCCESS);
            lblStatus.setCompactPadding();
            setCardBorderColor(PulseTheme.SUCCESS_SOFT_BORDER);
            setTopAccentColor(PulseTheme.SUCCESS);
        } else if (status == WorkerStatus.BUSY) {
            lblStatus.setText("BUSY");
            lblStatus.setPillStyle(PulseTheme.PRIMARY_SOFT_BG, PulseTheme.PRIMARY_SOFT_FG, PulseTheme.PRIMARY_SOFT_BORDER, PulseTheme.PRIMARY);
            lblStatus.setCompactPadding();
            setCardBorderColor(PulseTheme.PRIMARY_SOFT_BORDER);
            setTopAccentColor(PulseTheme.PRIMARY);
        } else {
            lblStatus.setText("OFFLINE");
            lblStatus.setPillStyle(PulseTheme.DANGER_SOFT_BG, PulseTheme.DANGER_SOFT_FG, PulseTheme.DANGER_SOFT_BORDER, PulseTheme.DANGER);
            lblStatus.setCompactPadding();
            setCardBorderColor(PulseTheme.DANGER_SOFT_BORDER);
            setTopAccentColor(PulseTheme.DANGER);
        }

        int cpu = Math.max(0, Math.min(100, (int) Math.round(metrics.getCpuLoadPercent())));
        pbCpu.setValue(cpu);
        pbCpu.setForeground(resolveUsageColor(cpu));
        lblCpuValue.setText(cpu + "%");
        lblCpuValue.setForeground(resolveUsageColor(cpu));

        int ramPercent = Math.max(0, Math.min(100, (int) Math.round(metrics.getRamUsagePercent())));
        pbRam.setValue(ramPercent);
        pbRam.setForeground(resolveUsageColor(ramPercent));
        lblRamValue.setText(metrics.getUsedRamMb() + " / " + metrics.getTotalRamMb() + " MB (" + ramPercent + "%)");
        lblRamValue.setForeground(PulseTheme.TEXT_PRIMARY);

        lblJobs.setText(String.format("Đang chấm: %d  •  Đã hoàn tất: %d bài",
                metrics.getActiveJobs(), metrics.getCompletedJobs()));
    }

    public void setOffline() {
        lblStatus.setText("TIMEOUT >6s");
        lblStatus.setPillStyle(PulseTheme.DANGER_SOFT_BG, PulseTheme.DANGER_SOFT_FG, PulseTheme.DANGER_SOFT_BORDER, PulseTheme.DANGER);
        lblStatus.setCompactPadding();
        setCardBorderColor(PulseTheme.DANGER_SOFT_BORDER);
        setTopAccentColor(PulseTheme.DANGER);
        pbCpu.setValue(0);
        pbCpu.setForeground(PulseTheme.TEXT_FAINT);
        lblCpuValue.setText("Mất tín hiệu");
        lblCpuValue.setForeground(PulseTheme.DANGER);
        pbRam.setValue(0);
        pbRam.setForeground(PulseTheme.TEXT_FAINT);
        lblRamValue.setText("Mất tín hiệu");
        lblRamValue.setForeground(PulseTheme.DANGER);
    }

    private static Color resolveUsageColor(int percent) {
        if (percent >= 85) {
            return PulseTheme.DANGER;
        }
        if (percent >= 60) {
            return PulseTheme.WARNING;
        }
        return PulseTheme.SUCCESS;
    }

    public String getWorkerId() {
        return workerId;
    }
}
