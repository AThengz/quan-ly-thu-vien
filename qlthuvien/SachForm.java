package qlthuvien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class SachForm extends JFrame {

    private final SachDAO dao = new SachDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Ma sach", "Ten sach", "Tac gia", "Nam XB", "So luong", "Ma loai"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtMa = new JTextField();
    private final JTextField txtTen = new JTextField();
    private final JTextField txtTacGia = new JTextField();
    private final JTextField txtNamXB = new JTextField();
    private final JTextField txtSoLuong = new JTextField();
    private final JComboBox<String> cboLoai = new JComboBox<>();
    private final JTextField txtTim = new JTextField(20);

    public SachForm(NhanVien nv) {
        setTitle("Quan ly thu vien");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 760);
        setLocationRelativeTo(null);

        UI.install(this, nv, "Quan Ly Sach", buildContent());

        UI.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromRow();
            }
        });

        UI.run(this, () -> {
            for (String loai : dao.getAllMaLoai()) {
                cboLoai.addItem(loai);
            }
            loadTable(dao.getAll());
        });
    }

    private JPanel buildContent() {
        JButton btnTim = new JButton("Tim");
        JButton btnAll = new JButton("Tat ca");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        search.setOpaque(false);
        search.setBorder(BorderFactory.createEmptyBorder(0, 40, 8, 40));
        search.add(UI.blueLabel("Tim kiem (ten sach / tac gia):"));
        search.add(txtTim);
        search.add(btnTim);
        search.add(btnAll);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(UI.titlePanel("Danh Sach Sach"), BorderLayout.NORTH);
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

        UI.addField(form, 0, 0, "Ma Sach", txtMa);
        UI.addField(form, 0, 1, "Ten Sach", txtTen);
        UI.addField(form, 0, 2, "Tac Gia", txtTacGia);
        UI.addField(form, 2, 0, "Nam XB", txtNamXB);
        UI.addField(form, 2, 1, "So Luong", txtSoLuong);
        UI.addField(form, 2, 2, "Ma Loai", cboLoai);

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

    private void loadTable(List<Sach> list) {
        model.setRowCount(0);
        for (Sach s : list) {
            model.addRow(new Object[]{
                    s.getMaSach(), s.getTenSach(), s.getTacGia(),
                    s.getNamXB() == null ? "" : s.getNamXB(),
                    s.getSoLuong(), s.getMaLoai()});
        }
    }

    private void fillFormFromRow() {
        int r = table.getSelectedRow();
        if (r < 0) {
            return;
        }
        txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
        txtTen.setText(String.valueOf(model.getValueAt(r, 1)));
        txtTacGia.setText(String.valueOf(model.getValueAt(r, 2)));
        txtNamXB.setText(String.valueOf(model.getValueAt(r, 3)));
        txtSoLuong.setText(String.valueOf(model.getValueAt(r, 4)));
        cboLoai.setSelectedItem(String.valueOf(model.getValueAt(r, 5)));
    }

    private void clearForm() {
        table.clearSelection();
        txtMa.setText("");
        txtTen.setText("");
        txtTacGia.setText("");
        txtNamXB.setText("");
        txtSoLuong.setText("");
        if (cboLoai.getItemCount() > 0) {
            cboLoai.setSelectedIndex(0);
        }
        txtMa.requestFocus();
    }

    private Sach readForm() {
        String ma = txtMa.getText().trim();
        String ten = txtTen.getText().trim();
        String tg = txtTacGia.getText().trim();
        if (ma.isEmpty() || ten.isEmpty() || tg.isEmpty()) {
            throw new IllegalArgumentException("Ma sach, ten sach va tac gia khong duoc de trong!");
        }
        if (cboLoai.getSelectedItem() == null) {
            throw new IllegalArgumentException("Chua co ma loai de chon!");
        }
        Integer nam = null;
        String namText = txtNamXB.getText().trim();
        if (!namText.isEmpty()) {
            try {
                nam = Integer.valueOf(namText);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Nam XB phai la so nguyen!");
            }
            if (nam <= 0) {
                throw new IllegalArgumentException("Nam XB phai lon hon 0!");
            }
        }
        int sl;
        try {
            sl = Integer.parseInt(txtSoLuong.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("So luong phai la so nguyen!");
        }
        if (sl < 0) {
            throw new IllegalArgumentException("So luong khong duoc am!");
        }
        return new Sach(ma, ten, tg, nam, sl, (String) cboLoai.getSelectedItem());
    }

    private void them() {
        UI.run(this, () -> {
            Sach s = readForm();
            if (dao.findById(s.getMaSach()) != null) {
                UI.info(this, "Ma sach da ton tai!");
                return;
            }
            if (dao.insert(s)) {
                UI.info(this, "Them thanh cong!");
                loadTable(dao.getAll());
                clearForm();
            }
        });
    }

    private void sua() {
        UI.run(this, () -> {
            Sach s = readForm();
            if (dao.findById(s.getMaSach()) == null) {
                UI.info(this, "Khong tim thay ma sach can sua!");
                return;
            }
            if (dao.update(s)) {
                UI.info(this, "Sua thanh cong!");
                loadTable(dao.getAll());
                clearForm();
            }
        });
    }

    private void xoa() {
        String ma = txtMa.getText().trim();
        if (ma.isEmpty()) {
            UI.info(this, "Hay chon mot sach trong bang de xoa!");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Ban co chac muon xoa sach " + ma + "?",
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
                UI.info(this, "Khong tim thay sach can xoa!");
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                UI.info(this, "Khong the xoa: sach nay dang nam trong phieu muon.");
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