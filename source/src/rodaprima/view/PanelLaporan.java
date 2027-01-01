package view;

import dao.LaporanDAO;
import dao.LaporanDAOImpl;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.MediaSizeName;
import javax.print.attribute.standard.OrientationRequested;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.LaporanPenyewaan;
import service.LaporanService;
import util.Validator;

public class PanelLaporan extends JPanel {

    private final LaporanService laporanService;

    private final JSpinner tanggalMulai;
    private final JSpinner tanggalSelesai;

    private final JComboBox<String> cmbJenis;

    private final JTable tabel;
    private final DefaultTableModel modelTabel;

    private final JLabel lblParameter;
    private final JLabel lblPendapatan;
    private final JLabel lblDenda;

    private final Color NAVY = new Color(20, 33, 61);
    private final Color AMBER = new Color(242, 163, 58);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(40, 48, 62);
    private final Color MUTED = new Color(125, 135, 150);
    private final Color BORDER = new Color(230, 233, 238);
    private final Color CREAM = new Color(247, 248, 250);

    private final NumberFormat formatRupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID"));

    public PanelLaporan() {

        LaporanDAO laporanDAO = new LaporanDAOImpl();

        laporanService = new LaporanService(laporanDAO);

        setLayout(new BorderLayout(0, 18));
        setBackground(CREAM);

        setBorder(
                BorderFactory.createEmptyBorder(
                        25, 28, 25, 28));

        formatRupiah.setMaximumFractionDigits(0);
        formatRupiah.setMinimumFractionDigits(0);

        tanggalMulai = buatSpinnerTanggal();
        tanggalSelesai = buatSpinnerTanggal();

        cmbJenis = new JComboBox<>(
                new String[]{"SEMUA", "MOBIL", "MOTOR"});
        aturCombo();

        lblParameter = new JLabel(
                "Parameter: Belum ada laporan");

        lblPendapatan = new JLabel("Rp0");
        lblDenda = new JLabel("Rp0");

        String[] kolom = {
            "ID Sewa",
            "Pelanggan",
            "Petugas",
            "Tanggal Sewa",
            "Rencana Kembali",
            "Jenis Kendaraan",
            "Kendaraan",
            "Total",
            "Status",
            "Tanggal Kembali",
            "Denda"
        };

        modelTabel = new DefaultTableModel(kolom, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        tabel = new JTable(modelTabel);

        aturTabel();

        add(buatPanelAtas(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);
        add(buatPanelRingkasan(), BorderLayout.SOUTH);
    }

    private JPanel buatPanelAtas() {

        JPanel utama = new JPanel(
                new BorderLayout(0, 16));

        utama.setOpaque(false);

        JPanel judulArea = new JPanel();

        judulArea.setOpaque(false);

        judulArea.setLayout(
                new javax.swing.BoxLayout(
                        judulArea,
                        javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = new JLabel(
                "Laporan Penyewaan");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 25));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Analisis transaksi, pendapatan, dan denda penyewaan kendaraan.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        deskripsi.setForeground(MUTED);

        judulArea.add(judul);

        judulArea.add(
                javax.swing.Box.createVerticalStrut(6));

        judulArea.add(deskripsi);

        JPanel filter = new JPanel(
                new BorderLayout(0, 14));

        filter.setBackground(WHITE);

        filter.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                16, 18, 16, 18)));

        JLabel judulFilter = new JLabel(
                "Parameter Laporan");

        judulFilter.setFont(
                new Font("SansSerif", Font.BOLD, 14));

        judulFilter.setForeground(NAVY);

        JPanel input = new JPanel(
                new GridLayout(2, 3, 14, 8));

        input.setOpaque(false);

        input.add(labelFilter("Tanggal Mulai"));
        input.add(labelFilter("Tanggal Selesai"));
        input.add(labelFilter("Jenis Kendaraan"));

        input.add(buatInputTanggal(tanggalMulai));
        input.add(buatInputTanggal(tanggalSelesai));
        input.add(cmbJenis);

        JPanel tombol = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT, 10, 0));

        tombol.setOpaque(false);

        JButton btnTampilkan = buatTombol(
                "Tampilkan Laporan",
                AMBER,
                NAVY);

        JButton btnPratinjau = buatTombol(
                "Pratinjau Laporan",
                NAVY,
                WHITE);

        btnTampilkan.addActionListener(
                e -> tampilkanLaporan());

        btnPratinjau.addActionListener(
                e -> tampilkanPratinjau());

        tombol.add(btnTampilkan);
        tombol.add(btnPratinjau);

        JPanel isiFilter = new JPanel(
                new BorderLayout(0, 14));

        isiFilter.setOpaque(false);

        isiFilter.add(input, BorderLayout.NORTH);
        isiFilter.add(tombol, BorderLayout.SOUTH);

        lblParameter.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        lblParameter.setForeground(MUTED);

        filter.add(judulFilter, BorderLayout.NORTH);
        filter.add(isiFilter, BorderLayout.CENTER);
        filter.add(lblParameter, BorderLayout.SOUTH);

        utama.add(judulArea, BorderLayout.NORTH);
        utama.add(filter, BorderLayout.CENTER);

        return utama;
    }

    private JLabel labelFilter(String teks) {

        JLabel label = new JLabel(teks);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        label.setForeground(TEXT);

        return label;
    }

    private JButton buatTombol(
            String teks,
            Color latar,
            Color warnaTeks) {

        RoundedButton tombol = new RoundedButton(
                teks,
                latar,
                latar,
                warnaTeks);

        tombol.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        tombol.setPreferredSize(
                new Dimension(165, 39));

        tombol.setFocusPainted(false);

        tombol.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR));

        return tombol;
    }

    private void aturSpinner(JSpinner spinner) {

        spinner.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        spinner.setPreferredSize(
                new Dimension(140, 37));

        spinner.setBorder(
                BorderFactory.createLineBorder(BORDER));

        JSpinner.DefaultEditor editor =
                (JSpinner.DefaultEditor) spinner.getEditor();

        editor.getTextField().setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        editor.getTextField().setForeground(TEXT);

        editor.getTextField().setBorder(
                BorderFactory.createEmptyBorder(
                        5, 8, 5, 8));
    }

    private void aturCombo() {

        cmbJenis.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        cmbJenis.setBackground(WHITE);
        cmbJenis.setForeground(TEXT);

        cmbJenis.setPreferredSize(
                new Dimension(160, 37));

        cmbJenis.setBorder(
                BorderFactory.createLineBorder(BORDER));
    }

    private JSpinner buatSpinnerTanggal() {

        JSpinner spinner = new JSpinner(
                new SpinnerDateModel(
                        new Date(),
                        null,
                        null,
                        java.util.Calendar.DAY_OF_MONTH));

        JSpinner.DateEditor editor =
                new JSpinner.DateEditor(
                        spinner,
                        "yyyy-MM-dd");

        spinner.setEditor(editor);

        aturSpinner(spinner);

        return spinner;
    }

    private JPanel buatInputTanggal(JSpinner spinner) {

        JSpinner.DefaultEditor editor =
                (JSpinner.DefaultEditor) spinner.getEditor();
        javax.swing.JTextField tf = editor.getTextField();
        tf.setEditable(false);
        tf.setBackground(WHITE);
        tf.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        Runnable bukaKalender = () -> {
            java.time.LocalDate awal = ((Date) spinner.getValue())
                    .toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            java.time.LocalDate dipilih = DatePickerDialog.pilihTanggal(
                    SwingUtilities.getWindowAncestor(this),
                    awal);

            if (dipilih != null) {
                Date tglDate = Date.from(
                        dipilih.atStartOfDay(
                                java.time.ZoneId.systemDefault())
                                .toInstant());
                spinner.setValue(tglDate);
            }
        };

        // Klik langsung di kotak tanggal -> buka popup kalender
        tf.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                bukaKalender.run();
            }
        });

        JButton btnPilih = new JButton("Kalender");
        btnPilih.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnPilih.setBackground(NAVY);
        btnPilih.setForeground(WHITE);
        btnPilih.setFocusPainted(false);
        btnPilih.setPreferredSize(new Dimension(95, 37));
        btnPilih.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPilih.addActionListener(e -> bukaKalender.run());

        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.setOpaque(false);
        panel.add(tf, BorderLayout.CENTER); // Hanya text field, tanpa panah atas-bawah
        panel.add(btnPilih, BorderLayout.EAST);

        return panel;
    }

    private JPanel buatPanelTabel() {

        JPanel panel = new JPanel(
                new BorderLayout(0, 14));

        panel.setBackground(WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                17, 19, 17, 19)));

        JPanel informasi = new JPanel();

        informasi.setOpaque(false);

        informasi.setLayout(
                new javax.swing.BoxLayout(
                        informasi,
                        javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = new JLabel(
                "Data Transaksi Penyewaan");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Rincian transaksi berdasarkan parameter yang dipilih.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        deskripsi.setForeground(MUTED);

        informasi.add(judul);

        informasi.add(
                javax.swing.Box.createVerticalStrut(5));

        informasi.add(deskripsi);

        JScrollPane scroll = new JScrollPane(tabel);

        scroll.setBorder(
                BorderFactory.createLineBorder(BORDER));

        scroll.getViewport().setBackground(WHITE);

        panel.add(informasi, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void aturTabel() {

        tabel.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        tabel.setForeground(TEXT);
        tabel.setBackground(WHITE);

        tabel.setRowHeight(38);

        tabel.setGridColor(BORDER);

        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);

        tabel.setFillsViewportHeight(true);

        tabel.setSelectionBackground(
                new Color(255, 239, 210));

        tabel.setSelectionForeground(TEXT);

        tabel.setAutoCreateRowSorter(true);

        tabel.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 10));

        tabel.getTableHeader().setBackground(NAVY);
        tabel.getTableHeader().setForeground(WHITE);

        tabel.getTableHeader().setPreferredSize(
                new Dimension(0, 42));

        tabel.getTableHeader().setReorderingAllowed(false);
    }

    private JPanel buatPanelRingkasan() {

        JPanel ringkasan = new JPanel(
                new java.awt.GridLayout(1, 2, 15, 0));

        ringkasan.setOpaque(false);

        ringkasan.add(
                buatKartuTotal(
                        "Total Pendapatan",
                        lblPendapatan,
                        NAVY));

        ringkasan.add(
                buatKartuTotal(
                        "Total Denda",
                        lblDenda,
                        AMBER));

        return ringkasan;
    }

    private JPanel buatKartuTotal(
            String judul,
            JLabel nilai,
            Color aksen) {

        JPanel kartu = new JPanel(
                new BorderLayout(8, 8));

        kartu.setBackground(WHITE);

        kartu.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(
                                        0, 5, 0, 0, aksen),
                                BorderFactory.createEmptyBorder(
                                        13, 16, 13, 16))));

        JLabel label = new JLabel(judul);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        label.setForeground(MUTED);

        nilai.setFont(
                new Font("SansSerif", Font.BOLD, 20));

        nilai.setForeground(NAVY);

        nilai.setHorizontalAlignment(
                SwingConstants.LEFT);

        kartu.add(label, BorderLayout.NORTH);
        kartu.add(nilai, BorderLayout.CENTER);

        return kartu;
    }

    private void tampilkanLaporan() {

        try {

            tanggalMulai.commitEdit();
            tanggalSelesai.commitEdit();

            java.time.LocalDate mulai =
                    ((Date) tanggalMulai.getValue())
                            .toInstant()
                            .atZone(
                                    java.time.ZoneId.systemDefault())
                            .toLocalDate();

            java.time.LocalDate selesai =
                    ((Date) tanggalSelesai.getValue())
                            .toInstant()
                            .atZone(
                                    java.time.ZoneId.systemDefault())
                            .toLocalDate();

            String jenis =
                    (String) cmbJenis.getSelectedItem();

            if (!Validator.rentangTanggalValid(
                    mulai, selesai)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Tanggal selesai tidak boleh sebelum tanggal mulai.",
                        "Validasi Parameter",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            List<LaporanPenyewaan> daftar =
                    laporanService.ambilLaporan(
                            mulai,
                            selesai,
                            jenis);

            modelTabel.setRowCount(0);

            for (LaporanPenyewaan laporan : daftar) {

                modelTabel.addRow(new Object[]{
                    laporan.getIdSewa(),
                    laporan.getNamaPelanggan(),
                    laporan.getNamaPetugas(),
                    laporan.getTanggalSewa(),
                    laporan.getTanggalRencanaKembali(),
                    laporan.getJenisKendaraan(),
                    laporan.getKendaraan(),
                    formatRupiah.format(laporan.getTotal()),
                    laporan.getStatus(),
                    laporan.getTanggalKembali() == null
                            ? "-"
                            : laporan.getTanggalKembali(),
                    formatRupiah.format(laporan.getDenda())
                });
            }

            BigDecimal totalPendapatan =
                    laporanService.hitungTotalPendapatan(
                            daftar);

            BigDecimal totalDenda =
                    laporanService.hitungTotalDenda(
                            daftar);

            lblPendapatan.setText(
                    formatRupiah.format(totalPendapatan));

            lblDenda.setText(
                    formatRupiah.format(totalDenda));

            lblParameter.setText(
                    "Parameter: "
                    + mulai + " s.d. " + selesai
                    + " | Jenis Kendaraan: " + jenis);

            if (daftar.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Tidak ditemukan data penyewaan sesuai parameter.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (java.text.ParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal tidak valid.",
                    "Validasi Parameter",
                    JOptionPane.WARNING_MESSAGE);

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validasi Parameter",
                    JOptionPane.WARNING_MESSAGE);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil laporan:\n"
                    + ex.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String buatHTMLLaporan() {

        StringBuilder html = new StringBuilder();

        html.append("""
                <html>
                <head>
                <style>
                body {
                    font-family: Arial, sans-serif;
                    color: #14213D;
                    margin: 25px;
                    background: #FFFFFF;
                }
                h1 {
                    text-align: center;
                    font-size: 22px;
                    margin-bottom: 5px;
                }
                .subjudul {
                    text-align: center;
                    font-size: 12px;
                    color: #777777;
                    margin-bottom: 25px;
                }
                .parameter {
                    font-size: 12px;
                    margin-bottom: 15px;
                    padding: 10px;
                    background: #F5F6F8;
                }
                table {
                    width: 100%;
                    border-collapse: collapse;
                    font-size: 10px;
                }
                th {
                    background-color: #14213D;
                    color: white;
                    padding: 7px;
                    border: 1px solid #777;
                }
                td {
                    padding: 6px;
                    border: 1px solid #999;
                }
                .ringkasan {
                    margin-top: 25px;
                    font-size: 13px;
                    font-weight: bold;
                    padding: 15px;
                    background: #F5F6F8;
                }
                </style>
                </head>
                <body>
                <h1>LAPORAN PENYEWAAN KENDARAAN</h1>
                <div class="subjudul">RODA PRIMA</div>
                <div class="parameter">
                """);

        html.append(
                escapeHTML(lblParameter.getText()));

        html.append("</div><table><tr>");

        for (int kolom = 0;
                kolom < modelTabel.getColumnCount();
                kolom++) {

            html.append("<th>")
                    .append(
                            escapeHTML(
                                    modelTabel.getColumnName(kolom)))
                    .append("</th>");
        }

        html.append("</tr>");

        for (int baris = 0;
                baris < modelTabel.getRowCount();
                baris++) {

            html.append("<tr>");

            for (int kolom = 0;
                    kolom < modelTabel.getColumnCount();
                    kolom++) {

                Object nilai =
                        modelTabel.getValueAt(baris, kolom);

                html.append("<td>")
                        .append(
                                escapeHTML(
                                        nilai == null
                                                ? ""
                                                : nilai.toString()))
                        .append("</td>");
            }

            html.append("</tr>");
        }

        html.append("""
                </table>
                <div class="ringkasan">
                Total Pendapatan:
                """);

        html.append(
                escapeHTML(lblPendapatan.getText()));

        html.append("""
                <br><br>
                Total Denda:
                """);

        html.append(
                escapeHTML(lblDenda.getText()));

        html.append("""
                </div>
                </body>
                </html>
                """);

        return html.toString();
    }

    private String escapeHTML(String teks) {

        return teks
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private void tampilkanPratinjau() {

        if (modelTabel.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada data laporan untuk ditampilkan.",
                    "Pratinjau Laporan",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Pratinjau Laporan - Roda Prima",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);

        dialog.setLayout(
                new BorderLayout(10, 10));

        JEditorPane halaman = new JEditorPane();

        halaman.setContentType("text/html");
        halaman.setEditable(false);
        halaman.setText(buatHTMLLaporan());
        halaman.setCaretPosition(0);
        halaman.setBackground(WHITE);

        JScrollPane scroll = new JScrollPane(halaman);

        scroll.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        dialog.add(scroll, BorderLayout.CENTER);

        JPanel tombol = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT, 10, 10));

        tombol.setBackground(WHITE);

        JButton btnCetak = buatTombol(
                "Cetak",
                NAVY,
                WHITE);

        JButton btnTutup = buatTombol(
                "Tutup",
                AMBER,
                NAVY);

        btnCetak.addActionListener(
                e -> cetakLaporan());

        btnTutup.addActionListener(
                e -> dialog.dispose());

        tombol.add(btnCetak);
        tombol.add(btnTutup);

        dialog.add(tombol, BorderLayout.SOUTH);

        dialog.setSize(1100, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void cetakLaporan() {

        if (modelTabel.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada data laporan untuk dicetak.",
                    "Cetak Laporan",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        PrinterJob job = PrinterJob.getPrinterJob();

        job.setJobName(
                "Laporan Penyewaan Roda Prima");

        PrintRequestAttributeSet atributCetak =
                new HashPrintRequestAttributeSet();

        atributCetak.add(MediaSizeName.ISO_A4);

        atributCetak.add(
                OrientationRequested.LANDSCAPE);

        job.setPrintable(new LaporanPrintable());

        if (job.printDialog(atributCetak)) {

            try {

                PageFormat format =
                        job.getPageFormat(atributCetak);

                job.setPrintable(
                        new LaporanPrintable(),
                        format);

                job.print(atributCetak);

                JOptionPane.showMessageDialog(
                        this,
                        "Laporan berhasil dikirim ke printer.",
                        "Cetak Laporan",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (PrinterException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Gagal mencetak laporan:\n"
                        + ex.getMessage(),
                        "Kesalahan Printer",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class LaporanPrintable implements Printable {

        private static final int[] BOBOT_KOLOM = {
            6, 12, 11, 11, 12, 9, 16, 10, 9, 11, 9
        };

        private static final int TINGGI_HEADER = 34;
        private static final int TINGGI_BARIS = 34;

        @Override
        public int print(
                Graphics graphics,
                PageFormat pageFormat,
                int pageIndex) throws PrinterException {

            int jumlahData = modelTabel.getRowCount();

            double lebar =
                    pageFormat.getImageableWidth();

            double tinggi =
                    pageFormat.getImageableHeight();

            int ruangData = (int) tinggi - 150;

            int barisPerHalaman = Math.max(
                    1,
                    ruangData / TINGGI_BARIS);

            int jumlahHalaman = Math.max(
                    1,
                    (int) Math.ceil(
                            jumlahData
                            / (double) barisPerHalaman));

            if (pageIndex >= jumlahHalaman) {
                return NO_SUCH_PAGE;
            }

            Graphics2D g2 =
                    (Graphics2D) graphics.create();

            try {

                g2.translate(
                        pageFormat.getImageableX(),
                        pageFormat.getImageableY());

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setRenderingHint(
                        RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                g2.setColor(Color.BLACK);

                g2.setFont(
                        new Font("Arial", Font.BOLD, 16));

                gambarTeksTengah(
                        g2,
                        "LAPORAN PENYEWAAN KENDARAAN",
                        lebar,
                        20);

                g2.setFont(
                        new Font("Arial", Font.BOLD, 11));

                gambarTeksTengah(
                        g2,
                        "RODA PRIMA",
                        lebar,
                        38);

                g2.setFont(
                        new Font("Arial", Font.PLAIN, 8));

                g2.drawString(
                        lblParameter.getText(),
                        0,
                        57);

                g2.drawString(
                        "Halaman "
                        + (pageIndex + 1)
                        + " dari "
                        + jumlahHalaman,
                        (float) Math.max(0, lebar - 90),
                        57);

                int jumlahKolom =
                        modelTabel.getColumnCount();

                int[] lebarKolom =
                        hitungLebarKolom(
                                lebar,
                                jumlahKolom);

                int y = 70;

                int x = 0;

                g2.setFont(
                        new Font("Arial", Font.BOLD, 7));

                g2.setColor(
                        new Color(225, 230, 239));

                g2.fillRect(
                        0,
                        y,
                        (int) lebar,
                        TINGGI_HEADER);

                g2.setColor(Color.BLACK);

                for (int kolom = 0;
                        kolom < jumlahKolom;
                        kolom++) {

                    int w = lebarKolom[kolom];

                    g2.drawRect(
                            x,
                            y,
                            w,
                            TINGGI_HEADER);

                    gambarTeksBungkus(
                            g2,
                            modelTabel.getColumnName(kolom),
                            x + 3,
                            y + 12,
                            Math.max(4, w - 6),
                            8,
                            3);

                    x += w;
                }

                int awal =
                        pageIndex * barisPerHalaman;

                int akhir = Math.min(
                        awal + barisPerHalaman,
                        jumlahData);

                y += TINGGI_HEADER;

                g2.setFont(
                        new Font("Arial", Font.PLAIN, 7));

                for (int baris = awal;
                        baris < akhir;
                        baris++) {

                    x = 0;

                    for (int kolom = 0;
                            kolom < jumlahKolom;
                            kolom++) {

                        int w = lebarKolom[kolom];

                        g2.setColor(Color.BLACK);

                        g2.drawRect(
                                x,
                                y,
                                w,
                                TINGGI_BARIS);

                        Object nilai =
                                modelTabel.getValueAt(
                                        baris,
                                        kolom);

                        String teks =
                                nilai == null
                                        ? ""
                                        : nilai.toString();

                        gambarTeksBungkus(
                                g2,
                                teks,
                                x + 3,
                                y + 11,
                                Math.max(4, w - 6),
                                8,
                                3);

                        x += w;
                    }

                    y += TINGGI_BARIS;
                }

                if (pageIndex == jumlahHalaman - 1) {

                    y += 20;

                    g2.setFont(
                            new Font("Arial", Font.BOLD, 9));

                    g2.drawString(
                            "Total Pendapatan: "
                            + lblPendapatan.getText(),
                            0,
                            y);

                    y += 16;

                    g2.drawString(
                            "Total Denda: "
                            + lblDenda.getText(),
                            0,
                            y);
                }

                return PAGE_EXISTS;

            } finally {

                g2.dispose();
            }
        }

        private int[] hitungLebarKolom(
                double lebar,
                int jumlahKolom) {

            int[] hasil = new int[jumlahKolom];

            int totalBobot = 0;

            for (int i = 0; i < jumlahKolom; i++) {
                totalBobot += BOBOT_KOLOM[i];
            }

            int terpakai = 0;

            for (int i = 0; i < jumlahKolom; i++) {

                if (i == jumlahKolom - 1) {
                    hasil[i] = (int) lebar - terpakai;
                } else {
                    hasil[i] = (int) Math.round(
                            lebar * BOBOT_KOLOM[i] / totalBobot);
                    terpakai += hasil[i];
                }
            }

            return hasil;
        }

        private void gambarTeksTengah(
                Graphics2D g2,
                String teks,
                double lebar,
                int y) {

            FontMetrics fm = g2.getFontMetrics();
            int x = (int) Math.max(0, (lebar - fm.stringWidth(teks)) / 2);
            g2.drawString(teks, x, y);
        }

        private void gambarTeksBungkus(
                Graphics2D g2,
                String teks,
                int x,
                int y,
                int lebarMaks,
                int tinggiBaris,
                int maksBaris) {

            if (teks == null || teks.isEmpty()) {
                return;
            }

            FontMetrics fm = g2.getFontMetrics();
            String[] kata = teks.split("\\s+");
            StringBuilder barisSekarang = new StringBuilder();
            int barisTerpakai = 0;

            for (String k : kata) {
                String calon = barisSekarang.length() == 0
                        ? k
                        : barisSekarang + " " + k;

                if (fm.stringWidth(calon) <= lebarMaks) {
                    barisSekarang.setLength(0);
                    barisSekarang.append(calon);
                } else {
                    if (barisSekarang.length() > 0) {
                        g2.drawString(
                                barisSekarang.toString(),
                                x,
                                y + (barisTerpakai * tinggiBaris));
                        barisTerpakai++;
                        if (barisTerpakai >= maksBaris) {
                            return;
                        }
                    }
                    barisSekarang.setLength(0);
                    barisSekarang.append(k);
                }
            }

            if (barisSekarang.length() > 0 && barisTerpakai < maksBaris) {
                g2.drawString(
                        barisSekarang.toString(),
                        x,
                        y + (barisTerpakai * tinggiBaris));
            }
        }
    }
}
