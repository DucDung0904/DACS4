package com.vku.pulseoj.frontend.ui.theme;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Crisp, HiDPI-safe Java2D vector icon library for PulseOJ.
 * Eliminates inconsistent platform emoji glyphs and legacy ASCII symbols.
 */
public final class PulseIcons {

    private PulseIcons() {
    }

    @FunctionalInterface
    private interface Painter {
        void paint(Graphics2D g2, int size, Color color);
    }

    private static final class VectorIcon implements Icon {
        private final int size;
        private final Color color;
        private final Painter painter;

        VectorIcon(int size, Color color, Painter painter) {
            this.size = size;
            this.color = color;
            this.painter = painter;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.translate(x, y);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                Color effective = color != null ? color : (c != null ? c.getForeground() : PulseTheme.TEXT_PRIMARY);
                if (c != null && !c.isEnabled()) {
                    effective = new Color(effective.getRed(), effective.getGreen(), effective.getBlue(), 110);
                }
                painter.paint(g2, size, effective);
            } finally {
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    /**
     * PulseOJ brand emblem: rounded gradient tile with crisp white heartbeat pulse line.
     */
    public static Icon pulseLogo(int size) {
        return pulseLogo(size, PulseTheme.INDIGO, PulseTheme.PRIMARY);
    }

    public static Icon pulseLogo(int size, Color startColor, Color endColor) {
        return new VectorIcon(size, Color.WHITE, (g2, s, c) -> {
            float arc = s * 0.28f;
            GradientPaint gp = new GradientPaint(0, 0, startColor, s, s, endColor);
            g2.setPaint(gp);
            g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, s - 1f, s - 1f, arc, arc));

            // Subtle inner top highlight
            g2.setColor(new Color(255, 255, 255, 45));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(1f, 1f, s - 2f, s - 2f, arc, arc));

            // Heartbeat waveform
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(Math.max(1.8f, s * 0.082f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            GeneralPath path = new GeneralPath();
            float cy = s * 0.54f;
            path.moveTo(s * 0.16f, cy);
            path.lineTo(s * 0.32f, cy);
            path.lineTo(s * 0.41f, s * 0.27f);
            path.lineTo(s * 0.52f, s * 0.74f);
            path.lineTo(s * 0.62f, s * 0.42f);
            path.lineTo(s * 0.70f, cy);
            path.lineTo(s * 0.84f, cy);
            g2.draw(path);
        });
    }

    public static Icon dot(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            float pad = s * 0.18f;
            g2.setColor(c);
            g2.fill(new Ellipse2D.Float(pad, pad, s - 2 * pad, s - 2 * pad));
        });
    }

    public static Icon play(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            GeneralPath p = new GeneralPath();
            p.moveTo(s * 0.26f, s * 0.18f);
            p.lineTo(s * 0.82f, s * 0.50f);
            p.lineTo(s * 0.26f, s * 0.82f);
            p.closePath();
            g2.fill(p);
        });
    }

    public static Icon stop(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            float m = s * 0.22f;
            float w = s - 2 * m;
            g2.fill(new RoundRectangle2D.Float(m, m, w, w, s * 0.16f, s * 0.16f));
        });
    }

    public static Icon plus(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            float m = s * 0.20f;
            float mid = s * 0.50f;
            g2.draw(new Line2D.Float(mid, m, mid, s - m));
            g2.draw(new Line2D.Float(m, mid, s - m, mid));
        });
    }

    public static Icon close(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            float m = s * 0.24f;
            g2.draw(new Line2D.Float(m, m, s - m, s - m));
            g2.draw(new Line2D.Float(s - m, m, m, s - m));
        });
    }

    public static Icon refresh(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            int pad = Math.max(2, Math.round(s * 0.18f));
            int d = s - pad * 2;
            g2.drawArc(pad, pad, d, d, 35, 290);

            // Arrowhead at top-right
            float ax = s * 0.77f;
            float ay = s * 0.30f;
            GeneralPath arrow = new GeneralPath();
            arrow.moveTo(ax - s * 0.16f, ay + s * 0.03f);
            arrow.lineTo(ax + s * 0.04f, ay + s * 0.05f);
            arrow.lineTo(ax + s * 0.02f, ay - s * 0.15f);
            g2.draw(arrow);
        });
    }

    public static Icon search(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            float r = s * 0.50f;
            g2.draw(new Ellipse2D.Float(s * 0.16f, s * 0.16f, r, r));
            g2.draw(new Line2D.Float(s * 0.59f, s * 0.59f, s * 0.84f, s * 0.84f));
        });
    }

    public static Icon clock(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            float m = s * 0.14f;
            g2.draw(new Ellipse2D.Float(m, m, s - 2 * m, s - 2 * m));
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.28f, s * 0.50f, s * 0.52f));
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.52f, s * 0.67f, s * 0.61f));
        });
    }

    public static Icon broadcast(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            float cx = s * 0.50f;
            float cy = s * 0.50f;
            g2.fill(new Ellipse2D.Float(cx - s * 0.10f, cy - s * 0.10f, s * 0.20f, s * 0.20f));
            int r1 = Math.round(s * 0.24f);
            int r2 = Math.round(s * 0.39f);
            g2.drawArc(Math.round(cx - r1), Math.round(cy - r1), r1 * 2, r1 * 2, -45, 90);
            g2.drawArc(Math.round(cx - r1), Math.round(cy - r1), r1 * 2, r1 * 2, 135, 90);
            g2.drawArc(Math.round(cx - r2), Math.round(cy - r2), r2 * 2, r2 * 2, -50, 100);
            g2.drawArc(Math.round(cx - r2), Math.round(cy - r2), r2 * 2, r2 * 2, 130, 100);
        });
    }

    public static Icon bolt(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            GeneralPath p = new GeneralPath();
            p.moveTo(s * 0.56f, s * 0.12f);
            p.lineTo(s * 0.24f, s * 0.54f);
            p.lineTo(s * 0.49f, s * 0.54f);
            p.lineTo(s * 0.43f, s * 0.88f);
            p.lineTo(s * 0.76f, s * 0.45f);
            p.lineTo(s * 0.51f, s * 0.45f);
            p.closePath();
            g2.fill(p);
        });
    }

    public static Icon lock(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            g2.draw(new RoundRectangle2D.Float(s * 0.20f, s * 0.46f, s * 0.60f, s * 0.40f, s * 0.14f, s * 0.14f));
            int sw = Math.round(s * 0.36f);
            g2.drawArc(Math.round(s * 0.32f), Math.round(s * 0.16f), sw, Math.round(s * 0.42f), 0, 180);
        });
    }

    public static Icon key(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            g2.draw(new Ellipse2D.Float(s * 0.15f, s * 0.32f, s * 0.32f, s * 0.32f));
            g2.draw(new Line2D.Float(s * 0.47f, s * 0.48f, s * 0.86f, s * 0.48f));
            g2.draw(new Line2D.Float(s * 0.72f, s * 0.48f, s * 0.72f, s * 0.64f));
            g2.draw(new Line2D.Float(s * 0.84f, s * 0.48f, s * 0.84f, s * 0.61f));
        });
    }

    public static Icon edit(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            GeneralPath p = new GeneralPath();
            p.moveTo(s * 0.20f, s * 0.80f);
            p.lineTo(s * 0.28f, s * 0.56f);
            p.lineTo(s * 0.68f, s * 0.16f);
            p.lineTo(s * 0.84f, s * 0.32f);
            p.lineTo(s * 0.44f, s * 0.72f);
            p.closePath();
            g2.draw(p);
        });
    }

    public static Icon trash(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            g2.draw(new Line2D.Float(s * 0.18f, s * 0.28f, s * 0.82f, s * 0.28f));
            g2.draw(new Line2D.Float(s * 0.38f, s * 0.18f, s * 0.62f, s * 0.18f));
            g2.draw(new RoundRectangle2D.Float(s * 0.25f, s * 0.28f, s * 0.50f, s * 0.56f, s * 0.10f, s * 0.10f));
            g2.draw(new Line2D.Float(s * 0.42f, s * 0.43f, s * 0.42f, s * 0.70f));
            g2.draw(new Line2D.Float(s * 0.58f, s * 0.43f, s * 0.58f, s * 0.70f));
        });
    }

    public static Icon users(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            g2.draw(new Ellipse2D.Float(s * 0.30f, s * 0.16f, s * 0.28f, s * 0.28f));
            g2.drawArc(Math.round(s * 0.15f), Math.round(s * 0.52f), Math.round(s * 0.58f), Math.round(s * 0.46f), 0, 180);
            g2.draw(new Ellipse2D.Float(s * 0.64f, s * 0.24f, s * 0.19f, s * 0.19f));
            g2.drawArc(Math.round(s * 0.60f), Math.round(s * 0.54f), Math.round(s * 0.28f), Math.round(s * 0.36f), 0, 130);
        });
    }

    public static Icon code(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            GeneralPath left = new GeneralPath();
            left.moveTo(s * 0.37f, s * 0.26f);
            left.lineTo(s * 0.14f, s * 0.50f);
            left.lineTo(s * 0.37f, s * 0.74f);
            g2.draw(left);

            GeneralPath right = new GeneralPath();
            right.moveTo(s * 0.63f, s * 0.26f);
            right.lineTo(s * 0.86f, s * 0.50f);
            right.lineTo(s * 0.63f, s * 0.74f);
            g2.draw(right);

            g2.draw(new Line2D.Float(s * 0.55f, s * 0.22f, s * 0.45f, s * 0.78f));
        });
    }

    public static Icon list(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            float[] ys = {s * 0.26f, s * 0.50f, s * 0.74f};
            for (float y : ys) {
                g2.fill(new Ellipse2D.Float(s * 0.15f, y - s * 0.055f, s * 0.11f, s * 0.11f));
                g2.draw(new Line2D.Float(s * 0.36f, y, s * 0.84f, y));
            }
        });
    }

    public static Icon activity(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            GeneralPath p = new GeneralPath();
            p.moveTo(s * 0.12f, s * 0.52f);
            p.lineTo(s * 0.30f, s * 0.52f);
            p.lineTo(s * 0.42f, s * 0.20f);
            p.lineTo(s * 0.58f, s * 0.80f);
            p.lineTo(s * 0.70f, s * 0.52f);
            p.lineTo(s * 0.88f, s * 0.52f);
            g2.draw(p);
        });
    }

    public static Icon trophy(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            g2.draw(new RoundRectangle2D.Float(s * 0.28f, s * 0.18f, s * 0.44f, s * 0.40f, s * 0.16f, s * 0.22f));
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.58f, s * 0.50f, s * 0.78f));
            g2.draw(new Line2D.Float(s * 0.32f, s * 0.80f, s * 0.68f, s * 0.80f));
            g2.drawArc(Math.round(s * 0.14f), Math.round(s * 0.24f), Math.round(s * 0.18f), Math.round(s * 0.22f), 90, 180);
            g2.drawArc(Math.round(s * 0.68f), Math.round(s * 0.24f), Math.round(s * 0.18f), Math.round(s * 0.22f), -90, 180);
        });
    }

    public static Icon server(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            g2.draw(new RoundRectangle2D.Float(s * 0.16f, s * 0.18f, s * 0.68f, s * 0.26f, s * 0.10f, s * 0.10f));
            g2.draw(new RoundRectangle2D.Float(s * 0.16f, s * 0.56f, s * 0.68f, s * 0.26f, s * 0.10f, s * 0.10f));
            g2.fill(new Ellipse2D.Float(s * 0.26f, s * 0.28f, s * 0.07f, s * 0.07f));
            g2.fill(new Ellipse2D.Float(s * 0.26f, s * 0.66f, s * 0.07f, s * 0.07f));
        });
    }

    public static Icon terminal(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            g2.draw(new RoundRectangle2D.Float(s * 0.14f, s * 0.18f, s * 0.72f, s * 0.64f, s * 0.14f, s * 0.14f));
            GeneralPath p = new GeneralPath();
            p.moveTo(s * 0.28f, s * 0.38f);
            p.lineTo(s * 0.44f, s * 0.50f);
            p.lineTo(s * 0.28f, s * 0.62f);
            g2.draw(p);
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.62f, s * 0.70f, s * 0.62f));
        });
    }

    public static Icon powerOff(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            int pad = Math.round(s * 0.18f);
            int d = s - pad * 2;
            g2.drawArc(pad, pad, d, d, 130, 280);
            g2.draw(new Line2D.Float(s * 0.50f, s * 0.14f, s * 0.50f, s * 0.48f));
        });
    }

    public static Icon document(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            g2.draw(new RoundRectangle2D.Float(s * 0.20f, s * 0.14f, s * 0.60f, s * 0.72f, s * 0.10f, s * 0.10f));
            g2.draw(new Line2D.Float(s * 0.34f, s * 0.38f, s * 0.66f, s * 0.38f));
            g2.draw(new Line2D.Float(s * 0.34f, s * 0.54f, s * 0.66f, s * 0.54f));
            g2.draw(new Line2D.Float(s * 0.34f, s * 0.70f, s * 0.54f, s * 0.70f));
        });
    }

    public static Icon folder(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            GeneralPath p = new GeneralPath();
            p.moveTo(s * 0.14f, s * 0.30f);
            p.lineTo(s * 0.14f, s * 0.78f);
            p.lineTo(s * 0.86f, s * 0.78f);
            p.lineTo(s * 0.86f, s * 0.34f);
            p.lineTo(s * 0.48f, s * 0.34f);
            p.lineTo(s * 0.40f, s * 0.22f);
            p.lineTo(s * 0.14f, s * 0.22f);
            p.closePath();
            g2.draw(p);
        });
    }

    public static Icon check(int size, Color color) {
        return new VectorIcon(size, color, (g2, s, c) -> {
            g2.setColor(c);
            g2.setStroke(stroke(s));
            GeneralPath p = new GeneralPath();
            p.moveTo(s * 0.18f, s * 0.52f);
            p.lineTo(s * 0.42f, s * 0.75f);
            p.lineTo(s * 0.82f, s * 0.26f);
            g2.draw(p);
        });
    }

    private static BasicStroke stroke(int size) {
        return new BasicStroke(Math.max(1.4f, size * 0.115f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }
}
