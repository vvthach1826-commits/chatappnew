package chatapp.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/** Màu sắc và helper dùng chung toàn bộ UI */
public final class UITheme {

    // Dark theme (chat area)
    public static final Color SIDEBAR_BG  = new Color(0x2F3136);
    public static final Color SIDEBAR_SEC = new Color(0x36393F);
    public static final Color CHAT_BG     = new Color(0x36393F);
    public static final Color INPUT_BG    = new Color(0x40444B);
    public static final Color MSG_SELF    = new Color(0x4A5568);
    public static final Color MSG_OTHER   = new Color(0x40444B);

    // Accent
    public static final Color PRIMARY     = new Color(0x5B4FCF);
    public static final Color PRIMARY_DK  = new Color(0x3D35A8);
    public static final Color DISCORD     = new Color(0x7289DA);
    public static final Color SUCCESS     = new Color(0x43B581);
    public static final Color DANGER      = new Color(0xFF6B6B);
    public static final Color WARNING     = new Color(0xFAA61A);

    // Text
    public static final Color WHITE       = Color.WHITE;
    public static final Color TEXT_LIGHT  = new Color(0xDCDDDE);
    public static final Color TEXT_MUTED  = new Color(0x72767D);
    public static final Color TEXT_DARK   = new Color(0x2D2D2D);
    public static final Color TEXT_GRAY   = new Color(0x888888);

    // Light (forms)
    public static final Color FORM_BG     = new Color(0xF0F2F8);
    public static final Color FORM_WHITE  = Color.WHITE;

    private UITheme() {}

    public static JButton primaryBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() || getModel().isPressed() ? PRIMARY_DK : PRIMARY);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                g2.setColor(WHITE); g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent())/2-2);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setForeground(WHITE);
        b.setPreferredSize(new Dimension(200,42)); b.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton solidBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg); b.setForeground(WHITE);
        b.setBorder(new EmptyBorder(7,14,7,14)); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JTextField roundedField(int height) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(FORM_BG);
        tf.setForeground(TEXT_DARK);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(8, new Color(0xCCCCCC)),
            new EmptyBorder(6,10,6,10)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        tf.setPreferredSize(new Dimension(200, height));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    public static JLabel sectionLabel(String text) {
        JLabel l = new JLabel("  " + text.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(TEXT_MUTED);
        l.setBorder(new EmptyBorder(10,0,4,0));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        return l;
    }

    public static Color statusColor(String s) {
        if ("online".equals(s)) return SUCCESS;
        if ("busy".equals(s))   return WARNING;
        return TEXT_MUTED;
    }

    /** Rounded border */
    public static class RoundBorder extends AbstractBorder {
        private final int r; private final Color c;
        public RoundBorder(int r, Color c) { this.r=r; this.c=c; }
        @Override public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c); g2.drawRoundRect(x,y,w-1,h-1,r,r);
        }
        @Override public Insets getBorderInsets(Component c){ return new Insets(4,8,4,8); }
    }
}
