/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package desain;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
public class RawatInap extends javax.swing.JFrame {

     private String tgl ;
    private Connection con ;
    private ResultSet rs;
    DefaultTableModel tbl;
    
    private boolean loadingKunjunganCombo;
    private Boolean kamarTarifColumnCache;

    public RawatInap() {
        initComponents();
        tno.setEditable(false);
        tidkaryawan.setEditable(false);
        tnamakaryawan.setEditable(false);
        tgajipokok.setEditable(false);
        loadKunjunganCombo();
        tampilpembelian();
        ThemeUtils.applyHospitalTheme(this);
        SwingUtilities.invokeLater(() -> {
            ThemeUtils.sendWatermarkToBack(jPanel1, jLabel4);
            ThemeUtils.centerLabelInParent(jPanel1, jLabel4);
            onKunjunganChangedRawat();
        });
        initFormMode();
        refreshNewRawatId();
    }

    private static String extractId(String item) {
        if (item == null) {
            return "";
        }
        int p = item.indexOf('|');
        return p > 0 ? item.substring(0, p).trim() : item.trim();
    }

    private void loadKunjunganCombo() {
        loadingKunjunganCombo = true;
        java.util.Vector<String> v = new java.util.Vector<>();
        String sql = "SELECT k.id_kunjungan, p.nama_pasien, k.tanggal_masuk FROM tb_kunjungan k "
                + "JOIN tb_pasien p ON p.id_pasien = k.id_pasien ORDER BY k.tanggal_masuk DESC";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                v.add(r.getString("id_kunjungan") + " | " + r.getString("nama_pasien") + " | " + r.getTimestamp("tanggal_masuk"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load kunjungan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        cmbKunjungan.setModel(new DefaultComboBoxModel<>(v));
        loadingKunjunganCombo = false;
    }

    private boolean kamarHasTarifHarianColumn() {
        if (kamarTarifColumnCache != null) {
            return kamarTarifColumnCache;
        }
        try (Connection c = Db.getConnection();
             ResultSet rs = c.getMetaData().getColumns(null, c.getCatalog(), "tb_kamar", "tarif_harian")) {
            kamarTarifColumnCache = rs.next();
        } catch (Exception e) {
            kamarTarifColumnCache = Boolean.FALSE;
        }
        return Boolean.TRUE.equals(kamarTarifColumnCache);
    }

    private static int defaultTarifByKelas(String kelas) {
        if (kelas == null || kelas.isEmpty()) {
            return 500_000;
        }
        String k = kelas.toUpperCase();
        if (k.contains("ICU")) {
            return 2_500_000;
        }
        if (k.contains("VIP")) {
            return 1_800_000;
        }
        if (k.contains("II")) {
            return 550_000;
        }
        if (k.contains("I")) {
            return 850_000;
        }
        return 500_000;
    }

    private static int losInclusiveDays(Timestamp masuk, Timestamp keluar) {
        if (masuk == null) {
            return 1;
        }
        LocalDate d1 = masuk.toLocalDateTime().toLocalDate();
        LocalDate d2 = keluar != null ? keluar.toLocalDateTime().toLocalDate() : LocalDate.now();
        long days = ChronoUnit.DAYS.between(d1, d2) + 1L;
        return (int) Math.max(1L, days);
    }

    private void ensureSpesialisContains(String jabatan) {
        if (jabatan == null || jabatan.isEmpty()) {
            return;
        }
        javax.swing.DefaultComboBoxModel<String> m = (javax.swing.DefaultComboBoxModel<String>) cmbjenis.getModel();
        for (int i = 0; i < m.getSize(); i++) {
            if (jabatan.equals(m.getElementAt(i))) {
                cmbjenis.setSelectedItem(jabatan);
                return;
            }
        }
        m.addElement(jabatan);
        cmbjenis.setSelectedItem(jabatan);
    }

    private void onKunjunganChangedRawat() {
        if (loadingKunjunganCombo) {
            return;
        }
        String idK = extractId((String) cmbKunjungan.getSelectedItem());
        if (idK.isEmpty()) {
            tidkaryawan.setText("");
            tnamakaryawan.setText("");
            cmbjenis.setSelectedIndex(0);
            tgajipokok.setText("");
            ttotal.setText("");
            return;
        }
        try (Connection c = Db.getConnection()) {
            boolean hasTarif = kamarHasTarifHarianColumn();
            String sql = hasTarif
                    ? "SELECT k.tanggal_masuk, k.tanggal_keluar, k.id_kamar, COALESCE(km.tarif_harian,0) AS th, km.kelas, "
                    + "k.id_dokter_dpjp, d.nama_dokter, d.jabatan FROM tb_kunjungan k "
                    + "LEFT JOIN tb_kamar km ON km.id_kamar = k.id_kamar "
                    + "LEFT JOIN tb_dokter d ON d.id_dokter = k.id_dokter_dpjp WHERE k.id_kunjungan = ?"
                    : "SELECT k.tanggal_masuk, k.tanggal_keluar, k.id_kamar, km.kelas, "
                    + "k.id_dokter_dpjp, d.nama_dokter, d.jabatan FROM tb_kunjungan k "
                    + "LEFT JOIN tb_kamar km ON km.id_kamar = k.id_kamar "
                    + "LEFT JOIN tb_dokter d ON d.id_dokter = k.id_dokter_dpjp WHERE k.id_kunjungan = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, idK);
                try (ResultSet r = ps.executeQuery()) {
                    if (!r.next()) {
                        return;
                    }
                    Timestamp tMasuk = r.getTimestamp("tanggal_masuk");
                    Timestamp tKeluar = r.getTimestamp("tanggal_keluar");
                    int los = losInclusiveDays(tMasuk, tKeluar);
                    int tarifPerHari;
                    if (hasTarif) {
                        int th = r.getInt("th");
                        tarifPerHari = th > 0 ? th : defaultTarifByKelas(r.getString("kelas"));
                    } else {
                        tarifPerHari = defaultTarifByKelas(r.getString("kelas"));
                    }
                    int kamarTotal = tarifPerHari * los;
                    String idDok = r.getString("id_dokter_dpjp");
                    if (idDok != null && !idDok.isEmpty()) {
                        tidkaryawan.setText(idDok);
                        tnamakaryawan.setText(r.getString("nama_dokter") != null ? r.getString("nama_dokter") : "");
                        String jab = r.getString("jabatan");
                        if (jab != null && !jab.isEmpty()) {
                            ensureSpesialisContains(jab);
                        }
                    } else {
                        tidkaryawan.setText("");
                        tnamakaryawan.setText("");
                        cmbjenis.setSelectedIndex(0);
                    }
                    int sumPem = 0;
                    int sumBayar = 0;
                    try (PreparedStatement p1 = c.prepareStatement("SELECT COALESCE(SUM(total),0) FROM tb_pemeriksaan WHERE id_kunjungan=?")) {
                        p1.setString(1, idK);
                        try (ResultSet r1 = p1.executeQuery()) {
                            if (r1.next()) {
                                sumPem = r1.getInt(1);
                            }
                        }
                    }
                    try (PreparedStatement p2 = c.prepareStatement("SELECT COALESCE(SUM(total),0) FROM tb_pembayaran WHERE id_kunjungan=?")) {
                        p2.setString(1, idK);
                        try (ResultSet r2 = p2.executeQuery()) {
                            if (r2.next()) {
                                sumBayar = r2.getInt(1);
                            }
                        }
                    }
                    int biayaPokok = kamarTotal + sumPem + sumBayar;
                    tgajipokok.setText(String.valueOf(biayaPokok));
                    applyDiskonKeTotal();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data kunjungan/biaya: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyDiskonKeTotal() {
        String gap = tgajipokok.getText().trim();
        String pot = tpotongan.getText().trim();
        if (gap.isEmpty()) {
            return;
        }
        if (pot.isEmpty()) {
            pot = "0";
            tpotongan.setText("0");
        }
        try {
            int g = Integer.parseInt(gap);
            int p = Integer.parseInt(pot);
            ttotal.setText(String.valueOf(Math.max(0, g - p)));
        } catch (NumberFormatException ignored) {
        }
    }

    private void selectKunjunganById(String idKunjungan) {
        if (idKunjungan == null || idKunjungan.isEmpty()) {
            return;
        }
        loadingKunjunganCombo = true;
        try {
            for (int i = 0; i < cmbKunjungan.getItemCount(); i++) {
                if (extractId(cmbKunjungan.getItemAt(i)).equals(idKunjungan.trim())) {
                    cmbKunjungan.setSelectedIndex(i);
                    return;
                }
            }
        } finally {
            loadingKunjunganCombo = false;
        }
    }

    private void refreshNewRawatId() {
        if (!btnsimpan.isEnabled()) {
            return;
        }
        try (Connection c = Db.getConnection()) {
            tno.setText(AutoId.nextRawatInap(c));
        } catch (Exception e) {
            tno.setText("");
            JOptionPane.showMessageDialog(this, "Gagal membuat ID biaya: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initFormMode() {
        btnedit.setEnabled(false);
        btnhapus.setEnabled(false);
        btnsimpan.setEnabled(true);
        btnbatal.setEnabled(true);
        tabelgaji.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                applySelectedRowToForm();
            }
        });
    }

    private void applySelectedRowToForm() {
        int row = tabelgaji.getSelectedRow();
        if (row < 0) return;
        tno.setText(String.valueOf(tabelgaji.getValueAt(row, 0)));
        selectKunjunganById(String.valueOf(tabelgaji.getValueAt(row, 1)));
        tidkaryawan.setText(String.valueOf(tabelgaji.getValueAt(row, 2)));
        tnamakaryawan.setText(String.valueOf(tabelgaji.getValueAt(row, 3)));
        ensureSpesialisContains(String.valueOf(tabelgaji.getValueAt(row, 4)));
        tgajipokok.setText(String.valueOf(tabelgaji.getValueAt(row, 5)));
        tpotongan.setText(String.valueOf(tabelgaji.getValueAt(row, 6)));
        ttotal.setText(String.valueOf(tabelgaji.getValueAt(row, 7)));
        btnedit.setEnabled(true);
        btnhapus.setEnabled(true);
        btnsimpan.setEnabled(false);
    }

    private void backToInputMode() {
        tabelgaji.clearSelection();
        btnedit.setEnabled(false);
        btnhapus.setEnabled(false);
        btnsimpan.setEnabled(true);
        loadKunjunganCombo();
        refreshNewRawatId();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btnsimpan = new javax.swing.JButton();
        btnhapus = new javax.swing.JButton();
        btnedit = new javax.swing.JButton();
        btnbatal = new javax.swing.JButton();
        btnkeluar = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabelKun = new javax.swing.JLabel();
        cmbKunjungan = new javax.swing.JComboBox<>();
        tno = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        tidkaryawan = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        tnamakaryawan = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        tpotongan = new javax.swing.JTextField();
        btnhitung = new javax.swing.JButton();
        ttotal = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        cmbjenis = new javax.swing.JComboBox<>();
        tgajipokok = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelgaji = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/logo.png"))); // NOI18N
        jLabel4.setOpaque(false);
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 48, 820, 600));

        jPanel2.setBackground(new java.awt.Color(0, 60, 67));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon.png"))); // NOI18N
        jLabel2.setText("TRANSAKSI  RAWAT INAP");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 270, 80));

        btnsimpan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnsimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/folder (1).png"))); // NOI18N
        btnsimpan.setText("SIMPAN");
        btnsimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnsimpanActionPerformed(evt);
            }
        });
        jPanel2.add(btnsimpan, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 180, 170, 50));

        btnhapus.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnhapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/delete.png"))); // NOI18N
        btnhapus.setText("HAPUS");
        btnhapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnhapusActionPerformed(evt);
            }
        });
        jPanel2.add(btnhapus, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 250, 170, 50));

        btnedit.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnedit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/edit-info.png"))); // NOI18N
        btnedit.setText("EDIT");
        btnedit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneditActionPerformed(evt);
            }
        });
        jPanel2.add(btnedit, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 320, 170, 40));

        btnbatal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnbatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/no.png"))); // NOI18N
        btnbatal.setText("BATAL");
        btnbatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnbatalActionPerformed(evt);
            }
        });
        jPanel2.add(btnbatal, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 390, 170, 40));

        btnkeluar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnkeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/shutdown (1).png"))); // NOI18N
        btnkeluar.setContentAreaFilled(false);
        btnkeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnkeluarActionPerformed(evt);
            }
        });
        jPanel2.add(btnkeluar, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 690, 70, 70));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 310, 790));

        jLabelKun.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabelKun.setText("Kunjungan");
        jPanel1.add(jLabelKun, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 118, 90, 30));
        cmbKunjungan.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        cmbKunjungan.addActionListener(evt -> onKunjunganChangedRawat());
        jPanel1.add(cmbKunjungan, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 112, 450, 34));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("ID Biaya Rawat Inap");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 172, 140, -1));

        tno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tnoActionPerformed(evt);
            }
        });
        jPanel1.add(tno, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 162, 230, 30));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("ID Dokter");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 222, 70, 30));

        tidkaryawan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tidkaryawanActionPerformed(evt);
            }
        });
        jPanel1.add(tidkaryawan, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 218, 230, 30));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Nama Dokter");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 272, 90, 30));

        tnamakaryawan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tnamakaryawanActionPerformed(evt);
            }
        });
        jPanel1.add(tnamakaryawan, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 268, 230, 30));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 200, 79, 30));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("Diskon");
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 320, 90, 40));
        jPanel1.add(tpotongan, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 315, 150, 40));

        btnhitung.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnhitung.setText("Hitung");
        btnhitung.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnhitungActionPerformed(evt);
            }
        });
        jPanel1.add(btnhitung, new org.netbeans.lib.awtextra.AbsoluteConstraints(1000, 315, 80, 40));

        ttotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ttotalActionPerformed(evt);
            }
        });
        jPanel1.add(ttotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 440, 220, 40));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("Total Biaya");
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 390, 100, 40));

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText("Spesialis");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 200, 105, 36));

        cmbjenis.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cmbjenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "~ PILIH SPESIALIS ~", "Dokter Umum", "Dokter Anak", "Dokter Penyakit Dalam", "Dokter Bedah" }));
        cmbjenis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbjenisActionPerformed(evt);
            }
        });
        jPanel1.add(cmbjenis, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 195, 270, 40));

        tgajipokok.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        tgajipokok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tgajipokokActionPerformed(evt);
            }
        });
        jPanel1.add(tgajipokok, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 255, 250, 50));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("<html><center>Biaya pokok<br/><span style='font-size:10px'>(kamar×hari + obat)</span></center></html>");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 248, 120, 48));

        tabelgaji.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        tabelgaji.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID Biaya", "ID Kunjungan", "ID Dokter", "Nama Dokter", "Spesialis", "Biaya Pokok", "Diskon", "Total Biaya"
            }
        ));
        jScrollPane1.setViewportView(tabelgaji);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 520, 870, 220));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("RINGKASAN BIAYA RAWAT INAP");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 40, 530, -1));

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/previous.png"))); // NOI18N
        jButton1.setContentAreaFilled(false);
        jButton1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton1.setDefaultCapable(false);
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(1120, 20, 90, -1));

        ThemeUtils.sendWatermarkToBack(jPanel1, jLabel4);
        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1270, 790));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        Menu menu = new Menu();
        menu.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void ttotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ttotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ttotalActionPerformed

    private void btnhitungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnhitungActionPerformed
        applyDiskonKeTotal();
    }//GEN-LAST:event_btnhitungActionPerformed

    private void tnamakaryawanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tnamakaryawanActionPerformed

    }//GEN-LAST:event_tnamakaryawanActionPerformed

    private void tidkaryawanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tidkaryawanActionPerformed

        String id = tidkaryawan.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT nama_dokter, jabatan FROM tb_dokter WHERE id_dokter = ?")) {
            ps.setString(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    tnamakaryawan.setText(r.getString("nama_dokter"));
                    cmbjenis.setSelectedItem(r.getString("jabatan"));
                } else {
                    JOptionPane.showMessageDialog(this, "ID dokter tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal lookup dokter: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_tidkaryawanActionPerformed

    private void tnoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tnoActionPerformed

    }//GEN-LAST:event_tnoActionPerformed

    private void btnkeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnkeluarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnkeluarActionPerformed

    private void btnbatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnbatalActionPerformed

        tidkaryawan.setText("");
        tnamakaryawan.setText("");
        tgajipokok.setText("");
        tpotongan.setText("");
        ttotal.setText("");
        tidkaryawan.requestFocus();
        JOptionPane.showMessageDialog(this, "Input dibersihkan.", "Info", JOptionPane.INFORMATION_MESSAGE);
        backToInputMode();
    }//GEN-LAST:event_btnbatalActionPerformed

    private void btneditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneditActionPerformed

        String idRawat = tno.getText().trim();
        if (idRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diedit.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idKunjungan = extractId((String) cmbKunjungan.getSelectedItem());
        if (idKunjungan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih kunjungan.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idDokter = tidkaryawan.getText().trim();
        String namaDokter = tnamakaryawan.getText().trim();
        String spesialis = String.valueOf(cmbjenis.getSelectedItem());
        String gapokStr = tgajipokok.getText().trim();
        String potonganStr = tpotongan.getText().trim();
        String totalStr = ttotal.getText().trim();

        if (idDokter.isEmpty() || namaDokter.isEmpty() || gapokStr.isEmpty() || potonganStr.isEmpty() || totalStr.isEmpty()
                || spesialis == null || spesialis.contains("~")) {
            JOptionPane.showMessageDialog(this, "Pastikan kunjungan memiliki dokter DPJP dan data biaya lengkap.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int gapok, pot, total;
        try {
            gapok = Integer.parseInt(gapokStr);
            pot = Integer.parseInt(potonganStr);
            total = Integer.parseInt(totalStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Angka tidak valid (gaji pokok/potongan/total).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String q = "UPDATE tb_rawatinap SET id_kunjungan=?, id_dokter=?, nama_dokter=?, jabatan=?, biaya_pokok=?, diskon=?, total_biaya=? WHERE id_rawat=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, extractId((String) cmbKunjungan.getSelectedItem()));
            ps.setString(2, idDokter);
            ps.setString(3, namaDokter);
            ps.setString(4, spesialis);
            ps.setInt(5, gapok);
            ps.setInt(6, pot);
            ps.setInt(7, total);
            ps.setString(8, idRawat);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Data rawat inap berhasil diupdate.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            tampilpembelian();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal edit: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btneditActionPerformed

    private void btnhapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnhapusActionPerformed
        String idRawat = tno.getText().trim();
        if (idRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String q = "DELETE FROM tb_rawatinap WHERE id_rawat = ?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, idRawat);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Data rawat inap berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            tampilpembelian();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal hapus: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnhapusActionPerformed

    private void btnsimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnsimpanActionPerformed

        String idRawat = tno.getText().trim();
        String idKunjungan = extractId((String) cmbKunjungan.getSelectedItem());
        String idDokter = tidkaryawan.getText().trim();
        String namaDokter = tnamakaryawan.getText().trim();
        String spesialis = String.valueOf(cmbjenis.getSelectedItem());
        String gapokStr = tgajipokok.getText().trim();
        String potonganStr = tpotongan.getText().trim();
        String totalStr = ttotal.getText().trim();

        if (idKunjungan.isEmpty() || idDokter.isEmpty() || namaDokter.isEmpty() || gapokStr.isEmpty() || potonganStr.isEmpty() || totalStr.isEmpty()
                || spesialis == null || spesialis.contains("~")) {
            JOptionPane.showMessageDialog(this, "Pilih kunjungan dengan dokter DPJP, atau lengkapi data.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (idRawat.isEmpty()) {
            refreshNewRawatId();
            idRawat = tno.getText().trim();
        }
        if (idRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID biaya belum tersedia. Coba lagi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int gapok, pot, total;
        try {
            gapok = Integer.parseInt(gapokStr);
            pot = Integer.parseInt(potonganStr);
            total = Integer.parseInt(totalStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Angka tidak valid (biaya pokok/diskon/total).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String q = "INSERT INTO tb_rawatinap (id_rawat, id_kunjungan, id_dokter, nama_dokter, jabatan, biaya_pokok, diskon, total_biaya) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, idRawat);
            ps.setString(2, idKunjungan);
            ps.setString(3, idDokter);
            ps.setString(4, namaDokter);
            ps.setString(5, spesialis);
            ps.setInt(6, gapok);
            ps.setInt(7, pot);
            ps.setInt(8, total);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data rawat inap berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            tampilpembelian();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnsimpanActionPerformed

    private void cmbjenisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbjenisActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbjenisActionPerformed

    private void tgajipokokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tgajipokokActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tgajipokokActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(RawatInap.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RawatInap.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RawatInap.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RawatInap.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RawatInap().setVisible(true);
            }
        });
    }
    
     private void tampilpembelian(){
        DefaultTableModel tableModel= new DefaultTableModel();
        tableModel.addColumn("ID Biaya");
        tableModel.addColumn("ID Kunjungan");
        tableModel.addColumn("ID Dokter");
        tableModel.addColumn("Nama Dokter");
        tableModel.addColumn("Spesialis");
        tableModel.addColumn("Biaya Pokok");
        tableModel.addColumn("Diskon");
        tableModel.addColumn("Total Biaya");
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id_rawat,id_kunjungan,id_dokter,nama_dokter,jabatan,biaya_pokok,diskon,total_biaya FROM tb_rawatinap");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                tableModel.addRow(new Object[]{
                    r.getString("id_rawat"),
                    r.getString("id_kunjungan"),
                    r.getString("id_dokter"),
                    r.getString("nama_dokter"),
                    r.getString("jabatan"),
                    r.getInt("biaya_pokok"),
                    r.getInt("diskon"),
                    r.getInt("total_biaya")
                });
            }
            tabelgaji.setModel(tableModel);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnbatal;
    private javax.swing.JButton btnedit;
    private javax.swing.JButton btnhapus;
    private javax.swing.JButton btnhitung;
    private javax.swing.JButton btnkeluar;
    private javax.swing.JButton btnsimpan;
    private javax.swing.JComboBox<String> cmbjenis;
    private javax.swing.JComboBox<String> cmbKunjungan;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelKun;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabelgaji;
    private javax.swing.JTextField tgajipokok;
    private javax.swing.JTextField tidkaryawan;
    private javax.swing.JTextField tnamakaryawan;
    private javax.swing.JTextField tno;
    private javax.swing.JTextField tpotongan;
    private javax.swing.JTextField ttotal;
    // End of variables declaration//GEN-END:variables
}




