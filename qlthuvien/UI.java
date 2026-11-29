package qlthuvien;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.SQLException;

public class UI {

    public static final Color BG = new Color(240, 243, 248);
    public static final Color NAVY = new Color(30, 58, 95);
    public static final Color NAVY_LIGHT = new Color(46, 88, 140);
    private static final Color LABEL = new Color(51, 65, 85);
    private static final Color C_GREEN = new Color(22, 163, 74);
    private static final Color C_BLUE = new Color(37, 99, 235);
    private static final Color C_RED = new Color(220, 38, 38);
    private static final Color C_GRAY = new Color(100, 116, 139);

    public interface DbAction {
        void run() throws SQLException;
    }

    public static void setupLookAndFeel() {
        UIManager.put("control", BG);
        UIManager.put("nimbusFocus", C_BLUE);
        try {
            for (UIManager.LookAndFeelInfo lf : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(lf.getName())) {
                    UIManager.setLookAndFeel(lf.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }
    }

    public static void run(Component parent, DbAction action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            info(parent, e.getMessage());
        } catch (SQLException e) {
            error(parent, e);
        }
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Thong bao", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, SQLException e) {
        JOptionPane.showMessageDialog(parent, "Loi CSDL: " + e.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE);
    }

    public static JLabel blueLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(LABEL);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        return l;
    }

    public static JPanel titlePanel(String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 14));
        p.setOpaque(false);
        JLabel title = new JLabel(text);
        title.setForeground(NAVY);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        p.add(new JLabel(Icons.list(44)));
        p.add(title);
        return p;
    }

    public static JPanel banner(String title, String subtitle) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, NAVY, getWidth(), getHeight(), NAVY_LIGHT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        JLabel t = new JLabel(title);
        t.setForeground(Color.WHITE);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 22f));
        JLabel s = new JLabel(subtitle);
        s.setForeground(new Color(200, 215, 235));
        s.setFont(s.getFont().deriveFont(Font.PLAIN, 13f));
        JPanel texts = new JPanel(new GridLayout(2, 1));
        texts.setOpaque(false);
        texts.add(t);
        texts.add(s);
        p.add(new JLabel(Icons.book(46)));
        p.add(texts);
        return p;
    }

    public static JButton actionButton(String text, Icon icon) {
        String t = text.toLowerCase();
        Color c;
        if (t.equals("add") || t.equals("login") || t.startsWith("lap")) {
            c = C_GREEN;
        } else if (t.equals("update") || t.startsWith("tra")) {
            c = C_BLUE;
        } else if (t.equals("delete") || t.equals("exit") || t.startsWith("xoa")) {
            c = C_RED;
        } else {
            c = C_GRAY;
        }
        JButton b = new FlatButton(text, icon, c);
        b.setIconTextGap(10);
        b.setPreferredSize(new Dimension(130, 44));
        return b;
    }

    public static void addField(JPanel p, int col, int row, String label, JComponent comp) {
        GridBagConstraints gl = new GridBagConstraints();
        gl.gridx = col;
        gl.gridy = row;
        gl.anchor = GridBagConstraints.EAST;
        gl.insets = new Insets(8, 15, 8, 10);
        p.add(blueLabel(label), gl);

        GridBagConstraints gf = new GridBagConstraints();
        gf.gridx = col + 1;
        gf.gridy = row;
        gf.anchor = GridBagConstraints.WEST;
        gf.weightx = 0.3;
        gf.insets = new Insets(8, 0, 8, 15);
        comp.setPreferredSize(new Dimension(230, 30));
        p.add(comp, gf);
    }

    public static void styleTable(JTable table) {
        table.setFont(table.getFont().deriveFont(13f));
        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(100, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, false, false, r, c);
                setOpaque(true);
                setBackground(NAVY);
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD, 13f));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, false, r, c);
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (sel) {
                    setBackground(new Color(191, 219, 254));
                    setForeground(new Color(15, 23, 42));
                } else {
                    setBackground(r % 2 == 0 ? Color.WHITE : new Color(244, 247, 252));
                    setForeground(new Color(30, 41, 59));
                }
                return this;
            }
        });

        Container parent = table.getParent();
        if (parent instanceof JViewport) {
            parent.setBackground(Color.WHITE);
            Container sp = parent.getParent();
            if (sp instanceof JScrollPane) {
                ((JScrollPane) sp).setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
            }
        }
    }

    private static class FlatButton extends JButton {
        private final Color base;

        FlatButton(String text, Icon icon, Color base) {
            super(text, icon);
            this.base = base;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setForeground(Color.WHITE);
            setFont(getFont().deriveFont(Font.BOLD, 13f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            FontMetrics fm = getFontMetrics(getFont());
            String text = getText() == null ? "" : getText();
            Icon icon = getIcon();
            int iw = icon == null ? 0 : icon.getIconWidth();
            int ih = icon == null ? 0 : icon.getIconHeight();
            int tw = fm.stringWidth(text);
            int gap = (iw > 0 && tw > 0) ? getIconTextGap() : 0;
            return new Dimension(iw + gap + tw + 28, Math.max(ih, fm.getHeight()) + 16);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            if (base != null) {
                Color fill = base;
                if (getModel().isPressed()) {
                    fill = base.darker();
                } else if (getModel().isRollover()) {
                    fill = lighten(base, 25);
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            } else if (getModel().isRollover() || getModel().isPressed()) {
                g2.setColor(new Color(255, 255, 255, 50));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            }

            String text = getText() == null ? "" : getText();
            Icon icon = getIcon();
            FontMetrics fm = g2.getFontMetrics(getFont());
            int iw = icon == null ? 0 : icon.getIconWidth();
            int tw = fm.stringWidth(text);
            int gap = (iw > 0 && tw > 0) ? getIconTextGap() : 0;
            int x = (w - (iw + gap + tw)) / 2;

            if (icon != null) {
                icon.paintIcon(this, g2, x, (h - icon.getIconHeight()) / 2);
                x += iw + gap;
            }
            g2.setFont(getFont());
            g2.setColor(getForeground());
            g2.drawString(text, x, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }

        private static Color lighten(Color c, int d) {
            return new Color(Math.min(255, c.getRed() + d),
                    Math.min(255, c.getGreen() + d),
                    Math.min(255, c.getBlue() + d));
        }
    }

    private static JButton flat(String text, Icon icon) {
        JButton b = new FlatButton(text, icon, null);
        b.setIconTextGap(8);
        return b;
    }

    private static JPanel toolbar(JFrame self, NhanVien nv) {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, NAVY, getWidth(), 0, NAVY_LIGHT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };

        JLabel logo = new JLabel("QUAN LY THU VIEN", Icons.book(34), SwingConstants.LEFT);
        logo.setForeground(Color.WHITE);
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 18f));
        logo.setIconTextGap(10);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 30));

        JButton btnHeThong = flat("He Thong", Icons.gear(24));
        JButton btnMenu = flat("Menu", Icons.menu(24));
        JButton btnHelp = flat("Help", Icons.help(24));

        JPopupMenu pmHeThong = new JPopupMenu();
        JMenuItem miLogout = new JMenuItem("Dang xuat");
        JMenuItem miExit = new JMenuItem("Thoat");
        pmHeThong.add(miLogout);
        pmHeThong.addSeparator();
        pmHeThong.add(miExit);
        miLogout.addActionListener(e -> {
            self.dispose();
            new LoginForm().setVisible(true);
        });
        miExit.addActionListener(e -> System.exit(0));

        JPopupMenu pmMenu = new JPopupMenu();
        JMenuItem miSach = new JMenuItem("Quan ly sach");
        JMenuItem miDocGia = new JMenuItem("Quan ly doc gia");
        JMenuItem miMuonTra = new JMenuItem("Quan ly muon tra");
        pmMenu.add(miSach);
        pmMenu.add(miDocGia);
        pmMenu.add(miMuonTra);
        miSach.addActionListener(e -> {
            if (!(self instanceof SachForm)) {
                self.dispose();
                new SachForm(nv).setVisible(true);
            }
        });
        miDocGia.addActionListener(e -> {
            if (!(self instanceof DocGiaForm)) {
                self.dispose();
                new DocGiaForm(nv).setVisible(true);
            }
        });
        miMuonTra.addActionListener(e -> {
            if (!(self instanceof MuonTraForm)) {
                self.dispose();
                new MuonTraForm(nv).setVisible(true);
            }
        });

        JPopupMenu pmHelp = new JPopupMenu();
        JMenuItem miAbout = new JMenuItem("Gioi thieu");
        pmHelp.add(miAbout);
        miAbout.addActionListener(e -> info(self,
                "Phan mem quan ly thu vien\nChuc nang: them, sua, xoa, tim kiem sach va doc gia"));

        btnHeThong.addActionListener(e -> pmHeThong.show(btnHeThong, 0, btnHeThong.getHeight()));
        btnMenu.addActionListener(e -> pmMenu.show(btnMenu, 0, btnMenu.getHeight()));
        btnHelp.addActionListener(e -> pmHelp.show(btnHelp, 0, btnHelp.getHeight()));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 12));
        left.setOpaque(false);
        left.add(logo);
        left.add(btnHeThong);
        left.add(btnMenu);
        left.add(btnHelp);

        JLabel user = new JLabel("Xin chao: " + nv.getHoTen() + " (" + nv.getChucVu() + ")");
        user.setForeground(Color.WHITE);
        user.setFont(user.getFont().deriveFont(Font.BOLD, 13f));
        user.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));

        bar.add(left, BorderLayout.WEST);
        bar.add(user, BorderLayout.EAST);
        return bar;
    }

    public static void install(JFrame frame, NhanVien nv, String tabTitle, JPanel content) {
        content.setBackground(BG);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 13f));
        tabs.addTab(tabTitle, content);
        frame.add(toolbar(frame, nv), BorderLayout.NORTH);
        frame.add(tabs, BorderLayout.CENTER);
    }
}