package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Servis;
import util.Koneksi;

public class ServisDAOImpl implements ServisDAO {

    public static final String SUMBER_RENTAL = "RENTAL";
    public static final String SUMBER_CUSTOMER = "CUSTOMER";

    private String normalisasiSumber(String sumber) {
        if (sumber == null) {
            return SUMBER_CUSTOMER;
        }

        String nilai = sumber.trim().toUpperCase();
        if (SUMBER_RENTAL.equals(nilai)) {
            return SUMBER_RENTAL;
        }
        if (SUMBER_CUSTOMER.equals(nilai)) {
            return SUMBER_CUSTOMER;
        }
        throw new IllegalArgumentException(
                "Sumber kesalahan harus RENTAL atau CUSTOMER.");
    }

    /*
     * Kolom tanggal dibaca sebagai String agar data lama dengan format
     * "2026 12 03" tetap dapat diproses, termasuk bila kolom bertipe VARCHAR.
     */
    private LocalDate bacaTanggal(ResultSet rs, String namaKolom)
            throws SQLException {
        String nilai = rs.getString(namaKolom);
        if (nilai == null || nilai.trim().isEmpty()
                || "-".equals(nilai.trim())) {
            return null;
        }

        String teks = nilai.trim();
        String angka = teks.replaceAll("[^0-9]", "");

        if (angka.length() == 8
                && !teks.matches("^\\d{4}-\\d{1,2}-\\d{1,2}$")) {
            teks = angka.substring(0, 4) + "-"
                    + angka.substring(4, 6) + "-"
                    + angka.substring(6, 8);
        } else {
            teks = teks.replaceAll("[\\s/]+", "-");
        }

        try {
            return LocalDate.parse(teks);
        } catch (DateTimeParseException e) {
            throw new SQLException(
                    "Tanggal pada kolom " + namaKolom
                    + " tidak valid: " + nilai, e);
        }
    }

    private Servis buatServisDariResultSet(ResultSet rs)
            throws SQLException {
        LocalDate tanggalMasuk = bacaTanggal(rs, "tgl_masuk");
        LocalDate tanggalSelesai = bacaTanggal(rs, "tgl_selesai");

        BigDecimal biaya = rs.getBigDecimal("biaya");
        if (biaya == null) {
            biaya = BigDecimal.ZERO;
        }

        return new Servis(
                rs.getInt("id_servis"),
                rs.getInt("id_kendaraan"),
                tanggalMasuk,
                tanggalSelesai,
                biaya,
                rs.getString("keterangan"));
    }

    @Override
    public List<Servis> ambilSemua() throws SQLException {
        List<Servis> daftar = new ArrayList<>();

        String sql = "SELECT id_servis, id_kendaraan, tgl_masuk, "
                + "tgl_selesai, biaya, keterangan "
                + "FROM servis ORDER BY id_servis DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(buatServisDariResultSet(rs));
            }
        }

        return daftar;
    }

    /*
     * Servis model yang digunakan proyek saat ini belum memiliki properti
     * sumberKesalahan. Karena itu sumber dibaca terpisah berdasarkan ID servis,
     * tanpa reflection dan tanpa perlu mengubah model.Servis.
     */
    public Map<Integer, String> ambilSumberKesalahan() throws SQLException {
        Map<Integer, String> hasil = new LinkedHashMap<>();

        String sql = "SELECT id_servis, sumber_kesalahan "
                + "FROM servis ORDER BY id_servis DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String sumber = rs.getString("sumber_kesalahan");
                hasil.put(
                        rs.getInt("id_servis"),
                        normalisasiSumber(sumber));
            }
        }

        return hasil;
    }

    @Override
    public boolean masukServis(
            int idKendaraan,
            LocalDate tanggalMasuk,
            String keterangan) throws SQLException {

        return masukServis(
                idKendaraan, tanggalMasuk, keterangan, SUMBER_CUSTOMER);
    }

    public boolean masukServis(
            int idKendaraan,
            LocalDate tanggalMasuk,
            String keterangan,
            String sumberKesalahan) throws SQLException {

        if (idKendaraan <= 0 || tanggalMasuk == null) {
            throw new IllegalArgumentException(
                    "Kendaraan dan tanggal masuk wajib diisi.");
        }
        if (tanggalMasuk.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Tanggal masuk tidak boleh melebihi hari ini.");
        }
        if (keterangan == null || keterangan.trim().isEmpty()
                || keterangan.trim().length() > 200) {
            throw new IllegalArgumentException(
                    "Keterangan wajib diisi, maksimal 200 karakter.");
        }

        String sumber = normalisasiSumber(sumberKesalahan);

        String updateKendaraan = "UPDATE kendaraan "
                + "SET status = 'SERVIS' "
                + "WHERE id_kendaraan = ? AND status = 'TERSEDIA'";

        String insertServis = "INSERT INTO servis "
                + "(id_kendaraan, tgl_masuk, tgl_selesai, biaya, "
                + "keterangan, sumber_kesalahan) "
                + "VALUES (?, ?, NULL, 0, ?, ?)";

        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement ps =
                             conn.prepareStatement(updateKendaraan)) {
                    ps.setInt(1, idKendaraan);

                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                             conn.prepareStatement(insertServis)) {
                    ps.setInt(1, idKendaraan);
                    ps.setDate(2, Date.valueOf(tanggalMasuk));
                    ps.setString(3, keterangan.trim());
                    ps.setString(4, sumber);
                    ps.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    @Override
    public boolean selesaiServis(
            int idServis,
            LocalDate tanggalSelesai,
            BigDecimal biaya) throws SQLException {

        return selesaiServis(
                idServis, tanggalSelesai, biaya, SUMBER_CUSTOMER);
    }

    public boolean selesaiServis(
            int idServis,
            LocalDate tanggalSelesai,
            BigDecimal biaya,
            String sumberKesalahan) throws SQLException {

        if (idServis <= 0 || tanggalSelesai == null) {
            throw new IllegalArgumentException(
                    "ID servis dan tanggal selesai wajib diisi.");
        }
        if (tanggalSelesai.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Tanggal selesai tidak boleh melebihi hari ini.");
        }

        String sumber = normalisasiSumber(sumberKesalahan);
        BigDecimal biayaFinal;

        if (SUMBER_RENTAL.equals(sumber)) {
            biayaFinal = BigDecimal.ZERO;
        } else {
            if (biaya == null || biaya.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Biaya CUSTOMER wajib lebih dari 0.");
            }
            if (biaya.stripTrailingZeros().scale() > 2) {
                throw new IllegalArgumentException(
                        "Biaya maksimal memiliki 2 angka desimal.");
            }
            if (biaya.compareTo(new BigDecimal("9999999999.99")) > 0) {
                throw new IllegalArgumentException(
                        "Biaya melebihi batas maksimum kolom database.");
            }
            biayaFinal = biaya;
        }

        String cekServis = "SELECT id_kendaraan, tgl_masuk "
                + "FROM servis "
                + "WHERE id_servis = ? AND tgl_selesai IS NULL "
                + "FOR UPDATE";

        String updateServis = "UPDATE servis "
                + "SET tgl_selesai = ?, biaya = ?, sumber_kesalahan = ? "
                + "WHERE id_servis = ? AND tgl_selesai IS NULL";

        String updateKendaraan = "UPDATE kendaraan "
                + "SET status = 'TERSEDIA' "
                + "WHERE id_kendaraan = ? AND status = 'SERVIS'";

        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int idKendaraan;

                // Kunci baris servis agar tidak diselesaikan dua kali bersamaan.
                try (PreparedStatement ps = conn.prepareStatement(cekServis)) {
                    ps.setInt(1, idServis);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        idKendaraan = rs.getInt("id_kendaraan");
                        LocalDate tanggalMasuk = bacaTanggal(rs, "tgl_masuk");

                        if (tanggalMasuk == null) {
                            throw new SQLException(
                                    "Tanggal masuk servis tidak ditemukan.");
                        }
                        if (tanggalSelesai.isBefore(tanggalMasuk)) {
                            throw new IllegalArgumentException(
                                    "Tanggal selesai tidak boleh sebelum tanggal masuk.");
                        }
                    }
                }

                // Update servis dan kendaraan berada dalam transaksi yang sama.
                try (PreparedStatement ps =
                             conn.prepareStatement(updateServis)) {
                    ps.setDate(1, Date.valueOf(tanggalSelesai));
                    ps.setBigDecimal(2, biayaFinal);
                    ps.setString(3, sumber);
                    ps.setInt(4, idServis);

                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                             conn.prepareStatement(updateKendaraan)) {
                    ps.setInt(1, idKendaraan);

                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }
}
