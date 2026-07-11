package desain;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Generates sequential ids (PREFIX + digits) for read-only primary keys in forms.
 */
final class AutoId {

    private AutoId() {
    }

    static String nextPasien(Connection c) throws SQLException {
        return next(c, "tb_pasien", "id_pasien", "PSN", 6);
    }

    static String nextObat(Connection c) throws SQLException {
        return next(c, "tb_obat", "kode_obat", "OBT", 6);
    }

    static String nextDokter(Connection c) throws SQLException {
        return next(c, "tb_dokter", "id_dokter", "DKT", 6);
    }

    static String nextKamar(Connection c) throws SQLException {
        return next(c, "tb_kamar", "id_kamar", "KMR", 6);
    }

    static String nextKunjungan(Connection c) throws SQLException {
        return next(c, "tb_kunjungan", "id_kunjungan", "KUN", 8);
    }

    static String nextPemeriksaan(Connection c) throws SQLException {
        return next(c, "tb_pemeriksaan", "id_pemeriksaan", "PEM", 8);
    }

    static String nextPembayaran(Connection c) throws SQLException {
        return next(c, "tb_pembayaran", "id_pembayaran", "BYR", 8);
    }

    static String nextRawatInap(Connection c) throws SQLException {
        return next(c, "tb_rawatinap", "id_rawat", "RWT", 8);
    }

    private static String next(Connection c, String table, String column, String prefix, int digits) throws SQLException {
        int start = prefix.length() + 1;
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(`" + column + "`, " + start + ") AS UNSIGNED)), 0) + 1 AS n "
                + "FROM `" + table + "` WHERE `" + column + "` REGEXP ?";
        String pattern = "^" + prefix + "[0-9]+$";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                long n = rs.getLong("n");
                return prefix + pad(n, digits);
            }
        }
    }

    private static String pad(long n, int digits) {
        String s = Long.toString(n);
        if (s.length() >= digits) {
            return s;
        }
        StringBuilder sb = new StringBuilder(digits);
        for (int i = s.length(); i < digits; i++) {
            sb.append('0');
        }
        sb.append(s);
        return sb.toString();
    }
}
