
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import model.DashboardStatistik;
import model.DashboardStatistik.DataBulanan;
import model.DashboardStatistik.TransaksiTerbaru;
import util.Koneksi;

public class DashboardDAOImpl implements DashboardDAO {

    @Override
    public DashboardStatistik ambilStatistik()
            throws SQLException {

        try (Connection conn = Koneksi.getConnection()) {

            int disewa = 0;
            int tersedia = 0;
            int jatuhTempo = 0;
            int mobil = 0;
            int motor = 0;
            int servis = 0;

            BigDecimal pendapatan = BigDecimal.ZERO;

            String sqlStatistik =
                    "SELECT "
                    + "(SELECT COUNT(*) FROM kendaraan "
                    + "WHERE status='DISEWA') AS disewa, "

                    + "(SELECT COUNT(*) FROM kendaraan "
                    + "WHERE status='TERSEDIA') AS tersedia, "

                    + "(SELECT COUNT(*) FROM penyewaan "
                    + "WHERE status='BERJALAN' "
                    + "AND tgl_rencana_kembali=CURDATE()) "
                    + "AS jatuh_tempo, "

                    + "(SELECT COALESCE(SUM(total),0) "
                    + "FROM penyewaan "
                    + "WHERE tgl_sewa >= DATE_FORMAT("
                    + "CURDATE(), '%Y-%m-01') "
                    + "AND tgl_sewa < DATE_ADD("
                    + "DATE_FORMAT(CURDATE(), '%Y-%m-01'), "
                    + "INTERVAL 1 MONTH)) AS pendapatan, "

                    + "(SELECT COUNT(*) FROM kendaraan "
                    + "WHERE jenis='MOBIL') AS mobil, "

                    + "(SELECT COUNT(*) FROM kendaraan "
                    + "WHERE jenis='MOTOR') AS motor, "

                    + "(SELECT COUNT(*) FROM kendaraan "
                    + "WHERE status='SERVIS') AS servis";

            try (PreparedStatement ps =
                         conn.prepareStatement(sqlStatistik);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    disewa = rs.getInt("disewa");
                    tersedia = rs.getInt("tersedia");
                    jatuhTempo = rs.getInt("jatuh_tempo");

                    pendapatan = rs.getBigDecimal("pendapatan");

                    mobil = rs.getInt("mobil");
                    motor = rs.getInt("motor");
                    servis = rs.getInt("servis");
                }
            }

            if (pendapatan == null) {
                pendapatan = BigDecimal.ZERO;
            }

            List<DataBulanan> dataBulanan =
                    ambilDataBulanan(conn);

            List<TransaksiTerbaru> transaksi =
                    ambilTransaksiTerbaru(conn);

            return new DashboardStatistik(
                    disewa,
                    tersedia,
                    jatuhTempo,
                    pendapatan,
                    mobil,
                    motor,
                    servis,
                    dataBulanan,
                    transaksi
            );
        }
    }

    // ==========================================
    // DATA GRAFIK PENDAPATAN DAN PENYEWAAN
    // ==========================================

    private List<DataBulanan> ambilDataBulanan(
            Connection conn) throws SQLException {

        List<DataBulanan> hasil = new ArrayList<>();

        String sql =
                "SELECT "
                + "DATE_FORMAT(tgl_sewa,'%b %Y') AS bulan, "
                + "COALESCE(SUM(total),0) AS pendapatan, "
                + "COUNT(*) AS jumlah "
                + "FROM penyewaan "
                + "WHERE tgl_sewa >= DATE_FORMAT("
                + "DATE_SUB(CURDATE(), INTERVAL 5 MONTH), "
                + "'%Y-%m-01') "
                + "GROUP BY "
                + "YEAR(tgl_sewa), "
                + "MONTH(tgl_sewa), "
                + "DATE_FORMAT(tgl_sewa,'%b %Y') "
                + "ORDER BY "
                + "YEAR(tgl_sewa), "
                + "MONTH(tgl_sewa)";

        try (PreparedStatement ps =
                     conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String bulan = rs.getString("bulan");

                BigDecimal pendapatan =
                        rs.getBigDecimal("pendapatan");

                int jumlah = rs.getInt("jumlah");

                if (pendapatan == null) {
                    pendapatan = BigDecimal.ZERO;
                }

                hasil.add(new DataBulanan(
                        bulan,
                        pendapatan,
                        jumlah
                ));
            }
        }

        return hasil;
    }

    // ==========================================
    // DATA TRANSAKSI TERBARU
    // ==========================================

    private List<TransaksiTerbaru> ambilTransaksiTerbaru(
            Connection conn) throws SQLException {

        List<TransaksiTerbaru> hasil = new ArrayList<>();

        String sql =
                "SELECT "
                + "p.id_sewa, "
                + "pl.nama, "
                + "p.tgl_sewa, "
                + "p.status, "
                + "p.total, "
                + "GROUP_CONCAT(DISTINCT k.merek "
                + "ORDER BY k.merek SEPARATOR ', ') "
                + "AS kendaraan "

                + "FROM penyewaan p "

                + "JOIN pelanggan pl "
                + "ON p.id_pelanggan=pl.id_pelanggan "

                + "LEFT JOIN detail_sewa d "
                + "ON p.id_sewa=d.id_sewa "

                + "LEFT JOIN kendaraan k "
                + "ON d.id_kendaraan=k.id_kendaraan "

                + "GROUP BY "
                + "p.id_sewa, "
                + "pl.nama, "
                + "p.tgl_sewa, "
                + "p.status, "
                + "p.total "

                + "ORDER BY p.id_sewa DESC "

                + "LIMIT 5";

        try (PreparedStatement ps =
                     conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int idSewa = rs.getInt("id_sewa");

                String pelanggan = rs.getString("nama");

                String tanggal = rs.getString("tgl_sewa");

                String kendaraan = rs.getString("kendaraan");

                String status = rs.getString("status");

                BigDecimal total = rs.getBigDecimal("total");

                if (kendaraan == null
                        || kendaraan.trim().isEmpty()) {
                    kendaraan = "-";
                }

                if (total == null) {
                    total = BigDecimal.ZERO;
                }

                hasil.add(new TransaksiTerbaru(
                        idSewa,
                        pelanggan,
                        tanggal,
                        kendaraan,
                        status,
                        total
                ));
            }
        }

        return hasil;
    }
}
