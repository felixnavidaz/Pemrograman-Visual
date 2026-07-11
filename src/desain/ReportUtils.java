package desain;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public final class ReportUtils {

    private ReportUtils() {
    }

    public static Connection getConnection() throws Exception {
        return Db.getConnection();
    }

    public static void loadTable(JTable table, String query, String[] columns, String[] fields) throws Exception {
        DefaultTableModel model = new DefaultTableModel();
        for (String column : columns) {
            model.addColumn(column);
        }

        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                Object[] row = new Object[fields.length];
                for (int i = 0; i < fields.length; i++) {
                    row[i] = rs.getString(fields[i]);
                }
                model.addRow(row);
            }
        }
        table.setModel(model);
    }

    /**
     * Membuka laporan JasperReports dari classpath ({@code /report/nama_file.jrxml}).
     */
    public static void showJasperReport(String jrxmlResourceName, String title) {
        String path = "/report/" + jrxmlResourceName;
        try (InputStream in = ReportUtils.class.getResourceAsStream(path)) {
            if (in == null) {
                JOptionPane.showMessageDialog(null,
                        "Berkas laporan tidak ditemukan di classpath: " + path + "\nPastikan folder src/report disalin ke build (Clean and Build).",
                        "Laporan tidak ditemukan",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            Class<?> compileManagerClass = Class.forName("net.sf.jasperreports.engine.JasperCompileManager");
            Class<?> fillManagerClass = Class.forName("net.sf.jasperreports.engine.JasperFillManager");
            Class<?> viewerClass = Class.forName("net.sf.jasperreports.view.JasperViewer");
            Class<?> reportClass = Class.forName("net.sf.jasperreports.engine.JasperReport");
            Class<?> printClass = Class.forName("net.sf.jasperreports.engine.JasperPrint");

            Object report = compileManagerClass
                    .getMethod("compileReport", InputStream.class)
                    .invoke(null, in);

            Object print = fillManagerClass
                    .getMethod("fillReport", reportClass, java.util.Map.class, Connection.class)
                    .invoke(null, report, new HashMap<String, Object>(), getConnection());

            Object viewer = viewerClass
                    .getConstructor(printClass, boolean.class)
                    .newInstance(print, false);
            viewerClass.getMethod("setTitle", String.class).invoke(viewer, title);
            viewerClass.getMethod("setVisible", boolean.class).invoke(viewer, true);
            final Object viewerRef = viewer;
            java.awt.EventQueue.invokeLater(() -> {
                try {
                    viewerClass.getMethod("setFitWidthZoomRatio").invoke(viewerRef);
                } catch (Throwable ignored) {
                    // Versi JasperReports lama atau API berbeda — abaikan
                }
            });
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "Library JasperReports belum terpasang di NetBeans.\nTambahkan JasperReports ke Libraries project.",
                    "JasperReports belum tersedia",
                    JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            Throwable root = e;
            if (e instanceof java.lang.reflect.InvocationTargetException) {
                Throwable c = ((java.lang.reflect.InvocationTargetException) e).getCause();
                if (c != null) {
                    root = c;
                }
            }
            String msg = root.getMessage();
            if (msg == null || msg.isEmpty()) {
                msg = root.getClass().getSimpleName();
            }
            JOptionPane.showMessageDialog(null,
                    "Gagal membuka laporan Jasper: " + msg,
                    "Error laporan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
