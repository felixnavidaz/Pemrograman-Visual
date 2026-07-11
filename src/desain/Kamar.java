package desain;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Master data kamar / ruang rawat inap.
 */
public class Kamar extends javax.swing.JFrame {

    public Kamar() {
        initComponents();
        ThemeUtils.applyHospitalTheme(this);
        tid.setEditable(false);
        tampil();
        initFormMode();
        refreshNewId();
        SwingUtilities.invokeLater(() -> {
            ThemeUtils.sendWatermarkToBack(jPanel1, jLabelWatermark);
            ThemeUtils.centerLabelInParent(jPanel1, jLabelWatermark);
        });
    }

    private void initFormMode() {
        btnedit.setEnabled(false);
        btnhapus.setEnabled(false);
        btnsimpan.setEnabled(true);
        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                applyRow();
            }
        });
    }

    private void applyRow() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            return;
        }
        tid.setText(String.valueOf(tabel.getValueAt(row, 0)));
        tnama.setText(String.valueOf(tabel.getValueAt(row, 1)));
        tkelas.setText(String.valueOf(tabel.getValueAt(row, 2)));
        ttarif.setText(String.valueOf(tabel.getValueAt(row, 3)));
        chkAktif.setSelected(Boolean.TRUE.equals(tabel.getValueAt(row, 4)) || "1".equals(String.valueOf(tabel.getValueAt(row, 4))));
        btnedit.setEnabled(true);
        btnhapus.setEnabled(true);
        btnsimpan.setEnabled(false);
    }

    private void backToInputMode() {
        tabel.clearSelection();
        btnedit.setEnabled(false);
        btnhapus.setEnabled(false);
        btnsimpan.setEnabled(true);
        refreshNewId();
    }

    private void refreshNewId() {
        if (!btnsimpan.isEnabled()) {
            return;
        }
        try (Connection c = Db.getConnection()) {
            tid.setText(AutoId.nextKamar(c));
        } catch (Exception e) {
            tid.setText("");
            JOptionPane.showMessageDialog(this, "Gagal membuat ID kamar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initComponents() {
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        tid = new javax.swing.JTextField();
        tnama = new javax.swing.JTextField();
        tkelas = new javax.swing.JTextField();
        ttarif = new javax.swing.JTextField();
        chkAktif = new javax.swing.JCheckBox();
        jLabelWatermark = new javax.swing.JLabel();
        btnsimpan = new javax.swing.JButton();
        btnhapus = new javax.swing.JButton();
        btnedit = new javax.swing.JButton();
        btnbatal = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Data Kamar");
        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabelWatermark.setHorizontalAlignment(SwingConstants.CENTER);
        jLabelWatermark.setIcon(new ImageIcon(getClass().getResource("/img/logo_nobackgorund.png")));
        jLabelWatermark.setOpaque(false);
        jPanel1.add(jLabelWatermark, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 180, 520, 260));

        jPanel2.setBackground(new java.awt.Color(0, 60, 67));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 22));
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("MASTER KAMAR");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 20, 220, 40));

        jButton5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/back_12955.png")));
        jButton5.setContentAreaFilled(false);
        jButton5.addActionListener(evt -> jButton5ActionPerformed(evt));
        jPanel2.add(jButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(900, 10, 80, 50));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1000, 80));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel2.setText("ID Kamar");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, 100, 30));
        jPanel1.add(tid, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 105, 220, 36));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel3.setText("Nama Ruang");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 160, 100, 30));
        jPanel1.add(tnama, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 155, 320, 36));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel4.setText("Kelas");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 210, 100, 30));
        jPanel1.add(tkelas, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 205, 220, 36));

        javax.swing.JLabel jLabelTarif = new javax.swing.JLabel();
        jLabelTarif.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabelTarif.setText("Tarif / hari (Rp)");
        jPanel1.add(jLabelTarif, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 258, 120, 30));
        jPanel1.add(ttarif, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 253, 220, 36));

        chkAktif.setFont(new java.awt.Font("Segoe UI", 1, 12));
        chkAktif.setSelected(true);
        chkAktif.setText("Aktif");
        jPanel1.add(chkAktif, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 300, 120, 30));

        btnsimpan.setText("SIMPAN");
        btnsimpan.addActionListener(evt -> btnsimpanActionPerformed(evt));
        jPanel1.add(btnsimpan, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 348, 100, 40));

        btnhapus.setText("HAPUS");
        btnhapus.addActionListener(evt -> btnhapusActionPerformed(evt));
        jPanel1.add(btnhapus, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 348, 100, 40));

        btnedit.setText("EDIT");
        btnedit.addActionListener(evt -> btneditActionPerformed(evt));
        jPanel1.add(btnedit, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 348, 100, 40));

        btnbatal.setText("BATAL");
        btnbatal.addActionListener(evt -> btnbatalActionPerformed(evt));
        jPanel1.add(btnbatal, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 348, 100, 40));

        tabel.setModel(new DefaultTableModel(new Object[][]{}, new String[]{"ID Kamar", "Nama Ruang", "Kelas", "Tarif/hari", "Aktif"}));
        jScrollPane1.setViewportView(tabel);
        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 408, 920, 240));

        jPanel1.setPreferredSize(new java.awt.Dimension(1000, 700));
        ThemeUtils.sendWatermarkToBack(jPanel1, jLabelWatermark);
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {
        new Menu().setVisible(true);
        dispose();
    }

    private void btnsimpanActionPerformed(java.awt.event.ActionEvent evt) {
        String id = tid.getText().trim();
        String nama = tnama.getText().trim();
        String kelas = tkelas.getText().trim();
        String tarifStr = ttarif.getText().trim();
        if (nama.isEmpty() || kelas.isEmpty() || tarifStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama ruang, kelas, dan tarif harian wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int tarif;
        try {
            tarif = Integer.parseInt(tarifStr.replace(".", "").replace(",", ""));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Tarif harian harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (id.isEmpty()) {
            refreshNewId();
            id = tid.getText().trim();
        }
        int aktif = chkAktif.isSelected() ? 1 : 0;
        String q = "INSERT INTO tb_kamar (id_kamar, nama_ruang, kelas, tarif_harian, aktif) VALUES (?,?,?,?,?)";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, kelas);
            ps.setInt(4, tarif);
            ps.setInt(5, aktif);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data kamar disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            tampil();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnhapusActionPerformed(java.awt.event.ActionEvent evt) {
        String id = tid.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM tb_kamar WHERE id_kamar=?")) {
            ps.setString(1, id);
            int n = ps.executeUpdate();
            if (n == 0) {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Data kamar dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            tampil();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal hapus (mungkin masih dipakai kunjungan): " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btneditActionPerformed(java.awt.event.ActionEvent evt) {
        String id = tid.getText().trim();
        String nama = tnama.getText().trim();
        String kelas = tkelas.getText().trim();
        String tarifStr = ttarif.getText().trim();
        if (id.isEmpty() || nama.isEmpty() || kelas.isEmpty() || tarifStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lengkapi data.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int tarif;
        try {
            tarif = Integer.parseInt(tarifStr.replace(".", "").replace(",", ""));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Tarif harian harus angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int aktif = chkAktif.isSelected() ? 1 : 0;
        String q = "UPDATE tb_kamar SET nama_ruang=?, kelas=?, tarif_harian=?, aktif=? WHERE id_kamar=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, nama);
            ps.setString(2, kelas);
            ps.setInt(3, tarif);
            ps.setInt(4, aktif);
            ps.setString(5, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data kamar diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            tampil();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal edit: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnbatalActionPerformed(java.awt.event.ActionEvent evt) {
        tnama.setText("");
        tkelas.setText("");
        ttarif.setText("");
        chkAktif.setSelected(true);
        JOptionPane.showMessageDialog(this, "Input dibersihkan.", "Info", JOptionPane.INFORMATION_MESSAGE);
        backToInputMode();
    }

    private void tampil() {
        DefaultTableModel m = new DefaultTableModel();
        m.addColumn("ID Kamar");
        m.addColumn("Nama Ruang");
        m.addColumn("Kelas");
        m.addColumn("Tarif/hari");
        m.addColumn("Aktif");
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id_kamar, nama_ruang, kelas, tarif_harian, aktif FROM tb_kamar ORDER BY id_kamar");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                m.addRow(new Object[]{
                    r.getString("id_kamar"),
                    r.getString("nama_ruang"),
                    r.getString("kelas"),
                    r.getInt("tarif_harian"),
                    r.getInt("aktif") == 1
                });
            }
            tabel.setModel(m);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data (pastikan kolom tarif_harian ada — jalankan sql/migration_add_tarif_kamar.sql): " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private javax.swing.JButton btnbatal;
    private javax.swing.JButton btnedit;
    private javax.swing.JButton btnhapus;
    private javax.swing.JButton btnsimpan;
    private javax.swing.JCheckBox chkAktif;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabelWatermark;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabel;
    private javax.swing.JTextField tid;
    private javax.swing.JTextField tkelas;
    private javax.swing.JTextField tnama;
    private javax.swing.JTextField ttarif;
}
