
package model;

import java.math.BigDecimal;
import java.util.List;

public class DashboardStatistik {

    private final int kendaraanDisewa;
    private final int kendaraanTersedia;
    private final int jatuhTempoHariIni;
    private final BigDecimal pendapatanBulanIni;

    private final int jumlahMobil;
    private final int jumlahMotor;
    private final int jumlahServis;

    private final List<DataBulanan> dataBulanan;
    private final List<TransaksiTerbaru> transaksiTerbaru;

    public DashboardStatistik(
            int kendaraanDisewa,
            int kendaraanTersedia,
            int jatuhTempoHariIni,
            BigDecimal pendapatanBulanIni,
            int jumlahMobil,
            int jumlahMotor,
            int jumlahServis,
            List<DataBulanan> dataBulanan,
            List<TransaksiTerbaru> transaksiTerbaru) {

        this.kendaraanDisewa = kendaraanDisewa;
        this.kendaraanTersedia = kendaraanTersedia;
        this.jatuhTempoHariIni = jatuhTempoHariIni;
        this.pendapatanBulanIni = pendapatanBulanIni;
        this.jumlahMobil = jumlahMobil;
        this.jumlahMotor = jumlahMotor;
        this.jumlahServis = jumlahServis;
        this.dataBulanan = dataBulanan;
        this.transaksiTerbaru = transaksiTerbaru;
    }

    public int getKendaraanDisewa() {
        return kendaraanDisewa;
    }

    public int getKendaraanTersedia() {
        return kendaraanTersedia;
    }

    public int getJatuhTempoHariIni() {
        return jatuhTempoHariIni;
    }

    public BigDecimal getPendapatanBulanIni() {
        return pendapatanBulanIni;
    }

    public int getJumlahMobil() {
        return jumlahMobil;
    }

    public int getJumlahMotor() {
        return jumlahMotor;
    }

    public int getJumlahServis() {
        return jumlahServis;
    }

    public List<DataBulanan> getDataBulanan() {
        return dataBulanan;
    }

    public List<TransaksiTerbaru> getTransaksiTerbaru() {
        return transaksiTerbaru;
    }

    public static class DataBulanan {
        private final String bulan;
        private final BigDecimal pendapatan;
        private final int jumlahPenyewaan;

        public DataBulanan(
                String bulan,
                BigDecimal pendapatan,
                int jumlahPenyewaan) {
            this.bulan = bulan;
            this.pendapatan = pendapatan;
            this.jumlahPenyewaan = jumlahPenyewaan;
        }

        public String getBulan() {
            return bulan;
        }

        public BigDecimal getPendapatan() {
            return pendapatan;
        }

        public int getJumlahPenyewaan() {
            return jumlahPenyewaan;
        }
    }

    public static class TransaksiTerbaru {
        private final int idSewa;
        private final String pelanggan;
        private final String tanggal;
        private final String kendaraan;
        private final String status;
        private final BigDecimal total;

        public TransaksiTerbaru(
                int idSewa,
                String pelanggan,
                String tanggal,
                String kendaraan,
                String status,
                BigDecimal total) {

            this.idSewa = idSewa;
            this.pelanggan = pelanggan;
            this.tanggal = tanggal;
            this.kendaraan = kendaraan;
            this.status = status;
            this.total = total;
        }

        public int getIdSewa() {
            return idSewa;
        }

        public String getPelanggan() {
            return pelanggan;
        }

        public String getTanggal() {
            return tanggal;
        }

        public String getKendaraan() {
            return kendaraan;
        }

        public String getStatus() {
            return status;
        }

        public BigDecimal getTotal() {
            return total;
        }
    }
}
