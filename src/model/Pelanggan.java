package model;

/**
 * Model data pelanggan rental kendaraan.
 * Menggunakan enkapsulasi melalui atribut private
 * dan getter/setter.
 */
public class Pelanggan {

    private int idPelanggan;
    private String googleTracking;
    private String nama;
    private String noHp;
    private String alamat;

    public Pelanggan(
            int idPelanggan,
            String googleTracking,
            String nama,
            String noHp,
            String alamat) {

        this.idPelanggan = idPelanggan;
        this.googleTracking = googleTracking;
        this.nama = nama;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    public Pelanggan(
            String googleTracking,
            String nama,
            String noHp,
            String alamat) {

        this(0, googleTracking, nama, noHp, alamat);
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getGoogleTracking() {
        return googleTracking;
    }

    public void setGoogleTracking(String googleTracking) {
        this.googleTracking = googleTracking;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}
