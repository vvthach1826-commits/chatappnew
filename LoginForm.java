package chatapp.ui;

import chatapp.client.ChatClient;
import chatapp.database.AppDatabase;
import chatapp.model.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginForm extends JFrame {

    private JTextField    txtUser;
    private JPasswordField txtPass;
    private JLabel        lblStatus;
    private JButton       btnLogin;

    public LoginForm() {
        super("Chat App — Đăng Nhập");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        build();
    }

    private void build() {
        JPanel root = new JPanel(new GridLayout(1,2));
        root.add(leftPanel());
        root.add(rightPanel());
        setContentPane(root);
    }

    // ── Left gradient panel ──────────────────────────────────────────────────
    private JPanel leftPanel() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0, UITheme.PRIMARY, getWidth(), getHeight(), new Color(0x9C27B0)));
                g2.fillRect(0,0,getWidth(),getHeight());
                // decorative circles
                g2.setColor(new Color(255,255,255,20));
                g2.fillOval(-80,-80,320,320);
                g2.fillOval(getWidth()-140,getHeight()-140,320,320);
            }
        };
        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel ico = new JLabel("💬");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 68));
        ico.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Chat App");
        title.setFont(new Font("Segoe UI", Font.BOLD, 34));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("<html><center>Kết nối — Chia sẻ — Vui vẻ</center></html>");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(new Color(255,255,255,200));
        sub.setAlignmentX(CENTER_ALIGNMENT);

        inner.add(ico);
        inner.add(Box.createVerticalStrut(8));
        inner.add(title);
        inner.add(Box.createVerticalStrut(8));
        inner.add(sub);
        p.add(inner);
        return p;
    }

    // ── Right form panel ─────────────────────────────────────────────────────
    private JPanel rightPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.FORM_WHITE);

        JPanel form = new JPanel();
        form.setBackground(UITheme.FORM_WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(15,50,15,50));

        // Title
        JLabel h1 = new JLabel("Đăng Nhập");
        h1.setFont(new Font("Segoe UI", Font.BOLD, 26));
        h1.setForeground(UITheme.TEXT_DARK);
        h1.setAlignmentX(CENTER_ALIGNMENT);

        JLabel h2 = new JLabel("Chào mừng trở lại! 👋");
        h2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        h2.setForeground(UITheme.TEXT_GRAY);
        h2.setAlignmentX(CENTER_ALIGNMENT);

        form.add(h1);
        form.add(Box.createVerticalStrut(4));
        form.add(h2);
        form.add(Box.createVerticalStrut(28));

        // Fields
        form.add(fldLabel("Tên đăng nhập"));
        form.add(Box.createVerticalStrut(5));
        txtUser = UITheme.roundedField(42);
        form.add(txtUser);
        form.add(Box.createVerticalStrut(14));

        form.add(fldLabel("Mật khẩu"));
        form.add(Box.createVerticalStrut(5));
        txtPass = new JPasswordField();
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPass.setBackground(UITheme.FORM_BG);
        txtPass.setForeground(UITheme.TEXT_DARK);
        txtPass.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundBorder(8, new Color(0xCCCCCC)),
            new EmptyBorder(6,10,6,10)));
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtPass.setPreferredSize(new Dimension(200, 42));
        txtPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(txtPass);
        form.add(Box.createVerticalStrut(20));

        // Status
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(UITheme.DANGER);
        lblStatus.setAlignmentX(CENTER_ALIGNMENT);
        form.add(lblStatus);
        form.add(Box.createVerticalStrut(6));

        // Login button
        btnLogin = UITheme.primaryBtn("🔐  Đăng Nhập");
        form.add(btnLogin);
        form.add(Box.createVerticalStrut(10));

        // Register button
        JButton btnReg = new JButton("✨  Tạo tài khoản mới") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()?new Color(0xEEEBFF):UITheme.FORM_BG);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                g2.setColor(UITheme.PRIMARY); g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                g2.setFont(getFont()); FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent())/2-2);
            }
        };
        btnReg.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnReg.setForeground(UITheme.PRIMARY);
        btnReg.setContentAreaFilled(false); btnReg.setBorderPainted(false); btnReg.setFocusPainted(false);
        btnReg.setMaximumSize(new Dimension(Integer.MAX_VALUE,42)); btnReg.setAlignmentX(LEFT_ALIGNMENT);
        btnReg.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        form.add(btnReg);
        form.add(Box.createVerticalStrut(16));

        // Hint
        boolean demo = !AppDatabase.get().isUsingRealDB();
        JLabel hint = new JLabel(demo ? "⚡ Chạy chế độ Demo (không cần SQL Server)" : "✅ Đã kết nối SQL Server");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(demo ? UITheme.WARNING : UITheme.SUCCESS);
        hint.setAlignmentX(CENTER_ALIGNMENT);
        form.add(hint);

        p.add(form);

        // Events
        btnLogin.addActionListener(e -> doLogin());
        btnReg.addActionListener(e -> new RegisterForm(this).setVisible(true));
        KeyAdapter enter = new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if(e.getKeyCode()==KeyEvent.VK_ENTER) doLogin(); }
        };
        txtUser.addKeyListener(enter);
        txtPass.addKeyListener(enter);

        return p;
    }

    private JLabel fldLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UITheme.TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void doLogin() {
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword()).trim();
        if (u.isEmpty()||p.isEmpty()) { lblStatus.setText("⚠ Nhập đủ thông tin!"); return; }

        btnLogin.setEnabled(false);
        lblStatus.setText("⏳ Đang kiểm tra...");

        new SwingWorker<User,Void>() {
            @Override protected User doInBackground() { return AppDatabase.get().login(u,p); }
            @Override protected void done() {
                try {
                    User usr = get();
                    if (usr==null) {
                        lblStatus.setText("❌ Sai tên đăng nhập hoặc mật khẩu!");
                        btnLogin.setEnabled(true);
                    } else {
                        ChatClient client = new ChatClient(null);
                        client.connect(); // try server, ok if fails
                        MainChatForm chat = new MainChatForm(usr, client);
                        chat.setVisible(true);
                        dispose();
                    }
                } catch (Exception ex) {
                    lblStatus.setText("❌ Lỗi: " + ex.getMessage());
                    btnLogin.setEnabled(true);
                }
            }
        }.execute();
    }
}
