
package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Model data untuk satu baris laporan penyewaan.
 */
public class LaporanPenyewaan {

    private final int idSewa;
    private final String namaPelanggan;
    private final String namaPetugas;
    private final LocalDate tanggalSewa;
    private final LocalDate tanggalRencanaKembali;
    private final String jenisKendaraan;
    private final String kendaraan;
    private final BigDecimal total;
    private final String status;
    private final LocalDate tanggalKembali;
    private final BigDecimal denda;

    public LaporanPenyewaan(
            int idSewa,
            String namaPelanggan,
            String namaPetugas,
            LocalDate tanggalSewa,
            LocalDate tanggalRencanaKembali,
            String jenisKendaraan,
            String kendaraan,
            BigDecimal total,
            String status,
            LocalDate tanggalKembali,
            BigDecimal denda) {

        this.idSewa = idSewa;
        this.namaPelanggan = namaPelanggan;
        this.namaPetugas = namaPetugas;
        this.tanggalSewa = tanggalSewa;
        this.tanggalRencanaKembali = tanggalRencanaKembali;
        this.jenisKendaraan = jenisKendaraan;
        this.kendaraan = kendaraan;
        this.total = total == null ? BigDecimal.ZERO : total;
        this.status = status;
        this.tanggalKembali = tanggalKembali;
        this.denda = denda == null ? BigDecimal.ZERO : denda;
    }

    public int getIdSewa() {
        return idSewa;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }

    public LocalDate getTanggalSewa() {
        return tanggalSewa;
    }

    public LocalDate getTanggalRencanaKembali() {
        return tanggalRencanaKembali;
    }

    public String getJenisKendaraan() {
        return jenisKendaraan;
    }

    public String getKendaraan() {
        return kendaraan;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public BigDecimal getDenda() {
        return denda;
    }
}
