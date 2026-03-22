package chatapp.ui;

import chatapp.database.AppDatabase;
import chatapp.model.Room;
import chatapp.model.User;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class RoomManagerForm extends JDialog {

    private JTable             table;
    private DefaultTableModel  model;
    private JTextField         txtName, txtDesc, txtSearch;
    private JLabel             lblStatus;
    private List<Room>         data;
    private final User         currentUser;

    public RoomManagerForm(JFrame parent, User user) {
        super(parent, "🏠 Quản Lý Phòng Chat", true);
        this.currentUser = user;
        setSize(820, 520); setLocationRelativeTo(parent); setResizable(true);
        build(); load();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBackground(new Color(0xF5F5F5)); root.setBorder(new EmptyBorder(14,14,14,14));

        // Top
        JPanel top = new JPanel(new BorderLayout(10,0)); top.setBackground(new Color(0xF5F5F5));
        JLabel title = new JLabel("🏠 Quản Lý Phòng Chat");
        title.setFont(new Font("Segoe UI",Font.BOLD,18)); title.setForeground(UITheme.TEXT_DARK);
        JPanel sRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,5,0)); sRow.setBackground(new Color(0xF5F5F5));
        txtSearch = new JTextField(16); txtSearch.setFont(new Font("Segoe UI",Font.PLAIN,13));
        JButton bS = UITheme.solidBtn("🔍",UITheme.PRIMARY);
        JButton bR = UITheme.solidBtn("🔄",UITheme.SUCCESS);
        bS.addActionListener(e->search()); bR.addActionListener(e->{ txtSearch.setText(""); load(); });
        sRow.add(txtSearch); sRow.add(bS); sRow.add(bR);
        top.add(title,BorderLayout.WEST); top.add(sRow,BorderLayout.EAST);

        // Table
        model = new DefaultTableModel(new String[]{"ID","Tên phòng","Mô tả","Người tạo"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(model);
        table.setFont(new Font("Segoe UI",Font.PLAIN,13)); table.setRowHeight(30);
        table.setSelectionBackground(new Color(0xE8E5FF));
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));
        table.getTableHeader().setBackground(UITheme.PRIMARY); table.getTableHeader().setForeground(Color.WHITE);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getSelectionModel().addListSelectionListener(e->{
            int r=table.getSelectedRow();
            if(r>=0&&data!=null&&r<data.size()){Room rm=data.get(r); txtName.setText(rm.getRoomName()); txtDesc.setText(rm.getDescription()!=null?rm.getDescription():"");}
        });
        JScrollPane sc = new JScrollPane(table); sc.setBorder(BorderFactory.createLineBorder(new Color(0xDDDDDD)));

        // Form
        JPanel form = new JPanel(); form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        form.setBorder(new CompoundBorder(BorderFactory.createLineBorder(new Color(0xDDDDDD)),new EmptyBorder(14,14,14,14)));
        form.setPreferredSize(new Dimension(230,0));

        JLabel fl = new JLabel("📋 Thông tin phòng"); fl.setFont(new Font("Segoe UI",Font.BOLD,13));
        fl.setForeground(UITheme.TEXT_DARK); fl.setAlignmentX(LEFT_ALIGNMENT);
        form.add(fl); form.add(Box.createVerticalStrut(10));

        form.add(fLabel("Tên phòng *")); txtName=fField(); form.add(txtName); form.add(Box.createVerticalStrut(8));
        form.add(fLabel("Mô tả")); txtDesc=fField(); form.add(txtDesc); form.add(Box.createVerticalGlue());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,sc,form);
        split.setDividerLocation(545); split.setBorder(null);

        // Buttons
        JPanel bRow = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)); bRow.setBackground(new Color(0xF5F5F5));
        JButton bAdd  = UITheme.solidBtn("➕ Thêm",UITheme.SUCCESS);
        JButton bSave = UITheme.solidBtn("💾 Lưu",UITheme.PRIMARY);
        JButton bDel  = UITheme.solidBtn("🗑 Xóa",UITheme.DANGER);
        JButton bClr  = UITheme.solidBtn("🧹 Xóa form",new Color(0x888888));
        bAdd.addActionListener(e->{ clear(); txtName.requestFocus(); });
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

    private void load(){
        data=AppDatabase.get().getAllRooms(); model.setRowCount(0);
        for(Room r:data) model.addRow(new Object[]{r.getId(),r.getRoomName(),r.getDescription(),r.getCreatedBy()});
    }

    private void search(){
        String kw=txtSearch.getText().trim().toLowerCase(); model.setRowCount(0);
        for(Room r:data) if(r.getRoomName().toLowerCase().contains(kw)||(r.getDescription()!=null&&r.getDescription().toLowerCase().contains(kw)))
            model.addRow(new Object[]{r.getId(),r.getRoomName(),r.getDescription(),r.getCreatedBy()});
        status("Tìm thấy "+model.getRowCount()+" phòng",UITheme.PRIMARY);
    }

    private void save(){
        String name=txtName.getText().trim();
        if(name.isEmpty()){status("⚠ Tên phòng không được để trống!",UITheme.DANGER);return;}
        int row=table.getSelectedRow();
        if(row>=0&&data!=null&&row<data.size()){
            Room r=data.get(row); r.setRoomName(name); r.setDescription(txtDesc.getText().trim());
            if(AppDatabase.get().updateRoom(r)){status("✅ Cập nhật thành công!",UITheme.SUCCESS);load();}
        } else {
            Room r=new Room(); r.setRoomName(name); r.setDescription(txtDesc.getText().trim());
            r.setCreatedBy(currentUser.getUsername());
            if(AppDatabase.get().addRoom(r)){status("✅ Thêm thành công!",UITheme.SUCCESS);load();clear();}
            else status("❌ Tên phòng đã tồn tại!",UITheme.DANGER);
        }
    }

    private void delete(){
        int row=table.getSelectedRow();
        if(row<0){status("⚠ Chọn phòng cần xóa!",UITheme.DANGER);return;}
        Room r=data.get(row);
        if(JOptionPane.showConfirmDialog(this,"Xóa phòng: "+r.getRoomName()+"?","Xác nhận",JOptionPane.YES_NO_OPTION)==0)
            if(AppDatabase.get().deleteRoom(r.getId())){status("✅ Đã xóa phòng!",UITheme.SUCCESS);load();clear();}
    }

    private void clear(){ txtName.setText(""); txtDesc.setText(""); table.clearSelection(); }
    private void status(String t,Color c){ lblStatus.setText(t); lblStatus.setForeground(c); }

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
