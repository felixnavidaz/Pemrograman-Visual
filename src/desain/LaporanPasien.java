package desain;

import javax.swing.JOptionPane;

public class LaporanPasien extends javax.swing.JFrame {

    public LaporanPasien() {
        initComponents();
        loadData();
        ThemeUtils.applyHospitalTheme(this);
    }

    private void loadData() {
        try {
            ReportUtils.loadTable(
                    tabel,
                    "SELECT * FROM tb_pasien",
                    new String[]{"ID Pasien", "Nama Pasien", "No Telepon", "Alamat"},
                    new String[]{"id_pasien", "nama_pasien", "hp", "alamat"}
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan pasien: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jScrollPane1 = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        btnPrint = new javax.swing.JButton();
        setTitle("Laporan Pasien");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        tabel.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{}, new String[]{}));
        jScrollPane1.setViewportView(tabel);
        btnPrint.setText("Print");
        btnPrint.addActionListener(evt -> {
            try {
                tabel.print();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal print: " + e.getMessage());
            }
        });
        javax.swing.JPanel shell = ThemeUtils.buildReportShell("Laporan data pasien", jScrollPane1, btnPrint);
        getContentPane().add(shell);
        pack();
        setLocationRelativeTo(null);
    }

    private javax.swing.JButton btnPrint;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabel;
}
