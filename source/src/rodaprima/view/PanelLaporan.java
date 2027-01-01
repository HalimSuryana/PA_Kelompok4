package view;

import dao.LaporanDAOImpl;
import java.awt.*;
import java.awt.print.PrinterException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.LaporanPenyewaan;
import service.LaporanService;
import util.Validator;

public class PanelLaporan extends JPanel {

    private final LaporanService laporanService = new LaporanService(new LaporanDAOImpl());
    private final JTextField tfMulai = new JTextField(LocalDate.now().toString());
    private final JTextField tfSelesai = new JTextField(LocalDate.now().toString());
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"SEMUA", "MOBIL", "MOTOR"});
    private final DefaultTableModel modelTabel;
    private final JTable tabel;
    private final JLabel lblParameter = new JLabel("Parameter: Belum ada laporan");
    private final JLabel lblPendapatan = new JLabel("Rp0");
    private final JLabel lblDenda = new JLabel("Rp0");

    private final Color NAVY = new Color(20, 33, 61);
    private final Color AMBER = new Color(242, 163, 58);
    private final Color BORDER = new Color(230, 233, 238);
    private final Color CREAM = new Color(247, 248, 250);
    private final Color TEXT = new Color(40, 48, 62);
    private final Color MUTED = new Color(125, 135, 150);

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    public PanelLaporan() {
        setLayout(new BorderLayout(0, 18));
        setBackground(CREAM);
        setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));
        rupiah.setMaximumFractionDigits(0);
        rupiah.setMinimumFractionDigits(0);

        String[] kolom = {"ID Sewa", "Pelanggan", "Petugas", "Tanggal Sewa", "Rencana Kembali",
            "Jenis", "Kendaraan", "Total", "Status", "Tanggal Kembali", "Denda"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        aturTabel();

        cmbJenis.setBackground(Color.WHITE);
        cmbJenis.setPreferredSize(new Dimension(150, 37));

        add(buatPanelAtas(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);
        add(buatPanelRingkasan(), BorderLayout.SOUTH);
    }

    private JPanel buatPanelAtas() {
        JPanel utama = new JPanel(new BorderLayout(0, 14));
        utama.setOpaque(false);

        JPanel judulBox = new JPanel();
        judulBox.setOpaque(false);
        judulBox.setLayout(new BoxLayout(judulBox, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Laporan Penyewaan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 24));
        judul.setForeground(TEXT);
        JLabel sub = new JLabel("Analisis transaksi, pendapatan, dan denda penyewaan kendaraan.");
        sub.setForeground(MUTED);
        judulBox.add(judul);
        judulBox.add(Box.createVerticalStrut(4));
        judulBox.add(sub);

        JPanel filter = new JPanel(new BorderLayout(0, 12));
        filter.setBackground(Color.WHITE);
        filter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));

        JPanel input = new JPanel(new GridLayout(2, 3, 14, 6));
        input.setOpaque(false);
        input.add(new JLabel("Tanggal Mulai (yyyy-MM-dd)"));
        input.add(new JLabel("Tanggal Selesai (yyyy-MM-dd)"));
        input.add(new JLabel("Jenis Kendaraan"));
        input.add(buatInputTanggal(tfMulai));
        input.add(buatInputTanggal(tfSelesai));
        input.add(cmbJenis);

        JButton btnTampil = buatTombol("Tampilkan Laporan", AMBER, NAVY);
        JButton btnPratinjau = buatTombol("Pratinjau Laporan", NAVY, Color.WHITE);
        btnTampil.addActionListener(e -> tampilkanLaporan());
        btnPratinjau.addActionListener(e -> tampilkanPratinjau());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tombol.setOpaque(false);
        tombol.add(btnTampil);
        tombol.add(btnPratinjau);

        lblParameter.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblParameter.setForeground(MUTED);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        isi.add(input, BorderLayout.NORTH);
        isi.add(tombol, BorderLayout.SOUTH);

        filter.add(isi, BorderLayout.CENTER);
        filter.add(lblParameter, BorderLayout.SOUTH);

        utama.add(judulBox, BorderLayout.NORTH);
        utama.add(filter, BorderLayout.CENTER);
        return utama;
    }

    private JPanel buatInputTanggal(JTextField tf) {
        tf.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tf.setForeground(TEXT);
        tf.setBackground(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        JButton btnKalender = new JButton("Kalender");
        btnKalender.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnKalender.setBackground(NAVY);
        btnKalender.setForeground(Color.WHITE);
        btnKalender.setFocusPainted(false);
        btnKalender.setPreferredSize(new Dimension(92, 37));
        btnKalender.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnKalender.addActionListener(e -> {
            LocalDate awal;
            try {
                awal = LocalDate.parse(tf.getText().trim());
            } catch (DateTimeParseException ex) {
                awal = LocalDate.now();
            }
            LocalDate dipilih = DatePickerDialog.pilihTanggal(
                    SwingUtilities.getWindowAncestor(this), awal);
            if (dipilih != null) {
                tf.setText(dipilih.toString());
            }
        });

        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setOpaque(false);
        p.add(tf, BorderLayout.CENTER);
        p.add(btnKalender, BorderLayout.EAST);
        return p;
    }

    private JPanel buatPanelTabel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        JLabel judul = new JLabel("Data Transaksi Penyewaan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(judul, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return panel;
    }

    private void aturTabel() {
        tabel.setRowHeight(34);
        tabel.setGridColor(BORDER);
        tabel.setShowVerticalLines(false);
        tabel.setFillsViewportHeight(true);
        tabel.setAutoCreateRowSorter(true);
        tabel.getTableHeader().setBackground(NAVY);
        tabel.getTableHeader().setForeground(Color.WHITE);
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 38));
    }

    private JPanel buatPanelRingkasan() {
        JPanel p = new JPanel(new GridLayout(1, 2, 14, 0));
        p.setOpaque(false);
        p.add(buatKartu("Total Pendapatan", lblPendapatan, NAVY));
        p.add(buatKartu("Total Denda", lblDenda, AMBER));
        return p;
    }

    private JPanel buatKartu(String judul, JLabel nilai, Color aksen) {
        JPanel k = new JPanel(new BorderLayout(4, 4));
        k.setBackground(Color.WHITE);
        k.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 5, 0, 0, aksen),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14))));
        JLabel l = new JLabel(judul);
        l.setForeground(MUTED);
        nilai.setFont(new Font("SansSerif", Font.BOLD, 18));
        nilai.setForeground(NAVY);
        k.add(l, BorderLayout.NORTH);
        k.add(nilai, BorderLayout.CENTER);
        return k;
    }

    private JButton buatTombol(String teks, Color bg, Color fg) {
        RoundedButton b = new RoundedButton(teks, bg, bg, fg);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setPreferredSize(new Dimension(160, 38));
        b.setFocusPainted(false);
        return b;
    }

    private void tampilkanLaporan() {
        try {
            LocalDate mulai = LocalDate.parse(tfMulai.getText().trim());
            LocalDate selesai = LocalDate.parse(tfSelesai.getText().trim());
            String jenis = (String) cmbJenis.getSelectedItem();

            if (!Validator.rentangTanggalValid(mulai, selesai)) {
                JOptionPane.showMessageDialog(this, "Tanggal selesai tidak boleh sebelum tanggal mulai.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            List<LaporanPenyewaan> daftar = laporanService.ambilLaporan(mulai, selesai, jenis);
            modelTabel.setRowCount(0);
            for (LaporanPenyewaan lp : daftar) {
                modelTabel.addRow(new Object[]{
                    lp.getIdSewa(), lp.getNamaPelanggan(), lp.getNamaPetugas(),
                    lp.getTanggalSewa(), lp.getTanggalRencanaKembali(), lp.getJenisKendaraan(),
                    lp.getKendaraan(), rupiah.format(lp.getTotal()), lp.getStatus(),
                    lp.getTanggalKembali() == null ? "-" : lp.getTanggalKembali(),
                    rupiah.format(lp.getDenda())
                });
            }

            lblPendapatan.setText(rupiah.format(laporanService.hitungTotalPendapatan(daftar)));
            lblDenda.setText(rupiah.format(laporanService.hitungTotalDenda(daftar)));
            lblParameter.setText("Parameter: " + mulai + " s.d. " + selesai + " | Jenis: " + jenis);

            if (daftar.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tidak ada data penyewaan pada periode tersebut.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-MM-dd (contoh: 2027-01-01).", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil laporan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanPratinjau() {
        if (modelTabel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk dipratinjau.", "Pratinjau", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this), "Pratinjau Laporan - Roda Prima", Dialog.ModalityType.APPLICATION_MODAL);
        d.setLayout(new BorderLayout(10, 10));

        JTable tabelPreview = new JTable(modelTabel);
        tabelPreview.setRowHeight(28);
        tabelPreview.getTableHeader().setBackground(NAVY);
        tabelPreview.getTableHeader().setForeground(Color.WHITE);

        JLabel info = new JLabel(lblParameter.getText() + "   |   Pendapatan: " + lblPendapatan.getText() + "   |   Denda: " + lblDenda.getText());
        info.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));

        JButton btnCetak = buatTombol("Cetak", NAVY, Color.WHITE);
        JButton btnTutup = buatTombol("Tutup", AMBER, NAVY);
        btnCetak.addActionListener(e -> {
            try {
                tabelPreview.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(d, "Gagal mencetak: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnTutup.addActionListener(e -> d.dispose());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bawah.add(btnCetak);
        bawah.add(btnTutup);

        d.add(info, BorderLayout.NORTH);
        d.add(new JScrollPane(tabelPreview), BorderLayout.CENTER);
        d.add(bawah, BorderLayout.SOUTH);
        d.setSize(1000, 600);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }
}
