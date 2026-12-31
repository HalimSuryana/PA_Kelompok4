package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import dao.PelangganDAO;
import dao.PelangganDAOImpl;
import model.Pelanggan;
import util.Validator;

public class PanelPelanggan extends JPanel {

    private final PelangganDAO pelangganDAO =
            new PelangganDAOImpl();

    private JTextField txtGoogleTracking;
    private JTextField txtNama;
    private JTextField txtNoHp;
    private JTextField txtAlamat;
    private JTextField txtCari;

    private JTable tabel;
    private DefaultTableModel modelTabel;

    private int idTerpilih = -1;

    private final Color NAVY = new Color(20, 33, 61);
    private final Color NAVY_LIGHT = new Color(36, 54, 86);
    private final Color AMBER = new Color(242, 163, 58);
    private final Color CREAM = new Color(247, 248, 250);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(40, 48, 62);
    private final Color MUTED = new Color(125, 135, 150);
    private final Color BORDER = new Color(230, 233, 238);
    private final Color RED = new Color(200, 70, 70);

    public PanelPelanggan() {

        setLayout(new BorderLayout(0, 18));
        setBackground(CREAM);

        setBorder(BorderFactory.createEmptyBorder(
                25, 28, 25, 28));

        buatTampilan();
        muatData();
    }

    private void buatTampilan() {

        add(buatHeader(), BorderLayout.NORTH);

        JPanel isi = new JPanel(
                new BorderLayout(0, 18));

        isi.setOpaque(false);

        isi.add(buatPanelForm(), BorderLayout.NORTH);
        isi.add(buatPanelTabel(), BorderLayout.CENTER);

        add(isi, BorderLayout.CENTER);
    }

    private JPanel buatHeader() {

        JPanel panel = new JPanel(
                new BorderLayout());

        panel.setOpaque(false);

        JPanel kiri = new JPanel();

        kiri.setOpaque(false);

        kiri.setLayout(new javax.swing.BoxLayout(
                kiri,
                javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Data Pelanggan");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 25));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Kelola informasi dan data pelanggan Roda Prima.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        deskripsi.setForeground(MUTED);

        kiri.add(judul);
        kiri.add(javax.swing.Box.createVerticalStrut(6));
        kiri.add(deskripsi);

        panel.add(kiri, BorderLayout.WEST);

        return panel;
    }

    private JPanel buatPanelForm() {

        JPanel panel = buatKartu();

        panel.setLayout(new BorderLayout(0, 17));

        panel.setBorder(BorderFactory.createEmptyBorder(
                19, 21, 19, 21));

        JLabel judul = new JLabel(
                "Informasi Pelanggan");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Masukkan informasi pelanggan pada kolom berikut.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        deskripsi.setForeground(MUTED);

        JPanel header = new JPanel();

        header.setOpaque(false);

        header.setLayout(new javax.swing.BoxLayout(
                header,
                javax.swing.BoxLayout.Y_AXIS));

        header.add(judul);
        header.add(javax.swing.Box.createVerticalStrut(5));
        header.add(deskripsi);

        txtGoogleTracking = new JTextField();
        txtNama = new JTextField();
        txtNoHp = new JTextField();
        txtAlamat = new JTextField();

        styleField(txtGoogleTracking);
        styleField(txtNama);
        styleField(txtNoHp);
        styleField(txtAlamat);

        JPanel form = new JPanel(
                new GridLayout(2, 2, 18, 15));

        form.setOpaque(false);

        form.add(buatInput(
                "Google Tracking / Lokasi",
                txtGoogleTracking));

        form.add(buatInput(
                "Nama Pelanggan",
                txtNama));

        form.add(buatInput(
                "Nomor HP",
                txtNoHp));

        form.add(buatInput(
                "Alamat",
                txtAlamat));

        JPanel tombol = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 9, 0));

        tombol.setOpaque(false);

        JButton btnTambah = buatTombol(
                "Tambah", AMBER, NAVY);

        JButton btnUbah = buatTombol(
                "Ubah", NAVY, WHITE);

        JButton btnHapus = buatTombol(
                "Hapus", RED, WHITE);

        JButton btnBersihkan = buatTombol(
                "Bersihkan",
                new Color(235, 238, 243),
                TEXT);

        JButton btnMaps = buatTombol(
                "Buka di Maps",
                NAVY_LIGHT,
                WHITE);

        btnTambah.addActionListener(
                e -> tambahPelanggan());

        btnUbah.addActionListener(
                e -> ubahPelanggan());

        btnHapus.addActionListener(
                e -> hapusPelanggan());

        btnBersihkan.addActionListener(
                e -> bersihkanForm());

        btnMaps.addActionListener(
                e -> bukaMaps());

        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);
        tombol.add(btnMaps);

        JPanel tengah = new JPanel(
                new BorderLayout(0, 17));

        tengah.setOpaque(false);

        tengah.add(form, BorderLayout.CENTER);
        tengah.add(tombol, BorderLayout.SOUTH);

        panel.add(header, BorderLayout.NORTH);
        panel.add(tengah, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buatInput(
            String nama,
            JTextField field) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 7));

        panel.setOpaque(false);

        JLabel label = new JLabel(nama);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        label.setForeground(TEXT);

        field.setPreferredSize(
                new Dimension(100, 37));

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buatPanelTabel() {

        JPanel panel = buatKartu();

        panel.setLayout(new BorderLayout(0, 15));

        panel.setBorder(BorderFactory.createEmptyBorder(
                18, 20, 18, 20));

        JPanel header = new JPanel(
                new BorderLayout());

        header.setOpaque(false);

        JPanel judulArea = new JPanel();

        judulArea.setOpaque(false);

        judulArea.setLayout(new javax.swing.BoxLayout(
                judulArea,
                javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = new JLabel(
                "Daftar Pelanggan");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Informasi seluruh pelanggan yang terdaftar.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        deskripsi.setForeground(MUTED);

        judulArea.add(judul);
        judulArea.add(javax.swing.Box.createVerticalStrut(5));
        judulArea.add(deskripsi);

        JPanel pencarian = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));

        pencarian.setOpaque(false);

        txtCari = new JTextField();

        txtCari.setPreferredSize(
                new Dimension(200, 36));

        styleField(txtCari);

        txtCari.setToolTipText(
                "Cari nama atau Google Tracking pelanggan");

        JButton btnCari = buatTombol(
                "Cari", NAVY, WHITE);

        JButton btnSemua = buatTombol(
                "Tampilkan Semua",
                new Color(235, 238, 243),
                TEXT);

        btnCari.addActionListener(
                e -> cariPelanggan());

        txtCari.addActionListener(
                e -> cariPelanggan());

        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            muatData();
        });

        pencarian.add(txtCari);
        pencarian.add(btnCari);
        pencarian.add(btnSemua);

        header.add(judulArea, BorderLayout.WEST);
        header.add(pencarian, BorderLayout.EAST);

        String[] kolom = {
            "ID",
            "Google Tracking / Lokasi",
            "Nama Pelanggan",
            "Nomor HP",
            "Alamat"
        };

        modelTabel = new DefaultTableModel(
                kolom, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        tabel = new JTable(modelTabel);

        aturTabel();

        JScrollPane scroll = new JScrollPane(tabel);

        scroll.setBorder(
                BorderFactory.createLineBorder(BORDER));

        scroll.getViewport().setBackground(WHITE);

        panel.add(header, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        return panel;
    }

    private void aturTabel() {

        tabel.setRowHeight(39);

        tabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        tabel.setForeground(TEXT);
        tabel.setBackground(WHITE);
        tabel.setGridColor(BORDER);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);

        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabel.setSelectionBackground(
                new Color(255, 239, 210));

        tabel.setSelectionForeground(TEXT);
        tabel.setFillsViewportHeight(true);

        tabel.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);

        tabel.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 11));

        tabel.getTableHeader().setBackground(NAVY);
        tabel.getTableHeader().setForeground(WHITE);

        tabel.getTableHeader().setPreferredSize(
                new Dimension(0, 40));

        tabel.getTableHeader().setReorderingAllowed(false);

        tabel.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(250);
    }

    private JPanel buatKartu() {

        JPanel panel = new JPanel();

        panel.setBackground(WHITE);

        panel.setBorder(
                BorderFactory.createLineBorder(BORDER));

        return panel;
    }

    private void styleField(JTextField field) {

        field.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        field.setForeground(TEXT);
        field.setBackground(WHITE);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                7, 10, 7, 10)));
    }

    private JButton buatTombol(
            String teks,
            Color background,
            Color foreground) {

        JButton tombol = new JButton(teks);

        tombol.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        tombol.setBackground(background);
        tombol.setForeground(foreground);
        tombol.setFocusPainted(false);

        tombol.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 16, 10, 16));

        tombol.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR));

        return tombol;
    }

    private void muatData() {

        try {

            tampilkanData(pelangganDAO.semua());

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void tampilkanData(List<Pelanggan> daftar) {

        modelTabel.setRowCount(0);

        for (Pelanggan p : daftar) {

            modelTabel.addRow(new Object[]{
                p.getIdPelanggan(),
                p.getGoogleTracking(),
                p.getNama(),
                p.getNoHp(),
                p.getAlamat()
            });
        }

        idTerpilih = -1;
    }

    private void tambahPelanggan() {

        if (!validasiForm()) {
            return;
        }

        Pelanggan pelanggan = new Pelanggan(
                txtGoogleTracking.getText().trim(),
                txtNama.getText().trim(),
                txtNoHp.getText().trim(),
                txtAlamat.getText().trim());

        try {

            pelangganDAO.tambah(pelanggan);

            JOptionPane.showMessageDialog(
                    this,
                    "Data pelanggan berhasil ditambahkan.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);

            bukaMaps();
            bersihkanForm();
            muatData();

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void ubahPelanggan() {

        if (idTerpilih == -1) {

            pesan("Pilih data pelanggan yang ingin diubah.");

            return;
        }

        if (!validasiForm()) {
            return;
        }

        Pelanggan pelanggan = new Pelanggan(
                idTerpilih,
                txtGoogleTracking.getText().trim(),
                txtNama.getText().trim(),
                txtNoHp.getText().trim(),
                txtAlamat.getText().trim());

        try {

            pelangganDAO.ubah(pelanggan);

            pesan("Data pelanggan berhasil diubah.");

            bersihkanForm();
            muatData();

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void hapusPelanggan() {

        if (idTerpilih == -1) {

            pesan("Pilih data pelanggan yang ingin dihapus.");

            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus pelanggan ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            pelangganDAO.hapus(idTerpilih);

            pesan("Data pelanggan berhasil dihapus.");

            bersihkanForm();
            muatData();

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void cariPelanggan() {

        String kataKunci = txtCari.getText().trim();

        try {

            tampilkanData(
                    kataKunci.isEmpty()
                    ? pelangganDAO.semua()
                    : pelangganDAO.cari(kataKunci));

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void isiFormDariTabel() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            return;
        }

        int barisModel =
                tabel.convertRowIndexToModel(baris);

        idTerpilih = Integer.parseInt(
                modelTabel.getValueAt(
                        barisModel, 0).toString());

        txtGoogleTracking.setText(
                modelTabel.getValueAt(
                        barisModel, 1).toString());

        txtNama.setText(
                modelTabel.getValueAt(
                        barisModel, 2).toString());

        txtNoHp.setText(
                modelTabel.getValueAt(
                        barisModel, 3).toString());

        txtAlamat.setText(
                modelTabel.getValueAt(
                        barisModel, 4).toString());
    }

    private boolean validasiForm() {

        String googleTracking =
                txtGoogleTracking.getText().trim();

        String nama = txtNama.getText().trim();

        String noHp = txtNoHp.getText().trim();

        String alamat = txtAlamat.getText().trim();

        if (!Validator.wajibDiisi(googleTracking)
                || !Validator.wajibDiisi(nama)
                || !Validator.wajibDiisi(noHp)
                || !Validator.wajibDiisi(alamat)) {

            pesan("Semua data pelanggan wajib diisi.");

            return false;
        }

        if (!Validator.googleTrackingValid(googleTracking)) {

            pesan("Data Google Tracking atau lokasi tidak valid.");

            txtGoogleTracking.requestFocus();

            return false;
        }

        if (nama.length() > 80) {

            pesan("Nama maksimal 80 karakter.");

            txtNama.requestFocus();

            return false;
        }

        if (!Validator.noHpValid(noHp)) {

            pesan(
                    "Nomor HP harus berupa angka "
                    + "dan maksimal 15 digit.");

            txtNoHp.requestFocus();

            return false;
        }

        if (alamat.length() > 200) {

            pesan("Alamat maksimal 200 karakter.");

            txtAlamat.requestFocus();

            return false;
        }

        return true;
    }

    private void bukaMaps() {

        String tracking = txtGoogleTracking.getText().trim();
        String alamat = txtAlamat.getText().trim();

        String query = !tracking.isEmpty() ? tracking : alamat;

        if (query.isEmpty()) {

            pesan("Masukkan lokasi atau alamat pelanggan terlebih dahulu.");

            txtGoogleTracking.requestFocus();

            return;
        }

        try {

            String url;

            if (query.startsWith("http://") || query.startsWith("https://")) {
                url = query;
            } else {
                url = "https://www.google.com/maps/search/?api=1&query="
                        + java.net.URLEncoder.encode(
                                query,
                                java.nio.charset.StandardCharsets.UTF_8);
            }

            java.awt.Desktop.getDesktop().browse(
                    new java.net.URI(url));

        } catch (Exception e) {

            pesan("Gagal membuka Google Maps: "
                    + e.getMessage());
        }
    }

    private void bersihkanForm() {

        txtGoogleTracking.setText("");
        txtNama.setText("");
        txtNoHp.setText("");
        txtAlamat.setText("");

        idTerpilih = -1;

        tabel.clearSelection();

        txtGoogleTracking.requestFocus();
    }

    private void pesan(String teks) {

        JOptionPane.showMessageDialog(
                this,
                teks,
                "Informasi Pelanggan",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void tampilkanError(SQLException e) {

        String pesan = e.getMessage();

        if (e.getErrorCode() == 1062) {

            pesan = "Data Google Tracking tersebut sudah terdaftar. "
                    + "Gunakan data yang berbeda.";

        } else if (e.getErrorCode() == 1451) {

            pesan = "Pelanggan tidak dapat dihapus karena "
                    + "masih memiliki data transaksi penyewaan.";
        }

        JOptionPane.showMessageDialog(
                this,
                "Terjadi kesalahan database:\n" + pesan,
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }
}
