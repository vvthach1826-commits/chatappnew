package chatapp.ui;

import chatapp.server.ChatServer;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ServerAdminForm extends JFrame {

    private JTextArea  logArea;
    private JButton    btnStart, btnStop;
    private JLabel     lblStatus, lblCount;
    private ChatServer server;
    private javax.swing.Timer statTimer;

    public ServerAdminForm() {
        super("Chat Server — Bảng Điều Khiển");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 560); setLocationRelativeTo(null);
        build();
        log("Chào mừng đến với Chat Server Admin!");
        log("Nhấn [Khởi động Server] để bắt đầu.");
        log("Tài khoản demo: admin/admin123 · alice/alice123 · bob/bob123");
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout(0,0));
        root.setBackground(new Color(0x1E1E1E));

        // ── Top bar ──
        JPanel top = new JPanel(new BorderLayout(12,0));
        top.setBackground(new Color(0x1A1A2E)); top.setBorder(new EmptyBorder(12,20,12,20));
        JLabel ico = new JLabel("🖥 Chat Server");
        ico.setFont(new Font("Segoe UI Emoji",Font.BOLD,20)); ico.setForeground(UITheme.DISCORD);
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0)); statusRow.setOpaque(false);
        lblCount  = new JLabel("Kết nối: 0"); lblCount.setFont(new Font("Segoe UI",Font.PLAIN,12)); lblCount.setForeground(UITheme.TEXT_MUTED);
        lblStatus = new JLabel("● OFFLINE"); lblStatus.setFont(new Font("Segoe UI",Font.BOLD,13)); lblStatus.setForeground(UITheme.DANGER);
        statusRow.add(lblCount); statusRow.add(lblStatus);
        top.add(ico,BorderLayout.WEST); top.add(statusRow,BorderLayout.EAST);

        // ── Info cards ──
        JPanel cards = new JPanel(new GridLayout(1,3,10,0));
        cards.setBackground(new Color(0x1E1E1E)); cards.setBorder(new EmptyBorder(10,15,10,15));
        cards.add(card("🌐 Host","localhost"));
        cards.add(card("🔌 Port",String.valueOf(ChatServer.PORT)));
        cards.add(card("⚡ Protocol","TCP Socket"));

        // ── Log area ──
        logArea = new JTextArea();
        logArea.setFont(new Font("Consolas",Font.PLAIN,12));
        logArea.setBackground(new Color(0x0D1117));
        logArea.setForeground(new Color(0x58A6FF));
        logArea.setEditable(false); logArea.setLineWrap(true);
        logArea.setBorder(new EmptyBorder(10,12,10,12));
        JScrollPane sc = new JScrollPane(logArea);
        sc.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0x333333)),
            "📋 Server Log", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI",Font.BOLD,11), UITheme.TEXT_MUTED));
        JPanel logWrap = new JPanel(new BorderLayout()); logWrap.setBackground(new Color(0x1E1E1E));
        logWrap.setBorder(new EmptyBorder(0,15,10,15)); logWrap.add(sc);

        // ── Controls ──
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.CENTER,10,8));
        ctrl.setBackground(new Color(0x2D2D2D));
        btnStart = ctrlBtn("▶  Khởi động",UITheme.SUCCESS);
        btnStop  = ctrlBtn("⏹  Dừng",UITheme.DANGER);
        JButton bClr   = ctrlBtn("🗑  Xóa log",new Color(0x555555));
        JButton bLogin = ctrlBtn("🔐  Mở Client",UITheme.DISCORD);
        btnStop.setEnabled(false);
        btnStart.addActionListener(e->startServer());
        btnStop.addActionListener(e->stopServer());
        bClr.addActionListener(e->logArea.setText(""));
        bLogin.addActionListener(e->new LoginForm().setVisible(true));
        ctrl.add(btnStart); ctrl.add(btnStop); ctrl.add(bClr); ctrl.add(bLogin);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(new Color(0x1E1E1E));
        center.add(cards,BorderLayout.NORTH); center.add(logWrap,BorderLayout.CENTER);

        root.add(top,BorderLayout.NORTH); root.add(center,BorderLayout.CENTER); root.add(ctrl,BorderLayout.SOUTH);
        setContentPane(root);

        statTimer = new javax.swing.Timer(2000,e->updateStats()); statTimer.start();
    }

    private void startServer() {
        server = new ChatServer();
        new Thread(()->server.start(),"ChatServer-Thread").start();
        btnStart.setEnabled(false); btnStop.setEnabled(true);
        lblStatus.setText("● ONLINE"); lblStatus.setForeground(UITheme.SUCCESS);
        log("✅ Server khởi động trên port " + ChatServer.PORT);
    }

    private void stopServer() {
        if(server!=null) server.stop();
        btnStart.setEnabled(true); btnStop.setEnabled(false);
        lblStatus.setText("● OFFLINE"); lblStatus.setForeground(UITheme.DANGER);
        log("⛔ Server đã dừng.");
    }

    private void updateStats() {
        if(server!=null) lblCount.setText("Kết nối: "+server.getClients().size());
    }

    private void log(String s) {
        SwingUtilities.invokeLater(()->{
            logArea.append("["+new SimpleDateFormat("HH:mm:ss").format(new Date())+"] "+s+"\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private JPanel card(String label, String value) {
        JPanel c = new JPanel(new GridLayout(2,1,0,3));
        c.setBackground(new Color(0x2D2D2D)); c.setBorder(new EmptyBorder(10,15,10,15));
        JLabel l = new JLabel(label); l.setFont(new Font("Segoe UI",Font.PLAIN,11)); l.setForeground(UITheme.TEXT_MUTED);
        JLabel v = new JLabel(value); v.setFont(new Font("Segoe UI",Font.BOLD,14)); v.setForeground(UITheme.WHITE);
        c.add(l); c.add(v); return c;
    }

    private JButton ctrlBtn(String t, Color bg) {
        JButton b = new JButton(t);
        b.setFont(new Font("Segoe UI",Font.BOLD,13)); b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setBorder(new EmptyBorder(9,18,9,18)); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
}
