
package desain;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;


public class Pemeriksaan extends javax.swing.JFrame {

    private String tgl ;
    private Connection con ;
    private ResultSet rs;
    DefaultTableModel tbl;
            
    
    private boolean loadingKunjunganCombo;
    private boolean loadingPerawatCombo;
    private boolean loadingObatCombo;

    public Pemeriksaan() {
        initComponents();
        tno.setEditable(false);
        tnamaobat.setEditable(false);
        tharga.setEditable(false);
        loadKunjunganCombo();
        loadPerawatCombo();
        loadObatCombo();
        tampilpembelian();
        ThemeUtils.applyHospitalTheme(this);
        SwingUtilities.invokeLater(() -> {
            ThemeUtils.sendWatermarkToBack(jPanel3, jLabel4);
            ThemeUtils.centerLabelInParent(jPanel3, jLabel4);
        });
        initFormMode();
        refreshNewPemeriksaanId();
    }

    private static String extractId(String item) {
        if (item == null) {
            return "";
        }
        String t = item.trim();
        if (t.isEmpty() || t.startsWith("(Pilih")) {
            return "";
        }
        int p = item.indexOf('|');
        return p > 0 ? item.substring(0, p).trim() : t;
    }

    private static String extractNama(String item) {
        if (item == null) {
            return "";
        }
        int p = item.indexOf('|');
        return p > 0 ? item.substring(p + 1).trim() : "";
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

    private void selectKunjunganById(String idKunjungan) {
        if (idKunjungan == null || idKunjungan.isEmpty()) {
            return;
        }
        for (int i = 0; i < cmbKunjungan.getItemCount(); i++) {
            if (extractId(cmbKunjungan.getItemAt(i)).equals(idKunjungan.trim())) {
                cmbKunjungan.setSelectedIndex(i);
                return;
            }
        }
    }

    private void refreshNewPemeriksaanId() {
        if (!btnsimpan.isEnabled()) {
            return;
        }
        try (Connection c = Db.getConnection()) {
            tno.setText(AutoId.nextPemeriksaan(c));
        } catch (Exception e) {
            tno.setText("");
            JOptionPane.showMessageDialog(this, "Gagal membuat ID pemeriksaan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initFormMode() {
        btnedit.setEnabled(false);
        btnhapus.setEnabled(false);
        btnsimpan.setEnabled(true);
        btnbatal.setEnabled(true);
        tabeltransaksi.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                applySelectedRowToForm();
            }
        });
    }

    private void applySelectedRowToForm() {
        int row = tabeltransaksi.getSelectedRow();
        if (row < 0) return;
        tno.setText(String.valueOf(tabeltransaksi.getValueAt(row, 0)));
        selectKunjunganById(String.valueOf(tabeltransaksi.getValueAt(row, 1)));
        selectPerawatById(String.valueOf(tabeltransaksi.getValueAt(row, 2)));
        selectObatByKode(String.valueOf(tabeltransaksi.getValueAt(row, 4)));
        tnamaobat.setText(String.valueOf(tabeltransaksi.getValueAt(row, 5)));
        ensureJenisContains(String.valueOf(tabeltransaksi.getValueAt(row, 6)));
        tharga.setText(String.valueOf(tabeltransaksi.getValueAt(row, 7)));
        tjumlahbeli.setText(String.valueOf(tabeltransaksi.getValueAt(row, 8)));
        ttotal.setText(String.valueOf(tabeltransaksi.getValueAt(row, 9)));
        btnedit.setEnabled(true);
        btnhapus.setEnabled(true);
        btnsimpan.setEnabled(false);
    }

    private void backToInputMode() {
        tabeltransaksi.clearSelection();
        btnedit.setEnabled(false);
        btnhapus.setEnabled(false);
        btnsimpan.setEnabled(true);
        loadKunjunganCombo();
        loadPerawatCombo();
        loadObatCombo();
        refreshNewPemeriksaanId();
    }

    private void loadPerawatCombo() {
        loadingPerawatCombo = true;
        java.util.Vector<String> v = new java.util.Vector<>();
        v.add("(Pilih perawat)");
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id_perawat, nama_perawat FROM tb_perawat ORDER BY nama_perawat");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                v.add(r.getString("id_perawat") + " | " + r.getString("nama_perawat"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load perawat: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        cmbPerawat.setModel(new DefaultComboBoxModel<>(v));
        loadingPerawatCombo = false;
    }

    private void loadObatCombo() {
        loadingObatCombo = true;
        java.util.Vector<String> v = new java.util.Vector<>();
        v.add("(Pilih obat)");
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT kode_obat, nama_obat FROM tb_obat ORDER BY nama_obat");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                v.add(r.getString("kode_obat") + " | " + r.getString("nama_obat"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load obat: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        cmbObat.setModel(new DefaultComboBoxModel<>(v));
        loadingObatCombo = false;
    }

    private void onPerawatComboChanged(java.awt.event.ActionEvent evt) {
        if (loadingPerawatCombo) {
            return;
        }
    }

    private void ensureJenisContains(String jenis) {
        if (jenis == null || jenis.isEmpty()) {
            return;
        }
        javax.swing.DefaultComboBoxModel<String> m = (javax.swing.DefaultComboBoxModel<String>) cmbjenis.getModel();
        for (int i = 0; i < m.getSize(); i++) {
            if (jenis.equals(m.getElementAt(i))) {
                cmbjenis.setSelectedItem(jenis);
                return;
            }
        }
        m.addElement(jenis);
        cmbjenis.setSelectedItem(jenis);
    }

    private void onObatComboChanged(java.awt.event.ActionEvent evt) {
        if (loadingObatCombo) {
            return;
        }
        String kode = extractId((String) cmbObat.getSelectedItem());
        if (kode.isEmpty()) {
            tnamaobat.setText("");
            tharga.setText("");
            cmbjenis.setSelectedIndex(0);
            return;
        }
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT nama_obat, jenis_obat, harga_obat FROM tb_obat WHERE kode_obat = ?")) {
            ps.setString(1, kode);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    tnamaobat.setText(r.getString("nama_obat"));
                    tharga.setText(String.valueOf(r.getInt("harga_obat")));
                    ensureJenisContains(r.getString("jenis_obat"));
                } else {
                    tnamaobat.setText("");
                    tharga.setText("");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat obat: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selectPerawatById(String idPerawat) {
        if (idPerawat == null || idPerawat.isEmpty()) {
            return;
        }
        loadingPerawatCombo = true;
        try {
            for (int i = 0; i < cmbPerawat.getItemCount(); i++) {
                if (extractId(cmbPerawat.getItemAt(i)).equals(idPerawat.trim())) {
                    loadingPerawatCombo = false;
                    cmbPerawat.setSelectedIndex(i);
                    return;
                }
            }
        } finally {
            loadingPerawatCombo = false;
        }
        loadingPerawatCombo = false;
        cmbPerawat.setSelectedIndex(0);
    }

    private void selectObatByKode(String kodeObat) {
        if (kodeObat == null || kodeObat.isEmpty()) {
            return;
        }
        loadingObatCombo = true;
        try {
            for (int i = 0; i < cmbObat.getItemCount(); i++) {
                if (extractId(cmbObat.getItemAt(i)).equals(kodeObat.trim())) {
                    loadingObatCombo = false;
                    cmbObat.setSelectedIndex(i);
                    return;
                }
            }
        } finally {
            loadingObatCombo = false;
        }
        loadingObatCombo = false;
        cmbObat.setSelectedIndex(0);
    }

   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btnsimpan = new javax.swing.JButton();
        btnhapus = new javax.swing.JButton();
        btnedit = new javax.swing.JButton();
        btnbatal = new javax.swing.JButton();
        btnkeluar = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabelKun = new javax.swing.JLabel();
        cmbKunjungan = new javax.swing.JComboBox<>();
        tno = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cmbPerawat = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        cmbObat = new javax.swing.JComboBox<>();
        jLabelFlowPem = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        tnamaobat = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        cmbjenis = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        tharga = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        tjumlahbeli = new javax.swing.JTextField();
        btnhitung = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        ttotal = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabeltransaksi = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/logo.png"))); // NOI18N
        jLabel4.setOpaque(false);
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 72, 720, 560));

        jPanel1.setBackground(new java.awt.Color(0, 60, 67));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon.png"))); // NOI18N
        jLabel2.setText("PEMERIKSAAN (PERAWAT & OBAT)");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 270, 80));

        btnsimpan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnsimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/folder (1).png"))); // NOI18N
        btnsimpan.setText("SIMPAN");
        btnsimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnsimpanActionPerformed(evt);
            }
        });
        jPanel1.add(btnsimpan, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 180, 170, 50));

        btnhapus.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnhapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/delete.png"))); // NOI18N
        btnhapus.setText("HAPUS");
        btnhapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnhapusActionPerformed(evt);
            }
        });
        jPanel1.add(btnhapus, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 250, 170, 50));

        btnedit.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnedit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/edit-info.png"))); // NOI18N
        btnedit.setText("EDIT");
        btnedit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneditActionPerformed(evt);
            }
        });
        jPanel1.add(btnedit, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 320, 170, 40));

        btnbatal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnbatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/no.png"))); // NOI18N
        btnbatal.setText("BATAL");
        btnbatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnbatalActionPerformed(evt);
            }
        });
        jPanel1.add(btnbatal, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 390, 170, 40));

        btnkeluar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnkeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/shutdown (1).png"))); // NOI18N
        btnkeluar.setContentAreaFilled(false);
        btnkeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnkeluarActionPerformed(evt);
            }
        });
        jPanel1.add(btnkeluar, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 690, 70, 70));

        jPanel3.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 290, 770));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("DATA TRANSAKSI PEMERIKSAAN");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 28, 560, 36));

        jLabelFlowPem.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        jLabelFlowPem.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        jLabelFlowPem.setText("<html><div style='width:860px'><b>Fungsi pemeriksaan:</b> mencatat <u>pemberian/pelaporan obat oleh perawat</u> pada kunjungan rawat inap. "
                + "<b>Stok farmasi tidak berkurang</b> di sini — hanya jejak administrasi/klinis.</div></html>");
        jPanel3.add(jLabelFlowPem, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 68, 880, 48));

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/previous.png"))); // NOI18N
        jButton1.setContentAreaFilled(false);
        jButton1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton1.setDefaultCapable(false);
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel3.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(1100, 18, 90, 40));

        jLabelKun.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabelKun.setText("Kunjungan");
        jPanel3.add(jLabelKun, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 128, 100, 28));
        cmbKunjungan.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        jPanel3.add(cmbKunjungan, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 124, 400, 32));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("ID Pemeriksaan");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 172, 110, 24));

        tno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tnoActionPerformed(evt);
            }
        });
        jPanel3.add(tno, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 168, 240, 30));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("Perawat");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 212, 100, 24));

        cmbPerawat.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        cmbPerawat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                onPerawatComboChanged(evt);
            }
        });
        jPanel3.add(cmbPerawat, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 208, 400, 32));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel12.setText("Total (Rp)");
        jPanel3.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 256, 100, 28));

        ttotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ttotalActionPerformed(evt);
            }
        });
        jPanel3.add(ttotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 252, 220, 32));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setText("Obat");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 128, 80, 24));

        cmbObat.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        cmbObat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                onObatComboChanged(evt);
            }
        });
        jPanel3.add(cmbObat, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 154, 340, 32));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setText("Nama obat");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 196, 100, 24));

        tnamaobat.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        tnamaobat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tnamaobatActionPerformed(evt);
            }
        });
        jPanel3.add(tnamaobat, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 222, 340, 30));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setText("Jenis obat");
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 262, 100, 24));

        cmbjenis.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cmbjenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "~ JENIS OBAT ~", "Kapsul", "Cair", "Tablet", "Bubuk" }));
        cmbjenis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbjenisActionPerformed(evt);
            }
        });
        jPanel3.add(cmbjenis, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 288, 340, 30));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setText("Harga");
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 328, 80, 24));

        tharga.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        jPanel3.add(tharga, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 354, 340, 30));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setText("Jumlah");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 394, 80, 24));
        jPanel3.add(tjumlahbeli, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 420, 140, 32));

        btnhitung.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnhitung.setText("Hitung");
        btnhitung.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnhitungActionPerformed(evt);
            }
        });
        jPanel3.add(btnhitung, new org.netbeans.lib.awtextra.AbsoluteConstraints(980, 418, 90, 36));

        tabeltransaksi.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        tabeltransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID Pemeriksaan", "ID Kunjungan", "ID Perawat", "Nama Perawat", "Kode Obat", "Nama Obat", "Jenis Obat", "Harga Obat", "Jumlah Pemeriksaan", "Total Bayar"
            }
        ));
        jScrollPane1.setViewportView(tabeltransaksi);

        jPanel3.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 478, 880, 280));

        ThemeUtils.sendWatermarkToBack(jPanel3, jLabel4);
        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1240, 770));

        setSize(new java.awt.Dimension(1248, 810));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void tnoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tnoActionPerformed
       
     
    }//GEN-LAST:event_tnoActionPerformed

    private void tnamaobatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tnamaobatActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tnamaobatActionPerformed

    private void ttotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ttotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ttotalActionPerformed

    private void btnsimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnsimpanActionPerformed
     
        String idPemeriksaan = tno.getText().trim();
        String idKunjungan = extractId((String) cmbKunjungan.getSelectedItem());
        String idPerawat = extractId((String) cmbPerawat.getSelectedItem());
        String namaPerawat = extractNama((String) cmbPerawat.getSelectedItem());
        if (namaPerawat.isEmpty() && !idPerawat.isEmpty()) {
            try (Connection c = Db.getConnection();
                 PreparedStatement ps = c.prepareStatement("SELECT nama_perawat FROM tb_perawat WHERE id_perawat = ?")) {
                ps.setString(1, idPerawat);
                try (ResultSet r = ps.executeQuery()) {
                    if (r.next()) {
                        namaPerawat = r.getString("nama_perawat");
                    }
                }
            } catch (Exception ignored) {
            }
        }
        String kodeObat = extractId((String) cmbObat.getSelectedItem());
        String namaObat = tnamaobat.getText().trim();
        String jenisObat = String.valueOf(cmbjenis.getSelectedItem());
        String hargaStr = tharga.getText().trim();
        String jumlahStr = tjumlahbeli.getText().trim();
        String totalStr = ttotal.getText().trim();

        if (idKunjungan.isEmpty() || idPerawat.isEmpty() || namaPerawat.isEmpty() || kodeObat.isEmpty() || namaObat.isEmpty()
                || hargaStr.isEmpty() || jumlahStr.isEmpty() || totalStr.isEmpty() || jenisObat == null || jenisObat.contains("~")) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi (jenis obat harus dipilih).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (idPemeriksaan.isEmpty()) {
            refreshNewPemeriksaanId();
            idPemeriksaan = tno.getText().trim();
        }
        if (idPemeriksaan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID pemeriksaan belum tersedia.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int harga, jumlah, total;
        try {
            harga = Integer.parseInt(hargaStr);
            jumlah = Integer.parseInt(jumlahStr);
            total = Integer.parseInt(totalStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga/jumlah/total harus angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String q = "INSERT INTO tb_pemeriksaan (id_pemeriksaan, id_kunjungan, id_perawat, nama_perawat, kode_obat, nama_obat, jenis_obat, harga, jumlah, total) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, idPemeriksaan);
            ps.setString(2, idKunjungan);
            ps.setString(3, idPerawat);
            ps.setString(4, namaPerawat);
            ps.setString(5, kodeObat);
            ps.setString(6, namaObat);
            ps.setString(7, jenisObat);
            ps.setInt(8, harga);
            ps.setInt(9, jumlah);
            ps.setInt(10, total);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data pemeriksaan berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            tampilpembelian();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
     
    }//GEN-LAST:event_btnsimpanActionPerformed

    private void btnhapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnhapusActionPerformed
        String id = tno.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String q = "DELETE FROM tb_pemeriksaan WHERE id_pemeriksaan = ?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, id);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Data pemeriksaan berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            tampilpembelian();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal hapus: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
       
    }//GEN-LAST:event_btnhapusActionPerformed

    private void btneditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneditActionPerformed
      
        String idPemeriksaan = tno.getText().trim();
        if (idPemeriksaan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diedit.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idKunjungan = extractId((String) cmbKunjungan.getSelectedItem());
        String idPerawat = extractId((String) cmbPerawat.getSelectedItem());
        String namaPerawat = extractNama((String) cmbPerawat.getSelectedItem());
        if (namaPerawat.isEmpty() && !idPerawat.isEmpty()) {
            try (Connection c = Db.getConnection();
                 PreparedStatement ps = c.prepareStatement("SELECT nama_perawat FROM tb_perawat WHERE id_perawat = ?")) {
                ps.setString(1, idPerawat);
                try (ResultSet r = ps.executeQuery()) {
                    if (r.next()) {
                        namaPerawat = r.getString("nama_perawat");
                    }
                }
            } catch (Exception ignored) {
            }
        }
        String kodeObat = extractId((String) cmbObat.getSelectedItem());
        String namaObat = tnamaobat.getText().trim();
        String jenisObat = String.valueOf(cmbjenis.getSelectedItem());
        String hargaStr = tharga.getText().trim();
        String jumlahStr = tjumlahbeli.getText().trim();
        String totalStr = ttotal.getText().trim();

        if (idKunjungan.isEmpty() || idPerawat.isEmpty() || namaPerawat.isEmpty() || kodeObat.isEmpty() || namaObat.isEmpty()
                || hargaStr.isEmpty() || jumlahStr.isEmpty() || totalStr.isEmpty() || jenisObat == null || jenisObat.contains("~")) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int harga, jumlah, total;
        try {
            harga = Integer.parseInt(hargaStr);
            jumlah = Integer.parseInt(jumlahStr);
            total = Integer.parseInt(totalStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga/jumlah/total harus angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String q = "UPDATE tb_pemeriksaan SET id_kunjungan=?, id_perawat=?, nama_perawat=?, kode_obat=?, nama_obat=?, jenis_obat=?, harga=?, jumlah=?, total=? "
                + "WHERE id_pemeriksaan=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, idKunjungan);
            ps.setString(2, idPerawat);
            ps.setString(3, namaPerawat);
            ps.setString(4, kodeObat);
            ps.setString(5, namaObat);
            ps.setString(6, jenisObat);
            ps.setInt(7, harga);
            ps.setInt(8, jumlah);
            ps.setInt(9, total);
            ps.setString(10, idPemeriksaan);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Data pemeriksaan berhasil diupdate.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            tampilpembelian();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal edit: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
      
    }//GEN-LAST:event_btneditActionPerformed

    private void btnbatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnbatalActionPerformed
       cmbPerawat.setSelectedIndex(0);
       cmbObat.setSelectedIndex(0);
       tnamaobat.setText("");
       tharga.setText("");
       tjumlahbeli.setText("");
       ttotal.setText("");
       JOptionPane.showMessageDialog(this, "Input dibersihkan.", "Info", JOptionPane.INFORMATION_MESSAGE);
       backToInputMode();
     
               
    }//GEN-LAST:event_btnbatalActionPerformed

    private void btnkeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnkeluarActionPerformed
       this.dispose();
    }//GEN-LAST:event_btnkeluarActionPerformed

    private void btnhitungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnhitungActionPerformed
        try {
            int jumlahbeli = Integer.parseInt(tjumlahbeli.getText().trim());
            int harga = Integer.parseInt(tharga.getText().trim());
            ttotal.setText(String.valueOf(harga * jumlahbeli));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Isi harga dan jumlah dengan angka valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnhitungActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
         Menu menu = new Menu();
        menu.setVisible(true);
        this.dispose();
      
    }//GEN-LAST:event_jButton1ActionPerformed

    private void cmbjenisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbjenisActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbjenisActionPerformed

    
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
            java.util.logging.Logger.getLogger(Pemeriksaan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Pemeriksaan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Pemeriksaan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Pemeriksaan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Pemeriksaan().setVisible(true);
            }
        });
    }
    
     private void tampilpembelian(){
        DefaultTableModel tableModel= new DefaultTableModel();
        tableModel.addColumn("ID Pemeriksaan");
        tableModel.addColumn("ID Kunjungan");
        tableModel.addColumn("ID Perawat");
        tableModel.addColumn("Nama Perawat");
        tableModel.addColumn("Kode Obat");
        tableModel.addColumn("Nama Obat");
        tableModel.addColumn("Jenis Obat");
        tableModel.addColumn("Harga Obat");
        tableModel.addColumn("Jumlah Pemeriksaan");
        tableModel.addColumn("Total Bayar");
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id_pemeriksaan,id_kunjungan,id_perawat,nama_perawat,kode_obat,nama_obat,jenis_obat,harga,jumlah,total FROM tb_pemeriksaan");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                tableModel.addRow(new Object[]{
                    r.getString("id_pemeriksaan"),
                    r.getString("id_kunjungan"),
                    r.getString("id_perawat"),
                    r.getString("nama_perawat"),
                    r.getString("kode_obat"),
                    r.getString("nama_obat"),
                    r.getString("jenis_obat"),
                    r.getInt("harga"),
                    r.getInt("jumlah"),
                    r.getInt("total")
                });
            }
            tabeltransaksi.setModel(tableModel);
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
    private javax.swing.JComboBox<String> cmbObat;
    private javax.swing.JComboBox<String> cmbPerawat;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelFlowPem;
    private javax.swing.JLabel jLabelKun;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabeltransaksi;
    private javax.swing.JTextField tharga;
    private javax.swing.JTextField tjumlahbeli;
    private javax.swing.JTextField tnamaobat;
    private javax.swing.JTextField tno;
    private javax.swing.JTextField ttotal;
    // End of variables declaration//GEN-END:variables
}




