package desain;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class Obat extends javax.swing.JFrame {
    
    private String tgl ;
    private Connection con ;
    private ResultSet rs;
    DefaultTableModel tbl;
            
    public Obat() {
        initComponents();
        ThemeUtils.applyHospitalTheme(this);
        widenCrudButtons();
        tkode.setEditable(false);
        tampilobat();
        ThemeUtils.centerLabelInParent(jPanel1, jLabel8);
        initFormMode();
        refreshNewObatKode();
    }

    private void refreshNewObatKode() {
        if (!btn_simpan.isEnabled()) {
            return;
        }
        try (Connection c = Db.getConnection()) {
            tkode.setText(AutoId.nextObat(c));
        } catch (Exception e) {
            tkode.setText("");
            JOptionPane.showMessageDialog(this, "Gagal membuat kode obat: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void widenCrudButtons() {
        try {
            java.awt.Rectangle b1 = btn_simpan.getBounds();
            btn_simpan.setBounds(b1.x, b1.y, 120, b1.height);
            java.awt.Rectangle b2 = btn_hapus.getBounds();
            btn_hapus.setBounds(b2.x, b2.y, 120, b2.height);
            java.awt.Rectangle b3 = btn_edit.getBounds();
            btn_edit.setBounds(b3.x, b3.y, 120, b3.height);
            java.awt.Rectangle b4 = btn_batal.getBounds();
            btn_batal.setBounds(b4.x, b4.y, 120, b4.height);
        } catch (Exception ignored) {
        }
    }

    private void initFormMode() {
        btn_edit.setEnabled(false);
        btn_hapus.setEnabled(false);
        btn_simpan.setEnabled(true);
        btn_batal.setEnabled(true);
        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                applySelectedRowToForm();
            }
        });
    }

    private void applySelectedRowToForm() {
        int row = tabel.getSelectedRow();
        if (row < 0) return;
        tkode.setText(String.valueOf(tabel.getValueAt(row, 0)));
        tnama.setText(String.valueOf(tabel.getValueAt(row, 1)));
        cmbjenis.setSelectedItem(String.valueOf(tabel.getValueAt(row, 2)));
        tstok.setText(String.valueOf(tabel.getValueAt(row, 3)));
        tharga.setText(String.valueOf(tabel.getValueAt(row, 4)));
        btn_edit.setEnabled(true);
        btn_hapus.setEnabled(true);
        btn_simpan.setEnabled(false);
    }

    private void backToInputMode() {
        tabel.clearSelection();
        btn_edit.setEnabled(false);
        btn_hapus.setEnabled(false);
        btn_simpan.setEnabled(true);
        refreshNewObatKode();
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btn_back = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        tkode = new javax.swing.JTextField();
        tnama = new javax.swing.JTextField();
        tstok = new javax.swing.JTextField();
        tharga = new javax.swing.JTextField();
        btn_simpan = new javax.swing.JButton();
        btn_edit = new javax.swing.JButton();
        btn_hapus = new javax.swing.JButton();
        btn_batal = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        cmbjenis = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        jLabel8 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 60, 67));
        jPanel2.setPreferredSize(new java.awt.Dimension(829, 50));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel1.setText("DATA OBAT ");
        jLabel1.setPreferredSize(new java.awt.Dimension(10, 10));
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(116, 21, 188, 43));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon.png"))); // NOI18N
        jLabel2.setPreferredSize(new java.awt.Dimension(15, 15));
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 0, 80, 80));

        btn_back.setBackground(new java.awt.Color(255, 255, 255));
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/back_12955.png"))); // NOI18N
        btn_back.setAutoscrolls(true);
        btn_back.setBorder(null);
        btn_back.setContentAreaFilled(false);
        btn_back.setDefaultCapable(false);
        btn_back.setDoubleBuffered(true);
        btn_back.setFocusCycleRoot(true);
        btn_back.setPreferredSize(new java.awt.Dimension(10, 10));
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel2.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 10, 89, 67));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1059, 88));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Kode Obat");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(74, 109, 79, 31));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Nama Obat");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(74, 180, 79, 31));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Stok Obat");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(74, 325, 75, 31));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Harga Obat");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(74, 399, 79, 32));

        tkode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tkodeActionPerformed(evt);
            }
        });
        jPanel1.add(tkode, new org.netbeans.lib.awtextra.AbsoluteConstraints(171, 106, 303, 40));

        tnama.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        jPanel1.add(tnama, new org.netbeans.lib.awtextra.AbsoluteConstraints(171, 177, 303, 40));

        tstok.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        jPanel1.add(tstok, new org.netbeans.lib.awtextra.AbsoluteConstraints(167, 325, 303, 40));

        tharga.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        jPanel1.add(tharga, new org.netbeans.lib.awtextra.AbsoluteConstraints(171, 397, 303, 40));

        btn_simpan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_simpan.setForeground(new java.awt.Color(0, 60, 67));
        btn_simpan.setText("SIMPAN");
        btn_simpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_simpanActionPerformed(evt);
            }
        });
        jPanel1.add(btn_simpan, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 130, 83, 40));

        btn_edit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_edit.setForeground(new java.awt.Color(0, 60, 67));
        btn_edit.setText("EDIT");
        btn_edit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_editActionPerformed(evt);
            }
        });
        jPanel1.add(btn_edit, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 280, 83, 40));

        btn_hapus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_hapus.setForeground(new java.awt.Color(0, 60, 67));
        btn_hapus.setText("HAPUS");
        btn_hapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_hapusActionPerformed(evt);
            }
        });
        jPanel1.add(btn_hapus, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 200, 83, 40));

        btn_batal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_batal.setForeground(new java.awt.Color(0, 60, 67));
        btn_batal.setText("BATAL");
        btn_batal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_batalActionPerformed(evt);
            }
        });
        jPanel1.add(btn_batal, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 350, 83, 40));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Jenis Obat");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(74, 251, 79, 31));

        cmbjenis.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cmbjenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "~ JENIS OBAT ~", "Kapsul", "Cair", "Tablet", "Bubuk" }));
        cmbjenis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbjenisActionPerformed(evt);
            }
        });
        jPanel1.add(cmbjenis, new org.netbeans.lib.awtextra.AbsoluteConstraints(171, 248, 303, 40));

        tabel.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Kode Obat", "Nama Obat", "Jenis Obat", "Stok obat", "Harga Obat"
            }
        ));
        jScrollPane1.setViewportView(tabel);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(59, 458, 950, 340));

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/logo_nobackgorund.png"))); // NOI18N
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 110, 440, 260));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 870));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btn_hapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_hapusActionPerformed
        String kode = tkode.getText().trim();
        if (kode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi Kode Obat yang akan dihapus.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String q = "DELETE FROM tb_obat WHERE kode_obat = ?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, kode);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Data obat berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            tampilobat();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal hapus: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_hapusActionPerformed

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        Menu menu = new Menu();
        menu.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    private void btn_batalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_batalActionPerformed
        tnama.setText("");
        tharga.setText("");
        tstok.setText("");
        tnama.requestFocus();
        JOptionPane.showMessageDialog(this, "Input dibersihkan.", "Info", JOptionPane.INFORMATION_MESSAGE);
        backToInputMode();
    }//GEN-LAST:event_btn_batalActionPerformed

    private void btn_simpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_simpanActionPerformed
        String kode = tkode.getText().trim();
        String nama = tnama.getText().trim();
        String jenis = String.valueOf(cmbjenis.getSelectedItem());
        String stokStr = tstok.getText().trim();
        String hargaStr = tharga.getText().trim();

        if (nama.isEmpty() || stokStr.isEmpty() || hargaStr.isEmpty() || jenis == null || jenis.trim().isEmpty() || jenis.contains("~")) {
            JOptionPane.showMessageDialog(this, "Nama, stok, harga, dan jenis obat wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (kode.isEmpty()) {
            refreshNewObatKode();
            kode = tkode.getText().trim();
        }
        if (kode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode obat belum tersedia. Coba lagi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int stok;
        int harga;
        try {
            stok = Integer.parseInt(stokStr);
            harga = Integer.parseInt(hargaStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Stok dan harga harus angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String q = "INSERT INTO tb_obat (kode_obat, nama_obat, jenis_obat, stok_obat, harga_obat) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setString(3, jenis);
            ps.setInt(4, stok);
            ps.setInt(5, harga);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data obat berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            tampilobat();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_simpanActionPerformed

    private void btn_editActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_editActionPerformed
        String kode = tkode.getText().trim();
        String nama = tnama.getText().trim();
        String jenis = String.valueOf(cmbjenis.getSelectedItem());
        String stokStr = tstok.getText().trim();
        String hargaStr = tharga.getText().trim();

        if (kode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi Kode Obat yang akan diedit.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nama.isEmpty() || stokStr.isEmpty() || hargaStr.isEmpty() || jenis == null || jenis.trim().isEmpty() || jenis.contains("~")) {
            JOptionPane.showMessageDialog(this, "Nama/jenis/stok/harga wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int stok;
        int harga;
        try {
            stok = Integer.parseInt(stokStr);
            harga = Integer.parseInt(hargaStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Stok dan harga harus angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String q = "UPDATE tb_obat SET nama_obat = ?, jenis_obat = ?, stok_obat = ?, harga_obat = ? WHERE kode_obat = ?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, nama);
            ps.setString(2, jenis);
            ps.setInt(3, stok);
            ps.setInt(4, harga);
            ps.setString(5, kode);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Data obat berhasil diupdate.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            tampilobat();
            backToInputMode();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal edit: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_editActionPerformed

    private void tkodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tkodeActionPerformed
        String kode = tkode.getText().trim();
        if (kode.isEmpty()) return;

        String q = "SELECT nama_obat, jenis_obat, stok_obat, harga_obat FROM tb_obat WHERE kode_obat = ?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, kode);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    tnama.setText(r.getString("nama_obat"));
                    cmbjenis.setSelectedItem(r.getString("jenis_obat"));
                    tharga.setText(String.valueOf(r.getInt("harga_obat")));
                    tstok.setText(String.valueOf(r.getInt("stok_obat")));
                } else {
                    JOptionPane.showMessageDialog(this, "Kode obat tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal lookup: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_tkodeActionPerformed

    private void cmbjenisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbjenisActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbjenisActionPerformed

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
            java.util.logging.Logger.getLogger(Obat.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Obat.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Obat.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Obat.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Obat().setVisible(true);
            }
        });
    }
    private void tampilobat(){
        DefaultTableModel tableModel= new DefaultTableModel();
        tableModel.addColumn("Kode Obat");
        tableModel.addColumn("Nama Obat");
        tableModel.addColumn("Jenis Obat");
        tableModel.addColumn("Stok Obat");
        tableModel.addColumn("Harga Obat");
        int no=1;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT kode_obat, nama_obat, jenis_obat, stok_obat, harga_obat FROM tb_obat");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                tableModel.addRow(new Object[]{
                    r.getString("kode_obat"),
                    r.getString("nama_obat"),
                    r.getString("jenis_obat"),
                    r.getInt("stok_obat"),
                    r.getInt("harga_obat")
                });
            }
            tabel.setModel(tableModel);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JButton btn_batal;
    private javax.swing.JButton btn_edit;
    private javax.swing.JButton btn_hapus;
    private javax.swing.JButton btn_simpan;
    private javax.swing.JComboBox<String> cmbjenis;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabel;
    private javax.swing.JTextField tharga;
    private javax.swing.JTextField tkode;
    private javax.swing.JTextField tnama;
    private javax.swing.JTextField tstok;
    // End of variables declaration//GEN-END:variables

  
 }



