
package dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.LaporanPenyewaan;

/**
 * Kontrak akses data laporan penyewaan.
 */
public interface LaporanDAO {

    /**
     * Mengambil laporan penyewaan berdasarkan
     * rentang tanggal dan jenis kendaraan.
     *
     * Jenis kendaraan:
     * MOBIL, MOTOR, atau SEMUA.
     */
    List<LaporanPenyewaan> ambilLaporan(
            LocalDate tanggalMulai,
            LocalDate tanggalSelesai,
            String jenisKendaraan
    ) throws SQLException;
}
