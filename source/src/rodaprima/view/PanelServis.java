package view;

import dao.KendaraanDAO;
import dao.KendaraanDAOImpl;
import dao.ServisDAOImpl;
import model.Kendaraan;
import model.Servis;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class PanelServis extends JPanel {

    private static final Color NAVY = new Color(20, 33, 61);
    private static final Color AMBER = new Color(242, 163, 58);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(40, 48, 62);
    private static final Color MUTED = new Color(125, 135, 150);
    private static final Color BORDER = new Color(230, 233, 238);
    private static final Color CREAM = new Color(247, 248, 250);

    private final ServisDAOImpl servisDAO = new ServisDAOImpl();
    private final KendaraanDAO kendaraanDAO = new KendaraanDAOImpl();
    private final Map<Integer, Kendaraan> daftarKendaraan = new LinkedHashMap<>();

    private final JComboBox<String> cmbKendaraan = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString());
    private final JTextField txtKeterangan = new JTextField();
    private final JComboBox<String> cmbSumberKesalahan = new JComboBox<>(new String[]{
        "CUSTOMER - Kesalahan Pengguna (Berbayar)",
        "RENTAL - Kesalahan Pihak Kita (Gratis)"
    });
    private final JTextField txtBiaya = new JTextField("0");

    private final RoundedButton btnMasuk = new RoundedButton(
            "Masuk Servis", AMBER, AMBER, NAVY);
    private final RoundedButton btnSelesai = new RoundedButton(
            "Selesai Servis", NAVY, NAVY, WHITE);
    private final RoundedButton btnMuat = new RoundedButton(
            "Muat Ulang", WHITE, WHITE, NAVY);

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new Object[]{
                "ID", "Plat", "Merek", "Tanggal Masuk", "Tanggal Selesai",
                "Sumber", "Biaya", "Keterangan", "Status"
            }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(modelTabel);
    private final JProgressBar progressBar = new JProgressBar();
    private SwingWorker<DataServis, Void> worker;

    private static class DataServis {
        final List<Kendaraan> kendaraan;
        final List<Servis> servis;
        final Map<Integer, String> sumberKesalahan;

        DataServis(List<Kendaraan> kendaraan, List<Servis> servis,
                   Map<Integer, String> sumberKesalahan) {
            this.kendaraan = kendaraan;
            this.servis = servis;
            this.sumberKesalahan = sumberKesalahan;
        }
    }

    public PanelServis() {
        setLayout(new BorderLayout(0, 20));
        setBackground(CREAM);
        setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));

        aturKomponen();
        add(buatPanelAtas(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);

        progressBar.setIndeterminate(true);
        progressBar.setStringPainted(true);
        progressBar.setString("Memuat data servis...");
        progressBar.setVisible(false);
        progressBar.setForeground(AMBER);
        progressBar.setBackground(WHITE);
        add(progressBar, BorderLayout.SOUTH);

        sinkronBiaya();
        muatData();
    }

    private void aturKomponen() {
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabel.setForeground(TEXT);
        tabel.setBackground(WHITE);
        tabel.setRowHeight(40);
        tabel.setGridColor(BORDER);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setFillsViewportHeight(true);
        tabel.setSelectionBackground(new Color(255, 239, 210));
        tabel.setSelectionForeground(TEXT);
        tabel.setAutoCreateRowSorter(true);
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        tabel.getTableHeader().setBackground(NAVY);
        tabel.getTableHeader().setForeground(WHITE);
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 42));
        tabel.getTableHeader().setReorderingAllowed(false);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                sinkronFormDariBarisTerpilih();
            }
        });

        aturCombo(cmbKendaraan);
        aturCombo(cmbSumberKesalahan);
        cmbSumberKesalahan.addActionListener(e -> sinkronBiaya());

        aturInput(txtTanggal);
        aturInput(txtKeterangan);
        aturInput(txtBiaya);
    }

    private JPanel buatPanelAtas() {
        JPanel utama = new JPanel(new BorderLayout(0, 18));
        utama.setOpaque(false);

        JPanel judulArea = new JPanel();
        judulArea.setOpaque(false);
        judulArea.setLayout(new BoxLayout(judulArea, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Manajemen Servis Kendaraan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 25));
        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Kelola perawatan, sumber kesalahan, biaya, dan status servis kendaraan.");
        deskripsi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        deskripsi.setForeground(MUTED);
        judulArea.add(judul);
        judulArea.add(Box.createVerticalStrut(6));
        judulArea.add(deskripsi);

        JPanel formPanel = new JPanel(new java.awt.GridLayout(5, 2, 15, 12));
        formPanel.setBackground(WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        txtTanggal.setEditable(false);
        txtTanggal.setBackground(WHITE);
        txtTanggal.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        Runnable bukaKalender = () -> {
            LocalDate awal = parseTanggalAman(txtTanggal.getText());
            if (awal == null) {
                awal = LocalDate.now();
            }
            LocalDate dipilih = DatePickerDialog.pilihTanggal(
                    SwingUtilities.getWindowAncestor(this), awal);
            if (dipilih != null) {
                txtTanggal.setText(dipilih.toString());
            }
        };

        txtTanggal.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                bukaKalender.run();
            }
        });

        JButton btnPilihTanggal = new JButton("Kalender");
        btnPilihTanggal.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnPilihTanggal.setBackground(NAVY);
        btnPilihTanggal.setForeground(WHITE);
        btnPilihTanggal.setFocusPainted(false);
        btnPilihTanggal.setPreferredSize(new Dimension(95, 37));
        btnPilihTanggal.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPilihTanggal.addActionListener(e -> bukaKalender.run());

        JPanel panelTanggal = new JPanel(new BorderLayout(6, 0));
        panelTanggal.setOpaque(false);
        panelTanggal.add(txtTanggal, BorderLayout.CENTER);
        panelTanggal.add(btnPilihTanggal, BorderLayout.EAST);

        formPanel.add(label("Kendaraan"));
        formPanel.add(cmbKendaraan);
        formPanel.add(label("Tanggal Masuk / Selesai"));
        formPanel.add(panelTanggal);
        formPanel.add(label("Keterangan Masuk Servis"));
        formPanel.add(txtKeterangan);
        formPanel.add(label("Sumber Kesalahan"));
        formPanel.add(cmbSumberKesalahan);
        formPanel.add(label("Biaya Akhir Servis (Rp)"));
        formPanel.add(txtBiaya);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tombol.setOpaque(false);
        btnMasuk.addActionListener(e -> masukServis());
        btnSelesai.addActionListener(e -> selesaiServis());
        btnMuat.addActionListener(e -> muatData());

        aturTombol(btnMasuk);
        aturTombol(btnSelesai);
        aturTombol(btnMuat);
        btnSelesai.setEnabled(false);
        tombol.add(btnMasuk);
        tombol.add(btnSelesai);
        tombol.add(btnMuat);

        JPanel isi = new JPanel(new BorderLayout(0, 15));
        isi.setOpaque(false);
        isi.add(formPanel, BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);

        utama.add(judulArea, BorderLayout.NORTH);
        utama.add(isi, BorderLayout.CENTER);
        return utama;
    }

    private JPanel buatPanelTabel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        JPanel informasi = new JPanel();
        informasi.setOpaque(false);
        informasi.setLayout(new BoxLayout(informasi, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Riwayat Servis Kendaraan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 15));
        judul.setForeground(TEXT);
        JLabel deskripsi = new JLabel(
                "Daftar servis kendaraan beserta sumber kesalahan, status, dan biaya perawatan.");
        deskripsi.setFont(new Font("SansSerif", Font.PLAIN, 11));
        deskripsi.setForeground(MUTED);
        informasi.add(judul);
        informasi.add(Box.createVerticalStrut(5));
        informasi.add(deskripsi);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(WHITE);
        panel.add(informasi, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JLabel label(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(TEXT);
        return label;
    }

    private void aturInput(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 12));
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    private void aturCombo(JComboBox<String> combo) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        combo.setForeground(TEXT);
        combo.setBackground(WHITE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER));
        combo.setPreferredSize(new Dimension(200, 38));
    }

    private void aturTombol(JButton tombol) {
        tombol.setFont(new Font("SansSerif", Font.BOLD, 11));
        tombol.setPreferredSize(new Dimension(145, 39));
        tombol.setFocusPainted(false);
        tombol.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    private boolean isKesalahanRental() {
        Object item = cmbSumberKesalahan.getSelectedItem();
        return item != null && item.toString().startsWith("RENTAL");
    }

    private void sinkronBiaya() {
        if (isKesalahanRental()) {
            txtBiaya.setText("0");
            txtBiaya.setEnabled(false);
            txtBiaya.setBackground(CREAM);
        } else {
            txtBiaya.setEnabled(true);
            txtBiaya.setBackground(WHITE);
        }
    }

    /*
     * Mendukung tanggal database lama seperti:
     * 2026-12-03, 2026 12 03, 20261203, dan 2026/12/03.
     */
    private LocalDate parseTanggalAman(String raw) {
        if (raw == null) {
            return null;
        }
        String teks = raw.trim();
        if (teks.isEmpty() || "-".equals(teks)) {
            return null;
        }

        String angka = teks.replaceAll("[^0-9]", "");
        if (angka.length() == 8 && !teks.matches("^\\d{4}-\\d{1,2}-\\d{1,2}$")) {
            teks = angka.substring(0, 4) + "-"
                    + angka.substring(4, 6) + "-"
                    + angka.substring(6, 8);
        } else {
            teks = teks.replaceAll("[\\s/]+", "-");
        }

        try {
            return LocalDate.parse(teks);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal tidak valid: " + raw);
        }
    }

    private BigDecimal parseBiaya(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Biaya wajib diisi.");
        }

        String teks = raw.trim()
                .replaceAll("(?i)rp", "")
                .replaceAll("\\s+", "");

        if (teks.isEmpty()) {
            throw new IllegalArgumentException("Biaya wajib diisi.");
        }

        // Format Indonesia: 200.000 atau 200.000,50.
        if (teks.contains(".") && teks.contains(",")) {
            teks = teks.replace(".", "").replace(",", ".");
        } else if (teks.matches("\\d{1,3}(\\.\\d{3})+")) {
            teks = teks.replace(".", "");
        } else if (teks.contains(",")) {
            teks = teks.replace(",", ".");
        }

        if (!teks.matches("\\d+(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException(
                    "Format biaya tidak valid. Contoh: 200000, 200.000, atau Rp 200.000.");
        }

        return new BigDecimal(teks);
    }

    private LocalDate validasiTanggal() {
        try {
            LocalDate tanggal = parseTanggalAman(txtTanggal.getText());
            if (tanggal == null) {
                pesanError("Tanggal wajib diisi.");
                return null;
            }
            if (tanggal.isAfter(LocalDate.now())) {
                pesanError("Tanggal tidak boleh melebihi hari ini.");
                return null;
            }
            return tanggal;
        } catch (IllegalArgumentException e) {
            pesanError(e.getMessage());
            return null;
        }
    }

    private void sinkronFormDariBarisTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            btnSelesai.setEnabled(false);
            return;
        }

        int barisModel = tabel.convertRowIndexToModel(baris);
        String sumber = String.valueOf(modelTabel.getValueAt(barisModel, 5));
        Object biayaObj = modelTabel.getValueAt(barisModel, 6);
        String keterangan = String.valueOf(modelTabel.getValueAt(barisModel, 7));
        String status = String.valueOf(modelTabel.getValueAt(barisModel, 8));

        txtKeterangan.setText("-".equals(keterangan) ? "" : keterangan);
        if (sumber.toUpperCase().startsWith("RENTAL")) {
            cmbSumberKesalahan.setSelectedIndex(1);
            txtBiaya.setText("0");
        } else {
            cmbSumberKesalahan.setSelectedIndex(0);
            txtBiaya.setText(biayaObj == null ? "0" : biayaObj.toString());
        }

        sinkronBiaya();
        btnSelesai.setEnabled("SERVIS".equalsIgnoreCase(status));
    }

    public void muatData() {
        if (worker != null) {
            return;
        }

        progressBar.setVisible(true);
        tabel.setEnabled(false);
        cmbKendaraan.setEnabled(false);
        btnMasuk.setEnabled(false);
        btnSelesai.setEnabled(false);
        btnMuat.setEnabled(false);

        worker = new SwingWorker<DataServis, Void>() {
            @Override
            protected DataServis doInBackground() throws Exception {
                return new DataServis(
                        kendaraanDAO.ambilSemua(),
                        servisDAO.ambilSemua(),
                        servisDAO.ambilSumberKesalahan());
            }

            @Override
            protected void done() {
                try {
                    tampilkanData(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    pesanError("Pemuatan data terganggu.");
                } catch (ExecutionException e) {
                    Throwable penyebab = e.getCause();
                    pesanError("Gagal memuat data servis: "
                            + (penyebab == null ? e.getMessage() : penyebab.getMessage()));
                } finally {
                    worker = null;
                    progressBar.setVisible(false);
                    tabel.setEnabled(true);
                    cmbKendaraan.setEnabled(true);
                    btnMasuk.setEnabled(true);
                    btnMuat.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void tampilkanData(DataServis data) {
        daftarKendaraan.clear();
        cmbKendaraan.removeAllItems();
        modelTabel.setRowCount(0);

        for (Kendaraan k : data.kendaraan) {
            daftarKendaraan.put(k.getIdKendaraan(), k);
            if (Kendaraan.TERSEDIA.equalsIgnoreCase(k.getStatus())) {
                cmbKendaraan.addItem(
                        k.getIdKendaraan() + " | "
                        + k.getPlat() + " | "
                        + k.getMerek() + " | "
                        + k.getStatus());
            }
        }

        for (Servis s : data.servis) {
            Kendaraan k = daftarKendaraan.get(s.getIdKendaraan());
            String sumber = data.sumberKesalahan.get(s.getIdServis());
            if (sumber == null || sumber.trim().isEmpty()) {
                sumber = ServisDAOImpl.SUMBER_CUSTOMER;
            }
            sumber = sumber.trim().toUpperCase();

            String labelSumber = ServisDAOImpl.SUMBER_RENTAL.equals(sumber)
                    ? "RENTAL - Kesalahan Pihak Kita (Gratis)"
                    : "CUSTOMER - Kesalahan Pengguna (Berbayar)";

            modelTabel.addRow(new Object[]{
                s.getIdServis(),
                k == null ? "-" : k.getPlat(),
                k == null ? "-" : k.getMerek(),
                s.getTanggalMasuk() == null ? "-" : s.getTanggalMasuk().toString(),
                s.getTanggalSelesai() == null ? "-" : s.getTanggalSelesai().toString(),
                labelSumber,
                s.getBiaya() == null ? BigDecimal.ZERO : s.getBiaya(),
                s.getKeterangan() == null ? "-" : s.getKeterangan(),
                s.isSelesai() ? "SELESAI" : "SERVIS"
            });
        }
    }

    private void masukServis() {
        if (worker != null) {
            pesanError("Data sedang dimuat. Silakan tunggu.");
            return;
        }

        try {
            String pilihan = (String) cmbKendaraan.getSelectedItem();
            if (pilihan == null) {
                pesanError("Pilih kendaraan TERSEDIA terlebih dahulu.");
                return;
            }

            int idKendaraan = Integer.parseInt(pilihan.split("\\|")[0].trim());
            LocalDate tanggal = validasiTanggal();
            if (tanggal == null) {
                return;
            }

            String keterangan = txtKeterangan.getText().trim();
            Kendaraan kendaraan = daftarKendaraan.get(idKendaraan);
            if (kendaraan == null
                    || !Kendaraan.TERSEDIA.equalsIgnoreCase(kendaraan.getStatus())) {
                pesanError("Hanya kendaraan TERSEDIA yang boleh masuk servis.");
                return;
            }
            if (keterangan.isEmpty() || keterangan.length() > 200) {
                pesanError("Keterangan wajib diisi, maksimal 200 karakter.");
                txtKeterangan.requestFocusInWindow();
                return;
            }

            if (servisDAO.masukServis(
                    idKendaraan, tanggal, keterangan,
                    isKesalahanRental()
                            ? ServisDAOImpl.SUMBER_RENTAL
                            : ServisDAOImpl.SUMBER_CUSTOMER)) {
                pesan("Kendaraan berhasil masuk servis.");
                bersihkanForm();
                muatData();
            } else {
                pesanError("Kendaraan tidak tersedia atau sudah berubah status.");
                muatData();
            }
        } catch (Exception e) {
            pesanError("Gagal masuk servis: " + e.getMessage());
        }
    }

    private void selesaiServis() {
        if (worker != null) {
            pesanError("Data sedang dimuat. Silakan tunggu.");
            return;
        }

        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesanError("Pilih data servis pada tabel.");
            return;
        }

        try {
            int barisModel = tabel.convertRowIndexToModel(baris);
            int idServis = Integer.parseInt(
                    modelTabel.getValueAt(barisModel, 0).toString());
            String status = modelTabel.getValueAt(barisModel, 8).toString();

            if ("SELESAI".equalsIgnoreCase(status)) {
                pesanError("Servis tersebut sudah selesai.");
                return;
            }

            LocalDate tanggal = validasiTanggal();
            if (tanggal == null) {
                return;
            }

            LocalDate tanggalMasuk = parseTanggalAman(
                    String.valueOf(modelTabel.getValueAt(barisModel, 3)));
            if (tanggalMasuk != null && tanggal.isBefore(tanggalMasuk)) {
                pesanError("Tanggal selesai tidak boleh sebelum tanggal masuk.");
                return;
            }

            String sumber = isKesalahanRental()
                    ? ServisDAOImpl.SUMBER_RENTAL
                    : ServisDAOImpl.SUMBER_CUSTOMER;

            BigDecimal biaya;
            if (ServisDAOImpl.SUMBER_RENTAL.equals(sumber)) {
                biaya = BigDecimal.ZERO;
            } else {
                biaya = parseBiaya(txtBiaya.getText());
                if (biaya.compareTo(BigDecimal.ZERO) <= 0) {
                    pesanError("Untuk CUSTOMER, biaya servis wajib lebih dari 0.");
                    txtBiaya.requestFocusInWindow();
                    return;
                }
                if (biaya.compareTo(new BigDecimal("9999999999.99")) > 0
                        || biaya.stripTrailingZeros().scale() > 2) {
                    pesanError("Biaya maksimal Rp 9.999.999.999,99.");
                    return;
                }
            }

            String konfirmasiBiaya = ServisDAOImpl.SUMBER_RENTAL.equals(sumber)
                    ? "Gratis / Rp 0 - Kesalahan pihak rental"
                    : "Rp " + biaya.toPlainString();

            int konfirmasi = JOptionPane.showConfirmDialog(
                    this,
                    "Selesaikan servis kendaraan ini?\n" + konfirmasiBiaya,
                    "Konfirmasi Selesai Servis",
                    JOptionPane.YES_NO_OPTION);

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }

            boolean berhasil = servisDAO.selesaiServis(
                    idServis, tanggal, biaya, sumber);

            if (berhasil) {
                pesan("Servis selesai. Kendaraan kembali TERSEDIA.");
                bersihkanForm();
                muatData();
            } else {
                pesanError("Servis tidak dapat diselesaikan. Data mungkin sudah berubah.");
                muatData();
            }
        } catch (Exception e) {
            pesanError("Gagal menyelesaikan servis: " + e.getMessage());
        }
    }

    private void bersihkanForm() {
        txtTanggal.setText(LocalDate.now().toString());
        txtKeterangan.setText("");
        cmbSumberKesalahan.setSelectedIndex(0);
        txtBiaya.setText("0");
        sinkronBiaya();
        btnSelesai.setEnabled(false);
        tabel.clearSelection();
    }

    private void pesanError(String teks) {
        JOptionPane.showMessageDialog(
                this, teks, "Kesalahan Servis", JOptionPane.ERROR_MESSAGE);
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(
                this, teks, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }
}
