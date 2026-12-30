
package view;

import dao.KendaraanDAO;
import dao.KendaraanDAOImpl;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import model.Kendaraan;
import model.Mobil;
import model.Motor;
import util.Theme;
import util.Validator;

public class PanelKendaraan extends JPanel {

    private final KendaraanDAO kendaraanDAO =
            new KendaraanDAOImpl();

    private final JTextField txtPlat = new JTextField();
    private final JTextField txtMerek = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtCari = new JTextField();

    private final JComboBox<String> cmbJenis =
            new JComboBox<>(new String[]{
                Kendaraan.MOBIL,
                Kendaraan.MOTOR
            });

    private final JComboBox<String> cmbStatus =
            new JComboBox<>(new String[]{
                Kendaraan.TERSEDIA,
                Kendaraan.DISEWA,
                Kendaraan.SERVIS
            });

    private final DefaultTableModel modelTabel =
            new DefaultTableModel(
                    new Object[]{
                        "ID",
                        "Plat Nomor",
                        "Merek Kendaraan",
                        "Jenis",
                        "Harga Per Hari",
                        "Status"
                    }, 0) {

                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

    private final JTable tabel = new JTable(modelTabel);

    private final TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(modelTabel);

    private int idTerpilih = 0;

    private final Color NAVY = new Color(20, 33, 61);
    private final Color AMBER = new Color(242, 163, 58);
    private final Color CREAM = new Color(247, 248, 250);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(40, 48, 62);
    private final Color MUTED = new Color(125, 135, 150);
    private final Color BORDER = new Color(230, 233, 238);
    private final Color GREEN = new Color(42, 150, 105);
    private final Color RED = new Color(200, 70, 70);

    private final NumberFormat formatRupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID"));

    public PanelKendaraan() {

        formatRupiah.setMaximumFractionDigits(0);
        formatRupiah.setMinimumFractionDigits(0);

        setLayout(new BorderLayout(0, 18));
        setBackground(CREAM);

        setBorder(BorderFactory.createEmptyBorder(
                25, 28, 25, 28));

        aturTabel();
        aturForm();

        add(buatHeader(), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris();
            }
        });

        aturPencarian();
        muatData();
    }

    // ==========================================
    // HEADER
    // ==========================================

    private JPanel buatHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new javax.swing.BoxLayout(
                kiri, javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Manajemen Kendaraan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 25));
        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Kelola data kendaraan dan ketersediaan armada rental.");

        deskripsi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        deskripsi.setForeground(MUTED);

        kiri.add(judul);
        kiri.add(javax.swing.Box.createVerticalStrut(6));
        kiri.add(deskripsi);

        JButton btnMuat = buatTombol(
                "Muat Ulang", NAVY, WHITE);

        btnMuat.addActionListener(e -> {
            muatData();
            bersihkanForm();
        });

        panel.add(kiri, BorderLayout.WEST);
        panel.add(btnMuat, BorderLayout.EAST);

        return panel;
    }

    // ==========================================
    // KONTEN UTAMA
    // ==========================================

    private JPanel buatKonten() {

        JPanel utama = new JPanel(new BorderLayout(0, 16));
        utama.setOpaque(false);

        utama.add(buatPanelForm(), BorderLayout.NORTH);
        utama.add(buatPanelTabel(), BorderLayout.CENTER);

        return utama;
    }

    // ==========================================
    // PANEL FORM
    // ==========================================

    private JPanel buatPanelForm() {

        JPanel panel = buatKartu();
        panel.setLayout(new BorderLayout(0, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(
                18, 20, 18, 20));

        JLabel judul = new JLabel("Informasi Kendaraan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 15));
        judul.setForeground(TEXT);

        JLabel subjudul = new JLabel(
                "Masukkan informasi kendaraan yang akan dikelola.");

        subjudul.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subjudul.setForeground(MUTED);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new javax.swing.BoxLayout(
                header, javax.swing.BoxLayout.Y_AXIS));

        header.add(judul);
        header.add(javax.swing.Box.createVerticalStrut(5));
        header.add(subjudul);

        JPanel form = new JPanel(new GridLayout(1, 5, 14, 0));
        form.setOpaque(false);

        form.add(buatInput("Plat Nomor", txtPlat));
        form.add(buatInput("Merek Kendaraan", txtMerek));
        form.add(buatInput("Jenis Kendaraan", cmbJenis));
        form.add(buatInput("Harga Per Hari", txtHarga));
        form.add(buatInput("Status Kendaraan", cmbStatus));

        JPanel tombol = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 9, 0));

        tombol.setOpaque(false);

        JButton btnTambah = buatTombol(
                "Tambah", AMBER, NAVY);

        JButton btnUbah = buatTombol(
                "Ubah", NAVY, WHITE);

        JButton btnHapus = buatTombol(
                "Hapus", RED, WHITE);

        JButton btnStatus = buatTombol(
                "Ubah Status", NAVY, WHITE);

        JButton btnBersihkan = buatTombol(
                "Bersihkan", new Color(235, 238, 243), TEXT);

        btnTambah.addActionListener(e -> tambahKendaraan());
        btnUbah.addActionListener(e -> ubahKendaraan());
        btnHapus.addActionListener(e -> hapusKendaraan());
        btnStatus.addActionListener(e -> ubahStatus());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnStatus);
        tombol.add(btnBersihkan);

        JPanel isi = new JPanel(new BorderLayout(0, 15));
        isi.setOpaque(false);

        isi.add(form, BorderLayout.NORTH);
        isi.add(tombol, BorderLayout.SOUTH);

        panel.add(header, BorderLayout.NORTH);
        panel.add(isi, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buatInput(String nama, java.awt.Component komponen) {

        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setOpaque(false);

        JLabel label = new JLabel(nama);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(TEXT);

        komponen.setPreferredSize(new Dimension(100, 36));

        panel.add(label, BorderLayout.NORTH);
        panel.add(komponen, BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // PANEL TABEL
    // ==========================================

    private JPanel buatPanelTabel() {

        JPanel panel = buatKartu();
        panel.setLayout(new BorderLayout(0, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(
                18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel judulArea = new JPanel();
        judulArea.setOpaque(false);
        judulArea.setLayout(new javax.swing.BoxLayout(
                judulArea, javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Daftar Kendaraan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 15));
        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Data seluruh kendaraan yang terdaftar.");

        deskripsi.setFont(new Font("SansSerif", Font.PLAIN, 11));
        deskripsi.setForeground(MUTED);

        judulArea.add(judul);
        judulArea.add(javax.swing.Box.createVerticalStrut(5));
        judulArea.add(deskripsi);

        JPanel pencarian = new JPanel(new FlowLayout(
                FlowLayout.RIGHT, 8, 0));

        pencarian.setOpaque(false);

        txtCari.setPreferredSize(new Dimension(220, 35));
        txtCari.setToolTipText("Cari plat, merek, jenis, atau status");
        styleField(txtCari);

        JLabel cariLabel = new JLabel("Cari kendaraan");
        cariLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        cariLabel.setForeground(MUTED);

        JButton btnSemua = buatTombol(
                "Tampilkan Semua", NAVY, WHITE);

        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            sorter.setRowFilter(null);
        });

        pencarian.add(cariLabel);
        pencarian.add(txtCari);
        pencarian.add(btnSemua);

        header.add(judulArea, BorderLayout.WEST);
        header.add(pencarian, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(WHITE);

        panel.add(header, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // STYLE TABEL
    // ==========================================

    private void aturTabel() {

        tabel.setRowHeight(39);
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabel.setForeground(TEXT);
        tabel.setBackground(WHITE);

        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabel.setSelectionBackground(
                new Color(255, 239, 210));

        tabel.setSelectionForeground(TEXT);
        tabel.setGridColor(BORDER);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setFillsViewportHeight(true);

        tabel.setRowSorter(sorter);

        tabel.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 11));

        tabel.getTableHeader().setBackground(NAVY);
        tabel.getTableHeader().setForeground(WHITE);
        tabel.getTableHeader().setPreferredSize(
                new Dimension(0, 40));

        tabel.getTableHeader().setReorderingAllowed(false);

        tabel.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);

        tabel.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(190);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(140);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(100);
    }

    private void aturForm() {

        styleField(txtPlat);
        styleField(txtMerek);
        styleField(txtHarga);

        cmbJenis.setFont(Theme.FONT_BODY);
        cmbStatus.setFont(Theme.FONT_BODY);

        cmbJenis.setBackground(WHITE);
        cmbStatus.setBackground(WHITE);
    }

    private JPanel buatKartu() {

        JPanel panel = new JPanel();
        panel.setBackground(WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(1, 1, 1, 1)));

        return panel;
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("SansSerif", Font.PLAIN, 12));
        field.setForeground(TEXT);
        field.setBackground(WHITE);

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
    }

    private JButton buatTombol(
            String teks, Color background, Color foreground) {

        JButton tombol = new JButton(teks);

        tombol.setFont(new Font("SansSerif", Font.BOLD, 11));
        tombol.setBackground(background);
        tombol.setForeground(foreground);
        tombol.setFocusPainted(false);
        tombol.setBorder(BorderFactory.createEmptyBorder(
                10, 16, 10, 16));

        tombol.setCursor(new java.awt.Cursor(
                java.awt.Cursor.HAND_CURSOR));

        return tombol;
    }

    // ==========================================
    // PENCARIAN
    // ==========================================

    private void aturPencarian() {

        txtCari.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filterData();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterData();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterData();
            }
        });
    }

    private void filterData() {

        String keyword = txtCari.getText().trim();

        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(keyword)));
        }
    }

    // ==========================================
    // AMBIL DATA FORM
    // ==========================================

    private Kendaraan ambilDataForm(int id) {

        String plat = txtPlat.getText()
                .trim().toUpperCase();

        String merek = txtMerek.getText().trim();
        String harga = txtHarga.getText().trim();

        String jenis = (String) cmbJenis.getSelectedItem();
        String status = (String) cmbStatus.getSelectedItem();

        if (!Validator.wajibDiisi(plat)) {
            pesan("Plat nomor wajib diisi.");
            txtPlat.requestFocus();
            return null;
        }

        if (!Validator.wajibDiisi(merek)) {
            pesan("Merek kendaraan wajib diisi.");
            txtMerek.requestFocus();
            return null;
        }

        if (!Validator.wajibDiisi(harga)) {
            pesan("Harga sewa wajib diisi.");
            txtHarga.requestFocus();
            return null;
        }

        if (!Validator.platValid(plat)) {
            pesan("Format plat nomor tidak valid.");
            txtPlat.requestFocus();
            return null;
        }

        if (!Validator.angkaPositif(harga)) {
            pesan("Harga harus berupa angka lebih dari nol.");
            txtHarga.requestFocus();
            return null;
        }

        try {

            BigDecimal hargaPerHari =
                    new BigDecimal(harga);

            Kendaraan kendaraan;

            if (Kendaraan.MOBIL.equals(jenis)) {

                kendaraan = new Mobil(
                        plat,
                        merek,
                        hargaPerHari,
                        status);

            } else {

                kendaraan = new Motor(
                        plat,
                        merek,
                        hargaPerHari,
                        status);
            }

            kendaraan.setIdKendaraan(id);

            return kendaraan;

        } catch (Exception ex) {

            pesan("Data kendaraan tidak valid: "
                    + ex.getMessage());

            return null;
        }
    }

    // ==========================================
    // MUAT DATA
    // ==========================================

    public void muatData() {

        try {

            List<Kendaraan> daftar =
                    kendaraanDAO.ambilSemua();

            modelTabel.setRowCount(0);

            for (Kendaraan k : daftar) {

                modelTabel.addRow(new Object[]{
                    k.getIdKendaraan(),
                    k.getPlat(),
                    k.getMerek(),
                    k.getJenis(),
                    formatRupiah.format(
                            k.getHargaPerHari()),
                    k.getStatus()
                });
            }

        } catch (SQLException ex) {

            pesan("Gagal mengambil data kendaraan: "
                    + ex.getMessage());
        }
    }

    // ==========================================
    // TAMBAH KENDARAAN
    // ==========================================

    private void tambahKendaraan() {

        try {

            Kendaraan kendaraan = ambilDataForm(0);

            if (kendaraan == null) {
                return;
            }

            if (kendaraanDAO.platSudahDigunakan(
                    kendaraan.getPlat(), 0)) {

                pesan("Plat nomor sudah digunakan kendaraan lain.");
                txtPlat.requestFocus();
                return;
            }

            if (kendaraanDAO.tambah(kendaraan)) {

                pesan("Data kendaraan berhasil ditambahkan.");

                bersihkanForm();
                muatData();

            } else {

                pesan("Data kendaraan gagal ditambahkan.");
            }

        } catch (SQLException ex) {

            pesan("Gagal menambahkan kendaraan: "
                    + ex.getMessage());
        }
    }

    // ==========================================
    // UBAH KENDARAAN
    // ==========================================

    private void ubahKendaraan() {

        if (idTerpilih == 0) {
            pesan("Pilih kendaraan yang ingin diubah.");
            return;
        }

        try {

            Kendaraan kendaraan =
                    ambilDataForm(idTerpilih);

            if (kendaraan == null) {
                return;
            }

            if (kendaraanDAO.platSudahDigunakan(
                    kendaraan.getPlat(), idTerpilih)) {

                pesan("Plat nomor sudah digunakan kendaraan lain.");
                txtPlat.requestFocus();
                return;
            }

            if (kendaraanDAO.ubah(kendaraan)) {

                pesan("Data kendaraan berhasil diubah.");

                bersihkanForm();
                muatData();

            } else {

                pesan("Data kendaraan tidak ditemukan.");
            }

        } catch (SQLException ex) {

            pesan("Gagal mengubah kendaraan: "
                    + ex.getMessage());
        }
    }

    // ==========================================
    // HAPUS KENDARAAN
    // ==========================================

    private void hapusKendaraan() {

        if (idTerpilih == 0) {
            pesan("Pilih kendaraan yang ingin dihapus.");
            return;
        }

        int pilih = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus kendaraan ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (kendaraanDAO.hapus(idTerpilih)) {

                pesan("Data kendaraan berhasil dihapus.");

                bersihkanForm();
                muatData();

            } else {

                pesan("Data kendaraan tidak ditemukan.");
            }

        } catch (SQLException ex) {

            pesan("Kendaraan tidak dapat dihapus. "
                    + "Data mungkin sudah digunakan dalam transaksi atau servis.");
        }
    }

    // ==========================================
    // UBAH STATUS
    // ==========================================

    private void ubahStatus() {

        if (idTerpilih == 0) {
            pesan("Pilih kendaraan terlebih dahulu.");
            return;
        }

        String status =
                (String) cmbStatus.getSelectedItem();

        try {

            if (kendaraanDAO.ubahStatus(
                    idTerpilih, status)) {

                pesan("Status kendaraan berhasil diubah.");

                bersihkanForm();
                muatData();

            } else {

                pesan("Status kendaraan gagal diubah.");
            }

        } catch (SQLException ex) {

            pesan("Gagal mengubah status: "
                    + ex.getMessage());
        }
    }

    // ==========================================
    // PILIH BARIS TABEL
    // ==========================================

    private void pilihBaris() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            return;
        }

        int barisModel =
                tabel.convertRowIndexToModel(baris);

        idTerpilih = Integer.parseInt(
                modelTabel.getValueAt(
                        barisModel, 0).toString());

        txtPlat.setText(
                modelTabel.getValueAt(
                        barisModel, 1).toString());

        txtMerek.setText(
                modelTabel.getValueAt(
                        barisModel, 2).toString());

        cmbJenis.setSelectedItem(
                modelTabel.getValueAt(
                        barisModel, 3).toString());

        String harga = modelTabel.getValueAt(
                barisModel, 4).toString();

        harga = harga.replace("Rp", "")
                .replace(".", "")
                .replace(",", "")
                .trim();

        txtHarga.setText(harga);

        cmbStatus.setSelectedItem(
                modelTabel.getValueAt(
                        barisModel, 5).toString());
    }

    // ==========================================
    // BERSIHKAN FORM
    // ==========================================

    private void bersihkanForm() {

        idTerpilih = 0;

        txtPlat.setText("");
        txtMerek.setText("");
        txtHarga.setText("");

        cmbJenis.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);

        tabel.clearSelection();

        txtPlat.requestFocus();
    }

    // ==========================================
    // PESAN
    // ==========================================

    private void pesan(String teks) {

        JOptionPane.showMessageDialog(
                this,
                teks,
                "Informasi Kendaraan",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
