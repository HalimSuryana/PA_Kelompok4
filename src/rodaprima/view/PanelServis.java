package view;

import dao.KendaraanDAO;
import dao.KendaraanDAOImpl;
import dao.ServisDAO;
import dao.ServisDAOImpl;
import model.Kendaraan;
import model.Servis;
import util.Validator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelServis extends JPanel {

    private final ServisDAO servisDAO =
            new ServisDAOImpl();

    private final KendaraanDAO kendaraanDAO =
            new KendaraanDAOImpl();

    private final Map<Integer, Kendaraan> daftarKendaraan =
            new LinkedHashMap<>();

    private final JComboBox<String> cmbKendaraan =
            new JComboBox<>();

    private final JTextField txtTanggal =
            new JTextField(LocalDate.now().toString());

    private final JTextField txtKeterangan =
            new JTextField();

    private final JTextField txtBiaya =
            new JTextField("0");

    private final DefaultTableModel modelTabel =
            new DefaultTableModel(
                    new Object[]{
                        "ID",
                        "Plat",
                        "Merek",
                        "Tanggal Masuk",
                        "Tanggal Selesai",
                        "Biaya",
                        "Keterangan",
                        "Status"
                    }, 0) {

        @Override
        public boolean isCellEditable(
                int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(modelTabel);

    private final JProgressBar progressBar =
            new JProgressBar();

    private SwingWorker<DataServis, Void> worker;

    private final Color NAVY = new Color(20, 33, 61);
    private final Color AMBER = new Color(242, 163, 58);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(40, 48, 62);
    private final Color MUTED = new Color(125, 135, 150);
    private final Color BORDER = new Color(230, 233, 238);
    private final Color CREAM = new Color(247, 248, 250);

    private static class DataServis {

        final List<Kendaraan> kendaraan;
        final List<Servis> servis;

        DataServis(
                List<Kendaraan> kendaraan,
                List<Servis> servis) {

            this.kendaraan = kendaraan;
            this.servis = servis;
        }
    }

    public PanelServis() {

        setLayout(new BorderLayout(0, 20));
        setBackground(CREAM);

        setBorder(BorderFactory.createEmptyBorder(
                25, 28, 25, 28));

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

        muatData();
    }

    private void aturKomponen() {

        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        tabel.setForeground(TEXT);
        tabel.setBackground(WHITE);

        tabel.setRowHeight(40);

        tabel.setGridColor(BORDER);

        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);

        tabel.setFillsViewportHeight(true);

        tabel.setSelectionBackground(
                new Color(255, 239, 210));

        tabel.setSelectionForeground(TEXT);

        tabel.setAutoCreateRowSorter(true);

        tabel.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 11));

        tabel.getTableHeader().setBackground(NAVY);
        tabel.getTableHeader().setForeground(WHITE);

        tabel.getTableHeader().setPreferredSize(
                new Dimension(0, 42));

        tabel.getTableHeader().setReorderingAllowed(false);

        aturCombo(cmbKendaraan);

        aturInput(txtTanggal);
        aturInput(txtKeterangan);
        aturInput(txtBiaya);
    }

    private JPanel buatPanelAtas() {

        JPanel utama = new JPanel(
                new BorderLayout(0, 18));

        utama.setOpaque(false);

        JPanel judulArea = new JPanel();

        judulArea.setOpaque(false);

        judulArea.setLayout(
                new BoxLayout(
                        judulArea,
                        BoxLayout.Y_AXIS));

        JLabel judul = new JLabel(
                "Manajemen Servis Kendaraan");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 25));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Kelola perawatan, biaya, dan status servis kendaraan.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        deskripsi.setForeground(MUTED);

        judulArea.add(judul);

        judulArea.add(
                Box.createVerticalStrut(6));

        judulArea.add(deskripsi);

        JPanel formPanel = new JPanel(
                new GridLayout(4, 2, 15, 12));

        formPanel.setBackground(WHITE);

        formPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                18, 20, 18, 20)));

        // Disamakan dengan PanelLaporan: klik kotak tanggal atau tombol Kalender
        txtTanggal.setEditable(false);
        txtTanggal.setBackground(WHITE);
        txtTanggal.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        Runnable bukaKalender = () -> {
            LocalDate awal;
            try {
                awal = LocalDate.parse(txtTanggal.getText().trim());
            } catch (Exception ex) {
                awal = LocalDate.now();
            }
            LocalDate dipilih = DatePickerDialog.pilihTanggal(
                    SwingUtilities.getWindowAncestor(this),
                    awal);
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

        formPanel.add(label("Biaya Akhir Servis (Rp)"));
        formPanel.add(txtBiaya);

        JPanel tombol = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT, 10, 0));

        tombol.setOpaque(false);

        RoundedButton btnMasuk = new RoundedButton(
                "Masuk Servis",
                AMBER,
                AMBER,
                NAVY);

        RoundedButton btnSelesai = new RoundedButton(
                "Selesai Servis",
                NAVY,
                NAVY,
                WHITE);

        RoundedButton btnMuat = new RoundedButton(
                "Muat Ulang",
                WHITE,
                WHITE,
                NAVY);

        btnMasuk.addActionListener(
                e -> masukServis());

        btnSelesai.addActionListener(
                e -> selesaiServis());

        btnMuat.addActionListener(
                e -> muatData());

        aturTombol(btnMasuk);
        aturTombol(btnSelesai);
        aturTombol(btnMuat);

        tombol.add(btnMasuk);
        tombol.add(btnSelesai);
        tombol.add(btnMuat);

        JPanel isi = new JPanel(
                new BorderLayout(0, 15));

        isi.setOpaque(false);

        isi.add(formPanel, BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);

        utama.add(judulArea, BorderLayout.NORTH);
        utama.add(isi, BorderLayout.CENTER);

        return utama;
    }

    private JPanel buatPanelTabel() {

        JPanel panel = new JPanel(
                new BorderLayout(0, 14));

        panel.setBackground(WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                18, 20, 18, 20)));

        JPanel informasi = new JPanel();

        informasi.setOpaque(false);

        informasi.setLayout(
                new BoxLayout(
                        informasi,
                        BoxLayout.Y_AXIS));

        JLabel judul = new JLabel(
                "Riwayat Servis Kendaraan");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Daftar servis kendaraan beserta status dan biaya perawatan.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        deskripsi.setForeground(MUTED);

        informasi.add(judul);

        informasi.add(
                Box.createVerticalStrut(5));

        informasi.add(deskripsi);

        JScrollPane scroll = new JScrollPane(tabel);

        scroll.setBorder(
                BorderFactory.createLineBorder(BORDER));

        scroll.getViewport().setBackground(WHITE);

        panel.add(informasi, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JLabel label(String teks) {

        JLabel label = new JLabel(teks);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        label.setForeground(TEXT);

        return label;
    }

    private void aturInput(JTextField field) {

        field.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        field.setForeground(TEXT);
        field.setBackground(WHITE);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                8, 10, 8, 10)));
    }

    private void aturCombo(JComboBox<String> combo) {

        combo.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        combo.setForeground(TEXT);
        combo.setBackground(WHITE);

        combo.setBorder(
                BorderFactory.createLineBorder(BORDER));

        combo.setPreferredSize(
                new Dimension(200, 38));
    }

    private void aturTombol(JButton tombol) {

        tombol.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        tombol.setPreferredSize(
                new Dimension(135, 39));

        tombol.setFocusPainted(false);
        tombol.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR));
    }

    public void muatData() {

        if (worker != null) {
            return;
        }

        progressBar.setVisible(true);

        tabel.setEnabled(false);
        cmbKendaraan.setEnabled(false);

        worker = new SwingWorker<DataServis, Void>() {

            @Override
            protected DataServis doInBackground()
                    throws Exception {

                return new DataServis(
                        kendaraanDAO.ambilSemua(),
                        servisDAO.ambilSemua());
            }

            @Override
            protected void done() {

                try {

                    tampilkanData(get());

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    pesanError(
                            "Pemuatan data terganggu.");

                } catch (ExecutionException e) {

                    pesanError(
                            "Gagal memuat data servis. Periksa koneksi database.");

                } finally {

                    worker = null;

                    progressBar.setVisible(false);

                    tabel.setEnabled(true);
                    cmbKendaraan.setEnabled(true);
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

            daftarKendaraan.put(
                    k.getIdKendaraan(), k);

            cmbKendaraan.addItem(
                    k.getIdKendaraan() + " | "
                    + k.getPlat() + " | "
                    + k.getMerek() + " | "
                    + k.getStatus());
        }

        for (Servis s : data.servis) {

            Kendaraan k = daftarKendaraan.get(
                    s.getIdKendaraan());

            modelTabel.addRow(new Object[]{
                s.getIdServis(),
                k == null ? "-" : k.getPlat(),
                k == null ? "-" : k.getMerek(),
                s.getTanggalMasuk(),
                s.getTanggalSelesai() == null
                        ? "-" : s.getTanggalSelesai(),
                s.getBiaya(),
                s.getKeterangan(),
                s.isSelesai() ? "SELESAI" : "SERVIS"
            });
        }
    }

    private LocalDate validasiTanggal() {

        String teks = txtTanggal.getText().trim();

        if (!Validator.tanggalValid(teks)) {

            pesanError(
                    "Tanggal wajib valid dengan format YYYY-MM-DD.");

            txtTanggal.requestFocusInWindow();

            return null;
        }

        LocalDate tanggal = LocalDate.parse(teks);

        if (tanggal.isAfter(LocalDate.now())) {

            pesanError(
                    "Tanggal tidak boleh melebihi hari ini.");

            return null;
        }

        return tanggal;
    }

    private void masukServis() {

        if (worker != null) {

            pesanError(
                    "Data sedang dimuat. Silakan tunggu.");

            return;
        }

        try {

            String pilihan =
                    (String) cmbKendaraan.getSelectedItem();

            if (pilihan == null) {

                pesanError(
                        "Pilih kendaraan terlebih dahulu.");

                return;
            }

            int idKendaraan = Integer.parseInt(
                    pilihan.split("\\|")[0].trim());

            LocalDate tanggal = validasiTanggal();

            if (tanggal == null) {
                return;
            }

            String keterangan =
                    txtKeterangan.getText().trim();

            Kendaraan kendaraan =
                    daftarKendaraan.get(idKendaraan);

            if (kendaraan == null
                    || !Kendaraan.TERSEDIA.equals(
                            kendaraan.getStatus())) {

                pesanError(
                        "Hanya kendaraan TERSEDIA yang boleh masuk servis.");

                return;
            }

            if (keterangan.isEmpty()
                    || keterangan.length() > 200) {

                pesanError(
                        "Keterangan wajib diisi, maksimal 200 karakter.");

                txtKeterangan.requestFocusInWindow();

                return;
            }

            if (servisDAO.masukServis(
                    idKendaraan,
                    tanggal,
                    keterangan)) {

                pesan(
                        "Kendaraan berhasil masuk servis.");

                bersihkanForm();

                muatData();

            } else {

                pesanError(
                        "Hanya kendaraan TERSEDIA "
                        + "yang boleh masuk servis.");

                muatData();
            }

        } catch (Exception e) {

            pesanError(
                    "Gagal masuk servis: " + e.getMessage());
        }
    }

    private void selesaiServis() {

        if (worker != null) {

            pesanError(
                    "Data sedang dimuat. Silakan tunggu.");

            return;
        }

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            pesanError(
                    "Pilih data servis pada tabel.");

            return;
        }

        try {

            int barisModel =
                    tabel.convertRowIndexToModel(baris);

            int idServis = Integer.parseInt(
                    modelTabel.getValueAt(
                            barisModel, 0).toString());

            String status = modelTabel.getValueAt(
                    barisModel, 7).toString();

            if ("SELESAI".equals(status)) {

                pesanError(
                        "Servis tersebut sudah selesai.");

                return;
            }

            LocalDate tanggal = validasiTanggal();

            if (tanggal == null) {
                return;
            }

            LocalDate tanggalMasuk = LocalDate.parse(
                    modelTabel.getValueAt(
                            barisModel, 3).toString());

            if (tanggal.isBefore(tanggalMasuk)) {

                pesanError(
                        "Tanggal selesai tidak boleh sebelum tanggal masuk.");

                return;
            }

            String teksBiaya =
                    txtBiaya.getText().trim();

            if (!teksBiaya.matches(
                    "[0-9]+(\\.[0-9]{1,2})?")) {

                pesanError(
                        "Biaya wajib berupa angka tidak negatif, maksimal dua desimal.");

                txtBiaya.requestFocusInWindow();

                return;
            }

            BigDecimal biaya =
                    new BigDecimal(teksBiaya);

            if (biaya.compareTo(
                    new BigDecimal("9999999999.99")) > 0) {

                pesanError(
                        "Biaya maksimal Rp9999999999.99.");

                return;
            }

            int konfirmasi =
                    JOptionPane.showConfirmDialog(
                            this,
                            "Selesaikan servis kendaraan ini?",
                            "Konfirmasi",
                            JOptionPane.YES_NO_OPTION);

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }

            if (servisDAO.selesaiServis(
                    idServis,
                    tanggal,
                    biaya)) {

                pesan(
                        "Servis selesai. "
                        + "Kendaraan kembali TERSEDIA.");

                bersihkanForm();

                muatData();

            } else {

                pesanError(
                        "Servis gagal diselesaikan.");

                muatData();
            }

        } catch (Exception e) {

            pesanError(
                    "Gagal menyelesaikan servis: "
                    + e.getMessage());
        }
    }

    private void bersihkanForm() {

        txtTanggal.setText(
                LocalDate.now().toString());

        txtKeterangan.setText("");

        txtBiaya.setText("0");

        tabel.clearSelection();
    }

    private void pesanError(String teks) {

        JOptionPane.showMessageDialog(
                this,
                teks,
                "Kesalahan Servis",
                JOptionPane.ERROR_MESSAGE);
    }

    private void pesan(String teks) {

        JOptionPane.showMessageDialog(
                this,
                teks,
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
