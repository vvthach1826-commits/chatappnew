package chatapp.ui;

import chatapp.database.AppDatabase;
import chatapp.model.User;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class UserManagerForm extends JDialog {

    private JTable             table;
    private DefaultTableModel  model;
    private JTextField         txtUser, txtName, txtEmail, txtPass, txtSearch;
    private JLabel             lblStatus;
    private List<User>         data;
    private final User         me;

    public UserManagerForm(JFrame parent, User me) {
        super(parent, "⚙ Quản Lý Người Dùng", true);
        this.me = me;
        setSize(920, 580); setLocationRelativeTo(parent); setResizable(true);
        build(); load();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBackground(new Color(0xF5F5F5)); root.setBorder(new EmptyBorder(14,14,14,14));

        // ── Top ──
        JPanel top = new JPanel(new BorderLayout(10,0)); top.setBackground(new Color(0xF5F5F5));
        JLabel title = new JLabel("👥 Quản Lý Người Dùng");
        title.setFont(new Font("Segoe UI",Font.BOLD,18)); title.setForeground(UITheme.TEXT_DARK);
        JPanel sRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,5,0)); sRow.setBackground(new Color(0xF5F5F5));
        txtSearch = new JTextField(18); txtSearch.setFont(new Font("Segoe UI",Font.PLAIN,13));
        JButton bS = UITheme.solidBtn("🔍",UITheme.PRIMARY);
        JButton bR = UITheme.solidBtn("🔄",UITheme.SUCCESS);
        bS.addActionListener(e->search()); bR.addActionListener(e->{ txtSearch.setText(""); load(); });
        sRow.add(new JLabel("Tìm kiếm:")); sRow.add(txtSearch); sRow.add(bS); sRow.add(bR);
        top.add(title,BorderLayout.WEST); top.add(sRow,BorderLayout.EAST);

        // ── Table ──
        model = new DefaultTableModel(new String[]{"ID","Username","Họ tên","Email","Trạng thái"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(model);
        table.setFont(new Font("Segoe UI",Font.PLAIN,13)); table.setRowHeight(30);
        table.setSelectionBackground(new Color(0xE8E5FF));
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));
        table.getTableHeader().setBackground(UITheme.PRIMARY); table.getTableHeader().setForeground(Color.WHITE);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getSelectionModel().addListSelectionListener(e->{
            int r=table.getSelectedRow();
            if(r>=0&&data!=null&&r<data.size()) fill(data.get(r));
        });
        JScrollPane sc = new JScrollPane(table); sc.setBorder(BorderFactory.createLineBorder(new Color(0xDDDDDD)));

        // ── Form panel ──
        JPanel form = new JPanel(); form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        form.setBorder(new CompoundBorder(BorderFactory.createLineBorder(new Color(0xDDDDDD)),new EmptyBorder(14,14,14,14)));
        form.setPreferredSize(new Dimension(260,0));

        JLabel fl = new JLabel("📝 Thông tin"); fl.setFont(new Font("Segoe UI",Font.BOLD,13));
        fl.setForeground(UITheme.TEXT_DARK); fl.setAlignmentX(LEFT_ALIGNMENT);
        form.add(fl); form.add(Box.createVerticalStrut(12));

        form.add(fLabel("Username *")); txtUser=fField(); form.add(txtUser); form.add(Box.createVerticalStrut(8));
        form.add(fLabel("Họ và tên *")); txtName=fField(); form.add(txtName); form.add(Box.createVerticalStrut(8));
        form.add(fLabel("Email")); txtEmail=fField(); form.add(txtEmail); form.add(Box.createVerticalStrut(8));
        form.add(fLabel("Mật khẩu (để trống=giữ nguyên)")); txtPass=fField(); form.add(txtPass);
        form.add(Box.createVerticalGlue());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,sc,form);
        split.setDividerLocation(600); split.setBorder(null);

        // ── Buttons ──
        JPanel bRow = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)); bRow.setBackground(new Color(0xF5F5F5));
        JButton bAdd  = UITheme.solidBtn("➕ Thêm",UITheme.SUCCESS);
        JButton bSave = UITheme.solidBtn("💾 Lưu",UITheme.PRIMARY);
        JButton bDel  = UITheme.solidBtn("🗑 Xóa",UITheme.DANGER);
        JButton bClr  = UITheme.solidBtn("🧹 Xóa form",new Color(0x888888));
        bAdd.addActionListener(e->{ clear(); txtUser.requestFocus(); });
        bSave.addActionListener(e->save());
        bDel.addActionListener(e->delete());
        bClr.addActionListener(e->clear());
        bRow.add(bAdd); bRow.add(bSave); bRow.add(bDel); bRow.add(bClr);

        lblStatus = new JLabel(" "); lblStatus.setFont(new Font("Segoe UI",Font.PLAIN,12)); lblStatus.setForeground(UITheme.SUCCESS);

        JPanel bot = new JPanel(new BorderLayout()); bot.setBackground(new Color(0xF5F5F5));
        bot.add(bRow,BorderLayout.WEST); bot.add(lblStatus,BorderLayout.EAST);

        root.add(top,BorderLayout.NORTH); root.add(split,BorderLayout.CENTER); root.add(bot,BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void load() {
        data = AppDatabase.get().getAllUsers();
        model.setRowCount(0);
        for (User u : data)
            model.addRow(new Object[]{u.getId(),u.getUsername(),u.getDisplayName(),u.getEmail(),u.getStatus()});
    }

    private void search() {
        String kw = txtSearch.getText().trim();
        if(kw.isEmpty()){load();return;}
        data = AppDatabase.get().searchUsers(kw);
        model.setRowCount(0);
        for (User u : data)
            model.addRow(new Object[]{u.getId(),u.getUsername(),u.getDisplayName(),u.getEmail(),u.getStatus()});
        status("🔍 Tìm thấy "+data.size()+" kết quả",UITheme.PRIMARY);
    }

    private void fill(User u) {
        txtUser.setText(u.getUsername()); txtName.setText(u.getDisplayName());
        txtEmail.setText(u.getEmail()!=null?u.getEmail():""); txtPass.setText("");
    }

    private void save() {
        String user=txtUser.getText().trim(), name=txtName.getText().trim();
        if(user.isEmpty()||name.isEmpty()){status("⚠ Nhập Username và Họ tên!",UITheme.DANGER);return;}
        int row=table.getSelectedRow();
        if(row>=0&&data!=null&&row<data.size()){
            User u=data.get(row); u.setDisplayName(name); u.setEmail(txtEmail.getText().trim());
            if(!txtPass.getText().trim().isEmpty()) u.setPassword(txtPass.getText().trim());
            if(AppDatabase.get().updateUser(u)){status("✅ Cập nhật thành công!",UITheme.SUCCESS);load();}
        } else {
            if(AppDatabase.get().usernameExists(user)){status("❌ Username đã tồn tại!",UITheme.DANGER);return;}
            User u=new User(); u.setUsername(user); u.setDisplayName(name);
            u.setEmail(txtEmail.getText().trim());
            u.setPassword(txtPass.getText().trim().isEmpty()?"123456":txtPass.getText().trim());
            if(AppDatabase.get().addUser(u)){status("✅ Thêm mới thành công!",UITheme.SUCCESS);load();clear();}
        }
    }

    private void delete() {
        int row=table.getSelectedRow();
        if(row<0){status("⚠ Chọn người dùng cần xóa!",UITheme.DANGER);return;}
        User u=data.get(row);
        if(u.getUsername().equals(me.getUsername())){status("❌ Không thể tự xóa tài khoản đang dùng!",UITheme.DANGER);return;}
        if(JOptionPane.showConfirmDialog(this,"Xóa: "+u.getDisplayName()+"?","Xác nhận",JOptionPane.YES_NO_OPTION)==0)
            if(AppDatabase.get().deleteUser(u.getId())){status("✅ Đã xóa!",UITheme.SUCCESS);load();clear();}
    }

    private void clear(){txtUser.setText("");txtName.setText("");txtEmail.setText("");txtPass.setText("");table.clearSelection();}
    private void status(String t,Color c){lblStatus.setText(t);lblStatus.setForeground(c);}

    private JLabel fLabel(String t){
        JLabel l=new JLabel(t); l.setFont(new Font("Segoe UI",Font.BOLD,11)); l.setForeground(new Color(0x555555));
        l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }
    private JTextField fField(){
        JTextField tf=new JTextField(); tf.setFont(new Font("Segoe UI",Font.PLAIN,13));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE,34)); tf.setAlignmentX(LEFT_ALIGNMENT);
        tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xDDDDDD)),new EmptyBorder(5,8,5,8)));
        return tf;
    }
}
