package desain;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;

public final class ThemeUtils {

    private static final Color PRIMARY_DARK = new Color(0, 87, 122);
    private static final Color PRIMARY = new Color(0, 141, 218);
    private static final Color ACCENT = new Color(46, 204, 113);
    private static final Color SURFACE = Color.WHITE;
    private static final Color TEXT_DARK = new Color(33, 37, 41);
    private static final Font BASE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 15);

    private ThemeUtils() {
    }

    public static void applyHospitalTheme(JFrame frame) {
        if (frame == null) {
            return;
        }
        styleContainer(frame.getContentPane());
    }

    /**
     * Memastikan logo/watermark berada di lapisan belakang agar tidak menutupi form dan tabel.
     * (Komponen dengan indeks z-order lebih tinggi di {@link Container} digambar lebih belakang.)
     */
    public static void sendWatermarkToBack(Container parent, Component watermark) {
        if (parent == null || watermark == null) {
            return;
        }
        if (watermark.getParent() != parent) {
            return;
        }
        int n = parent.getComponentCount();
        if (n <= 1) {
            return;
        }
        synchronized (parent.getTreeLock()) {
            parent.setComponentZOrder(watermark, n - 1);
        }
    }

    /**
     * Header strip + watermark ringan untuk jendela laporan (logo rumah sakit).
     */
    public static JPanel buildReportShell(String title, javax.swing.JScrollPane scroll, AbstractButton action) {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(SURFACE);
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        header.setBackground(SURFACE);
        java.net.URL logoUrl = ThemeUtils.class.getResource("/img/logo_nobackgorund.png");
        if (logoUrl != null) {
            ImageIcon raw = new ImageIcon(logoUrl);
            Image img = raw.getImage().getScaledInstance(52, 52, Image.SCALE_SMOOTH);
            header.add(new JLabel(new ImageIcon(img)));
        }
        JLabel t = new JLabel(title);
        t.setFont(TITLE_FONT);
        t.setForeground(TEXT_DARK);
        header.add(t);
        root.add(header, BorderLayout.NORTH);
        scroll.setPreferredSize(new Dimension(920, 400));
        root.add(scroll, BorderLayout.CENTER);
        if (action != null) {
            JPanel southStack = new JPanel(new BorderLayout(0, 10));
            southStack.setBackground(SURFACE);
            JLabel foot = new JLabel("<html><div style='font-size:11px;color:#444;width:880px;'>"
                    + "<p style='margin:0 0 6px 0;'><b>Mengetahui</b> &emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp; "
                    + "<b>Penanggung jawab</b></p>"
                    + "<p style='margin:0;'>(&nbsp; _________________________________ &nbsp;) &emsp; "
                    + "(&nbsp; _________________________________ &nbsp;)</p>"
                    + "<p style='margin:4px 0 0 0;font-size:10px;color:#666;'>Nama jelas &amp; stempel instansi &emsp;&emsp; Nama jelas &amp; TTD</p>"
                    + "</div></html>");
            foot.setHorizontalAlignment(JLabel.LEFT);
            southStack.add(foot, BorderLayout.NORTH);
            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEADING));
            btnRow.setBackground(SURFACE);
            btnRow.add(action);
            southStack.add(btnRow, BorderLayout.SOUTH);
            root.add(southStack, BorderLayout.SOUTH);
        }
        return root;
    }

    public static void centerLabelInParent(Container parent, JLabel label) {
        if (parent == null || label == null) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            int x = Math.max(0, (parent.getWidth() - label.getWidth()) / 2);
            label.setLocation(x, label.getY());
            label.setHorizontalAlignment(JLabel.CENTER);
        });
    }

    private static void styleContainer(Container container) {
        for (Component comp : container.getComponents()) {
            styleComponent(comp);
            if (comp instanceof Container) {
                styleContainer((Container) comp);
            }
        }
    }

    private static void styleComponent(Component comp) {
        if (comp instanceof JPanel) {
            JPanel panel = (JPanel) comp;
            Color bg = panel.getBackground();
            if (isDark(bg)) {
                panel.setBackground(PRIMARY_DARK);
            } else {
                panel.setBackground(SURFACE);
            }
        }

        if (comp instanceof JLabel) {
            JLabel label = (JLabel) comp;
            if (label.getFont() != null && label.getFont().getSize() >= 16) {
                label.setFont(TITLE_FONT);
            } else {
                label.setFont(BASE_FONT);
            }
            label.setOpaque(false);
            if (!isDark(label.getForeground())) {
                label.setForeground(TEXT_DARK);
            }
        }

        if (comp instanceof AbstractButton) {
            AbstractButton button = (AbstractButton) comp;
            if (button.isContentAreaFilled()) {
                button.setBackground(PRIMARY);
                button.setForeground(Color.WHITE);
                button.setFont(TITLE_FONT);
                button.setFocusPainted(false);
                button.setBorderPainted(false);
            }
        }

        if (comp instanceof JTextField) {
            JTextField field = (JTextField) comp;
            field.setBackground(Color.WHITE);
            field.setForeground(TEXT_DARK);
            field.setFont(BASE_FONT);
        }

        if (comp instanceof JTextArea) {
            JTextArea area = (JTextArea) comp;
            area.setBackground(Color.WHITE);
            area.setForeground(TEXT_DARK);
            area.setFont(BASE_FONT);
        }

        if (comp instanceof JComboBox) {
            JComboBox combo = (JComboBox) comp;
            combo.setBackground(Color.WHITE);
            combo.setForeground(TEXT_DARK);
            combo.setFont(BASE_FONT);
        }

        if (comp instanceof JTable) {
            JTable table = (JTable) comp;
            table.setBackground(Color.WHITE);
            table.setForeground(TEXT_DARK);
            table.setGridColor(new Color(224, 239, 255));
            table.setSelectionBackground(PRIMARY);
            table.setSelectionForeground(Color.WHITE);
            table.setRowHeight(24);
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                header.setBackground(PRIMARY_DARK);
                header.setForeground(Color.WHITE);
                header.setFont(TITLE_FONT);
            }
        }

        if (comp instanceof JScrollPane) {
            JScrollPane pane = (JScrollPane) comp;
            pane.getViewport().setBackground(Color.WHITE);
        }

        if (comp instanceof AbstractButton && ((AbstractButton) comp).getText() != null) {
            String text = ((AbstractButton) comp).getText().toLowerCase();
            if (text.contains("simpan") || text.contains("login") || text.contains("print")) {
                ((AbstractButton) comp).setBackground(ACCENT);
            }
        }
    }

    private static boolean isDark(Color c) {
        if (c == null) {
            return false;
        }
        int brightness = (c.getRed() * 299 + c.getGreen() * 587 + c.getBlue() * 114) / 1000;
        return brightness < 100;
    }
}
