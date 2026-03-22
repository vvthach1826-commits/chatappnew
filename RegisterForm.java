package chatapp.ui;

import chatapp.database.AppDatabase;
import chatapp.model.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class RegisterForm extends JDialog {

    private JTextField    txtUser, txtName, txtEmail;
    private JPasswordField txtPass, txtConfirm;
    private JLabel        lblStatus;

    public RegisterForm(JFrame owner) {
        super(owner, "Đăng Ký Tài Khoản", true);
        setSize(440, 540);
        setLocationRelativeTo(owner);
        setResizable(false);
        build();
    }

    private void build() {
        JPanel root = new JPanel();
        root.setBackground(UITheme.FORM_WHITE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(25,40,25,40));

        JLabel ico = new JLabel("👤");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
        ico.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Tạo Tài Khoản");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UITheme.TEXT_DARK);
        title.setAlignmentX(CENTER_ALIGNMENT);

        root.add(ico);
        root.add(Box.createVerticalStrut(4));
        root.add(title);
        root.add(Box.createVerticalStrut(18));

        txtName  = addRow(root, "Họ và tên *");
        txtUser  = addRow(root, "Tên đăng nhập *");
        txtEmail = addRow(root, "Email");
        txtPass  = addPassRow(root, "Mật khẩu *");
        txtConfirm = addPassRow(root, "Xác nhận mật khẩu *");

        root.add(Box.createVerticalStrut(8));
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(UITheme.DANGER);
        lblStatus.setAlignmentX(CENTER_ALIGNMENT);
        root.add(lblStatus);
        root.add(Box.createVerticalStrut(6));

        JButton btnOk = UITheme.primaryBtn("✅  Đăng Ký");
        btnOk.addActionListener(e -> doRegister());
        root.add(btnOk);

        setContentPane(root);
    }

    private JTextField addRow(JPanel p, String label) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11)); l.setForeground(UITheme.TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField tf = UITheme.roundedField(36);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(tf); p.add(Box.createVerticalStrut(10));
        return tf;
    }

    private JPasswordField addPassRow(JPanel p, String label) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11)); l.setForeground(UITheme.TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPasswordField pf = new JPasswordField();
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pf.setBackground(UITheme.FORM_BG);
        pf.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundBorder(8, new Color(0xCCCCCC)), new EmptyBorder(5,10,5,10)));
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        pf.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(pf); p.add(Box.createVerticalStrut(10));
        return pf;
    }

    private void doRegister() {
        String name = txtName.getText().trim();
        String user = txtUser.getText().trim();
        String mail = txtEmail.getText().trim();
        String pass = new String(txtPass.getPassword());
        String conf = new String(txtConfirm.getPassword());

        if (name.isEmpty()||user.isEmpty()||pass.isEmpty()) {
            lblStatus.setText("⚠ Vui lòng điền các trường bắt buộc (*)"); return;
        }
        if (!pass.equals(conf)) {
            lblStatus.setText("❌ Mật khẩu xác nhận không khớp!"); return;
        }
        if (pass.length()<4) {
            lblStatus.setText("⚠ Mật khẩu tối thiểu 4 ký tự!"); return;
        }
        if (AppDatabase.get().usernameExists(user)) {
            lblStatus.setText("❌ Tên đăng nhập đã tồn tại!"); return;
        }

        User u = new User();
        u.setUsername(user); u.setPassword(pass);
        u.setDisplayName(name); u.setEmail(mail.isEmpty()?null:mail);

        if (AppDatabase.get().addUser(u)) {
            JOptionPane.showMessageDialog(this,"🎉 Đăng ký thành công!\nTài khoản: "+user,"Thành công",JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            lblStatus.setText("❌ Đăng ký thất bại! Thử lại.");
        }
    }
}
