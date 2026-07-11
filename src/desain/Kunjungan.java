package desain;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Transaksi induk: kunjungan / episode rawat inap, mengikat pasien, kamar opsional, dan dokter DPJP opsional.
 */
public class Kunjungan extends javax.swing.JFrame {

    private static final String NONE_KAMAR = "(Tanpa kamar)";
    private static final String NONE_DOKTER = "(Tidak ada DPJP)";

    public Kunjungan() {
        initComponents();
        ThemeUtils.applyHospitalTheme(this);
        tid.setEditable(false);
        loadPasienCombo();
        loadKamarCombo();
        loadDokterCombo();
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
        selectComboById(cmbPasien, String.valueOf(tabel.getValueAt(row, 1)));
        ttglMasuk.setText(fmtCell(tabel.getValueAt(row, 3)));
        Object pulang = tabel.getValueAt(row, 4);
        ttglKeluar.setText(pulang == null ? "" : fmtCell(pulang));
        selectKamarById(String.valueOf(tabel.getValueAt(row, 5)));
        cmbStatus.setSelectedItem(String.valueOf(tabel.getValueAt(row, 6)));
        selectDokterByNameOrId(String.valueOf(tabel.getValueAt(row, 7)));
        btnedit.setEnabled(true);
        btnhapus.setEnabled(true);
        btnsimpan.setEnabled(false);
    }

    private static String fmtCell(Object o) {
        if (o == null) {
            return "";
        }
        String s = String.valueOf(o);
        if (s.length() >= 19) {
            return s.substring(0, 19).replace('T', ' ');
        }
        return s;
    }

    private void selectComboById(JComboBox<String> combo, String idPasien) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (extractId(combo.getItemAt(i)).equals(idPasien)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectKamarById(String idOrDash) {
        if (idOrDash == null || idOrDash.isEmpty() || "-".equals(idOrDash)) {
            cmbKamar.setSelectedIndex(0);
            return;
        }
        for (int i = 0; i < cmbKamar.getItemCount(); i++) {
            if (extractId(cmbKamar.getItemAt(i)).equals(idOrDash.trim())) {
                cmbKamar.setSelectedIndex(i);
                return;
            }
        }
        cmbKamar.setSelectedIndex(0);
    }

    private void selectDokterByNameOrId(String namaDokterCell) {
        cmbDokter.setSelectedIndex(0);
        if (namaDokterCell == null || namaDokterCell.isEmpty() || "-".equals(namaDokterCell)) {
            return;
        }
        for (int i = 1; i < cmbDokter.getItemCount(); i++) {
            String item = cmbDokter.getItemAt(i);
            if (item.contains(namaDokterCell) || extractId(item).equals(namaDokterCell)) {
                cmbDokter.setSelectedIndex(i);
                return;
            }
        }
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
            tid.setText(AutoId.nextKunjungan(c));
        } catch (Exception e) {
            tid.setText("");
            JOptionPane.showMessageDialog(this, "Gagal membuat ID kunjungan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPasienCombo() {
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id_pasien, nama_pasien FROM tb_pasien ORDER BY nama_pasien");
             ResultSet r = ps.executeQuery()) {
            java.util.Vector<String> v = new java.util.Vector<>();
            while (r.next()) {
                v.add(r.getString("id_pasien") + " | " + r.getString("nama_pasien"));
            }
            cmbPasien.setModel(new DefaultComboBoxModel<>(v));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load pasien: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadKamarCombo() {
        java.util.Vector<String> v = new java.util.Vector<>();
        v.add(NONE_KAMAR);
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id_kamar, nama_ruang, kelas FROM tb_kamar WHERE aktif=1 ORDER BY nama_ruang");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                v.add(r.getString("id_kamar") + " | " + r.getString("nama_ruang") + " (" + r.getString("kelas") + ")");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load kamar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        cmbKamar.setModel(new DefaultComboBoxModel<>(v));
    }

    private void loadDokterCombo() {
        java.util.Vector<String> v = new java.util.Vector<>();
        v.add(NONE_DOKTER);
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id_dokter, nama_dokter FROM tb_dokter ORDER BY nama_dokter");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                v.add(r.getString("id_dokter") + " | " + r.getString("nama_dokter"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load dokter: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        cmbDokter.setModel(new DefaultComboBoxModel<>(v));
    }

    private static String extractId(String item) {
        if (item == null) {
            return "";
        }
        int p = item.indexOf('|');
        return p > 0 ? item.substring(0, p).trim() : item.trim();
    }

    private static Timestamp parseDateTime(String text, boolean required) throws Exception {
        if (text == null || text.trim().isEmpty()) {
            if (required) {
                throw new Exception("Tanggal masuk wajib diisi.");
            }
            return null;
        }
        String t = text.trim().replace('T', ' ');
        if (t.length() == 10) {
            t += " 00:00:00";
        }
        return Timestamp.valueOf(t);
    }

    private void initComponents() {
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jLabelId = new javax.swing.JLabel();
        tid = new javax.swing.JTextField();
        jLabelPas = new javax.swing.JLabel();
        cmbPasien = new javax.swing.JComboBox<>();
        jLabelMasuk = new javax.swing.JLabel();
        ttglMasuk = new DatePickerField();
        jLabelKeluar = new javax.swing.JLabel();
        ttglKeluar = new DatePickerField();
        jLabelKamar = new javax.swing.JLabel();
        cmbKamar = new javax.swing.JComboBox<>();
        jLabelStat = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>(new String[]{"dirawat", "selesai"});
        jLabelDok = new javax.swing.JLabel();
        cmbDokter = new javax.swing.JComboBox<>();
        jHint = new javax.swing.JLabel();
        btnsimpan = new javax.swing.JButton();
        btnhapus = new javax.swing.JButton();
        btnedit = new javax.swing.JButton();
        btnbatal = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        jLabelWatermark = new JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Kunjungan Rawat Inap");
        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabelWatermark.setHorizontalAlignment(SwingConstants.CENTER);
        jLabelWatermark.setIcon(new ImageIcon(getClass().getResource("/img/logo_nobackgorund.png")));
        jLabelWatermark.setOpaque(false);
        jPanel1.add(jLabelWatermark, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 200, 520, 260));

        jPanel2.setBackground(new java.awt.Color(0, 60, 67));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20));
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("TRANSAKSI KUNJUNGAN");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 16, 280, 36));
        jButton5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/back_12955.png")));
        jButton5.setContentAreaFilled(false);
        jButton5.addActionListener(evt -> {
            new Menu().setVisible(true);
            dispose();
        });
        jPanel2.add(jButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(900, 10, 80, 50));
        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1000, 70));

        int y = 90;
        jLabelId.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabelId.setText("ID Kunjungan");
        jPanel1.add(jLabelId, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, y, 120, 28));
        jPanel1.add(tid, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, y - 2, 200, 32));
        y += 48;
        jLabelPas.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabelPas.setText("Pasien");
        jPanel1.add(jLabelPas, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, y, 120, 28));
        jPanel1.add(cmbPasien, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, y - 2, 420, 32));
        y += 48;
        jLabelMasuk.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabelMasuk.setText("Tanggal masuk");
        jPanel1.add(jLabelMasuk, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, y, 120, 28));
        jPanel1.add(ttglMasuk, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, y - 2, 200, 32));
        jLabelKeluar.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabelKeluar.setText("Tanggal keluar");
        jPanel1.add(jLabelKeluar, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, y, 120, 28));
        jPanel1.add(ttglKeluar, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, y - 2, 200, 32));
        y += 48;
        jLabelKamar.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabelKamar.setText("Kamar");
        jPanel1.add(jLabelKamar, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, y, 120, 28));
        jPanel1.add(cmbKamar, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, y - 2, 360, 32));
        jLabelStat.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabelStat.setText("Status");
        jPanel1.add(jLabelStat, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, y, 80, 28));
        jPanel1.add(cmbStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, y - 2, 140, 32));
        y += 48;
        jLabelDok.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabelDok.setText("Dokter DPJP");
        jPanel1.add(jLabelDok, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, y, 120, 28));
        jPanel1.add(cmbDokter, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, y - 2, 420, 32));
        y += 40;
        jHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        jHint.setText("Tanggal: klik … untuk kalender, atau ketik yyyy-MM-dd / yyyy-MM-dd HH:mm:ss");
        jPanel1.add(jHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, y, 500, 22));
        y += 36;
        btnsimpan.setText("SIMPAN");
        btnsimpan.addActionListener(evt -> btnsimpanActionPerformed(evt));
        jPanel1.add(btnsimpan, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, y, 100, 36));
        btnhapus.setText("HAPUS");
        btnhapus.addActionListener(evt -> btnhapusActionPerformed(evt));
        jPanel1.add(btnhapus, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, y, 100, 36));
        btnedit.setText("EDIT");
        btnedit.addActionListener(evt -> btneditActionPerformed(evt));
        jPanel1.add(btnedit, new org.netbeans.lib.awtextra.AbsoluteConstraints(236, y, 100, 36));
        btnbatal.setText("BATAL");
        btnbatal.addActionListener(evt -> btnbatalActionPerformed(evt));
        jPanel1.add(btnbatal, new org.netbeans.lib.awtextra.AbsoluteConstraints(342, y, 100, 36));
        y += 52;
        tabel.setModel(new DefaultTableModel());
        jScrollPane1.setViewportView(tabel);
        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, y, 940, 260));

        jPanel1.setPreferredSize(new java.awt.Dimension(1000, 640));
        ThemeUtils.sendWatermarkToBack(jPanel1, jLabelWatermark);
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private void btnsimpanActionPerformed(java.awt.event.ActionEvent evt) {
        String id = tid.getText().trim();
        String idPasien = extractId((String) cmbPasien.getSelectedItem());
        if (idPasien.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih pasien.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Timestamp tMasuk = parseDateTime(ttglMasuk.getText(), true);
            Timestamp tKeluar = parseDateTime(ttglKeluar.getText(), false);
            String idKamar = null;
            if (cmbKamar.getSelectedIndex() > 0) {
                idKamar = extractId((String) cmbKamar.getSelectedItem());
            }
            String idDokter = null;
            if (cmbDokter.getSelectedIndex() > 0) {
                idDokter = extractId((String) cmbDokter.getSelectedItem());
            }
            String status = String.valueOf(cmbStatus.getSelectedItem());
            if (id.isEmpty()) {
                refreshNewId();
                id = tid.getText().trim();
            }
            String q = "INSERT INTO tb_kunjungan (id_kunjungan, id_pasien, tanggal_masuk, tanggal_keluar, id_kamar, status, id_dokter_dpjp) VALUES (?,?,?,?,?,?,?)";
            try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
                ps.setString(1, id);
                ps.setString(2, idPasien);
                ps.setTimestamp(3, tMasuk);
                if (tKeluar == null) {
                    ps.setNull(4, Types.TIMESTAMP);
                } else {
                    ps.setTimestamp(4, tKeluar);
                }
                if (idKamar == null) {
                    ps.setNull(5, Types.VARCHAR);
                } else {
                    ps.setString(5, idKamar);
                }
                ps.setString(6, status);
                if (idDokter == null) {
                    ps.setNull(7, Types.VARCHAR);
                } else {
                    ps.setString(7, idDokter);
                }
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Kunjungan disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                tampil();
                backToInputMode();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnhapusActionPerformed(java.awt.event.ActionEvent evt) {
        String id = tid.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM tb_kunjungan WHERE id_kunjungan=?")) {
            ps.setString(1, id);
            int n = ps.executeUpdate();
            if (n == 0) {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Kunjungan dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            tampil();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal hapus (hapus dulu transaksi turunan): " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btneditActionPerformed(java.awt.event.ActionEvent evt) {
        String id = tid.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        String idPasien = extractId((String) cmbPasien.getSelectedItem());
        if (idPasien.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih pasien.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Timestamp tMasuk = parseDateTime(ttglMasuk.getText(), true);
            Timestamp tKeluar = parseDateTime(ttglKeluar.getText(), false);
            String idKamar = null;
            if (cmbKamar.getSelectedIndex() > 0) {
                idKamar = extractId((String) cmbKamar.getSelectedItem());
            }
            String idDokter = null;
            if (cmbDokter.getSelectedIndex() > 0) {
                idDokter = extractId((String) cmbDokter.getSelectedItem());
            }
            String status = String.valueOf(cmbStatus.getSelectedItem());
            String q = "UPDATE tb_kunjungan SET id_pasien=?, tanggal_masuk=?, tanggal_keluar=?, id_kamar=?, status=?, id_dokter_dpjp=? WHERE id_kunjungan=?";
            try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
                ps.setString(1, idPasien);
                ps.setTimestamp(2, tMasuk);
                if (tKeluar == null) {
                    ps.setNull(3, Types.TIMESTAMP);
                } else {
                    ps.setTimestamp(3, tKeluar);
                }
                if (idKamar == null) {
                    ps.setNull(4, Types.VARCHAR);
                } else {
                    ps.setString(4, idKamar);
                }
                ps.setString(5, status);
                if (idDokter == null) {
                    ps.setNull(6, Types.VARCHAR);
                } else {
                    ps.setString(6, idDokter);
                }
                ps.setString(7, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Kunjungan diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                tampil();
                backToInputMode();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal edit: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnbatalActionPerformed(java.awt.event.ActionEvent evt) {
        ttglMasuk.setText("");
        ttglKeluar.setText("");
        cmbStatus.setSelectedIndex(0);
        cmbKamar.setSelectedIndex(0);
        cmbDokter.setSelectedIndex(0);
        JOptionPane.showMessageDialog(this, "Input dibersihkan.", "Info", JOptionPane.INFORMATION_MESSAGE);
        backToInputMode();
    }

    private void tampil() {
        DefaultTableModel m = new DefaultTableModel();
        m.addColumn("ID Kunjungan");
        m.addColumn("ID Pasien");
        m.addColumn("Nama Pasien");
        m.addColumn("Tgl Masuk");
        m.addColumn("Tgl Keluar");
        m.addColumn("ID Kamar");
        m.addColumn("Status");
        m.addColumn("Dokter DPJP");
        String sql = "SELECT k.id_kunjungan, k.id_pasien, p.nama_pasien, k.tanggal_masuk, k.tanggal_keluar, k.id_kamar, k.status, d.nama_dokter "
                + "FROM tb_kunjungan k JOIN tb_pasien p ON p.id_pasien = k.id_pasien "
                + "LEFT JOIN tb_dokter d ON d.id_dokter = k.id_dokter_dpjp ORDER BY k.tanggal_masuk DESC";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                m.addRow(new Object[]{
                    r.getString("id_kunjungan"),
                    r.getString("id_pasien"),
                    r.getString("nama_pasien"),
                    r.getTimestamp("tanggal_masuk"),
                    r.getTimestamp("tanggal_keluar"),
                    r.getString("id_kamar"),
                    r.getString("status"),
                    r.getString("nama_dokter")
                });
            }
            tabel.setModel(m);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private javax.swing.JButton btnbatal;
    private javax.swing.JButton btnedit;
    private javax.swing.JButton btnhapus;
    private javax.swing.JButton btnsimpan;
    private javax.swing.JButton jButton5;
    private javax.swing.JComboBox<String> cmbDokter;
    private javax.swing.JComboBox<String> cmbKamar;
    private javax.swing.JComboBox<String> cmbPasien;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel jHint;
    private javax.swing.JLabel jLabelWatermark;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabelDok;
    private javax.swing.JLabel jLabelId;
    private javax.swing.JLabel jLabelKamar;
    private javax.swing.JLabel jLabelKeluar;
    private javax.swing.JLabel jLabelMasuk;
    private javax.swing.JLabel jLabelPas;
    private javax.swing.JLabel jLabelStat;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabel;
    private javax.swing.JTextField tid;
    private DatePickerField ttglKeluar;
    private DatePickerField ttglMasuk;
}
