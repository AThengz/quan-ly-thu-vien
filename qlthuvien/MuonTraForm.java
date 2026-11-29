package qlthuvien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class MuonTraForm extends JFrame {

    private final PhieuMuonDAO dao = new PhieuMuonDAO();
    private final SachDAO sachDao = new SachDAO();
    private final DocGiaDAO docGiaDao = new DocGiaDAO();
    private final NhanVien nhanVien;

    private final DefaultTableModel mdPhieu = newModel(
            "Ma PM", "Ngay muon", "Han tra", "Ma NV", "Ma DG", "Doc gia", "Trang thai");
    private final DefaultTableModel mdChiTiet = newModel(
            "Ma sach", "Ten sach", "So luong", "Ngay tra", "Tien phat");
    private final DefaultTableModel mdGio = newModel("Ma sach", "Ten sach", "So luong");

    private final JTable tblPhieu = new JTable(mdPhieu);
    private final JTable tblChiTiet = new JTable(mdChiTiet);
    private final JTable tblGio = new JTable(mdGio);

    private final JTextField txtMaPM = new JTextField();
    private final JComboBox<String> cboDocGia = new JComboBox<>();
    private final JComboBox<String> cboSach = new JComboBox<>();
    private final JTextField txtNgayMuon = new JTextField();
    private final JTextField txtHanTra = new JTextField();
    private final JTextField txtSoLuong = new JTextField("1");
    private final JTextField txtTim = new JTextField(20);

    public MuonTraForm(NhanVien nv) {
        this.nhanVien = nv;
        setTitle("Quan ly thu vien");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 780);
        setLocationRelativeTo(null);

        UI.install(this, nv, "Quan Ly Muon Tra", buildContent());
        UI.styleTable(tblPhieu);
        UI.styleTable(tblChiTiet);
        UI.styleTable(tblGio);
        tblGio.setRowHeight(24);

        tblPhieu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadChiTiet();
            }
        });

        UI.run(this, () -> {
            napDanhMuc();
            loadPhieu(dao.getAll());
            resetForm();
        });
    }

    private static DefaultTableModel newModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel buildContent() {
        JButton btnTim = new JButton("Tim");
        JButton btnAll = new JButton("Tat ca");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        search.setOpaque(false);
        search.setBorder(BorderFactory.createEmptyBorder(0, 30, 8, 30));
        search.add(UI.blueLabel("Tim kiem (ma phieu / ten doc gia):"));
        search.add(txtTim);
        search.add(btnTim);
        search.add(btnAll);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(UI.titlePanel("Quan Ly Muon - Tra Sach"), BorderLayout.NORTH);
        north.add(search, BorderLayout.SOUTH);

        JPanel tables = new JPanel(new GridLayout(1, 2, 16, 0));
        tables.setOpaque(false);
        tables.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 30));
        tables.add(wrapTable("Danh sach phieu muon", tblPhieu));
        tables.add(wrapTable("Chi tiet phieu muon (chon phieu ben trai)", tblChiTiet));

        btnTim.addActionListener(e -> timKiem());
        txtTim.addActionListener(e -> timKiem());
        btnAll.addActionListener(e -> UI.run(this, () -> {
            txtTim.setText("");
            loadPhieu(dao.getAll());
        }));

        JPanel root = new JPanel(new BorderLayout());
        root.add(north, BorderLayout.NORTH);
        root.add(tables, BorderLayout.CENTER);
        root.add(buildForm(), BorderLayout.SOUTH);
        return root;
    }

    private JPanel wrapTable(String title, JTable table) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(UI.blueLabel(title), BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildForm() {
        txtMaPM.setEditable(false);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        UI.addField(fields, 0, 0, "Ma Phieu", txtMaPM);
        UI.addField(fields, 0, 1, "Doc Gia", cboDocGia);
        UI.addField(fields, 0, 2, "Sach", cboSach);
        UI.addField(fields, 2, 0, "Ngay Muon", txtNgayMuon);
        UI.addField(fields, 2, 1, "Han Tra", txtHanTra);
        UI.addField(fields, 2, 2, "So Luong", txtSoLuong);
        txtMaPM.setPreferredSize(new Dimension(230, 30));
        cboDocGia.setPreferredSize(new Dimension(230, 30));
        cboSach.setPreferredSize(new Dimension(230, 30));
        txtNgayMuon.setPreferredSize(new Dimension(150, 30));
        txtHanTra.setPreferredSize(new Dimension(150, 30));
        txtSoLuong.setPreferredSize(new Dimension(150, 30));

        JButton btnThemSach = new JButton("Them sach");
        JButton btnBoDong = new JButton("Bo dong chon");
        JPanel cartButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cartButtons.setOpaque(false);
        cartButtons.add(btnThemSach);
        cartButtons.add(btnBoDong);

        JScrollPane cartScroll = new JScrollPane(tblGio);
        cartScroll.setPreferredSize(new Dimension(280, 100));
        JPanel cart = new JPanel(new BorderLayout(0, 4));
        cart.setOpaque(false);
        cart.add(UI.blueLabel("Sach trong phieu moi"), BorderLayout.NORTH);
        cart.add(cartScroll, BorderLayout.CENTER);
        cart.add(cartButtons, BorderLayout.SOUTH);

        JButton btnLap = UI.actionButton("Lap phieu", Icons.add(26));
        JButton btnTra = UI.actionButton("Tra sach", Icons.check(26));
        JButton btnXoa = UI.actionButton("Xoa phieu", Icons.delete(26));
        JButton btnReset = UI.actionButton("Reset", Icons.clear(26));
        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
        buttons.setOpaque(false);
        buttons.add(btnLap);
        buttons.add(btnTra);
        buttons.add(btnXoa);
        buttons.add(btnReset);

        btnThemSach.addActionListener(e -> themSach());
        btnBoDong.addActionListener(e -> boDong());
        btnLap.addActionListener(e -> lapPhieu());
        btnTra.addActionListener(e -> traSach());
        btnXoa.addActionListener(e -> xoaPhieu());
        btnReset.addActionListener(e -> UI.run(this, this::resetForm));

        JPanel form = new JPanel(new BorderLayout(20, 0));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(15, 30, 20, 30));
        form.add(fields, BorderLayout.WEST);
        form.add(cart, BorderLayout.CENTER);
        form.add(buttons, BorderLayout.EAST);
        return form;
    }

    private void napDanhMuc() throws SQLException {
        cboDocGia.removeAllItems();
        for (DocGia d : docGiaDao.getAll()) {
            cboDocGia.addItem(d.getMaDG() + " - " + d.getHoTen());
        }
        napSach();
    }

    private void napSach() throws SQLException {
        cboSach.removeAllItems();
        for (Sach s : sachDao.getAll()) {
            cboSach.addItem(s.getMaSach() + " (con " + s.getSoLuong() + ") - " + s.getTenSach());
        }
    }

    private static String maOf(String item) {
        return item.split(" ")[0];
    }

    private void loadPhieu(List<PhieuMuonDAO.PhieuMuon> list) {
        mdPhieu.setRowCount(0);
        for (PhieuMuonDAO.PhieuMuon p : list) {
            mdPhieu.addRow(new Object[]{
                    p.getMaPM(), p.getNgayMuon().toString(), p.getHanTra().toString(),
                    p.getMaNV(), p.getMaDG(), p.getTenDG(), p.getTrangThai()});
        }
    }

    private void loadChiTiet() {
        int r = tblPhieu.getSelectedRow();
        mdChiTiet.setRowCount(0);
        if (r < 0) {
            return;
        }
        String ma = String.valueOf(mdPhieu.getValueAt(r, 0));
        UI.run(this, () -> {
            for (PhieuMuonDAO.ChiTiet c : dao.getChiTiet(ma)) {
                mdChiTiet.addRow(new Object[]{
                        c.getMaSach(), c.getTenSach(), c.getSoLuong(),
                        c.getNgayTra() == null ? "Chua tra" : c.getNgayTra().toString(),
                        String.format("%,.0f", c.getTienPhat())});
            }
        });
    }

    private void chonLaiDong(String ma) {
        for (int i = 0; i < mdPhieu.getRowCount(); i++) {
            if (ma.equals(String.valueOf(mdPhieu.getValueAt(i, 0)))) {
                tblPhieu.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    private String chonPhieu() {
        int r = tblPhieu.getSelectedRow();
        if (r < 0) {
            UI.info(this, "Hay chon mot phieu muon trong bang!");
            return null;
        }
        return String.valueOf(mdPhieu.getValueAt(r, 0));
    }

    private void resetForm() throws SQLException {
        tblPhieu.clearSelection();
        mdGio.setRowCount(0);
        txtMaPM.setText(dao.nextMaPM());
        txtNgayMuon.setText(LocalDate.now().toString());
        txtHanTra.setText(LocalDate.now().plusDays(14).toString());
        txtSoLuong.setText("1");
        if (cboDocGia.getItemCount() > 0) {
            cboDocGia.setSelectedIndex(0);
        }
        if (cboSach.getItemCount() > 0) {
            cboSach.setSelectedIndex(0);
        }
    }

    private int parseSoLuong() {
        int sl;
        try {
            sl = Integer.parseInt(txtSoLuong.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("So luong phai la so nguyen!");
        }
        if (sl <= 0) {
            throw new IllegalArgumentException("So luong phai lon hon 0!");
        }
        return sl;
    }

    private static LocalDate parseDate(String text, String label) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " phai co dang yyyy-MM-dd, vi du 2026-12-01!");
        }
    }

    private void themSach() {
        UI.run(this, () -> {
            String item = (String) cboSach.getSelectedItem();
            if (item == null) {
                throw new IllegalArgumentException("Chua co sach de chon!");
            }
            int sl = parseSoLuong();
            String ma = maOf(item);
            Sach s = sachDao.findById(ma);
            if (s == null) {
                throw new IllegalArgumentException("Khong tim thay sach " + ma + "!");
            }
            int daCo = 0;
            int dong = -1;
            for (int i = 0; i < mdGio.getRowCount(); i++) {
                if (ma.equals(String.valueOf(mdGio.getValueAt(i, 0)))) {
                    daCo = (Integer) mdGio.getValueAt(i, 2);
                    dong = i;
                }
            }
            if (daCo + sl > s.getSoLuong()) {
                throw new IllegalArgumentException("Kho chi con " + s.getSoLuong() + " cuon sach nay!");
            }
            if (dong >= 0) {
                mdGio.setValueAt(daCo + sl, dong, 2);
            } else {
                mdGio.addRow(new Object[]{ma, s.getTenSach(), sl});
            }
        });
    }

    private void boDong() {
        int r = tblGio.getSelectedRow();
        if (r < 0) {
            UI.info(this, "Hay chon mot dong trong danh sach sach cua phieu moi!");
            return;
        }
        mdGio.removeRow(r);
    }

    private void lapPhieu() {
        UI.run(this, () -> {
            if (mdGio.getRowCount() == 0) {
                throw new IllegalArgumentException("Hay them it nhat mot cuon sach vao phieu!");
            }
            String dg = (String) cboDocGia.getSelectedItem();
            if (dg == null) {
                throw new IllegalArgumentException("Chua co doc gia de chon!");
            }
            LocalDate ngayMuon = parseDate(txtNgayMuon.getText(), "Ngay muon");
            LocalDate hanTra = parseDate(txtHanTra.getText(), "Han tra");
            if (hanTra.isBefore(ngayMuon)) {
                throw new IllegalArgumentException("Han tra phai sau hoac bang ngay muon!");
            }
            String maPM = dao.nextMaPM();
            List<PhieuMuonDAO.DongMuon> dongs = new ArrayList<>();
            for (int i = 0; i < mdGio.getRowCount(); i++) {
                dongs.add(new PhieuMuonDAO.DongMuon(
                        String.valueOf(mdGio.getValueAt(i, 0)),
                        (Integer) mdGio.getValueAt(i, 2)));
            }
            PhieuMuonDAO.PhieuMuon pm = new PhieuMuonDAO.PhieuMuon(
                    maPM, ngayMuon, hanTra, nhanVien.getMaNV(), maOf(dg), null, PhieuMuonDAO.DANG_MUON);
            dao.taoPhieu(pm, dongs);
            UI.info(this, "Lap phieu " + maPM + " thanh cong!");
            loadPhieu(dao.getAll());
            napSach();
            resetForm();
            chonLaiDong(maPM);
        });
    }

    private void traSach() {
        String ma = chonPhieu();
        if (ma == null) {
            return;
        }
        UI.run(this, () -> {
            double phat = dao.traSach(ma, LocalDate.now());
            String msg = "Tra sach thanh cong!";
            if (phat > 0) {
                msg += "\nTien phat qua han: " + String.format("%,.0f", phat) + " dong";
            }
            UI.info(this, msg);
            loadPhieu(dao.getAll());
            napSach();
            chonLaiDong(ma);
        });
    }

    private void xoaPhieu() {
        String ma = chonPhieu();
        if (ma == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Ban co chac muon xoa phieu " + ma + "?",
                "Xac nhan xoa", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        UI.run(this, () -> {
            dao.xoaPhieu(ma);
            UI.info(this, "Xoa phieu thanh cong!");
            loadPhieu(dao.getAll());
            napSach();
            resetForm();
        });
    }

    private void timKiem() {
        UI.run(this, () -> {
            String kw = txtTim.getText().trim();
            loadPhieu(kw.isEmpty() ? dao.getAll() : dao.search(kw));
        });
    }
}