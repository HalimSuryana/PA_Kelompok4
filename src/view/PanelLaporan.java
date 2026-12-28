
package view;

import dao.LaporanDAO;
import dao.LaporanDAOImpl;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.MediaSizeName;
import javax.print.attribute.standard.OrientationRequested;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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
import util.Theme;
import util.Validator;

/**
 * Panel laporan penyewaan.
 * Mendukung pratinjau dan pencetakan laporan.
 */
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

    private final NumberFormat formatRupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID")
            );

    public PanelLaporan() {

        LaporanDAO laporanDAO = new LaporanDAOImpl();

        laporanService = new LaporanService(laporanDAO);

        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.CREAM);

        setBorder(
                BorderFactory.createEmptyBorder(
                        24, 28, 24, 28
                )
        );

        formatRupiah.setMaximumFractionDigits(0);
        formatRupiah.setMinimumFractionDigits(0);

        // ==============================
        // JUDUL
        // ==============================

        JLabel judul = new JLabel("Laporan Penyewaan");

        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);

        JPanel panelAtas = new JPanel(
                new BorderLayout(10, 15)
        );

        panelAtas.setOpaque(false);
        panelAtas.add(judul, BorderLayout.NORTH);

        // ==============================
        // FILTER LAPORAN
        // ==============================

        JPanel filter = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 8)
        );

        filter.setBackground(Theme.WHITE);

        filter.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        "Parameter Laporan"
                )
        );

        tanggalMulai = buatSpinnerTanggal();
        tanggalSelesai = buatSpinnerTanggal();

        cmbJenis = new JComboBox<>(
                new String[]{"SEMUA", "MOBIL", "MOTOR"}
        );

        JButton btnTampilkan = new JButton(
                "Tampilkan Laporan"
        );

        JButton btnPratinjau = new JButton(
                "Pratinjau Laporan"
        );

        btnTampilkan.setBackground(Theme.NAVY);
        btnTampilkan.setForeground(Theme.WHITE);
        btnTampilkan.setFocusPainted(false);

        btnPratinjau.setBackground(Theme.AMBER);
        btnPratinjau.setForeground(Theme.NAVY);
        btnPratinjau.setFocusPainted(false);

        filter.add(new JLabel("Tanggal Mulai:"));
        filter.add(tanggalMulai);

        filter.add(new JLabel("Tanggal Selesai:"));
        filter.add(tanggalSelesai);

        filter.add(new JLabel("Jenis Kendaraan:"));
        filter.add(cmbJenis);

        filter.add(btnTampilkan);
        filter.add(btnPratinjau);

        panelAtas.add(filter, BorderLayout.CENTER);

        // ==============================
        // PARAMETER TERPILIH
        // ==============================

        lblParameter = new JLabel(
                "Parameter: Belum ada laporan"
        );

        lblParameter.setFont(Theme.FONT_BOLD);
        lblParameter.setForeground(Theme.TEXT);

        panelAtas.add(lblParameter, BorderLayout.SOUTH);

        add(panelAtas, BorderLayout.NORTH);

        // ==============================
        // TABEL LAPORAN
        // ==============================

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
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(modelTabel);

        tabel.setFont(Theme.FONT_SMALL);
        tabel.setRowHeight(28);
        tabel.getTableHeader().setFont(Theme.FONT_BOLD);
        tabel.getTableHeader().setBackground(Theme.NAVY);
        tabel.getTableHeader().setForeground(Theme.WHITE);

        JScrollPane scroll = new JScrollPane(tabel);

        scroll.setBorder(
                BorderFactory.createLineBorder(Theme.BORDER)
        );

        add(scroll, BorderLayout.CENTER);

        // ==============================
        // RINGKASAN TOTAL
        // ==============================

        lblPendapatan = new JLabel("Rp0");
        lblDenda = new JLabel("Rp0");

        JPanel ringkasan = new JPanel(
                new java.awt.GridLayout(1, 2, 15, 0)
        );

        ringkasan.setOpaque(false);

        ringkasan.add(
                buatKartuTotal(
                        "Total Pendapatan",
                        lblPendapatan
                )
        );

        ringkasan.add(
                buatKartuTotal(
                        "Total Denda",
                        lblDenda
                )
        );

        add(ringkasan, BorderLayout.SOUTH);

        // ==============================
        // EVENT BUTTON
        // ==============================

        btnTampilkan.addActionListener(
                e -> tampilkanLaporan()
        );

        btnPratinjau.addActionListener(
                e -> tampilkanPratinjau()
        );
    }

    /**
     * Membuat spinner tanggal.
     */
    private JSpinner buatSpinnerTanggal() {

        JSpinner spinner = new JSpinner(
                new SpinnerDateModel(
                        new Date(),
                        null,
                        null,
                        java.util.Calendar.DAY_OF_MONTH
                )
        );

        JSpinner.DateEditor editor =
                new JSpinner.DateEditor(
                        spinner,
                        "yyyy-MM-dd"
                );

        spinner.setEditor(editor);

        return spinner;
    }

    /**
     * Membuat kartu ringkasan.
     */
    private JPanel buatKartuTotal(
            String judul,
            JLabel nilai) {

        JPanel kartu = new JPanel(
                new BorderLayout(8, 8)
        );

        kartu.setBackground(Theme.WHITE);

        kartu.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(
                                12, 16, 12, 16
                        )
                )
        );

        JLabel label = new JLabel(judul);

        label.setFont(Theme.FONT_SMALL);
        label.setForeground(Theme.TEXT_MUTED);

        nilai.setFont(
                Theme.FONT_TITLE.deriveFont(Font.BOLD, 19f)
        );

        nilai.setForeground(Theme.TEXT);
        nilai.setHorizontalAlignment(SwingConstants.LEFT);

        kartu.add(label, BorderLayout.NORTH);
        kartu.add(nilai, BorderLayout.CENTER);

        return kartu;
    }

    /**
     * Mengambil parameter dan menampilkan laporan.
     */
    private void tampilkanLaporan() {

        try {

            tanggalMulai.commitEdit();
            tanggalSelesai.commitEdit();

            java.time.LocalDate mulai =
                    ((Date) tanggalMulai.getValue())
                            .toInstant()
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate();

            java.time.LocalDate selesai =
                    ((Date) tanggalSelesai.getValue())
                            .toInstant()
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate();

            String jenis =
                    (String) cmbJenis.getSelectedItem();

            if (!Validator.rentangTanggalValid(mulai, selesai)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Tanggal selesai tidak boleh sebelum tanggal mulai.",
                        "Validasi Parameter",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            List<LaporanPenyewaan> daftar =
                    laporanService.ambilLaporan(
                            mulai,
                            selesai,
                            jenis
                    );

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
                    laporanService.hitungTotalPendapatan(daftar);

            BigDecimal totalDenda =
                    laporanService.hitungTotalDenda(daftar);

            lblPendapatan.setText(
                    formatRupiah.format(totalPendapatan)
            );

            lblDenda.setText(
                    formatRupiah.format(totalDenda)
            );

            lblParameter.setText(
                    "Parameter: "
                            + mulai + " s.d. " + selesai
                            + " | Jenis Kendaraan: " + jenis
            );

            if (daftar.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Tidak ditemukan data penyewaan sesuai parameter.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (java.text.ParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal tidak valid.",
                    "Validasi Parameter",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validasi Parameter",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil laporan:\n" + ex.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Membuat HTML untuk tampilan pratinjau.
     */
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
                }
                h1 {
                    text-align: center;
                    font-size: 22px;
                    margin-bottom: 5px;
                }
                .subjudul {
                    text-align: center;
                    font-size: 12px;
                    margin-bottom: 25px;
                }
                .parameter {
                    font-size: 12px;
                    margin-bottom: 15px;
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
                }
                </style>
                </head>
                <body>
                <h1>LAPORAN PENYEWAAN KENDARAAN</h1>
                <div class="subjudul">RODA PRIMA</div>
                <div class="parameter">
                """);

        html.append(escapeHTML(lblParameter.getText()));
        html.append("</div><table><tr>");

        for (int kolom = 0; kolom < modelTabel.getColumnCount(); kolom++) {
            html.append("<th>")
                    .append(escapeHTML(
                            modelTabel.getColumnName(kolom)
                    ))
                    .append("</th>");
        }

        html.append("</tr>");

        for (int baris = 0; baris < modelTabel.getRowCount(); baris++) {

            html.append("<tr>");

            for (int kolom = 0; kolom < modelTabel.getColumnCount(); kolom++) {

                Object nilai = modelTabel.getValueAt(baris, kolom);

                html.append("<td>")
                        .append(escapeHTML(
                                nilai == null ? "" : nilai.toString()
                        ))
                        .append("</td>");
            }

            html.append("</tr>");
        }

        html.append("""
                </table>
                <div class="ringkasan">
                Total Pendapatan: 
                """);

        html.append(escapeHTML(lblPendapatan.getText()));

        html.append("""
                <br><br>
                Total Denda:
                """);

        html.append(escapeHTML(lblDenda.getText()));

        html.append("""
                </div>
                </body>
                </html>
                """);

        return html.toString();
    }

    /**
     * Mengamankan teks sebelum dimasukkan ke HTML.
     */
    private String escapeHTML(String teks) {

        return teks
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    /**
     * Menampilkan dialog pratinjau laporan.
     */
    private void tampilkanPratinjau() {

        if (modelTabel.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada data laporan untuk ditampilkan.",
                    "Pratinjau Laporan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Pratinjau Laporan - Roda Prima",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setLayout(new BorderLayout(10, 10));

        JEditorPane halaman = new JEditorPane();

        halaman.setContentType("text/html");
        halaman.setEditable(false);
        halaman.setText(buatHTMLLaporan());
        halaman.setCaretPosition(0);

        halaman.setBackground(java.awt.Color.WHITE);

        JScrollPane scroll = new JScrollPane(halaman);

        scroll.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        dialog.add(scroll, BorderLayout.CENTER);

        JPanel tombol = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 10)
        );

        JButton btnCetak = new JButton("Cetak");
        JButton btnTutup = new JButton("Tutup");

        btnCetak.setBackground(Theme.NAVY);
        btnCetak.setForeground(Theme.WHITE);
        btnCetak.setFocusPainted(false);

        btnCetak.addActionListener(e -> cetakLaporan());

        btnTutup.addActionListener(e -> dialog.dispose());

        tombol.add(btnCetak);
        tombol.add(btnTutup);

        dialog.add(tombol, BorderLayout.SOUTH);

        dialog.setSize(1100, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * Membuka dialog printer dan mencetak laporan.
     */
    private void cetakLaporan() {

        if (modelTabel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada data laporan untuk dicetak.",
                    "Cetak Laporan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Laporan Penyewaan Roda Prima");

        // Minta driver printer menggunakan kertas A4 landscape.
        PrintRequestAttributeSet atributCetak =
                new HashPrintRequestAttributeSet();

        atributCetak.add(MediaSizeName.ISO_A4);
        atributCetak.add(OrientationRequested.LANDSCAPE);

        // Daftarkan Printable sebelum dialog printer dibuka.
        job.setPrintable(new LaporanPrintable());

        if (job.printDialog(atributCetak)) {
            try {
                // Ambil PageFormat dari atribut/driver printer yang dipilih.
                // Ini menghindari orientasi manual yang dapat bertentangan
                // dengan pengaturan Microsoft Print to PDF.
                PageFormat format = job.getPageFormat(atributCetak);

                job.setPrintable(new LaporanPrintable(), format);
                job.print(atributCetak);

                JOptionPane.showMessageDialog(
                        this,
                        "Laporan berhasil dikirim ke printer.",
                        "Cetak Laporan",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal mencetak laporan:\\n" + ex.getMessage(),
                        "Kesalahan Printer",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    /**
     * Printable laporan A4 landscape dengan lebar kolom proporsional,
     * teks yang dibungkus, dan pembagian halaman otomatis.
     */
    private class LaporanPrintable implements Printable {

        private static final int[] BOBOT_KOLOM = {
                6, 12, 11, 11, 12, 9, 16, 10, 9, 11, 9
        };

        private static final int TINGGI_HEADER = 34;
        private static final int TINGGI_BARIS = 34;
        private static final int BATAS_KARAKTER = 22;

        @Override
        public int print(
                Graphics graphics,
                PageFormat pageFormat,
                int pageIndex) throws PrinterException {

            int jumlahData = modelTabel.getRowCount();
            double lebar = pageFormat.getImageableWidth();
            double tinggi = pageFormat.getImageableHeight();

            int ruangData = (int) tinggi - 150;
            int barisPerHalaman = Math.max(
                    1,
                    ruangData / TINGGI_BARIS
            );

            int jumlahHalaman = Math.max(
                    1,
                    (int) Math.ceil(jumlahData / (double) barisPerHalaman)
            );

            if (pageIndex >= jumlahHalaman) {
                return NO_SUCH_PAGE;
            }

            Graphics2D g2 = (Graphics2D) graphics.create();

            try {
                g2.translate(
                        pageFormat.getImageableX(),
                        pageFormat.getImageableY()
                );

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );
                g2.setRenderingHint(
                        RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                );

                // Judul laporan.
                g2.setColor(java.awt.Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 16));
                gambarTeksTengah(
                        g2,
                        "LAPORAN PENYEWAAN KENDARAAN",
                        lebar,
                        20
                );

                g2.setFont(new Font("Arial", Font.BOLD, 11));
                gambarTeksTengah(g2, "RODA PRIMA", lebar, 38);

                g2.setFont(new Font("Arial", Font.PLAIN, 8));
                g2.drawString(lblParameter.getText(), 0, 57);
                g2.drawString(
                        "Halaman " + (pageIndex + 1) + " dari " + jumlahHalaman,
                        (float) Math.max(0, lebar - 90),
                        57
                );

                int jumlahKolom = modelTabel.getColumnCount();
                int[] lebarKolom = hitungLebarKolom(lebar, jumlahKolom);
                int y = 70;

                // Header tabel dengan judul kolom dibungkus.
                int x = 0;
                g2.setFont(new Font("Arial", Font.BOLD, 7));
                g2.setColor(new java.awt.Color(225, 230, 239));
                g2.fillRect(0, y, (int) lebar, TINGGI_HEADER);
                g2.setColor(java.awt.Color.BLACK);

                for (int kolom = 0; kolom < jumlahKolom; kolom++) {
                    int w = lebarKolom[kolom];
                    g2.drawRect(x, y, w, TINGGI_HEADER);
                    gambarTeksBungkus(
                            g2,
                            modelTabel.getColumnName(kolom),
                            x + 3,
                            y + 12,
                            Math.max(4, w - 6),
                            8,
                            3
                    );
                    x += w;
                }

                // Isi tabel.
                int awal = pageIndex * barisPerHalaman;
                int akhir = Math.min(awal + barisPerHalaman, jumlahData);
                y += TINGGI_HEADER;

                g2.setFont(new Font("Arial", Font.PLAIN, 7));

                for (int baris = awal; baris < akhir; baris++) {
                    x = 0;
                    for (int kolom = 0; kolom < jumlahKolom; kolom++) {
                        int w = lebarKolom[kolom];
                        g2.setColor(java.awt.Color.BLACK);
                        g2.drawRect(x, y, w, TINGGI_BARIS);

                        Object nilai = modelTabel.getValueAt(baris, kolom);
                        String teks = nilai == null ? "" : nilai.toString();

                        gambarTeksBungkus(
                                g2,
                                teks,
                                x + 3,
                                y + 11,
                                Math.max(4, w - 6),
                                8,
                                3
                        );
                        x += w;
                    }
                    y += TINGGI_BARIS;
                }

                // Ringkasan ditampilkan di halaman terakhir.
                if (pageIndex == jumlahHalaman - 1) {
                    y += 20;
                    g2.setFont(new Font("Arial", Font.BOLD, 9));
                    g2.drawString(
                            "Total Pendapatan: " + lblPendapatan.getText(),
                            0,
                            y
                    );
                    y += 16;
                    g2.drawString(
                            "Total Denda: " + lblDenda.getText(),
                            0,
                            y
                    );
                }

                return PAGE_EXISTS;

            } finally {
                g2.dispose();
            }
        }

        private int[] hitungLebarKolom(double lebar, int jumlahKolom) {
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
                    hasil[i] = (int) Math.floor(
                            lebar * BOBOT_KOLOM[i] / totalBobot
                    );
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

            int x = (int) (
                    (lebar - g2.getFontMetrics().stringWidth(teks)) / 2
            );
            g2.drawString(teks, Math.max(0, x), y);
        }

        /** Membungkus teks menjadi maksimal beberapa baris dalam sel. */
        private void gambarTeksBungkus(
                Graphics2D g2,
                String teks,
                int x,
                int y,
                int lebarMaks,
                int jarakBaris,
                int maksimalBaris) {

            if (teks == null || teks.isBlank()) {
                return;
            }

            FontMetricsWrapper metrics = new FontMetricsWrapper(g2);
            String[] kata = teks.split("\\s+");
            StringBuilder baris = new StringBuilder();
            int jumlahBaris = 0;

            for (String kataSaatIni : kata) {
                String calon = baris.length() == 0
                        ? kataSaatIni
                        : baris + " " + kataSaatIni;

                if (metrics.lebar(calon) <= lebarMaks) {
                    baris.setLength(0);
                    baris.append(calon);
                } else {
                    if (baris.length() > 0) {
                        g2.drawString(baris.toString(), x, y + jumlahBaris * jarakBaris);
                        jumlahBaris++;
                    }
                    baris.setLength(0);
                    baris.append(potongKata(kataSaatIni, lebarMaks, g2));
                }

                if (jumlahBaris >= maksimalBaris) {
                    break;
                }
            }

            if (jumlahBaris < maksimalBaris && baris.length() > 0) {
                g2.drawString(baris.toString(), x, y + jumlahBaris * jarakBaris);
            }
        }

        private String potongKata(String teks, int lebarMaks, Graphics2D g2) {
            String hasil = teks;
            while (!hasil.isEmpty()
                    && g2.getFontMetrics().stringWidth(hasil) > lebarMaks) {
                hasil = hasil.substring(0, hasil.length() - 1);
            }
            return hasil;
        }
    }

    /** Pembungkus sederhana untuk pengukuran lebar teks. */
    private static class FontMetricsWrapper {
        private final Graphics2D graphics;

        FontMetricsWrapper(Graphics2D graphics) {
            this.graphics = graphics;
        }

        int lebar(String teks) {
            return graphics.getFontMetrics().stringWidth(teks);
        }
    }

}
