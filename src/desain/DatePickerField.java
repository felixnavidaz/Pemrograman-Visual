package desain;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Kolom tanggal dengan tombol kalender; teks tetap bisa diedit (mis. jam manual).
 * Format tanggal dari kalender: yyyy-MM-dd; bagian jam di teks lama dipertahankan jika ada.
 */
public final class DatePickerField extends JPanel {

    private static final String[] WEEK_HEADERS = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};

    private final JTextField textField;
    private final JButton calendarButton;

    public DatePickerField() {
        super(new BorderLayout(4, 0));
        setOpaque(false);
        textField = new JTextField();
        textField.setToolTipText("Format: yyyy-MM-dd atau yyyy-MM-dd HH:mm:ss — klik … untuk kalender");
        calendarButton = new JButton("…");
        calendarButton.setFocusable(false);
        calendarButton.setToolTipText("Buka kalender");
        calendarButton.setMargin(new Insets(2, 6, 2, 6));
        calendarButton.setPreferredSize(new Dimension(30, 24));
        calendarButton.addActionListener(e -> openCalendarDialog());
        add(textField, BorderLayout.CENTER);
        add(calendarButton, BorderLayout.EAST);
        setPreferredSize(new Dimension(200, 32));
        setMinimumSize(new Dimension(160, 28));
    }

    public String getText() {
        return textField.getText();
    }

    public void setText(String t) {
        textField.setText(t != null ? t : "");
    }

    public void setEditable(boolean e) {
        textField.setEditable(e);
    }

    public boolean isEditable() {
        return textField.isEditable();
    }

    public JTextField getTextField() {
        return textField;
    }

    private Calendar parseFieldToCalendar() {
        Calendar c = Calendar.getInstance();
        String t = textField.getText().trim();
        if (t.length() >= 10) {
            try {
                String d = t.substring(0, 10);
                java.sql.Date sqlD = java.sql.Date.valueOf(d);
                c.setTimeInMillis(sqlD.getTime());
            } catch (Exception ignored) {
                // keep today
            }
        }
        return c;
    }

    private void applySelection(Calendar selectedDay) {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        String datePart = df.format(selectedDay.getTime());
        String old = textField.getText().trim();
        String tail = "";
        if (old.length() > 10) {
            char sep = old.charAt(10);
            if (sep == ' ' || sep == 'T') {
                tail = old.substring(10);
            }
        }
        textField.setText(datePart + tail);
    }

    private void openCalendarDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Pilih tanggal", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        final Calendar view = parseFieldToCalendar();
        view.set(Calendar.HOUR_OF_DAY, 0);
        view.set(Calendar.MINUTE, 0);
        view.set(Calendar.SECOND, 0);
        view.set(Calendar.MILLISECOND, 0);

        JLabel title = new JLabel(" ", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));

        JPanel dayGrid = new JPanel(new GridLayout(0, 7, 4, 4));

        JButton prevY = new JButton("«");
        JButton prevM = new JButton("<");
        JButton nextM = new JButton(">");
        JButton nextY = new JButton("»");
        prevY.setToolTipText("Tahun sebelumnya");
        prevM.setToolTipText("Bulan sebelumnya");
        nextM.setToolTipText("Bulan berikutnya");
        nextY.setToolTipText("Tahun berikutnya");

        Runnable refresh = () -> refreshMonthGrid(view, title, dayGrid, dlg);

        prevY.addActionListener(e -> {
            view.add(Calendar.YEAR, -1);
            refresh.run();
        });
        prevM.addActionListener(e -> {
            view.add(Calendar.MONTH, -1);
            refresh.run();
        });
        nextM.addActionListener(e -> {
            view.add(Calendar.MONTH, 1);
            refresh.run();
        });
        nextY.addActionListener(e -> {
            view.add(Calendar.YEAR, 1);
            refresh.run();
        });

        JPanel nav = new JPanel(new BorderLayout(8, 0));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        left.add(prevY);
        left.add(prevM);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        right.add(nextM);
        right.add(nextY);
        nav.add(left, BorderLayout.WEST);
        nav.add(title, BorderLayout.CENTER);
        nav.add(right, BorderLayout.EAST);

        JButton today = new JButton("Hari ini");
        today.addActionListener(e -> {
            Calendar now = Calendar.getInstance();
            applySelection(now);
            dlg.dispose();
        });
        JButton close = new JButton("Tutup");
        close.addActionListener(e -> dlg.dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        south.add(today);
        south.add(close);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        content.add(nav, BorderLayout.NORTH);
        content.add(dayGrid, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);
        dlg.setContentPane(content);

        refresh.run();
        dlg.pack();
        dlg.setMinimumSize(dlg.getPreferredSize());
        dlg.setLocationRelativeTo(owner != null ? owner : this);
        dlg.setVisible(true);
    }

    private void refreshMonthGrid(Calendar monthCal, JLabel title, JPanel dayGrid, JDialog dlg) {
        dayGrid.removeAll();
        for (String h : WEEK_HEADERS) {
            JLabel lab = new JLabel(h, SwingConstants.CENTER);
            lab.setFont(lab.getFont().deriveFont(Font.BOLD));
            dayGrid.add(lab);
        }

        Calendar first = (Calendar) monthCal.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);
        int dow = first.get(Calendar.DAY_OF_WEEK);
        int skip = (dow - Calendar.MONDAY + 7) % 7;
        for (int i = 0; i < skip; i++) {
            dayGrid.add(new JPanel());
        }

        int maxDay = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH);
        for (int d = 1; d <= maxDay; d++) {
            JButton b = new JButton(String.valueOf(d));
            b.setMargin(new Insets(4, 4, 4, 4));
            final int day = d;
            b.addActionListener(e -> {
                Calendar sel = (Calendar) monthCal.clone();
                sel.set(Calendar.DAY_OF_MONTH, day);
                applySelection(sel);
                dlg.dispose();
            });
            dayGrid.add(b);
        }

        while (dayGrid.getComponentCount() % 7 != 0) {
            dayGrid.add(new JPanel());
        }

        SimpleDateFormat titleFmt = new SimpleDateFormat("MMMM yyyy", new Locale("id", "ID"));
        title.setText(titleFmt.format(monthCal.getTime()));
        dayGrid.revalidate();
        dayGrid.repaint();
    }
}
