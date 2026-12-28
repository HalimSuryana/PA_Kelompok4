
package view;

import dao.LaporanDAO;
import dao.LaporanDAOImpl;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import model.LaporanPenyewaan;
import service.LaporanService;
import util.Theme;
import util.Validator;

/**
 * Panel laporan penyewaan.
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
            new String[] {"SEMUA", "MOBIL", "MOTOR"}
        );

        JButton btnTampilkan = new JButton(
            "Tampilkan Laporan"
        );

        btnTampilkan.setBackground(Theme.NAVY);
        btnTampilkan.setForeground(Theme.WHITE);
        btnTampilkan.setFocusPainted(false);

        filter.add(new JLabel("Tanggal Mulai:"));
        filter.add(tanggalMulai);

        filter.add(new JLabel("Tanggal Selesai:"));
        filter.add(tanggalSelesai);

        filter.add(new JLabel("Jenis Kendaraan:"));
        filter.add(cmbJenis);

        filter.add(btnTampilkan);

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
            public boolean isCellEditable(
                    int row, int column) {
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
            new GridLayout(1, 2, 15, 0)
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
                ((java.util.Date) tanggalMulai.getValue())
                    .toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            java.time.LocalDate selesai =
                ((java.util.Date) tanggalSelesai.getValue())
                    .toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            String jenis =
                (String) cmbJenis.getSelectedItem();

            if (!Validator.rentangTanggalValid(
                    mulai, selesai)) {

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

                modelTabel.addRow(new Object[] {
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
}
