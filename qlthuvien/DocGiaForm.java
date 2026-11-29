package qlthuvien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class DocGiaForm extends JFrame {

    private final DocGiaDAO dao = new DocGiaDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Ma DG", "Ho ten", "So dien thoai", "Dia chi", "Ngay dang ky"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtMa = new JTextField();
    private final JTextField txtHoTen = new JTextField();
    private final JTextField txtSdt = new JTextField();
    private final JTextField txtDiaChi = new JTextField();
    private final JTextField txtNgay = new JTextField(LocalDate.now().toString());
    private final JTextField txtTim = new JTextField(20);

    public DocGiaForm(NhanVien nv) {
        setTitle("Quan ly thu vien");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 760);
        setLocationRelativeTo(null);

        UI.install(this, nv, "Quan Ly Doc Gia", buildContent());

        UI.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromRow();
            }
        });

        UI.run(this, () -> loadTable(dao.getAll()));
    }

    private JPanel buildContent() {
        JButton btnTim = new JButton("Tim");
        JButton btnAll = new JButton("Tat ca");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        search.setOpaque(false);
        search.setBorder(BorderFactory.createEmptyBorder(0, 40, 8, 40));
        search.add(UI.blueLabel("Tim kiem (ho ten / so dien thoai):"));
        search.add(txtTim);
        search.add(btnTim);
        search.add(btnAll);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(UI.titlePanel("Danh Sach Doc Gia"), BorderLayout.NORTH);
        north.add(search, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        btnTim.addActionListener(e -> timKiem());
        txtTim.addActionListener(e -> timKiem());
        btnAll.addActionListener(e -> UI.run(this, () -> {
            txtTim.setText("");
            loadTable(dao.getAll());
        }));

        JPanel root = new JPanel(new BorderLayout());
        root.add(north, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(buildForm(), BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 30, 20));

        UI.addField(form, 0, 0, "Ma Doc Gia", txtMa);
        UI.addField(form, 0, 1, "Ho Ten", txtHoTen);
        UI.addField(form, 0, 2, "So Dien Thoai", txtSdt);
        UI.addField(form, 2, 0, "Dia Chi", txtDiaChi);
        UI.addField(form, 2, 1, "Ngay Dang Ky", txtNgay);

        JLabel hint = new JLabel("(dinh dang yyyy-MM-dd)");
        GridBagConstraints gh = new GridBagConstraints();
        gh.gridx = 3;
        gh.gridy = 2;
        gh.anchor = GridBagConstraints.NORTHWEST;
        gh.insets = new Insets(0, 0, 0, 15);
        form.add(hint, gh);

        JButton btnAdd = UI.actionButton("ADD", Icons.add(32));
        JButton btnUpdate = UI.actionButton("Update", Icons.refresh(32));
        JButton btnDelete = UI.actionButton("Delete", Icons.delete(32));
        JButton btnReset = UI.actionButton("Reset", Icons.clear(32));

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 10));
        buttons.setOpaque(false);
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnReset);

        GridBagConstraints gb = new GridBagConstraints();
        gb.gridx = 4;
        gb.gridy = 0;
        gb.gridheight = 3;
        gb.insets = new Insets(8, 30, 8, 10);
        form.add(buttons, gb);

        btnAdd.addActionListener(e -> them());
        btnUpdate.addActionListener(e -> sua());
        btnDelete.addActionListener(e -> xoa());
        btnReset.addActionListener(e -> clearForm());
        return form;
    }

    private void loadTable(List<DocGia> list) {
        model.setRowCount(0);
        for (DocGia d : list) {
            model.addRow(new Object[]{
                    d.getMaDG(), d.getHoTen(), d.getSoDienThoai(),
                    d.getDiaChi() == null ? "" : d.getDiaChi(),
                    d.getNgayDangKy().toString()});
        }
    }

    private void fillFormFromRow() {
        int r = table.getSelectedRow();
        if (r < 0) {
            return;
        }
        txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
        txtHoTen.setText(String.valueOf(model.getValueAt(r, 1)));
        txtSdt.setText(String.valueOf(model.getValueAt(r, 2)));
        txtDiaChi.setText(String.valueOf(model.getValueAt(r, 3)));
        txtNgay.setText(String.valueOf(model.getValueAt(r, 4)));
    }

    private void clearForm() {
        table.clearSelection();
        txtMa.setText("");
        txtHoTen.setText("");
        txtSdt.setText("");
        txtDiaChi.setText("");
        txtNgay.setText(LocalDate.now().toString());
        txtMa.requestFocus();
    }

    private DocGia readForm() {
        String ma = txtMa.getText().trim();
        String ten = txtHoTen.getText().trim();
        String sdt = txtSdt.getText().trim();
        if (ma.isEmpty() || ten.isEmpty() || sdt.isEmpty()) {
            throw new IllegalArgumentException("Ma doc gia, ho ten va so dien thoai khong duoc de trong!");
        }
        if (!sdt.matches("\\d{8,15}")) {
            throw new IllegalArgumentException("So dien thoai chi gom chu so (8 den 15 so)!");
        }
        LocalDate ngay;
        try {
            ngay = LocalDate.parse(txtNgay.getText().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngay dang ky phai co dang yyyy-MM-dd, vi du 2026-11-20!");
        }
        String diaChi = txtDiaChi.getText().trim();
        return new DocGia(ma, ten, sdt, diaChi.isEmpty() ? null : diaChi, ngay);
    }

    private void them() {
        UI.run(this, () -> {
            DocGia d = readForm();
            if (dao.findById(d.getMaDG()) != null) {
                UI.info(this, "Ma doc gia da ton tai!");
                return;
            }
            if (dao.insert(d)) {
                UI.info(this, "Them thanh cong!");
                loadTable(dao.getAll());
                clearForm();
            }
        });
    }

    private void sua() {
        UI.run(this, () -> {
            DocGia d = readForm();
            if (dao.findById(d.getMaDG()) == null) {
                UI.info(this, "Khong tim thay ma doc gia can sua!");
                return;
            }
            if (dao.update(d)) {
                UI.info(this, "Sua thanh cong!");
                loadTable(dao.getAll());
                clearForm();
            }
        });
    }

    private void xoa() {
        String ma = txtMa.getText().trim();
        if (ma.isEmpty()) {
            UI.info(this, "Hay chon mot doc gia trong bang de xoa!");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Ban co chac muon xoa doc gia " + ma + "?",
                "Xac nhan xoa", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(ma)) {
                UI.info(this, "Xoa thanh cong!");
                loadTable(dao.getAll());
                clearForm();
            } else {
                UI.info(this, "Khong tim thay doc gia can xoa!");
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                UI.info(this, "Khong the xoa: doc gia nay da co phieu muon.");
            } else {
                UI.error(this, e);
            }
        }
    }

    private void timKiem() {
        UI.run(this, () -> {
            String kw = txtTim.getText().trim();
            loadTable(kw.isEmpty() ? dao.getAll() : dao.search(kw));
        });
    }
}