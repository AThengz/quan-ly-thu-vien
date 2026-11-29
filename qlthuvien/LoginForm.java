package qlthuvien;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    private final NhanVienDAO dao = new NhanVienDAO();
    private final JTextField txtMaNV = new JTextField(16);
    private final JPasswordField txtMatKhau = new JPasswordField(16);

    public LoginForm() {
        setTitle("Dang nhap - Quan ly thu vien");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        UI.addField(form, 0, 0, "Ma Nhan Vien", txtMaNV);
        UI.addField(form, 0, 1, "Mat Khau", txtMatKhau);

        JButton btnLogin = UI.actionButton("Login", Icons.check(26));
        JButton btnExit = UI.actionButton("Exit", Icons.delete(26));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttons.setOpaque(false);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        buttons.add(btnLogin);
        buttons.add(btnExit);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UI.BG);
        root.add(UI.banner("QUAN LY THU VIEN", "Dang nhap he thong"), BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);

        btnLogin.addActionListener(e -> dangNhap());
        txtMatKhau.addActionListener(e -> dangNhap());
        btnExit.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnLogin);

        pack();
        setLocationRelativeTo(null);
    }

    private void dangNhap() {
        String ma = txtMaNV.getText().trim();
        String mk = new String(txtMatKhau.getPassword());
        if (ma.isEmpty() || mk.isEmpty()) {
            UI.info(this, "Vui long nhap ma nhan vien va mat khau!");
            return;
        }
        UI.run(this, () -> {
            NhanVien nv = dao.login(ma, mk);
            if (nv == null) {
                JOptionPane.showMessageDialog(this, "Sai ma nhan vien hoac mat khau!",
                        "Dang nhap that bai", JOptionPane.ERROR_MESSAGE);
                txtMatKhau.setText("");
                return;
            }
            new SachForm(nv).setVisible(true);
            dispose();
        });
    }

    public static void main(String[] args) {
        UI.setupLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}