
package desain;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
public class Pembayaran extends javax.swing.JFrame {

 private String tgl ;
    private Connection con ;
    private ResultSet rs;
    DefaultTableModel tbl;
    
    public Pembayaran() {
        initComponents();
        tno.setEditable(false);
        tidpelanggan.setEditable(false);
        tnamaobat.setEditable(false);
        tharga.setEditable(false);
        loadKunjunganCombo();
        loadObatCombo();
        tampilpenjualan();
        ThemeUtils.applyHospitalTheme(this);
        SwingUtilities.invokeLater(() -> {
            ThemeUtils.sendWatermarkToBack(jPanel1, jLabel4);
            ThemeUtils.centerLabelInParent(jPanel1, jLabel4);
            onKunjunganChanged();
        });
        initFormMode();
        refreshNewPembayaranId();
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

    private boolean loadingKunjunganCombo;
    private boolean loadingObatCombo;

    private void loadKunjunganCombo() {
        loadingKunjunganCombo = true;
        java.util.Vector<String> v = new java.util.Vector<>();
        String sql = "SELECT k.id_kunjungan, p.nama_pasien, k.tanggal_masuk FROM tb_kunjungan k "
                + "JOIN tb_pasien p ON p.id_pasien = k.id_pasien ORDER BY k.tanggal_masuk DESC";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                String id = r.getString("id_kunjungan");
                String nm = r.getString("nama_pasien");
                String tgl = String.valueOf(r.getTimestamp("tanggal_masuk"));
                v.add(id + " | " + nm + " | " + tgl);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load kunjungan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        cmbKunjungan.setModel(new DefaultComboBoxModel<>(v));
        loadingKunjunganCombo = false;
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

    private void onObatComboChanged() {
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

    private void onKunjunganChanged() {
        if (loadingKunjunganCombo) {
            return;
        }
        String kid = extractId((String) cmbKunjungan.getSelectedItem());
        if (kid.isEmpty()) {
            tidpelanggan.setText("");
            tnamapelanggan.setText("");
            return;
        }
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT k.id_pasien, p.nama_pasien FROM tb_kunjungan k JOIN tb_pasien p ON p.id_pasien = k.id_pasien WHERE k.id_kunjungan = ?")) {
            ps.setString(1, kid);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    tidpelanggan.setText(r.getString("id_pasien"));
                    tnamapelanggan.setText(r.getString("nama_pasien"));
                } else {
                    tidpelanggan.setText("");
                    tnamapelanggan.setText("");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pasien kunjungan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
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

    private void refreshNewPembayaranId() {
        if (!btnsimpan.isEnabled()) {
            return;
        }
        try (Connection c = Db.getConnection()) {
            tno.setText(AutoId.nextPembayaran(c));
        } catch (Exception e) {
            tno.setText("");
            JOptionPane.showMessageDialog(this, "Gagal membuat ID pembayaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
        tidpelanggan.setText(String.valueOf(tabeltransaksi.getValueAt(row, 2)));
        tnamapelanggan.setText(String.valueOf(tabeltransaksi.getValueAt(row, 3)));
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
        loadObatCombo();
        refreshNewPembayaranId();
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
        jLabel2 = new javax.swing.JLabel();
        btnsimpan = new javax.swing.JButton();
        btnhapus = new javax.swing.JButton();
        btnedit = new javax.swing.JButton();
        btnbatal = new javax.swing.JButton();
        btnkeluar = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabelKun = new javax.swing.JLabel();
        cmbKunjungan = new javax.swing.JComboBox<>();
        tno = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        tidpelanggan = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        tnamapelanggan = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        cmbObat = new javax.swing.JComboBox<>();
        jLabelFlowBayar = new javax.swing.JLabel();
        tnamaobat = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        cmbjenis = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        tharga = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        tjumlahbeli = new javax.swing.JTextField();
        btnhitung = new javax.swing.JButton();
        ttotal = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabeltransaksi = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/logo.png")));
        jLabel4.setOpaque(false);
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 72, 720, 560));

        jPanel2.setBackground(new java.awt.Color(0, 60, 67));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon.png"))); // NOI18N
        jLabel2.setText("PEMBAYARAN / TAGIHAN OBAT");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 270, 80));

        btnsimpan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnsimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/folder (1).png"))); // NOI18N
        btnsimpan.setText("SIMPAN");
        btnsimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnsimpanActionPerformed(evt);
            }
        });
        jPanel2.add(btnsimpan, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 180, 200, 50));

        btnhapus.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnhapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/delete.png"))); // NOI18N
        btnhapus.setText("HAPUS");
        btnhapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnhapusActionPerformed(evt);
            }
        });
        jPanel2.add(btnhapus, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 250, 200, 50));

        btnedit.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnedit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/edit-info.png"))); // NOI18N
        btnedit.setText("EDIT");
        btnedit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneditActionPerformed(evt);
            }
        });
        jPanel2.add(btnedit, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 320, 200, 50));

        btnbatal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnbatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/no.png"))); // NOI18N
        btnbatal.setText("BATAL");
        btnbatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnbatalActionPerformed(evt);
            }
        });
        jPanel2.add(btnbatal, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 390, 200, 60));

        btnkeluar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnkeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/shutdown (1).png"))); // NOI18N
        btnkeluar.setContentAreaFilled(false);
        btnkeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnkeluarActionPerformed(evt);
            }
        });
        jPanel2.add(btnkeluar, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 690, 70, 70));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 290, 780));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("DATA TRANSAKSI PEMBAYARAN");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 28, 560, 36));

        jLabelFlowBayar.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        jLabelFlowBayar.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        jLabelFlowBayar.setText("<html><div style='width:860px'><b>Fungsi pembayaran:</b> mencatat <u>tagihan/pembelian obat</u> untuk pasien pada kunjungan. "
                + "ID dan nama pasien mengikuti kunjungan yang dipilih. Saat simpan, <b>stok gudang obat berkurang</b> sesuai jumlah.</div></html>");
        jPanel1.add(jLabelFlowBayar, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 68, 880, 48));

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/previous.png"))); // NOI18N
        jButton1.setContentAreaFilled(false);
        jButton1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton1.setDefaultCapable(false);
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(1100, 18, 90, 40));

        jLabelKun.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabelKun.setText("Kunjungan");
        jPanel1.add(jLabelKun, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 128, 100, 28));

        cmbKunjungan.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        cmbKunjungan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                onKunjunganChanged();
            }
        });
        jPanel1.add(cmbKunjungan, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 124, 400, 32));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("ID Pembayaran");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 172, 110, 24));

        tno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tnoActionPerformed(evt);
            }
        });
        jPanel1.add(tno, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 168, 240, 30));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("ID Pasien");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 212, 100, 28));

        tidpelanggan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tidpelangganActionPerformed(evt);
            }
        });
        jPanel1.add(tidpelanggan, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 208, 240, 30));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Nama Pasien");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 252, 100, 28));

        tnamapelanggan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tnamapelangganActionPerformed(evt);
            }
        });
        jPanel1.add(tnamapelanggan, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 248, 400, 30));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel12.setText("Total bayar (Rp)");
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 296, 120, 28));

        ttotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ttotalActionPerformed(evt);
            }
        });
        jPanel1.add(ttotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 292, 220, 32));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setText("Obat");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 128, 80, 24));

        cmbObat.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        cmbObat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                onObatComboChanged();
            }
        });
        jPanel1.add(cmbObat, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 154, 340, 32));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setText("Nama obat (otomatis)");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 196, 160, 24));

        tnamaobat.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        tnamaobat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tnamaobatActionPerformed(evt);
            }
        });
        jPanel1.add(tnamaobat, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 222, 340, 30));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setText("Jenis Obat");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 262, 100, 24));

        cmbjenis.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cmbjenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "~ JENIS OBAT ~", "Kapsul", "Cair", "Tablet", "Bubuk" }));
        jPanel1.add(cmbjenis, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 288, 340, 30));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setText("Harga Obat");
        jPanel1.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 328, 100, 24));

        tharga.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        jPanel1.add(tharga, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 354, 340, 30));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setText("Jumlah");
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 394, 80, 24));
        jPanel1.add(tjumlahbeli, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 420, 140, 32));

        btnhitung.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnhitung.setText("Hitung");
        btnhitung.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnhitungActionPerformed(evt);
            }
        });
        jPanel1.add(btnhitung, new org.netbeans.lib.awtextra.AbsoluteConstraints(980, 418, 90, 36));

        tabeltransaksi.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        tabeltransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID Pembayaran", "ID Kunjungan", "ID Pasien", "Nama Pasien", "Kode Obat", "Nama Obat", "Jenis Obat", "Harga Obat", "Jumlah Bayar", "Total Bayar"
            }
        ));
        jScrollPane1.setViewportView(tabeltransaksi);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 478, 880, 280));

        ThemeUtils.sendWatermarkToBack(jPanel1, jLabel4);
        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1210, 780));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnsimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnsimpanActionPerformed

        String idPembayaran = tno.getText().trim();
        String idKunjungan = extractId((String) cmbKunjungan.getSelectedItem());
        String idPasien = tidpelanggan.getText().trim();
        String namaPasien = tnamapelanggan.getText().trim();
        String kodeObat = extractId((String) cmbObat.getSelectedItem());
        String namaObat = tnamaobat.getText().trim();
        String jenisObat = String.valueOf(cmbjenis.getSelectedItem());
        String hargaStr = tharga.getText().trim();
        String jumlahStr = tjumlahbeli.getText().trim();
        String totalStr = ttotal.getText().trim();

        if (idKunjungan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih kunjungan.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (idPasien.isEmpty() || namaPasien.isEmpty() || kodeObat.isEmpty() || namaObat.isEmpty()
                || hargaStr.isEmpty() || jumlahStr.isEmpty() || totalStr.isEmpty() || jenisObat == null || jenisObat.contains("~")) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi (jenis obat harus dipilih).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (idPembayaran.isEmpty()) {
            refreshNewPembayaranId();
            idPembayaran = tno.getText().trim();
        }
        if (idPembayaran.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID pembayaran belum tersedia. Coba lagi.", "Validasi", JOptionPane.WARNING_MESSAGE);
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

        try (Connection c = Db.getConnection()) {
            try (PreparedStatement chk = c.prepareStatement("SELECT id_pasien FROM tb_kunjungan WHERE id_kunjungan = ?")) {
                chk.setString(1, idKunjungan);
                try (ResultSet r = chk.executeQuery()) {
                    if (!r.next()) {
                        JOptionPane.showMessageDialog(this, "Kunjungan tidak ditemukan.", "Validasi", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    if (!idPasien.equals(r.getString("id_pasien"))) {
                        JOptionPane.showMessageDialog(this, "ID pasien tidak sama dengan pasien pada kunjungan.", "Validasi", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            try (PreparedStatement stokPs = c.prepareStatement("SELECT stok_obat FROM tb_obat WHERE kode_obat = ?")) {
                stokPs.setString(1, kodeObat);
                try (ResultSet rs = stokPs.executeQuery()) {
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(this, "Kode obat tidak ditemukan.", "Validasi", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    if (rs.getInt("stok_obat") < jumlah) {
                        JOptionPane.showMessageDialog(this, "Stok obat tidak mencukupi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            c.setAutoCommit(false);
            try {
                String q = "INSERT INTO tb_pembayaran (id_pembayaran, id_kunjungan, id_pasien, kode_obat, nama_obat, jenis_obat, harga, jumlah, total) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(q)) {
                    ps.setString(1, idPembayaran);
                    ps.setString(2, idKunjungan);
                    ps.setString(3, idPasien);
                    ps.setString(4, kodeObat);
                    ps.setString(5, namaObat);
                    ps.setString(6, jenisObat);
                    ps.setInt(7, harga);
                    ps.setInt(8, jumlah);
                    ps.setInt(9, total);
                    ps.executeUpdate();
                }
                try (PreparedStatement psSt = c.prepareStatement("UPDATE tb_obat SET stok_obat = stok_obat - ? WHERE kode_obat = ?")) {
                    psSt.setInt(1, jumlah);
                    psSt.setString(2, kodeObat);
                    int u = psSt.executeUpdate();
                    if (u == 0) {
                        throw new Exception("Kode obat tidak ditemukan untuk update stok.");
                    }
                }
                c.commit();
                JOptionPane.showMessageDialog(this, "Data pembayaran berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                tampilpenjualan();
                backToInputMode();
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btnsimpanActionPerformed

    private void btnhapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnhapusActionPerformed
        String id = tno.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih baris / ID pembayaran.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String q = "DELETE FROM tb_pembayaran WHERE id_pembayaran = ?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, id);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Data pembayaran berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            tampilpenjualan();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal hapus: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btnhapusActionPerformed

    private void btneditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneditActionPerformed

        String idPembayaran = tno.getText().trim();
        if (idPembayaran.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diedit.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idKunjungan = extractId((String) cmbKunjungan.getSelectedItem());
        String idPasien = tidpelanggan.getText().trim();
        String namaPasien = tnamapelanggan.getText().trim();
        String kodeObat = extractId((String) cmbObat.getSelectedItem());
        String namaObat = tnamaobat.getText().trim();
        String jenisObat = String.valueOf(cmbjenis.getSelectedItem());
        String hargaStr = tharga.getText().trim();
        String jumlahStr = tjumlahbeli.getText().trim();
        String totalStr = ttotal.getText().trim();

        if (idKunjungan.isEmpty() || idPasien.isEmpty() || namaPasien.isEmpty() || kodeObat.isEmpty() || namaObat.isEmpty()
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

        try (Connection c = Db.getConnection();
             PreparedStatement chk = c.prepareStatement("SELECT id_pasien FROM tb_kunjungan WHERE id_kunjungan = ?")) {
            chk.setString(1, idKunjungan);
            try (ResultSet r = chk.executeQuery()) {
                if (!r.next() || !idPasien.equals(r.getString("id_pasien"))) {
                    JOptionPane.showMessageDialog(this, "Pasien tidak cocok dengan kunjungan.", "Validasi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Validasi gagal: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String q = "UPDATE tb_pembayaran SET id_kunjungan=?, id_pasien=?, kode_obat=?, nama_obat=?, jenis_obat=?, harga=?, jumlah=?, total=? WHERE id_pembayaran=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, idKunjungan);
            ps.setString(2, idPasien);
            ps.setString(3, kodeObat);
            ps.setString(4, namaObat);
            ps.setString(5, jenisObat);
            ps.setInt(6, harga);
            ps.setInt(7, jumlah);
            ps.setInt(8, total);
            ps.setString(9, idPembayaran);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Data pembayaran berhasil diupdate.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            tampilpenjualan();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal edit: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btneditActionPerformed

    private void btnbatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnbatalActionPerformed

        tidpelanggan.setText("");
        tnamapelanggan.setText("");
        cmbObat.setSelectedIndex(0);
        tnamaobat.setText("");
        tharga.setText("");
        tjumlahbeli.setText("");
        ttotal.setText("");
        tidpelanggan.requestFocus();
        JOptionPane.showMessageDialog(this, "Input dibersihkan.", "Info", JOptionPane.INFORMATION_MESSAGE);
        backToInputMode();

    }//GEN-LAST:event_btnbatalActionPerformed

    private void btnkeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnkeluarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnkeluarActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        Menu menu = new Menu();
        menu.setVisible(true);
        this.dispose();

    }//GEN-LAST:event_jButton1ActionPerformed

    private void tnoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tnoActionPerformed

    }//GEN-LAST:event_tnoActionPerformed

    private void tidpelangganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tidpelangganActionPerformed

        String id = tidpelanggan.getText().trim();
        if (id.isEmpty()) return;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT nama_pasien FROM tb_pasien WHERE id_pasien = ?")) {
            ps.setString(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    tnamapelanggan.setText(r.getString("nama_pasien"));
                } else {
                    JOptionPane.showMessageDialog(this, "ID pasien tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal lookup pasien: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_tidpelangganActionPerformed

    private void tnamapelangganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tnamapelangganActionPerformed

    }//GEN-LAST:event_tnamapelangganActionPerformed

    private void tnamaobatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tnamaobatActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tnamaobatActionPerformed

    private void btnhitungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnhitungActionPerformed
        try {
            int jumlahbeli = Integer.parseInt(tjumlahbeli.getText().trim());
            int harga = Integer.parseInt(tharga.getText().trim());
            ttotal.setText(String.valueOf(harga * jumlahbeli));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Isi harga dan jumlah dengan angka valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnhitungActionPerformed

    private void ttotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ttotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ttotalActionPerformed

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
            java.util.logging.Logger.getLogger(Pembayaran.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Pembayaran.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Pembayaran.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Pembayaran.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Pembayaran().setVisible(true);
            }
        });
    }
    
     private void tampilpenjualan(){
        DefaultTableModel tableModel= new DefaultTableModel();
        tableModel.addColumn("ID Pembayaran");
        tableModel.addColumn("ID Kunjungan");
        tableModel.addColumn("ID Pasien");
        tableModel.addColumn("Nama Pasien");
        tableModel.addColumn("Kode Obat");
        tableModel.addColumn("Nama Obat");
        tableModel.addColumn("Jenis Obat");
        tableModel.addColumn("Harga Obat");
        tableModel.addColumn("Jumlah Bayar");
        tableModel.addColumn("Total Bayar");
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT b.id_pembayaran, b.id_kunjungan, b.id_pasien, p.nama_pasien, b.kode_obat, b.nama_obat, b.jenis_obat, b.harga, b.jumlah, b.total "
                             + "FROM tb_pembayaran b JOIN tb_pasien p ON p.id_pasien = b.id_pasien ORDER BY b.id_pembayaran DESC");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                tableModel.addRow(new Object[]{
                    r.getString("id_pembayaran"),
                    r.getString("id_kunjungan"),
                    r.getString("id_pasien"),
                    r.getString("nama_pasien"),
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
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelFlowBayar;
    private javax.swing.JLabel jLabelKun;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabeltransaksi;
    private javax.swing.JTextField tharga;
    private javax.swing.JTextField tidpelanggan;
    private javax.swing.JTextField tjumlahbeli;
    private javax.swing.JTextField tnamaobat;
    private javax.swing.JTextField tnamapelanggan;
    private javax.swing.JTextField tno;
    private javax.swing.JTextField ttotal;
    // End of variables declaration//GEN-END:variables
}




