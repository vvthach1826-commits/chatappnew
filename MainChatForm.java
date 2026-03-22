package chatapp.ui;

import chatapp.client.ChatClient;
import chatapp.database.AppDatabase;
import chatapp.model.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Timer;

public class MainChatForm extends JFrame {

    // ── State ────────────────────────────────────────────────────────────────
    private final User         currentUser;
    private final ChatClient   chatClient;
    private String             currentRoom       = "General";
    private String             currentPrivateUser = null;
    private boolean            isPrivateMode     = false;

    // ── UI components ─────────────────────────────────────────────────────────
    private JPanel     messagesPanel;
    private JScrollPane messagesScroll;
    private JTextField txtInput;
    private JLabel     lblChatTitle, lblChatSub;
    private JPanel     roomListPanel, friendListPanel, memberListPanel;
    private JTextField txtSearchSidebar;
    private Timer      refreshTimer;

    public MainChatForm(User user, ChatClient client) {
        super("Chat App — " + user.getDisplayName());
        this.currentUser = user;
        this.chatClient  = client;

        if (client != null && client.isConnected()) {
            client.login(user.getUsername(), user.getPassword());
        }

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);

        buildUI();
        loadRoomList();
        loadFriendList();
        loadMessages();
        loadMemberList();
        startAutoRefresh();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (refreshTimer != null) refreshTimer.cancel();
                if (client != null) client.logout();
                AppDatabase.get().updateStatus(user.getUsername(), "offline");
                new LoginForm().setVisible(true);
            }
        });
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BUILD UI
    // ═══════════════════════════════════════════════════════════════════════════
    private void buildUI() {
        JSplitPane sp1 = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildSidebar(), buildChatArea());
        sp1.setDividerLocation(255); sp1.setDividerSize(1); sp1.setBorder(null);

        JSplitPane sp2 = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sp1, buildMembersPanel());
        sp2.setDividerLocation(980); sp2.setDividerSize(1); sp2.setBorder(null);

        setContentPane(sp2);
    }

    // ── SIDEBAR ──────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.SIDEBAR_BG);
        p.setPreferredSize(new Dimension(255,0));

        // User info bar
        JPanel userBar = new JPanel(new BorderLayout(8,0));
        userBar.setBackground(new Color(0x292B2F));
        userBar.setBorder(new EmptyBorder(10,12,10,12));

        JLabel avt = new JLabel(emojiFor(currentUser.getDisplayName()));
        avt.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JPanel nameBox = new JPanel(); nameBox.setOpaque(false);
        nameBox.setLayout(new BoxLayout(nameBox, BoxLayout.Y_AXIS));
        JLabel n1 = new JLabel(currentUser.getDisplayName()); n1.setFont(new Font("Segoe UI",Font.BOLD,13)); n1.setForeground(UITheme.WHITE);
        JLabel n2 = new JLabel("@"+currentUser.getUsername()); n2.setFont(new Font("Segoe UI",Font.PLAIN,11)); n2.setForeground(UITheme.TEXT_MUTED);
        nameBox.add(n1); nameBox.add(n2);

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT,3,0)); acts.setOpaque(false);
        JButton bSet = iconBtn("⚙"); bSet.addActionListener(e -> new UserManagerForm(this, currentUser).setVisible(true));
        JButton bOut = iconBtn("🚪"); bOut.addActionListener(e -> logout());
        acts.add(bSet); acts.add(bOut);

        userBar.add(avt,BorderLayout.WEST); userBar.add(nameBox,BorderLayout.CENTER); userBar.add(acts,BorderLayout.EAST);

        // Search
        JPanel searchRow = new JPanel(new BorderLayout(4,0));
        searchRow.setBackground(UITheme.SIDEBAR_BG);
        searchRow.setBorder(new EmptyBorder(8,10,4,10));
        txtSearchSidebar = new JTextField();
        txtSearchSidebar.setBackground(UITheme.INPUT_BG); txtSearchSidebar.setForeground(UITheme.TEXT_LIGHT);
        txtSearchSidebar.setCaretColor(UITheme.WHITE); txtSearchSidebar.setFont(new Font("Segoe UI",Font.PLAIN,12));
        txtSearchSidebar.setBorder(new EmptyBorder(6,8,6,8));
        txtSearchSidebar.setToolTipText("Tìm kiếm...");
        txtSearchSidebar.addActionListener(e -> doSearch());
        JLabel sico = new JLabel("🔍 "); sico.setForeground(UITheme.TEXT_MUTED);
        searchRow.add(sico,BorderLayout.WEST); searchRow.add(txtSearchSidebar,BorderLayout.CENTER);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(UITheme.SIDEBAR_BG); tabs.setForeground(UITheme.TEXT_LIGHT);
        tabs.setFont(new Font("Segoe UI",Font.PLAIN,12));

        roomListPanel = new JPanel(); roomListPanel.setLayout(new BoxLayout(roomListPanel,BoxLayout.Y_AXIS));
        roomListPanel.setBackground(UITheme.SIDEBAR_BG);
        JScrollPane rs = new JScrollPane(roomListPanel); rs.setBorder(null);

        friendListPanel = new JPanel(); friendListPanel.setLayout(new BoxLayout(friendListPanel,BoxLayout.Y_AXIS));
        friendListPanel.setBackground(UITheme.SIDEBAR_BG);
        JScrollPane fs = new JScrollPane(friendListPanel); fs.setBorder(null);

        tabs.addTab("# Phòng",rs);
        tabs.addTab("👥 Bạn bè",fs);

        // Add room button
        JPanel addRow = new JPanel(new BorderLayout());
        addRow.setBackground(UITheme.SIDEBAR_BG); addRow.setBorder(new EmptyBorder(4,10,6,10));
        JButton bAdd = new JButton("+ Tạo phòng mới");
        bAdd.setFont(new Font("Segoe UI",Font.PLAIN,12)); bAdd.setForeground(UITheme.TEXT_MUTED);
        bAdd.setBackground(UITheme.SIDEBAR_BG); bAdd.setBorderPainted(false); bAdd.setFocusPainted(false);
        bAdd.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bAdd.addActionListener(e -> { new RoomManagerForm(this,currentUser).setVisible(true); loadRoomList(); });
        addRow.add(bAdd,BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout()); center.setBackground(UITheme.SIDEBAR_BG);
        center.add(searchRow,BorderLayout.NORTH); center.add(tabs,BorderLayout.CENTER); center.add(addRow,BorderLayout.SOUTH);

        p.add(userBar,BorderLayout.NORTH); p.add(center,BorderLayout.CENTER);
        return p;
    }

    // ── CHAT AREA ─────────────────────────────────────────────────────────────
    private JPanel buildChatArea() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.CHAT_BG);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout(10,0));
        topBar.setBackground(UITheme.SIDEBAR_SEC);
        topBar.setBorder(new EmptyBorder(11,16,11,16));

        JPanel titles = new JPanel(); titles.setOpaque(false); titles.setLayout(new BoxLayout(titles,BoxLayout.Y_AXIS));
        lblChatTitle = new JLabel("# General"); lblChatTitle.setFont(new Font("Segoe UI",Font.BOLD,16)); lblChatTitle.setForeground(UITheme.WHITE);
        lblChatSub   = new JLabel("Phòng chat chung"); lblChatSub.setFont(new Font("Segoe UI",Font.PLAIN,11)); lblChatSub.setForeground(UITheme.TEXT_MUTED);
        titles.add(lblChatTitle); titles.add(lblChatSub);

        JPanel topActs = new JPanel(new FlowLayout(FlowLayout.RIGHT,5,0)); topActs.setOpaque(false);
        JButton bSearch = iconBtn("🔍"); bSearch.addActionListener(e -> searchInChat());
        JButton bManage = iconBtn("⚙");  bManage.addActionListener(e -> { new RoomManagerForm(this,currentUser).setVisible(true); loadRoomList(); });
        topActs.add(bSearch); topActs.add(bManage);
        topBar.add(titles,BorderLayout.CENTER); topBar.add(topActs,BorderLayout.EAST);

        // Messages
        messagesPanel = new JPanel(); messagesPanel.setLayout(new BoxLayout(messagesPanel,BoxLayout.Y_AXIS));
        messagesPanel.setBackground(UITheme.CHAT_BG); messagesPanel.setBorder(new EmptyBorder(10,12,10,12));
        messagesScroll = new JScrollPane(messagesPanel); messagesScroll.setBorder(null);
        messagesScroll.getVerticalScrollBar().setUnitIncrement(20);

        // Input area
        JPanel inputArea = new JPanel(new BorderLayout(8,0));
        inputArea.setBackground(UITheme.SIDEBAR_SEC);
        inputArea.setBorder(new EmptyBorder(10,16,10,16));

        JPanel inputBox = new JPanel(new BorderLayout(6,0));
        inputBox.setBackground(UITheme.INPUT_BG);
        inputBox.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundBorder(10,UITheme.INPUT_BG), new EmptyBorder(8,12,8,8)));

        txtInput = new JTextField();
        txtInput.setBackground(UITheme.INPUT_BG); txtInput.setForeground(UITheme.TEXT_LIGHT);
        txtInput.setCaretColor(UITheme.WHITE); txtInput.setFont(new Font("Segoe UI",Font.PLAIN,13));
        txtInput.setBorder(null);

        JButton bSend = new JButton("Gửi ➤");
        bSend.setFont(new Font("Segoe UI",Font.BOLD,12));
        bSend.setBackground(UITheme.PRIMARY); bSend.setForeground(UITheme.WHITE);
        bSend.setBorder(new EmptyBorder(7,14,7,14)); bSend.setFocusPainted(false);
        bSend.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bSend.addActionListener(e -> sendMessage());
        txtInput.addActionListener(e -> sendMessage());

        inputBox.add(new JLabel("😊 "){{setForeground(UITheme.TEXT_MUTED);}},BorderLayout.WEST);
        inputBox.add(txtInput,BorderLayout.CENTER);
        inputArea.add(inputBox,BorderLayout.CENTER);
        inputArea.add(bSend,BorderLayout.EAST);

        p.add(topBar,BorderLayout.NORTH);
        p.add(messagesScroll,BorderLayout.CENTER);
        p.add(inputArea,BorderLayout.SOUTH);
        return p;
    }

    // ── MEMBERS PANEL ─────────────────────────────────────────────────────────
    private JPanel buildMembersPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.SIDEBAR_SEC);
        p.setPreferredSize(new Dimension(200,0));

        JLabel t = new JLabel("  Thành viên"); t.setFont(new Font("Segoe UI",Font.BOLD,12));
        t.setForeground(UITheme.TEXT_MUTED); t.setBorder(new EmptyBorder(12,12,8,12));

        memberListPanel = new JPanel(); memberListPanel.setLayout(new BoxLayout(memberListPanel,BoxLayout.Y_AXIS));
        memberListPanel.setBackground(UITheme.SIDEBAR_SEC);
        JScrollPane sc = new JScrollPane(memberListPanel); sc.setBorder(null);

        p.add(t,BorderLayout.NORTH); p.add(sc,BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DATA LOADERS
    // ═══════════════════════════════════════════════════════════════════════════
    private void loadRoomList() {
        roomListPanel.removeAll();
        roomListPanel.add(UITheme.sectionLabel("Phòng chat"));
        List<Room> rooms = AppDatabase.get().getAllRooms();
        for (Room r : rooms) roomListPanel.add(roomItem(r));
        roomListPanel.add(Box.createVerticalGlue());
        roomListPanel.revalidate(); roomListPanel.repaint();
    }

    private void loadFriendList() {
        friendListPanel.removeAll();
        friendListPanel.add(UITheme.sectionLabel("Người dùng"));
        List<User> users = AppDatabase.get().getAllUsers();
        for (User u : users) {
            if (!u.getUsername().equals(currentUser.getUsername()))
                friendListPanel.add(friendItem(u));
        }
        friendListPanel.add(Box.createVerticalGlue());
        friendListPanel.revalidate(); friendListPanel.repaint();
    }

    private void loadMessages() {
        List<Message> msgs = isPrivateMode
            ? AppDatabase.get().getPrivateMessages(currentUser.getUsername(), currentPrivateUser)
            : AppDatabase.get().getRoomMessages(currentRoom);

        messagesPanel.removeAll();
        for (Message m : msgs) renderBubble(m);
        messagesPanel.revalidate(); messagesPanel.repaint();
        scrollBottom();
    }

    private void loadMemberList() {
        memberListPanel.removeAll();
        memberListPanel.add(UITheme.sectionLabel("Online"));
        List<User> users = AppDatabase.get().getAllUsers();
        for (User u : users) {
            JPanel item = new JPanel(new BorderLayout(6,0));
            item.setBackground(UITheme.SIDEBAR_SEC); item.setBorder(new EmptyBorder(5,12,5,12));
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE,36));
            JLabel dot = new JLabel("●"); dot.setFont(new Font("Arial",Font.PLAIN,9)); dot.setForeground(UITheme.statusColor(u.getStatus()));
            JLabel name = new JLabel(u.getDisplayName()); name.setFont(new Font("Segoe UI",Font.PLAIN,12)); name.setForeground(UITheme.TEXT_LIGHT);
            item.add(dot,BorderLayout.WEST); item.add(name,BorderLayout.CENTER);
            memberListPanel.add(item);
        }
        memberListPanel.revalidate(); memberListPanel.repaint();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  RENDER MESSAGE BUBBLE
    // ═══════════════════════════════════════════════════════════════════════════
    private void renderBubble(Message msg) {
        boolean self = currentUser.getUsername().equals(msg.getSenderUsername());
        String time = msg.getSentAt() != null ? new SimpleDateFormat("HH:mm").format(msg.getSentAt()) : "";
        String senderName = msg.getSenderDisplayName() != null ? msg.getSenderDisplayName() : msg.getSenderUsername();

        JPanel row = new JPanel(new BorderLayout(8,0));
        row.setBackground(UITheme.CHAT_BG);
        row.setBorder(new EmptyBorder(3,5,3,5));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel avt = new JLabel(emojiFor(senderName));
        avt.setFont(new Font("Segoe UI Emoji",Font.PLAIN,22));
        avt.setVerticalAlignment(SwingConstants.TOP);

        JPanel content = new JPanel(); content.setOpaque(false);
        content.setLayout(new BoxLayout(content,BoxLayout.Y_AXIS));

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0)); header.setOpaque(false);
        JLabel nLbl = new JLabel(self?"Bạn":senderName);
        nLbl.setFont(new Font("Segoe UI",Font.BOLD,12));
        nLbl.setForeground(self ? UITheme.DISCORD : UITheme.SUCCESS);
        JLabel tLbl = new JLabel(time);
        tLbl.setFont(new Font("Segoe UI",Font.PLAIN,10)); tLbl.setForeground(UITheme.TEXT_MUTED);
        header.add(nLbl); header.add(tLbl);

        // Bubble
        Color bgColor = self ? UITheme.MSG_SELF : UITheme.MSG_OTHER;
        JTextArea ta = new JTextArea(msg.getContent());
        ta.setFont(new Font("Segoe UI",Font.PLAIN,13));
        ta.setForeground(UITheme.TEXT_LIGHT);
        ta.setBackground(bgColor);
        ta.setLineWrap(true); ta.setWrapStyleWord(true); ta.setEditable(false); ta.setOpaque(true);
        ta.setBorder(new EmptyBorder(7,10,7,10));

        JPanel bubble = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor); g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
            }
        };
        bubble.setOpaque(false); bubble.add(ta,BorderLayout.CENTER);
        bubble.setMaximumSize(new Dimension(520,Integer.MAX_VALUE));

        // Context menu
        MouseAdapter ctx = new MouseAdapter() {
            public void mousePressed(MouseEvent e)  { if(e.isPopupTrigger()) showCtx(e,msg); }
            public void mouseReleased(MouseEvent e) { if(e.isPopupTrigger()) showCtx(e,msg); }
        };
        bubble.addMouseListener(ctx); ta.addMouseListener(ctx);

        content.add(header); content.add(Box.createVerticalStrut(2)); content.add(bubble);

        if (self) { row.add(content,BorderLayout.CENTER); row.add(avt,BorderLayout.EAST); }
        else       { row.add(avt,BorderLayout.WEST);      row.add(content,BorderLayout.CENTER); }

        messagesPanel.add(row);
        messagesPanel.add(Box.createVerticalStrut(2));
    }

    private void showCtx(MouseEvent e, Message msg) {
        JPopupMenu m = new JPopupMenu();
        if (currentUser.getUsername().equals(msg.getSenderUsername())) {
            JMenuItem edit = new JMenuItem("✏ Sửa tin nhắn");
            edit.addActionListener(ae -> {
                String nc = JOptionPane.showInputDialog(this,"Sửa tin nhắn:",msg.getContent());
                if (nc!=null && !nc.trim().isEmpty()) {
                    if (AppDatabase.get().editMessage(msg.getId(),nc.trim(),currentUser.getUsername()))
                        loadMessages();
                }
            });
            JMenuItem del = new JMenuItem("🗑 Xóa tin nhắn");
            del.addActionListener(ae -> {
                if (JOptionPane.showConfirmDialog(this,"Xóa tin nhắn này?","Xác nhận",JOptionPane.YES_NO_OPTION)==0) {
                    if (AppDatabase.get().deleteMessage(msg.getId(),currentUser.getUsername()))
                        loadMessages();
                }
            });
            m.add(edit); m.add(del);
        }
        JMenuItem copy = new JMenuItem("📋 Sao chép");
        copy.addActionListener(ae -> Toolkit.getDefaultToolkit().getSystemClipboard()
            .setContents(new java.awt.datatransfer.StringSelection(msg.getContent()),null));
        m.add(copy);
        m.show(e.getComponent(),e.getX(),e.getY());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ACTIONS
    // ═══════════════════════════════════════════════════════════════════════════
    private void sendMessage() {
        String text = txtInput.getText().trim();
        if (text.isEmpty()) return;

        Message msg = new Message(currentUser.getUsername(), currentUser.getDisplayName(),
                                  isPrivateMode ? null : currentRoom, text);
        if (isPrivateMode) msg.setReceiverUsername(currentPrivateUser);

        AppDatabase.get().sendMessage(msg);

        if (chatClient != null && chatClient.isConnected()) {
            if (isPrivateMode) chatClient.sendPrivate(currentPrivateUser, text);
            else chatClient.sendRoom(currentRoom, text);
        }

        txtInput.setText("");
        loadMessages();
    }

    private void searchInChat() {
        String kw = JOptionPane.showInputDialog(this,"Từ khóa tìm kiếm:","");
        if (kw==null||kw.trim().isEmpty()) return;
        List<Message> found = AppDatabase.get().searchMessages(kw.trim(), currentRoom);
        if (found.isEmpty()) { JOptionPane.showMessageDialog(this,"Không tìm thấy: "+kw); return; }
        messagesPanel.removeAll();
        for (Message m : found) renderBubble(m);
        messagesPanel.revalidate(); messagesPanel.repaint();
        lblChatSub.setText("🔍 Kết quả: "+found.size()+" tin nhắn cho \""+kw+"\"");
    }

    private void doSearch() {
        String kw = txtSearchSidebar.getText().trim();
        if (kw.isEmpty()) { loadRoomList(); loadFriendList(); return; }
        friendListPanel.removeAll();
        friendListPanel.add(UITheme.sectionLabel("Kết quả"));
        AppDatabase.get().searchUsers(kw).forEach(u -> friendListPanel.add(friendItem(u)));
        friendListPanel.revalidate(); friendListPanel.repaint();
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this,"Đăng xuất?","",JOptionPane.YES_NO_OPTION)==0) {
            if (refreshTimer!=null) refreshTimer.cancel();
            if (chatClient!=null) chatClient.logout();
            AppDatabase.get().updateStatus(currentUser.getUsername(),"offline");
            dispose();
            new LoginForm().setVisible(true);
        }
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(true);
        refreshTimer.scheduleAtFixedRate(new TimerTask(){
            public void run() {
                SwingUtilities.invokeLater(()-> loadMemberList());
            }
        }, 5000, 5000);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SIDEBAR ITEMS
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel roomItem(Room r) {
        boolean sel = !isPrivateMode && r.getRoomName().equals(currentRoom);
        JPanel p = new JPanel(new BorderLayout(6,0)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(sel ? new Color(0x4F545C) : UITheme.SIDEBAR_BG); g.fillRect(0,0,getWidth(),getHeight());
            }
        };
        p.setBorder(new EmptyBorder(7,12,7,12));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));

        JLabel lbl = new JLabel("# " + r.getRoomName());
        lbl.setFont(new Font("Segoe UI",Font.PLAIN,13));
        lbl.setForeground(sel ? UITheme.WHITE : UITheme.TEXT_MUTED);
        p.add(lbl,BorderLayout.CENTER);

        p.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e) {
                isPrivateMode=false; currentRoom=r.getRoomName();
                lblChatTitle.setText("# "+r.getRoomName());
                lblChatSub.setText(r.getDescription()!=null?r.getDescription():"");
                loadMessages(); loadRoomList(); loadMemberList();
            }
            public void mouseEntered(MouseEvent e){ p.setBackground(new Color(0x4F545C)); p.repaint(); }
            public void mouseExited(MouseEvent e) { p.repaint(); }
        });
        return p;
    }

    private JPanel friendItem(User u) {
        JPanel p = new JPanel(new BorderLayout(6,0));
        p.setBackground(UITheme.SIDEBAR_BG);
        p.setBorder(new EmptyBorder(6,12,6,12));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));

        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Arial",Font.PLAIN,9)); dot.setForeground(UITheme.statusColor(u.getStatus()));
        JLabel name = new JLabel(u.getDisplayName());
        name.setFont(new Font("Segoe UI",Font.PLAIN,13)); name.setForeground(UITheme.TEXT_LIGHT);
        p.add(dot,BorderLayout.WEST); p.add(name,BorderLayout.CENTER);

        p.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e) {
                isPrivateMode=true; currentPrivateUser=u.getUsername();
                lblChatTitle.setText("💬 "+u.getDisplayName());
                lblChatSub.setText("Tin nhắn riêng • " + statusText(u.getStatus()));
                loadMessages();
                memberListPanel.removeAll(); memberListPanel.revalidate();
            }
            public void mouseEntered(MouseEvent e){ p.setBackground(new Color(0x4F545C)); }
            public void mouseExited(MouseEvent e) { p.setBackground(UITheme.SIDEBAR_BG); }
        });
        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════════════════════
    private JButton iconBtn(String icon) {
        JButton b = new JButton(icon);
        b.setFont(new Font("Segoe UI Emoji",Font.PLAIN,14));
        b.setForeground(UITheme.TEXT_MUTED);
        b.setBackground(null); b.setBorderPainted(false); b.setContentAreaFilled(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ b.setForeground(UITheme.WHITE); }
            public void mouseExited(MouseEvent e) { b.setForeground(UITheme.TEXT_MUTED); }
        });
        return b;
    }

    private void scrollBottom() {
        SwingUtilities.invokeLater(()-> messagesScroll.getVerticalScrollBar()
            .setValue(messagesScroll.getVerticalScrollBar().getMaximum()));
    }

    private String emojiFor(String name) {
        String[] e = {"😊","😎","🦁","🐱","🦊","🐻","🐼","🐨","🐯","🦄","🍀","⭐"};
        return name==null?e[0]:e[Math.abs(name.hashCode())%e.length];
    }

    private String statusText(String s) {
        if ("online".equals(s)) return "🟢 Online";
        if ("busy".equals(s))   return "🟡 Bận";
        return "⚫ Offline";
    }
}
