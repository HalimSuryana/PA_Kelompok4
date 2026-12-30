
package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import dao.PelangganDAO;
import dao.PelangganDAOImpl;
import dao.PenyewaanDAO;
import dao.PenyewaanDAOImpl;
import model.Kendaraan;
import model.Pelanggan;
import model.Penyewaan;
import util.Theme;
import util.Validator;

public class PanelPenyewaan extends JPanel {

    private final PenyewaanDAO penyewaanDAO =
            new PenyewaanDAOImpl();

    private final PelangganDAO pelangganDAO =
            new PelangganDAOImpl();

    private final int idUser;
    private final RoundedButton btnBuat;

    private final Color NAVY = new Color(20, 33, 61);
    private final Color AMBER = new Color(242, 163, 58);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(40, 48, 62);
    private final Color MUTED = new Color(125, 135, 150);
    private final Color BORDER = new Color(230, 233, 238);
    private final Color CREAM = new Color(247, 248, 250);

    private final DefaultTableModel modelSewa =
            new DefaultTableModel(
                    new String[]{
                        "ID Sewa",
                        "Pelanggan",
                        "Tanggal Sewa",
                        "Rencana Kembali",
                        "Total (Rp)",
                        "Status"
                    }, 0) {

        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };

    private final JTable tabel = new JTable(modelSewa);

    public PanelPenyewaan(int idUser) {

        this.idUser = idUser;

        setLayout(new BorderLayout(0, 20));
        setBackground(CREAM);

        setBorder(BorderFactory.createEmptyBorder(
                25, 28, 25, 28));

        btnBuat = new RoundedButton(
                "+ Buat Penyewaan",
                AMBER,
                AMBER,
                NAVY);

        btnBuat.addActionListener(e -> bukaForm());

        add(buatHeader(), BorderLayout.NORTH);

        add(buatPanelTabel(), BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatData();
            }
        });

        muatData();
    }

    private JPanel buatHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel judulArea = new JPanel();

        judulArea.setOpaque(false);

        judulArea.setLayout(new javax.swing.BoxLayout(
                judulArea,
                javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Manajemen Penyewaan");

        judul.setFont(new Font("SansSerif", Font.BOLD, 25));
        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Kelola transaksi penyewaan kendaraan Roda Prima.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        deskripsi.setForeground(MUTED);

        judulArea.add(judul);
        judulArea.add(javax.swing.Box.createVerticalStrut(6));
        judulArea.add(deskripsi);

        btnBuat.setFont(
                new Font("SansSerif", Font.BOLD, 12));

        btnBuat.setPreferredSize(new Dimension(190, 42));

        panel.add(judulArea, BorderLayout.WEST);
        panel.add(btnBuat, BorderLayout.EAST);

        return panel;
    }

    private JPanel buatPanelTabel() {

        JPanel panel = new JPanel(new BorderLayout(0, 15));

        panel.setBackground(WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(
                        18, 20, 18, 20)));

        JPanel header = new JPanel(new BorderLayout());

        header.setOpaque(false);

        JPanel informasi = new JPanel();

        informasi.setOpaque(false);

        informasi.setLayout(new javax.swing.BoxLayout(
                informasi,
                javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Daftar Transaksi Penyewaan");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Informasi seluruh transaksi penyewaan kendaraan.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        deskripsi.setForeground(MUTED);

        informasi.add(judul);
        informasi.add(javax.swing.Box.createVerticalStrut(5));
        informasi.add(deskripsi);

        header.add(informasi, BorderLayout.WEST);

        aturTabel();

        JScrollPane scroll = new JScrollPane(tabel);

        scroll.setBorder(
                BorderFactory.createLineBorder(BORDER));

        scroll.getViewport().setBackground(WHITE);

        panel.add(header, BorderLayout.NORTH);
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

        btnBuat.setEnabled(false);

        new SwingWorker<List<Object[]>, Void>() {

            @Override
            protected List<Object[]> doInBackground()
                    throws Exception {

                return penyewaanDAO.ambilSemua();
            }

            @Override
            protected void done() {

                btnBuat.setEnabled(true);

                try {

                    modelSewa.setRowCount(0);

                    for (Object[] baris : get()) {
                        modelSewa.addRow(baris);
                    }

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                } catch (ExecutionException ex) {

                    pesanError(
                            ex.getCause().getMessage());
                }
            }
        }.execute();
    }

    private void bukaForm() {

        btnBuat.setEnabled(false);

        new SwingWorker<Object[], Void>() {

            @Override
            protected Object[] doInBackground()
                    throws Exception {

                List<Pelanggan> pelanggan =
                        pelangganDAO.semua();

                List<Kendaraan> kendaraan =
                        penyewaanDAO.ambilKendaraanTersedia();

                return new Object[]{
                    pelanggan,
                    kendaraan
                };
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {

                btnBuat.setEnabled(true);

                try {

                    Object[] hasil = get();

                    List<Pelanggan> pelanggan =
                            (List<Pelanggan>) hasil[0];

                    List<Kendaraan> kendaraan =
                            (List<Kendaraan>) hasil[1];

                    if (pelanggan.isEmpty()
                            || kendaraan.isEmpty()) {

                        pesanError(
                                "Belum ada pelanggan atau kendaraan tersedia.");

                        return;
                    }

                    tampilkanDialogForm(
                            pelanggan,
                            kendaraan);

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                } catch (ExecutionException ex) {

                    pesanError(
                            ex.getCause().getMessage());
                }
            }
        }.execute();
    }

    private void tampilkanDialogForm(
            List<Pelanggan> pelanggan,
            List<Kendaraan> kendaraan) {

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Buat Penyewaan",
                Dialog.ModalityType.APPLICATION_MODAL);

        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE);

        JComboBox<String> cbPelanggan =
                new JComboBox<>();

        for (Pelanggan p : pelanggan) {

            cbPelanggan.addItem(
                    p.getNama() + " - " + p.getNoHp());
        }

        JTextField txtSewa =
                new JTextField(LocalDate.now().toString());

        JTextField txtKembali =
                new JTextField(
                        LocalDate.now().plusDays(1).toString());

        aturInput(txtSewa);
        aturInput(txtKembali);

        cbPelanggan.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        cbPelanggan.setBackground(WHITE);

        DefaultTableModel modelKendaraan =
                new DefaultTableModel(
                        new String[]{
                            "Pilih",
                            "Plat",
                            "Merek",
                            "Jenis",
                            "Harga/Hari"
                        }, 0) {

            @Override
            public Class<?> getColumnClass(int kolom) {
                return kolom == 0
                        ? Boolean.class
                        : Object.class;
            }

            @Override
            public boolean isCellEditable(
                    int baris, int kolom) {

                return kolom == 0;
            }
        };

        for (Kendaraan k : kendaraan) {

            modelKendaraan.addRow(new Object[]{
                false,
                k.getPlat(),
                k.getMerek(),
                k.getJenis(),
                k.getHargaPerHari()
            });
        }

        JTable tabelKendaraan =
                new JTable(modelKendaraan);

        tabelKendaraan.setRowHeight(34);
        tabelKendaraan.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        tabelKendaraan.setSelectionBackground(
                new Color(255, 239, 210));

        tabelKendaraan.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 11));

        tabelKendaraan.getTableHeader().setBackground(NAVY);
        tabelKendaraan.getTableHeader().setForeground(WHITE);

        tabelKendaraan.getTableHeader()
                .setReorderingAllowed(false);

        JLabel lblTotal = new JLabel();

        lblTotal.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        lblTotal.setForeground(NAVY);

        Runnable hitung = () -> {

            try {

                Penyewaan s = susun(
                        1,
                        txtSewa,
                        txtKembali,
                        modelKendaraan,
                        kendaraan,
                        false);

                lblTotal.setText(
                        "Durasi: " + s.getDurasiHari()
                        + " hari     Total: Rp "
                        + s.getTotal().toPlainString());

            } catch (IllegalArgumentException ex) {

                lblTotal.setText(ex.getMessage());
            }
        };

        DocumentListener pantau =
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                hitung.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitung.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitung.run();
            }
        };

        txtSewa.getDocument().addDocumentListener(pantau);
        txtKembali.getDocument().addDocumentListener(pantau);

        modelKendaraan.addTableModelListener(
                e -> hitung.run());

        hitung.run();

        RoundedButton btnSimpan = new RoundedButton(
                "Simpan Penyewaan",
                AMBER,
                AMBER,
                NAVY);

        btnSimpan.setFont(
                new Font("SansSerif", Font.BOLD, 12));

        btnSimpan.addActionListener(e -> {

            Penyewaan penyewaan;

            try {

                int idx = cbPelanggan.getSelectedIndex();

                if (idx < 0) {
                    throw new IllegalArgumentException(
                            "Pelanggan wajib dipilih.");
                }

                int idPelanggan =
                        pelanggan.get(idx).getIdPelanggan();

                penyewaan = susun(
                        idPelanggan,
                        txtSewa,
                        txtKembali,
                        modelKendaraan,
                        kendaraan,
                        true);

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                        dialog,
                        ex.getMessage(),
                        "Validasi Gagal",
                        JOptionPane.ERROR_MESSAGE);

                return;
            }

            btnSimpan.setEnabled(false);

            new SwingWorker<Void, Void>() {

                @Override
                protected Void doInBackground()
                        throws Exception {

                    penyewaanDAO.simpan(penyewaan);

                    return null;
                }

                @Override
                protected void done() {

                    btnSimpan.setEnabled(true);

                    try {

                        get();

                        JOptionPane.showMessageDialog(
                                dialog,
                                "Penyewaan berhasil disimpan.",
                                "Berhasil",
                                JOptionPane.INFORMATION_MESSAGE);

                        dialog.dispose();

                        muatData();

                    } catch (InterruptedException ex) {

                        Thread.currentThread().interrupt();

                    } catch (ExecutionException ex) {

                        JOptionPane.showMessageDialog(
                                dialog,
                                ex.getCause().getMessage(),
                                "Gagal",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });

        JPanel form = new JPanel(
                new GridLayout(3, 2, 12, 12));

        form.setBackground(WHITE);

        form.add(labelForm("Pelanggan"));
        form.add(cbPelanggan);

        form.add(labelForm("Tanggal Sewa (yyyy-MM-dd)"));
        form.add(txtSewa);

        form.add(labelForm("Rencana Kembali (yyyy-MM-dd)"));
        form.add(txtKembali);

        JPanel panelKendaraan = new JPanel(
                new BorderLayout(0, 8));

        panelKendaraan.setBackground(WHITE);

        JLabel judulKendaraan = labelForm(
                "Pilih Kendaraan yang Akan Disewa");

        panelKendaraan.add(
                judulKendaraan,
                BorderLayout.NORTH);

        JScrollPane scrollKendaraan =
                new JScrollPane(tabelKendaraan);

        scrollKendaraan.setBorder(
                BorderFactory.createLineBorder(BORDER));

        panelKendaraan.add(
                scrollKendaraan,
                BorderLayout.CENTER);

        JPanel bawah = new JPanel(
                new BorderLayout(10, 10));

        bawah.setBackground(WHITE);

        bawah.add(lblTotal, BorderLayout.WEST);

        JPanel tombol = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        tombol.setBackground(WHITE);

        tombol.add(btnSimpan);

        bawah.add(tombol, BorderLayout.EAST);

        JPanel isi = new JPanel(
                new BorderLayout(0, 17));

        isi.setBackground(WHITE);

        isi.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 22, 20, 22));

        isi.add(form, BorderLayout.NORTH);

        isi.add(panelKendaraan, BorderLayout.CENTER);

        isi.add(bawah, BorderLayout.SOUTH);

        dialog.setContentPane(isi);
        dialog.setSize(760, 530);
        dialog.setMinimumSize(new Dimension(680, 470));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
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

    private Penyewaan susun(
            int idPelanggan,
            JTextField txtSewa,
            JTextField txtKembali,
            DefaultTableModel model,
            List<Kendaraan> kendaraan,
            boolean wajibPilihKendaraan) {

        String sewa = txtSewa.getText().trim();

        String kembali = txtKembali.getText().trim();

        if (!Validator.tanggalValid(sewa)
                || !Validator.tanggalValid(kembali)) {

            throw new IllegalArgumentException(
                    "Format tanggal harus yyyy-MM-dd.");
        }

        LocalDate tglSewa =
                Validator.parseTanggal(sewa);

        LocalDate tglKembali =
                Validator.parseTanggal(kembali);

        if (wajibPilihKendaraan
                && !Validator.tidakDiMasaLalu(tglSewa)) {

            throw new IllegalArgumentException(
                    "Tanggal sewa tidak boleh sebelum hari ini.");
        }

        if (tglKembali.isBefore(tglSewa)) {

            throw new IllegalArgumentException(
                    "Tanggal rencana kembali tidak boleh sebelum tanggal sewa.");
        }

        Penyewaan penyewaan = new Penyewaan(
                idPelanggan,
                idUser,
                tglSewa,
                tglKembali);

        for (int i = 0; i < model.getRowCount(); i++) {

            if (Boolean.TRUE.equals(
                    model.getValueAt(i, 0))) {

                penyewaan.tambahKendaraan(
                        kendaraan.get(i));
            }
        }

        if (wajibPilihKendaraan
                && penyewaan.getDaftarDetail().isEmpty()) {

            throw new IllegalArgumentException(
                    "Pilih minimal satu kendaraan.");
        }

        return penyewaan;
    }

    private void pesanError(String pesan) {

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }
}
