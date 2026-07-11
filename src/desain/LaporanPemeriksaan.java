package desain;

import javax.swing.JOptionPane;

public class LaporanPemeriksaan extends javax.swing.JFrame {

    public LaporanPemeriksaan() {
        initComponents();
        loadData();
        ThemeUtils.applyHospitalTheme(this);
    }

    private void loadData() {
        try {
            ReportUtils.loadTable(
                    tabel,
                    "SELECT pm.id_pemeriksaan, pm.id_kunjungan, pm.id_perawat, pm.nama_perawat, pm.kode_obat, pm.nama_obat, pm.jenis_obat, pm.harga, pm.jumlah, pm.total, p.nama_pasien "
                            + "FROM tb_pemeriksaan pm JOIN tb_kunjungan k ON k.id_kunjungan = pm.id_kunjungan JOIN tb_pasien p ON p.id_pasien = k.id_pasien",
                    new String[]{"ID Pemeriksaan", "ID Kunjungan", "ID Perawat", "Nama Perawat", "Kode Obat", "Nama Obat", "Jenis", "Harga", "Jumlah", "Total", "Nama Pasien"},
                    new String[]{"id_pemeriksaan", "id_kunjungan", "id_perawat", "nama_perawat", "kode_obat", "nama_obat", "jenis_obat", "harga", "jumlah", "total", "nama_pasien"}
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan pemeriksaan: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jScrollPane1 = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        btnPrint = new javax.swing.JButton();
        setTitle("Laporan Pemeriksaan");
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
        javax.swing.JPanel shell = ThemeUtils.buildReportShell("Laporan pemeriksaan & pemberian obat", jScrollPane1, btnPrint);
        getContentPane().add(shell);
        pack();
        setLocationRelativeTo(null);
    }

    private javax.swing.JButton btnPrint;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabel;
}
