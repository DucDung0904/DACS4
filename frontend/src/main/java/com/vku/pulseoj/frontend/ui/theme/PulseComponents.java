package com.vku.pulseoj.frontend.ui.theme;

import net.miginfocom.swing.MigLayout;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Function;

/**
 * Reusable modern Swing components built with crisp Java2D rendering:
 * - RoundedPanel (elevated modern card surface)
 * - SectionCard (clean modern alternative to legacy TitledBorder boxes)
 * - PillLabel (anti-aliased capsule status/metadata chip)
 * - HeaderBanner (unified brand header with PulseOJ emblem & role badge)
 * - BadgeCellRenderer (crisp rounded pill badges inside JTable cells)
 */
public final class PulseComponents {

    private PulseComponents() {
    }

    /**
     * Modern anti-aliased rounded card panel with optional top accent bar and soft elevation.
     */
    public static class RoundedPanel extends JPanel {
        private int arc = 12;
        private Color cardBackground = PulseTheme.BG_SURFACE;
        private Color cardBorderColor = PulseTheme.BORDER_LIGHT;
        private Color topAccentColor = null;
        private boolean elevated = false;

        public RoundedPanel() {
            this(new BorderLayout());
        }

        public RoundedPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        public RoundedPanel withArc(int arc) {
            this.arc = arc;
            repaint();
            return this;
        }

        public RoundedPanel withCardBackground(Color bg) {
            this.cardBackground = bg;
            repaint();
            return this;
        }

        public RoundedPanel withCardBorderColor(Color borderColor) {
            this.cardBorderColor = borderColor;
            repaint();
            return this;
        }

        public RoundedPanel withTopAccentColor(Color accentColor) {
            this.topAccentColor = accentColor;
            repaint();
            return this;
        }

        public RoundedPanel withElevation(boolean elevated) {
            this.elevated = elevated;
            repaint();
            return this;
        }

        public void setCardBorderColor(Color borderColor) {
            this.cardBorderColor = borderColor;
            repaint();
        }

        public void setTopAccentColor(Color accentColor) {
            this.topAccentColor = accentColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int shadowOffset = elevated ? 2 : 0;

                if (elevated) {
                    g2.setColor(new Color(15, 23, 42, 12));
                    g2.fill(new RoundRectangle2D.Float(1f, 2f, w - 2f, h - 2.5f, arc, arc));
                }

                float cardH = h - shadowOffset - 1f;
                RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, cardH, arc, arc);

                g2.setColor(cardBackground);
                g2.fill(shape);

                if (topAccentColor != null) {
                    g2.setClip(shape);
                    g2.setColor(topAccentColor);
                    g2.fillRect(0, 0, w, 4);
                    g2.setClip(null);
                }

                if (cardBorderColor != null) {
                    g2.setColor(cardBorderColor);
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(shape);
                }
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /**
     * Clean modern replacement for TitledBorder containers:
     * a rounded white card with a crisp header strip (icon + title + optional right component) and body.
     */
    public static class SectionCard extends RoundedPanel {
        private final JPanel headerPanel;
        private final JLabel titleLabel;

        public SectionCard(String title, Icon icon, JComponent body) {
            this(title, icon, null, body);
        }

        public SectionCard(String title, Icon icon, JComponent headerRight, JComponent body) {
            super(new BorderLayout(0, 0));
            withArc(12);
            withCardBackground(PulseTheme.BG_SURFACE);
            withCardBorderColor(PulseTheme.BORDER_LIGHT);

            this.headerPanel = new JPanel(new MigLayout("insets 9 14 9 14, fillx, gap 8", "[grow,fill][]", "[]"));
            this.headerPanel.setOpaque(false);
            this.headerPanel.setBorder(PulseTheme.subtleMatteBottom());

            this.titleLabel = new JLabel(title);
            this.titleLabel.setFont(PulseTheme.FONT_SECTION_TITLE);
            this.titleLabel.setForeground(PulseTheme.TEXT_PRIMARY);
            if (icon != null) {
                this.titleLabel.setIcon(icon);
                this.titleLabel.setIconTextGap(8);
            }
            this.headerPanel.add(this.titleLabel, "align left");
            if (headerRight != null) {
                this.headerPanel.add(headerRight, "align right");
            }

            add(this.headerPanel, BorderLayout.NORTH);
            if (body != null) {
                add(body, BorderLayout.CENTER);
            }
        }

        public JLabel getTitleLabel() {
            return titleLabel;
        }

        public JPanel getHeaderPanel() {
            return headerPanel;
        }
    }

    /**
     * Anti-aliased capsule pill chip, drop-in subclass of JLabel.
     */
    public static class PillLabel extends JLabel {
        private Color pillBg = PulseTheme.NEUTRAL_SOFT_BG;
        private Color pillBorder = PulseTheme.NEUTRAL_SOFT_BORDER;
        private Color dotColor = null;
        private int arc = 999;

        public PillLabel() {
            this("");
        }

        public PillLabel(String text) {
            super(text);
            setOpaque(false);
            setFont(PulseTheme.FONT_BADGE);
            setForeground(PulseTheme.NEUTRAL_SOFT_FG);
            setBorder(BorderFactory.createEmptyBorder(5, 11, 5, 11));
        }

        public void setPillStyle(Color bg, Color fg, Color border) {
            this.pillBg = bg;
            this.pillBorder = border;
            setForeground(fg);
            repaint();
        }

        public void setPillStyle(Color bg, Color fg, Color border, Color dotColor) {
            this.dotColor = dotColor;
            setPillStyle(bg, fg, border);
            updateInsetsForDot();
        }

        public void setDotColor(Color dotColor) {
            this.dotColor = dotColor;
            updateInsetsForDot();
            repaint();
        }

        public void setArc(int arc) {
            this.arc = arc;
            repaint();
        }

        public void setCompactPadding() {
            int left = (dotColor != null) ? 20 : 9;
            setBorder(BorderFactory.createEmptyBorder(4, left, 4, 9));
        }

        public void setStandardPadding() {
            int left = (dotColor != null) ? 23 : 11;
            setBorder(BorderFactory.createEmptyBorder(5, left, 5, 11));
        }

        private void updateInsetsForDot() {
            Insets cur = getInsets();
            int top = Math.max(4, cur.top);
            int bottom = Math.max(4, cur.bottom);
            int right = Math.max(9, cur.right);
            int left = (dotColor != null) ? (right + 12) : right;
            setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                float effArc = Math.min(arc, h);

                if (pillBg != null) {
                    g2.setColor(pillBg);
                    g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, effArc, effArc));
                }
                if (pillBorder != null) {
                    g2.setColor(pillBorder);
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, effArc, effArc));
                }
                if (dotColor != null) {
                    float d = 7f;
                    float dx = 10f;
                    float dy = (h - d) / 2f;
                    g2.setColor(new Color(dotColor.getRed(), dotColor.getGreen(), dotColor.getBlue(), 55));
                    g2.fill(new Ellipse2D.Float(dx - 2f, dy - 2f, d + 4f, d + 4f));
                    g2.setColor(dotColor);
                    g2.fill(new Ellipse2D.Float(dx, dy, d, d));
                }
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /**
     * Unified modern top header banner with PulseOJ emblem, title, role badge, subtitle, and right-aligned slot.
     */
    public static JPanel createHeaderBanner(
            String appTitle,
            String roleBadgeText,
            Color roleBg,
            Color roleFg,
            Color roleBorder,
            String subtitle,
            Color logoStart,
            Color logoEnd,
            JComponent rightContent
    ) {
        JPanel banner = new JPanel(new MigLayout("insets 12 20 12 20, fillx, gap 14", "[grow][]", "[]"));
        banner.setBackground(PulseTheme.BG_SURFACE);
        banner.setBorder(PulseTheme.subtleMatteBottom());

        JPanel left = new JPanel(new MigLayout("insets 0, gap 12 2", "[][grow]", "[][]"));
        left.setOpaque(false);

        JLabel logoLabel = new JLabel(PulseIcons.pulseLogo(36, logoStart, logoEnd));
        left.add(logoLabel, "span 1 2, aligny center");

        JPanel titleRow = new JPanel(new MigLayout("insets 0, gap 8", "[][]", "[]"));
        titleRow.setOpaque(false);
        JLabel lblTitle = new JLabel(appTitle);
        lblTitle.setFont(PulseTheme.FONT_APP_TITLE);
        lblTitle.setForeground(PulseTheme.TEXT_PRIMARY);
        titleRow.add(lblTitle);

        if (roleBadgeText != null && !roleBadgeText.isBlank()) {
            PillLabel rolePill = new PillLabel(roleBadgeText);
            rolePill.setPillStyle(roleBg, roleFg, roleBorder);
            rolePill.setFont(new Font(PulseTheme.UI_FONT_FAMILY, Font.BOLD, 10));
            rolePill.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            titleRow.add(rolePill, "aligny center");
        }

        JLabel lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(PulseTheme.FONT_SUBTITLE);
        lblSubtitle.setForeground(PulseTheme.TEXT_MUTED);

        left.add(titleRow, "wrap");
        left.add(lblSubtitle);

        banner.add(left, "align left");
        if (rightContent != null) {
            banner.add(rightContent, "align right, aligny center");
        }
        return banner;
    }

    /**
     * Modern JTable cell renderer that paints an anti-aliased rounded pill badge inside the cell
     * instead of filling the entire rectangular cell edge-to-edge.
     */
    public static class BadgeCellRenderer extends DefaultTableCellRenderer {
        private final Function<Object, BadgeSpec> resolver;
        private final int alignment;
        private BadgeSpec currentSpec;
        private boolean rowSelected;

        public record BadgeSpec(String text, Color bg, Color fg, Color border, Color dotColor) {
            public BadgeSpec(String text, Color bg, Color fg, Color border) {
                this(text, bg, fg, border, null);
            }
        }

        public BadgeCellRenderer(Function<Object, BadgeSpec> resolver) {
            this(resolver, SwingConstants.CENTER);
        }

        public BadgeCellRenderer(Function<Object, BadgeSpec> resolver, int alignment) {
            this.resolver = resolver;
            this.alignment = alignment;
            setOpaque(true);
            setHorizontalAlignment(alignment);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            this.rowSelected = isSelected;
            this.currentSpec = resolver.apply(value);
            setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            if (currentSpec != null) {
                setText(currentSpec.text());
                setFont(PulseTheme.FONT_BADGE);
            } else {
                setText(value != null ? value.toString() : "");
                setFont(PulseTheme.FONT_BODY);
            }
            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(table.getBackground());
                setForeground(table.getForeground());
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                int w = getWidth();
                int h = getHeight();
                g2.setColor(getBackground());
                g2.fillRect(0, 0, w, h);

                if (currentSpec == null || currentSpec.text() == null || currentSpec.text().isEmpty()) {
                    return;
                }

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(PulseTheme.FONT_BADGE);

                FontMetrics fm = g2.getFontMetrics();
                String text = currentSpec.text();
                int dotExtra = (currentSpec.dotColor() != null) ? 11 : 0;
                int padX = 9;
                int textW = fm.stringWidth(text);
                int maxBadgeW = Math.max(24, w - 10);
                int badgeW = Math.min(maxBadgeW, textW + padX * 2 + dotExtra);
                int badgeH = Math.min(h - 6, 22);

                int bx;
                if (alignment == SwingConstants.LEFT) {
                    bx = 8;
                } else if (alignment == SwingConstants.RIGHT) {
                    bx = w - badgeW - 8;
                } else {
                    bx = (w - badgeW) / 2;
                }
                int by = (h - badgeH) / 2;

                RoundRectangle2D.Float pill = new RoundRectangle2D.Float(bx, by, badgeW, badgeH, badgeH, badgeH);
                if (currentSpec.bg() != null) {
                    g2.setColor(currentSpec.bg());
                    g2.fill(pill);
                }
                if (currentSpec.border() != null) {
                    g2.setColor(currentSpec.border());
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(pill);
                }

                int contentStartX = bx + padX;
                if (currentSpec.dotColor() != null) {
                    float d = 6f;
                    g2.setColor(currentSpec.dotColor());
                    g2.fill(new Ellipse2D.Float(contentStartX, by + (badgeH - d) / 2f, d, d));
                    contentStartX += 10;
                }

                // Clip text if cell is narrow
                String drawText = text;
                int availTextW = badgeW - (contentStartX - bx) - padX + 2;
                if (fm.stringWidth(drawText) > availTextW && availTextW > 16) {
                    while (drawText.length() > 1 && fm.stringWidth(drawText + "…") > availTextW) {
                        drawText = drawText.substring(0, drawText.length() - 1);
                    }
                    drawText = drawText + "…";
                }

                g2.setColor(currentSpec.fg() != null ? currentSpec.fg() : PulseTheme.TEXT_PRIMARY);
                int ty = by + ((badgeH - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(drawText, contentStartX, ty);
            } finally {
                g2.dispose();
            }
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 16, Math.max(d.height, 26));
        }
    }

    /**
     * Reusable verdict pill cell renderer for tables displaying AC/WA/TLE/RE/CE/RUNNING/PENDING.
     */
    public static BadgeCellRenderer createVerdictBadgeRenderer() {
        return new BadgeCellRenderer(value -> {
            if (value == null) {
                return null;
            }
            String s = value.toString().trim();
            if (s.isEmpty()) {
                return null;
            }
            Color[] c = PulseTheme.resolveVerdictColors(s);
            return new BadgeCellRenderer.BadgeSpec(s, c[0], c[1], c[2], c[1]);
        }, SwingConstants.CENTER);
    }

    /**
     * Reusable pill cell renderer for sample vs hidden test case badges.
     */
    public static BadgeCellRenderer createTestTypeBadgeRenderer() {
        return new BadgeCellRenderer(value -> {
            if (value == null) {
                return null;
            }
            String s = value.toString().trim();
            if (s.isEmpty() || "-".equals(s)) {
                return new BadgeCellRenderer.BadgeSpec(s, null, PulseTheme.TEXT_MUTED, null);
            }
            if (s.contains("MẪU")) {
                return new BadgeCellRenderer.BadgeSpec(s, PulseTheme.CYAN_SOFT_BG, PulseTheme.CYAN_SOFT_FG, PulseTheme.CYAN_SOFT_BORDER);
            }
            return new BadgeCellRenderer.BadgeSpec(s, PulseTheme.WARNING_SOFT_BG, PulseTheme.WARNING_SOFT_FG, PulseTheme.WARNING_SOFT_BORDER);
        }, SwingConstants.CENTER);
    }

    /**
     * Clean centered/aligned renderer for numeric or ID table columns.
     */
    public static DefaultTableCellRenderer createAlignedCellRenderer(int alignment, boolean bold, Color foreground) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
            ) {
                super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setHorizontalAlignment(alignment);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setFont(bold ? PulseTheme.FONT_LABEL : PulseTheme.FONT_BODY);
                if (!isSelected) {
                    setForeground(foreground != null ? foreground : table.getForeground());
                    setBackground(table.getBackground());
                }
                return this;
            }
        };
    }
}
