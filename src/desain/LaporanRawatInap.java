package desain;

import javax.swing.JOptionPane;

public class LaporanRawatInap extends javax.swing.JFrame {

    public LaporanRawatInap() {
        initComponents();
        loadData();
        ThemeUtils.applyHospitalTheme(this);
    }

    private void loadData() {
        try {
            ReportUtils.loadTable(
                    tabel,
                    "SELECT r.id_rawat, r.id_kunjungan, r.id_dokter, r.nama_dokter, r.jabatan, r.biaya_pokok, r.diskon, r.total_biaya, p.nama_pasien "
                            + "FROM tb_rawatinap r LEFT JOIN tb_kunjungan k ON k.id_kunjungan = r.id_kunjungan LEFT JOIN tb_pasien p ON p.id_pasien = k.id_pasien",
                    new String[]{"ID Biaya", "ID Kunjungan", "ID Dokter", "Nama Dokter", "Spesialis", "Biaya Pokok", "Diskon", "Total Biaya", "Nama Pasien"},
                    new String[]{"id_rawat", "id_kunjungan", "id_dokter", "nama_dokter", "jabatan", "biaya_pokok", "diskon", "total_biaya", "nama_pasien"}
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan rawat inap: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jScrollPane1 = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        btnPrint = new javax.swing.JButton();
        setTitle("Laporan Rawat Inap");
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
        javax.swing.JPanel shell = ThemeUtils.buildReportShell("Laporan ringkasan biaya rawat inap", jScrollPane1, btnPrint);
        getContentPane().add(shell);
        pack();
        setLocationRelativeTo(null);
    }

    private javax.swing.JButton btnPrint;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabel;
}
