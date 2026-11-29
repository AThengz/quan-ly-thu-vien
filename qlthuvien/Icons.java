package qlthuvien;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

public class Icons {

    private static final Color BLUE = new Color(35, 135, 205);

    private abstract static class Base implements Icon {
        protected final int size;

        Base(int size) {
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            draw(g2);
            g2.dispose();
        }

        protected abstract void draw(Graphics2D g2);
    }

    public static Icon gear(int s) {
        return new Base(s) {
            @Override
            protected void draw(Graphics2D g2) {
                double c = size / 2.0;
                g2.setColor(new Color(110, 110, 110));
                g2.fill(new Ellipse2D.Double(0, 0, size, size));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(size * 0.09f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Double(size * 0.2, size * 0.2, size * 0.6, size * 0.6));
                for (int i = 0; i < 3; i++) {
                    double a = Math.toRadians(90 + i * 120);
                    g2.draw(new Line2D.Double(c, c, c + Math.cos(a) * size * 0.3, c - Math.sin(a) * size * 0.3));
                }
                g2.fill(new Ellipse2D.Double(c - size * 0.07, c - size * 0.07, size * 0.14, size * 0.14));
            }
        };
    }

    public static Icon menu(int s) {
        return new Base(s) {
            @Override
            protected void draw(Graphics2D g2) {
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(size * 0.05, size * 0.05, size * 0.9, size * 0.9));
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(size * 0.09f));
                g2.draw(new Ellipse2D.Double(size * 0.05, size * 0.05, size * 0.9, size * 0.9));
                g2.setStroke(new BasicStroke(size * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 3; i++) {
                    double y = size * (0.34 + i * 0.16);
                    g2.draw(new Line2D.Double(size * 0.28, y, size * 0.72, y));
                }
            }
        };
    }

    public static Icon help(int s) {
        return new Base(s) {
            @Override
            protected void draw(Graphics2D g2) {
                g2.setColor(new Color(150, 200, 80));
                g2.fill(new Ellipse2D.Double(0, 0, size, size));
                g2.setColor(new Color(195, 228, 150));
                g2.setStroke(new BasicStroke(size * 0.06f));
                g2.draw(new Ellipse2D.Double(size * 0.03, size * 0.03, size * 0.94, size * 0.94));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, (int) (size * 0.72)));
                FontMetrics fm = g2.getFontMetrics();
                int sw = fm.stringWidth("?");
                g2.drawString("?", (size - sw) / 2, (size - fm.getHeight()) / 2 + fm.getAscent());
            }
        };
    }

    public static Icon add(int s) {
        return new Base(s) {
            @Override
            protected void draw(Graphics2D g2) {
                g2.setColor(BLUE);
                g2.fill(new Ellipse2D.Double(0, 0, size, size));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(size * 0.16f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(size * 0.27, size * 0.5, size * 0.73, size * 0.5));
                g2.draw(new Line2D.Double(size * 0.5, size * 0.27, size * 0.5, size * 0.73));
            }
        };
    }

    public static Icon refresh(int s) {
        return new Base(s) {
            @Override
            protected void draw(Graphics2D g2) {
                g2.setColor(BLUE);
                g2.fill(new Ellipse2D.Double(0, 0, size, size));
                double c = size / 2.0;
                double r = size * 0.24;
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(size * 0.08f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                g2.draw(new Arc2D.Double(c - r, c - r, 2 * r, 2 * r, 60, 270, Arc2D.OPEN));
                double th = Math.toRadians(330);
                double ex = c + r * Math.cos(th);
                double ey = c - r * Math.sin(th);
                double tx = -Math.sin(th);
                double ty = -Math.cos(th);
                double nx = Math.cos(th);
                double ny = -Math.sin(th);
                double h = size * 0.16;
                double w = size * 0.13;
                Path2D.Double tri = new Path2D.Double();
                tri.moveTo(ex + tx * h, ey + ty * h);
                tri.lineTo(ex + nx * w, ey + ny * w);
                tri.lineTo(ex - nx * w, ey - ny * w);
                tri.closePath();
                g2.fill(tri);
            }
        };
    }

    public static Icon delete(int s) {
        return new Base(s) {
            @Override
            protected void draw(Graphics2D g2) {
                g2.setColor(BLUE);
                g2.setStroke(new BasicStroke(size * 0.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(size * 0.18, size * 0.18, size * 0.82, size * 0.82));
                g2.draw(new Line2D.Double(size * 0.82, size * 0.18, size * 0.18, size * 0.82));
            }
        };
    }

    public static Icon clear(int s) {
        return new Base(s) {
            @Override
            protected void draw(Graphics2D g2) {
                g2.setColor(new Color(235, 145, 35));
                g2.fill(new Ellipse2D.Double(0, 0, size, size));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(size * 0.16f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(size * 0.27, size * 0.5, size * 0.73, size * 0.5));
            }
        };
    }

    public static Icon list(int s) {
        return new Base(s) {
            @Override
            protected void draw(Graphics2D g2) {
                g2.setColor(new Color(60, 180, 70));
                g2.fill(new RoundRectangle2D.Double(0, 0, size, size, size * 0.35, size * 0.35));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(size * 0.09f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 3; i++) {
                    double y = size * (0.3 + i * 0.2);
                    g2.fill(new Ellipse2D.Double(size * 0.17, y - size * 0.05, size * 0.1, size * 0.1));
                    g2.draw(new Line2D.Double(size * 0.38, y, size * 0.82, y));
                }
            }
        };
    }
}