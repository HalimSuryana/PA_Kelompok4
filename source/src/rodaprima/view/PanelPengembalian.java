package view;

import dao.PenyewaanDAO;
import dao.PenyewaanDAOImpl;
import dao.PengembalianDAO;
import dao.PengembalianDAOImpl;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.Penyewaan;
import service.PengembalianService;

public class PanelPengembalian extends JPanel {

    private final PenyewaanDAO penyewaanDAO =
            new PenyewaanDAOImpl();

    private final PengembalianDAO pengembalianDAO =
            new PengembalianDAOImpl();

    private final PengembalianService service =
            new PengembalianService(pengembalianDAO);

    private final Color NAVY = new Color(20, 33, 61);
    private final Color AMBER = new Color(242, 163, 58);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(40, 48, 62);
    private final Color MUTED = new Color(125, 135, 150);
    private final Color BORDER = new Color(230, 233, 238);
    private final Color CREAM = new Color(247, 248, 250);

    private final DefaultTableModel modelTabel =
            new DefaultTableModel(
                    new String[]{
                        "ID Sewa",
                        "Pelanggan",
                        "Kendaraan",
                        "Tanggal Sewa",
                        "Rencana Kembali",
                        "Status"
                    }, 0) {

        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };

    private final JTable tabel = new JTable(modelTabel);
    private final JTextField txtCari = new JTextField();

    public PanelPengembalian() {

        setLayout(new BorderLayout(0, 20));
        setBackground(CREAM);

        setBorder(BorderFactory.createEmptyBorder(
                25, 28, 25, 28));

        RoundedButton btnProses = new RoundedButton(
                "Proses Pengembalian",
                AMBER,
                AMBER,
                NAVY);

        btnProses.setFont(
                new Font("SansSerif", Font.BOLD, 12));

        btnProses.setPreferredSize(
                new Dimension(190, 42));

        btnProses.addActionListener(
                e -> bukaFormPengembalian());

        JPanel judulArea = new JPanel();

        judulArea.setOpaque(false);

        judulArea.setLayout(
                new BoxLayout(
                        judulArea,
                        BoxLayout.Y_AXIS));

        JLabel judul = new JLabel(
                "Manajemen Pengembalian");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 25));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Kelola pengembalian kendaraan dan perhitungan denda.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        deskripsi.setForeground(MUTED);

        judulArea.add(judul);
        judulArea.add(Box.createVerticalStrut(6));
        judulArea.add(deskripsi);

        JPanel header = new JPanel(new BorderLayout());

        header.setOpaque(false);

        header.add(judulArea, BorderLayout.WEST);
        header.add(btnProses, BorderLayout.EAST);

        JPanel panelCari = buatPanelPencarian();

        JPanel bagianAtas = new JPanel(
                new BorderLayout(0, 18));

        bagianAtas.setOpaque(false);

        bagianAtas.add(header, BorderLayout.NORTH);
        bagianAtas.add(panelCari, BorderLayout.CENTER);

        add(bagianAtas, BorderLayout.NORTH);

        add(buatPanelTabel(), BorderLayout.CENTER);

        txtCari.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                cariData();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cariData();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cariData();
            }
        });

        addComponentListener(
                new java.awt.event.ComponentAdapter() {

            @Override
            public void componentShown(
                    java.awt.event.ComponentEvent e) {
                cariData();
            }
        });

        muatData();
    }

    private JPanel buatPanelPencarian() {

        JPanel panel = new JPanel(
                new BorderLayout(12, 8));

        panel.setBackground(WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                14, 18, 14, 18)));

        JLabel label = new JLabel(
                "Cari Pelanggan / Plat Kendaraan");

        label.setFont(
                new Font("SansSerif", Font.BOLD, 12));

        label.setForeground(TEXT);

        txtCari.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        txtCari.setForeground(TEXT);
        txtCari.setBackground(WHITE);

        txtCari.setPreferredSize(
                new Dimension(300, 38));

        txtCari.setToolTipText(
                "Masukkan nama pelanggan atau plat kendaraan");

        txtCari.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                8, 12, 8, 12)));

        panel.add(label, BorderLayout.WEST);
        panel.add(txtCari, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buatPanelTabel() {

        JPanel panel = new JPanel(
                new BorderLayout(0, 15));

        panel.setBackground(WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(
                                18, 20, 18, 20)));

        JLabel judul = new JLabel(
                "Daftar Penyewaan Berjalan");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Pilih transaksi untuk memproses pengembalian kendaraan.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        deskripsi.setForeground(MUTED);

        JPanel informasi = new JPanel();

        informasi.setOpaque(false);

        informasi.setLayout(
                new BoxLayout(
                        informasi,
                        BoxLayout.Y_AXIS));

        informasi.add(judul);

        informasi.add(Box.createVerticalStrut(5));

        informasi.add(deskripsi);

        aturTabel();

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
    }

    private void muatData() {
        cariData();
    }

    private void tambahBaris(Object[] baris) {

        Object status = baris.length > 5
                ? baris[5]
                : "BERJALAN";

        modelTabel.addRow(new Object[]{
            baris[0],
            baris[1],
            baris[2],
            baris[3],
            baris[4],
            status
        });
    }

    private void cariData() {

        String kataKunci = txtCari.getText().trim();

        try {

            modelTabel.setRowCount(0);

            List<Object[]> daftar;

            if (kataKunci.isEmpty()) {

                daftar =
                        penyewaanDAO.ambilPenyewaanBerjalan();

            } else {

                daftar =
                        penyewaanDAO.cariPenyewaanBerjalan(
                                kataKunci);
            }

            for (Object[] baris : daftar) {
                tambahBaris(baris);
            }

        } catch (SQLException ex) {

            pesanError(
                    "Gagal mencari penyewaan: "
                    + ex.getMessage());
        }
    }

    private void bukaFormPengembalian() {

        int baris = tabel.getSelectedRow();

        if (baris < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih penyewaan yang akan dikembalikan.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        int barisModel =
                tabel.convertRowIndexToModel(baris);

        int idSewa = Integer.parseInt(
                modelTabel.getValueAt(
                        barisModel, 0).toString());

        try {

            Penyewaan penyewaan =
                    penyewaanDAO.cariPenyewaanBerjalan(
                            idSewa);

            if (penyewaan == null) {

                pesanError(
                        "Penyewaan sudah tidak berstatus BERJALAN.");

                cariData();

                return;
            }

            tampilkanForm(penyewaan);

        } catch (SQLException ex) {

            pesanError(
                    "Gagal mengambil data penyewaan: "
                    + ex.getMessage());
        }
    }

    private void tampilkanForm(Penyewaan penyewaan) {

        JTextField txtTanggal = new JTextField(
                LocalDate.now().toString());

        aturInput(txtTanggal);

        JTextArea txtCatatan = new JTextArea(3, 25);

        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);

        txtCatatan.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        txtCatatan.setForeground(TEXT);

        txtCatatan.setBorder(
                BorderFactory.createEmptyBorder(
                        8, 10, 8, 10));

        JLabel lblDenda = new JLabel();

        lblDenda.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        lblDenda.setForeground(NAVY);

        Runnable hitungDenda = () -> {

            try {

                LocalDate tanggalAktual =
                        LocalDate.parse(
                                txtTanggal.getText().trim());

                if (tanggalAktual.isBefore(
                        penyewaan.getTanggalSewa())) {

                    lblDenda.setText(
                            "Tanggal tidak boleh sebelum tanggal sewa.");

                    return;
                }

                BigDecimal denda = service.hitungDenda(
                        penyewaan.getTanggalRencanaKembali(),
                        tanggalAktual);

                lblDenda.setText(
                        "Total Denda: Rp "
                        + denda.toPlainString());

            } catch (DateTimeParseException ex) {

                lblDenda.setText(
                        "Format tanggal harus yyyy-MM-dd.");

            } catch (IllegalArgumentException ex) {

                lblDenda.setText(ex.getMessage());
            }
        };

        txtTanggal.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                hitungDenda.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitungDenda.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitungDenda.run();
            }
        });

        hitungDenda.run();

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        form.setPreferredSize(new Dimension(420, 390));

        JLabel judul = new JLabel("Informasi Pengembalian");
        judul.setFont(new Font("SansSerif", Font.BOLD, 17));
        judul.setForeground(NAVY);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblId = labelForm("ID Penyewaan: " + penyewaan.getIdSewa());
        lblId.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblTglSewa = labelForm("Tanggal Sewa: " + penyewaan.getTanggalSewa());
        lblTglSewa.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblRencana = labelForm("Rencana Kembali: " + penyewaan.getTanggalRencanaKembali());
        lblRencana.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblTglAktual = labelForm("Tanggal Aktual Kembali (yyyy-MM-dd):");
        lblTglAktual.setAlignmentX(LEFT_ALIGNMENT);

        txtTanggal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtTanggal.setAlignmentX(LEFT_ALIGNMENT);

        lblDenda.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblCatatan = labelForm("Catatan Pengembalian:");
        lblCatatan.setAlignmentX(LEFT_ALIGNMENT);

        JScrollPane scrollCatatan = new JScrollPane(txtCatatan);
        scrollCatatan.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollCatatan.setPreferredSize(new Dimension(380, 80));
        scrollCatatan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        scrollCatatan.setAlignmentX(LEFT_ALIGNMENT);

        form.add(judul);
        form.add(Box.createVerticalStrut(12));
        form.add(lblId);
        form.add(Box.createVerticalStrut(6));
        form.add(lblTglSewa);
        form.add(Box.createVerticalStrut(6));
        form.add(lblRencana);
        form.add(Box.createVerticalStrut(12));
        form.add(lblTglAktual);
        form.add(Box.createVerticalStrut(6));
        form.add(txtTanggal);
        form.add(Box.createVerticalStrut(10));
        form.add(lblDenda);
        form.add(Box.createVerticalStrut(12));
        form.add(lblCatatan);
        form.add(Box.createVerticalStrut(6));
        form.add(scrollCatatan);

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                form,
                "Konfirmasi Pengembalian",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        LocalDate tanggalAktual;

        try {

            tanggalAktual = LocalDate.parse(
                    txtTanggal.getText().trim());

            if (tanggalAktual.isBefore(
                    penyewaan.getTanggalSewa())) {

                pesanError(
                        "Tanggal kembali tidak boleh sebelum tanggal sewa.");

                return;
            }

        } catch (DateTimeParseException ex) {

            pesanError(
                    "Format tanggal harus yyyy-MM-dd.");

            return;
        }

        BigDecimal denda = service.hitungDenda(
                penyewaan.getTanggalRencanaKembali(),
                tanggalAktual);

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Simpan pengembalian kendaraan?\n\n"
                + "ID Penyewaan: " + penyewaan.getIdSewa()
                + "\nTanggal Kembali: " + tanggalAktual
                + "\nDenda: Rp " + denda.toPlainString(),
                "Konfirmasi Akhir",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean berhasil =
                    service.prosesPengembalian(
                            penyewaan,
                            tanggalAktual,
                            txtCatatan.getText());

            if (berhasil) {

                JOptionPane.showMessageDialog(
                        this,
                        "Pengembalian berhasil disimpan.\n"
                        + "Denda: Rp " + denda.toPlainString(),
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE);

                cariData();

            } else {

                pesanError(
                        "Pengembalian gagal. "
                        + "Penyewaan mungkin sudah selesai.");
            }

        } catch (SQLException ex) {

            pesanError(
                    "Gagal menyimpan pengembalian: "
                    + ex.getMessage());

        } catch (IllegalArgumentException ex) {

            pesanError(ex.getMessage());
        }
    }

    private JLabel labelForm(String teks) {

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

    private void pesanError(String pesan) {

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
