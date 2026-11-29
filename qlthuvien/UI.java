package qlthuvien;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.SQLException;

public class UI {

    public static final Color BG = new Color(214, 217, 228);
    public static final Color BLUE = new Color(0, 0, 200);
    public static final Color GREEN = new Color(0, 150, 50);

    public interface DbAction {
        void run() throws SQLException;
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
        l.setForeground(BLUE);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        return l;
    }

    public static JPanel titlePanel(String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        p.setOpaque(false);
        JLabel title = new JLabel(text);
        title.setForeground(GREEN);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        p.add(new JLabel(Icons.list(46)));
        p.add(title);
        return p;
    }

    public static JButton actionButton(String text, Icon icon) {
        JButton b = new JButton(text, icon);
        b.setIconTextGap(10);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setPreferredSize(new Dimension(125, 46));
        b.setFocusPainted(false);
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
        comp.setPreferredSize(new Dimension(230, 28));
        p.add(comp, gf);
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(22);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(238, 238, 238));
                }
                return comp;
            }
        });
    }

    private static JButton toolButton(String text, Icon icon) {
        JButton b = new JButton(text, icon);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalTextPosition(SwingConstants.RIGHT);
        b.setIconTextGap(6);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static JPanel toolbar(JFrame self, NhanVien nv) {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Color.WHITE, 0, getHeight(), BG));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };

        JButton btnHeThong = toolButton("He Thong", Icons.gear(44));
        JButton btnMenu = toolButton("Menu", Icons.menu(44));
        JButton btnHelp = toolButton("Help", Icons.help(44));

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
        pmMenu.add(miSach);
        pmMenu.add(miDocGia);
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

        JPopupMenu pmHelp = new JPopupMenu();
        JMenuItem miAbout = new JMenuItem("Gioi thieu");
        pmHelp.add(miAbout);
        miAbout.addActionListener(e -> info(self,
                "Phan mem quan ly thu vien\nChuc nang: them, sua, xoa, tim kiem sach va doc gia"));

        btnHeThong.addActionListener(e -> pmHeThong.show(btnHeThong, 0, btnHeThong.getHeight()));
        btnMenu.addActionListener(e -> pmMenu.show(btnMenu, 0, btnMenu.getHeight()));
        btnHelp.addActionListener(e -> pmHelp.show(btnHelp, 0, btnHelp.getHeight()));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        left.setOpaque(false);
        left.add(btnHeThong);
        left.add(btnMenu);
        left.add(btnHelp);

        JLabel user = new JLabel("Xin chao: " + nv.getHoTen() + " (" + nv.getChucVu() + ")");
        user.setFont(user.getFont().deriveFont(Font.BOLD));
        user.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));

        bar.add(left, BorderLayout.WEST);
        bar.add(user, BorderLayout.EAST);
        return bar;
    }

    public static void install(JFrame frame, NhanVien nv, String tabTitle, JPanel content) {
        content.setBackground(BG);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab(tabTitle, content);
        frame.add(toolbar(frame, nv), BorderLayout.NORTH);
        frame.add(tabs, BorderLayout.CENTER);
    }
}