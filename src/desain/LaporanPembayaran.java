package desain;

import javax.swing.JOptionPane;

public class LaporanPembayaran extends javax.swing.JFrame {

    public LaporanPembayaran() {
        initComponents();
        loadData();
        ThemeUtils.applyHospitalTheme(this);
    }

    private void loadData() {
        try {
            ReportUtils.loadTable(
                    tabel,
                    "SELECT b.id_pembayaran, b.id_kunjungan, b.id_pasien, p.nama_pasien, b.kode_obat, b.nama_obat, b.jenis_obat, b.harga, b.jumlah, b.total "
                            + "FROM tb_pembayaran b JOIN tb_pasien p ON p.id_pasien = b.id_pasien",
                    new String[]{"ID Pembayaran", "ID Kunjungan", "ID Pasien", "Nama Pasien", "Kode Obat", "Nama Obat", "Jenis", "Harga", "Jumlah", "Total"},
                    new String[]{"id_pembayaran", "id_kunjungan", "id_pasien", "nama_pasien", "kode_obat", "nama_obat", "jenis_obat", "harga", "jumlah", "total"}
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan pembayaran: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jScrollPane1 = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        btnPrint = new javax.swing.JButton();
        setTitle("Laporan Pembayaran");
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
        javax.swing.JPanel shell = ThemeUtils.buildReportShell("Laporan pembayaran / tagihan obat", jScrollPane1, btnPrint);
        getContentPane().add(shell);
        pack();
        setLocationRelativeTo(null);
    }

    private javax.swing.JButton btnPrint;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabel;
}
