
package service;

import dao.LaporanDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.LaporanPenyewaan;
import util.Validator;

/**
 * Service untuk mengelola laporan penyewaan.
 */
public class LaporanService {

    private final LaporanDAO laporanDAO;

    public LaporanService(LaporanDAO laporanDAO) {
        if (laporanDAO == null) {
            throw new IllegalArgumentException(
                "LaporanDAO tidak boleh kosong."
            );
        }

        this.laporanDAO = laporanDAO;
    }

    /**
     * Mengambil data laporan berdasarkan parameter.
     */
    public List<LaporanPenyewaan> ambilLaporan(
            LocalDate tanggalMulai,
            LocalDate tanggalSelesai,
            String jenisKendaraan) throws SQLException {

        if (tanggalMulai == null || tanggalSelesai == null) {
            throw new IllegalArgumentException(
                "Tanggal mulai dan tanggal selesai wajib diisi."
            );
        }

        if (!Validator.rentangTanggalValid(
                tanggalMulai, tanggalSelesai)) {
            throw new IllegalArgumentException(
                "Tanggal selesai tidak boleh sebelum tanggal mulai."
            );
        }

        if (jenisKendaraan == null
                || !(jenisKendaraan.equals("SEMUA")
                || jenisKendaraan.equals("MOBIL")
                || jenisKendaraan.equals("MOTOR"))) {
            throw new IllegalArgumentException(
                "Silakan pilih jenis kendaraan yang valid."
            );
        }

        return laporanDAO.ambilLaporan(
            tanggalMulai,
            tanggalSelesai,
            jenisKendaraan
        );
    }

    /**
     * Menghitung total pendapatan dari data laporan.
     */
    public BigDecimal hitungTotalPendapatan(
            List<LaporanPenyewaan> daftar) {

        BigDecimal total = BigDecimal.ZERO;

        for (LaporanPenyewaan laporan : daftar) {
            total = total.add(laporan.getTotal());
        }

        return total;
    }

    /**
     * Menghitung total denda dari data laporan.
     */
    public BigDecimal hitungTotalDenda(
            List<LaporanPenyewaan> daftar) {

        BigDecimal total = BigDecimal.ZERO;

        for (LaporanPenyewaan laporan : daftar) {
            total = total.add(laporan.getDenda());
        }

        return total;
    }
}
