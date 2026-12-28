
package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.LaporanPenyewaan;
import util.Koneksi;

/**
 * Implementasi DAO laporan penyewaan.
 */
public class LaporanDAOImpl implements LaporanDAO {

    @Override
    public List<LaporanPenyewaan> ambilLaporan(
            LocalDate tanggalMulai,
            LocalDate tanggalSelesai,
            String jenisKendaraan) throws SQLException {

        // Validasi parameter
        if (tanggalMulai == null || tanggalSelesai == null) {
            throw new IllegalArgumentException(
                "Tanggal mulai dan tanggal selesai wajib diisi."
            );
        }

        if (tanggalSelesai.isBefore(tanggalMulai)) {
            throw new IllegalArgumentException(
                "Tanggal selesai tidak boleh sebelum tanggal mulai."
            );
        }

        if (jenisKendaraan == null
                || !(jenisKendaraan.equals("SEMUA")
                || jenisKendaraan.equals("MOBIL")
                || jenisKendaraan.equals("MOTOR"))) {

            throw new IllegalArgumentException(
                "Jenis kendaraan tidak valid."
            );
        }

        String sql =
            "SELECT "
            + "s.id_sewa, "
            + "p.nama AS nama_pelanggan, "
            + "u.nama_lengkap AS nama_petugas, "
            + "s.tgl_sewa, "
            + "s.tgl_rencana_kembali, "

            // Menggabungkan jenis kendaraan
            + "GROUP_CONCAT(DISTINCT k.jenis "
            + "SEPARATOR ', ') AS jenis_kendaraan, "

            // Menggabungkan kendaraan dalam satu transaksi
            + "GROUP_CONCAT("
            + "CONCAT(k.merek, ' (', k.plat, ')') "
            + "SEPARATOR ', ') AS daftar_kendaraan, "

            + "s.total, "
            + "s.status, "
            + "pg.tgl_kembali, "
            + "COALESCE(pg.denda, 0) AS denda "

            + "FROM penyewaan s "

            + "JOIN pelanggan p "
            + "ON p.id_pelanggan = s.id_pelanggan "

            + "JOIN users u "
            + "ON u.id_user = s.id_user "

            + "JOIN detail_sewa ds "
            + "ON ds.id_sewa = s.id_sewa "

            + "JOIN kendaraan k "
            + "ON k.id_kendaraan = ds.id_kendaraan "

            + "LEFT JOIN pengembalian pg "
            + "ON pg.id_sewa = s.id_sewa "

            + "WHERE s.tgl_sewa BETWEEN ? AND ? "

            // Filter menggunakan EXISTS agar transaksi
            // tidak muncul berulang ketika memiliki
            // beberapa jenis kendaraan.
            + "AND ("
            + "? = 'SEMUA' "
            + "OR EXISTS ("
            + "SELECT 1 "
            + "FROM detail_sewa ds2 "
            + "JOIN kendaraan k2 "
            + "ON k2.id_kendaraan = ds2.id_kendaraan "
            + "WHERE ds2.id_sewa = s.id_sewa "
            + "AND k2.jenis = ?"
            + ")"
            + ") "

            + "GROUP BY "
            + "s.id_sewa, "
            + "p.nama, "
            + "u.nama_lengkap, "
            + "s.tgl_sewa, "
            + "s.tgl_rencana_kembali, "
            + "s.total, "
            + "s.status, "
            + "pg.tgl_kembali, "
            + "pg.denda "

            + "ORDER BY s.tgl_sewa DESC, s.id_sewa DESC";

        List<LaporanPenyewaan> daftar = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(tanggalMulai));
            ps.setDate(2, Date.valueOf(tanggalSelesai));
            ps.setString(3, jenisKendaraan);
            ps.setString(4, jenisKendaraan);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Date tanggalKembali =
                        rs.getDate("tgl_kembali");

                    LocalDate tanggalAktual =
                        tanggalKembali == null
                        ? null
                        : tanggalKembali.toLocalDate();

                    LaporanPenyewaan laporan =
                        new LaporanPenyewaan(
                            rs.getInt("id_sewa"),
                            rs.getString("nama_pelanggan"),
                            rs.getString("nama_petugas"),
                            rs.getDate("tgl_sewa").toLocalDate(),
                            rs.getDate("tgl_rencana_kembali").toLocalDate(),
                            rs.getString("jenis_kendaraan"),
                            rs.getString("daftar_kendaraan"),
                            rs.getBigDecimal("total"),
                            rs.getString("status"),
                            tanggalAktual,
                            rs.getBigDecimal("denda")
                        );

                    daftar.add(laporan);
                }
            }
        }

        return daftar;
    }
}
