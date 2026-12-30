
package view;

import java.awt.*;
import java.awt.geom.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import dao.DashboardDAO;
import dao.DashboardDAOImpl;
import model.DashboardStatistik;
import model.DashboardStatistik.DataBulanan;
import model.DashboardStatistik.TransaksiTerbaru;
import model.Pengguna;
import util.Theme;

public class MainFrame extends JFrame {

    private final Pengguna pengguna;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel konten = new JPanel(cardLayout);

    private final Map<String, RoundedButton> tombolMenu =
            new LinkedHashMap<>();

    private final Map<String, JPanel> panelTerdaftar =
            new LinkedHashMap<>();

    private final DashboardDAO dashboardDAO =
            new DashboardDAOImpl();

    private JLabel lblDisewa;
    private JLabel lblTersedia;
    private JLabel lblJatuhTempo;
    private JLabel lblPendapatan;

    private JLabel lblMobil;
    private JLabel lblMotor;
    private JLabel lblServis;

    private ChartPanel grafikPendapatan;
    private ChartPanel grafikPenyewaan;

    private DefaultTableModel modelTransaksi;

    private static final Color NAVY = new Color(20, 33, 61);
    private static final Color NAVY_LIGHT = new Color(36, 54, 86);
    private static final Color AMBER = new Color(242, 163, 58);
    private static final Color CREAM = new Color(247, 248, 250);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(40, 48, 62);
    private static final Color MUTED = new Color(125, 135, 150);
    private static final Color BORDER = new Color(230, 233, 238);
    private static final Color GREEN = new Color(42, 150, 105);
    private static final Color RED = new Color(205, 75, 75);

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID"));

    public MainFrame(Pengguna pengguna) {
        super("Roda Prima - Rental Management");

        this.pengguna = pengguna;

        rupiah.setMaximumFractionDigits(0);
        rupiah.setMinimumFractionDigits(0);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buatSidebar(), BorderLayout.WEST);

        konten.setBackground(CREAM);
        add(konten, BorderLayout.CENTER);

        for (String menu : pengguna.getMenuDiizinkan()) {

            if (menu.equalsIgnoreCase("Dashboard")) {
                daftarPanel(menu, buatDashboard());

            } else if (menu.equalsIgnoreCase("Kendaraan")
                    || menu.equalsIgnoreCase("Data Kendaraan")) {
                daftarPanel(menu, new PanelKendaraan());

            } else if (menu.equalsIgnoreCase("Pelanggan")
                    || menu.equalsIgnoreCase("Data Pelanggan")) {
                daftarPanel(menu, new PanelPelanggan());

            } else if (menu.equalsIgnoreCase("Servis")) {
                daftarPanel(menu, new PanelServis());

            } else if (menu.equalsIgnoreCase("Penyewaan")) {
                daftarPanel(menu,
                        new PanelPenyewaan(pengguna.getIdUser()));

            } else if (menu.equalsIgnoreCase("Pengembalian")) {
                daftarPanel(menu, new PanelPengembalian());

            } else if (menu.equalsIgnoreCase("Pengguna")) {
                daftarPanel(menu, new PanelPengguna());

            } else if (menu.equalsIgnoreCase("Laporan")) {
                daftarPanel(menu, new PanelLaporan());

            } else {
                daftarPanel(menu, new PanelSementara(menu));
            }
        }

        tampilkan("Dashboard");
    }

    public void daftarPanel(String nama, JPanel panel) {
        JPanel lama = panelTerdaftar.put(nama, panel);

        if (lama != null) {
            konten.remove(lama);
        }

        konten.add(panel, nama);
        konten.revalidate();
        konten.repaint();
    }

    public void tampilkanPanel(String nama) {
        tampilkan(nama);
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 16, 20, 16));

        JLabel logo = new JLabel("Roda Prima");
        logo.setFont(new Font("SansSerif", Font.BOLD, 25));
        logo.setForeground(AMBER);
        logo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel keterangan = new JLabel("RENTAL MANAGEMENT");
        keterangan.setFont(new Font("SansSerif", Font.BOLD, 9));
        keterangan.setForeground(new Color(170, 180, 195));
        keterangan.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(keterangan);
        sidebar.add(Box.createVerticalStrut(35));

        JLabel labelMenu = new JLabel("MENU UTAMA");
        labelMenu.setFont(new Font("SansSerif", Font.BOLD, 10));
        labelMenu.setForeground(new Color(150, 165, 185));
        labelMenu.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(labelMenu);
        sidebar.add(Box.createVerticalStrut(12));

        for (String menu : pengguna.getMenuDiizinkan()) {

            RoundedButton tombol = new RoundedButton(
                    "   " + menu,
                    NAVY,
                    NAVY_LIGHT,
                    new Color(225, 230, 238));

            tombol.setHorizontalAlignment(JButton.LEFT);
            tombol.setFont(new Font("SansSerif", Font.PLAIN, 13));
            tombol.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE, 43));
            tombol.setPreferredSize(new Dimension(195, 43));
            tombol.setAlignmentX(LEFT_ALIGNMENT);

            tombol.addActionListener(e -> tampilkan(menu));

            tombolMenu.put(menu, tombol);
            sidebar.add(tombol);
            sidebar.add(Box.createVerticalStrut(6));
        }

        sidebar.add(Box.createVerticalGlue());

        JPanel profil = new JPanel();
        profil.setOpaque(false);
        profil.setLayout(new BoxLayout(profil, BoxLayout.Y_AXIS));
        profil.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nama = new JLabel(pengguna.getNamaLengkap());
        nama.setForeground(WHITE);
        nama.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel peran = new JLabel(pengguna.getPeran());
        peran.setForeground(new Color(175, 185, 200));
        peran.setFont(new Font("SansSerif", Font.PLAIN, 11));

        RoundedButton keluar = new RoundedButton(
                "Keluar", NAVY_LIGHT, AMBER, WHITE);

        keluar.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 39));
        keluar.setAlignmentX(LEFT_ALIGNMENT);
        keluar.addActionListener(e -> keluar());

        profil.add(nama);
        profil.add(Box.createVerticalStrut(5));
        profil.add(peran);

        sidebar.add(profil);
        sidebar.add(Box.createVerticalStrut(16));
        sidebar.add(keluar);

        return sidebar;
    }

    private void tampilkan(String menu) {
        if (!panelTerdaftar.containsKey(menu)) {
            return;
        }

        cardLayout.show(konten, menu);

        JPanel aktif = panelTerdaftar.get(menu);

        if (aktif instanceof PanelServis) {
            ((PanelServis) aktif).muatData();

        } else if (aktif instanceof PanelKendaraan) {
            ((PanelKendaraan) aktif).muatData();
        }

        if (menu.equalsIgnoreCase("Dashboard")) {
            muatStatistikDashboard();
        }

        tombolMenu.forEach((nama, tombol) -> {
            boolean dipilih = nama.equals(menu);
            tombol.setAktif(dipilih);
            tombol.setForeground(
                    dipilih ? NAVY : new Color(225, 230, 238));
        });
    }

    private JPanel buatDashboard() {

        JPanel halaman = new JPanel(new BorderLayout(0, 20));
        halaman.setBackground(CREAM);
        halaman.setBorder(new EmptyBorder(28, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel judulArea = new JPanel();
        judulArea.setOpaque(false);
        judulArea.setLayout(
                new BoxLayout(judulArea, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Dashboard");
        judul.setFont(new Font("SansSerif", Font.BOLD, 27));
        judul.setForeground(TEXT);

        JLabel sambutan = new JLabel(
                "Selamat datang kembali, "
                + pengguna.getNamaLengkap()
                + ". Berikut ringkasan operasional rental Anda.");

        sambutan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sambutan.setForeground(MUTED);

        judulArea.add(judul);
        judulArea.add(Box.createVerticalStrut(7));
        judulArea.add(sambutan);

        JLabel tanggal = new JLabel(
                java.time.LocalDate.now().format(
                        java.time.format.DateTimeFormatter.ofPattern(
                                "EEEE, dd MMMM yyyy",
                                new Locale("id", "ID"))));

        tanggal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tanggal.setForeground(MUTED);

        header.add(judulArea, BorderLayout.WEST);
        header.add(tanggal, BorderLayout.EAST);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        JPanel kartu = new JPanel(new GridLayout(1, 4, 16, 0));
        kartu.setOpaque(false);
        kartu.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 132));
        kartu.setPreferredSize(new Dimension(800, 132));

        lblDisewa = buatLabelNilai();
        lblTersedia = buatLabelNilai();
        lblJatuhTempo = buatLabelNilai();
        lblPendapatan = buatLabelNilai();

        kartu.add(buatKartu(
                "KENDARAAN DISEWA",
                lblDisewa,
                "Unit sedang digunakan",
                new Color(55, 105, 180)));

        kartu.add(buatKartu(
                "KENDARAAN TERSEDIA",
                lblTersedia,
                "Siap untuk disewakan",
                GREEN));

        kartu.add(buatKartu(
                "JATUH TEMPO HARI INI",
                lblJatuhTempo,
                "Perlu ditindaklanjuti",
                AMBER));

        kartu.add(buatKartu(
                "PENDAPATAN BULAN INI",
                lblPendapatan,
                "Total transaksi penyewaan",
                NAVY));

        isi.add(kartu);
        isi.add(Box.createVerticalStrut(20));

        JPanel grafikArea = new JPanel(new GridLayout(1, 2, 16, 0));
        grafikArea.setOpaque(false);
        grafikArea.setPreferredSize(new Dimension(800, 270));
        grafikArea.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 270));

        grafikPendapatan = new ChartPanel(true);
        grafikPenyewaan = new ChartPanel(false);

        grafikArea.add(buatPanelGrafik(
                "Pendapatan Bulanan",
                "Ringkasan pendapatan enam bulan terakhir",
                grafikPendapatan));

        grafikArea.add(buatPanelGrafik(
                "Tren Penyewaan",
                "Jumlah transaksi setiap bulan",
                grafikPenyewaan));

        isi.add(grafikArea);
        isi.add(Box.createVerticalStrut(20));

        JPanel bawah = new JPanel(new GridLayout(1, 2, 16, 0));
        bawah.setOpaque(false);
        bawah.setPreferredSize(new Dimension(800, 270));
        bawah.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 270));

        bawah.add(buatPanelTransaksi());
        bawah.add(buatPanelArmada());

        isi.add(bawah);

        JScrollPane scroll = new JScrollPane(isi);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        halaman.add(header, BorderLayout.NORTH);
        halaman.add(scroll, BorderLayout.CENTER);

        return halaman;
    }

    private JLabel buatLabelNilai() {
        JLabel label = new JLabel("-");
        label.setFont(new Font("SansSerif", Font.BOLD, 25));
        label.setForeground(TEXT);
        return label;
    }

    private JPanel buatKartu(
            String judul,
            JLabel nilai,
            String deskripsi,
            Color aksen) {

        JPanel kartu = panelPutih();
        kartu.setLayout(new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(17, 17, 15, 17));

        JPanel garis = new JPanel();
        garis.setBackground(aksen);
        garis.setPreferredSize(new Dimension(5, 5));

        JLabel nama = new JLabel(judul);
        nama.setFont(new Font("SansSerif", Font.BOLD, 10));
        nama.setForeground(MUTED);

        JLabel ket = new JLabel(deskripsi);
        ket.setFont(new Font("SansSerif", Font.PLAIN, 10));
        ket.setForeground(MUTED);

        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(
                tengah, BoxLayout.Y_AXIS));

        tengah.add(nilai);
        tengah.add(Box.createVerticalStrut(8));
        tengah.add(ket);

        JPanel atas = new JPanel(new BorderLayout(8, 0));
        atas.setOpaque(false);
        atas.add(garis, BorderLayout.WEST);
        atas.add(nama, BorderLayout.CENTER);

        kartu.add(atas, BorderLayout.NORTH);
        kartu.add(tengah, BorderLayout.CENTER);

        return kartu;
    }

    private JPanel buatPanelGrafik(
            String judul,
            String deskripsi,
            ChartPanel grafik) {

        JPanel panel = panelPutih();
        panel.setLayout(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(16, 17, 12, 17));

        JLabel title = new JLabel(judul);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(TEXT);

        JLabel sub = new JLabel(deskripsi);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 10));
        sub.setForeground(MUTED);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(
                header, BoxLayout.Y_AXIS));
        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(sub);

        panel.add(header, BorderLayout.NORTH);
        panel.add(grafik, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buatPanelTransaksi() {

        JPanel panel = panelPutih();
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(16, 17, 15, 17));

        JLabel judul = new JLabel("Transaksi Terbaru");
        judul.setFont(new Font("SansSerif", Font.BOLD, 14));
        judul.setForeground(TEXT);

        modelTransaksi = new DefaultTableModel(
                new Object[]{
                    "ID", "Pelanggan", "Tanggal",
                    "Kendaraan", "Status", "Total"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabel = new JTable(modelTransaksi);
        styleTable(tabel);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(null);

        panel.add(judul, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buatPanelArmada() {

        JPanel panel = panelPutih();
        panel.setLayout(new BorderLayout(0, 15));
        panel.setBorder(new EmptyBorder(16, 18, 15, 18));

        JLabel judul = new JLabel("Ketersediaan Armada");
        judul.setFont(new Font("SansSerif", Font.BOLD, 14));
        judul.setForeground(TEXT);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        lblMobil = labelArmada();
        lblMotor = labelArmada();
        lblServis = labelArmada();

        isi.add(barisArmada("Mobil", lblMobil, new Color(55, 105, 180)));
        isi.add(Box.createVerticalStrut(18));
        isi.add(barisArmada("Motor", lblMotor, AMBER));
        isi.add(Box.createVerticalStrut(18));
        isi.add(barisArmada("Dalam servis", lblServis, RED));

        panel.add(judul, BorderLayout.NORTH);
        panel.add(isi, BorderLayout.CENTER);

        return panel;
    }

    private JLabel labelArmada() {
        JLabel label = new JLabel("0 unit");
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT);
        return label;
    }

    private JPanel barisArmada(
            String nama,
            JLabel jumlah,
            Color warna) {

        JPanel baris = new JPanel(new BorderLayout());
        baris.setOpaque(false);

        JLabel label = new JLabel(nama);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(MUTED);

        JPanel kiri = new JPanel(new BorderLayout(8, 0));
        kiri.setOpaque(false);

        JPanel titik = new JPanel();
        titik.setBackground(warna);
        titik.setPreferredSize(new Dimension(8, 8));

        kiri.add(titik, BorderLayout.WEST);
        kiri.add(label, BorderLayout.CENTER);

        baris.add(kiri, BorderLayout.WEST);
        baris.add(jumlah, BorderLayout.EAST);

        return baris;
    }

    private JPanel panelPutih() {
        JPanel panel = new JPanel();
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(1, 1, 1, 1)));
        return panel;
    }

    private void styleTable(JTable tabel) {
        tabel.setRowHeight(29);
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        tabel.setForeground(TEXT);
        tabel.setBackground(WHITE);
        tabel.setGridColor(BORDER);
        tabel.setSelectionBackground(new Color(240, 243, 248));
        tabel.setSelectionForeground(TEXT);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        tabel.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 10));
        tabel.getTableHeader().setBackground(
                new Color(242, 244, 248));
        tabel.getTableHeader().setForeground(TEXT);
        tabel.getTableHeader().setReorderingAllowed(false);
    }

    private void muatStatistikDashboard() {

        try {
            DashboardStatistik data =
                    dashboardDAO.ambilStatistik();

            lblDisewa.setText(
                    String.valueOf(data.getKendaraanDisewa()));

            lblTersedia.setText(
                    String.valueOf(data.getKendaraanTersedia()));

            lblJatuhTempo.setText(
                    String.valueOf(data.getJatuhTempoHariIni()));

            lblPendapatan.setText(
                    rupiah.format(data.getPendapatanBulanIni()));

            lblPendapatan.setFont(
                    new Font("SansSerif", Font.BOLD, 17));

            lblMobil.setText(data.getJumlahMobil() + " unit");
            lblMotor.setText(data.getJumlahMotor() + " unit");
            lblServis.setText(data.getJumlahServis() + " unit");

            grafikPendapatan.setData(data.getDataBulanan());
            grafikPenyewaan.setData(data.getDataBulanan());

            modelTransaksi.setRowCount(0);

            for (TransaksiTerbaru transaksi
                    : data.getTransaksiTerbaru()) {

                modelTransaksi.addRow(new Object[]{
                    transaksi.getIdSewa(),
                    transaksi.getPelanggan(),
                    transaksi.getTanggal(),
                    transaksi.getKendaraan(),
                    transaksi.getStatus(),
                    rupiah.format(transaksi.getTotal())
                });
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil data dashboard:\n"
                            + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void keluar() {

        int pilih = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin keluar?",
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION);

        if (pilih == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private static class ChartPanel extends JPanel {

        private final boolean grafikUang;
        private java.util.List<DataBulanan> data =
                new java.util.ArrayList<>();

        ChartPanel(boolean grafikUang) {
            this.grafikUang = grafikUang;
            setOpaque(false);
            setPreferredSize(new Dimension(300, 190));
        }

        void setData(java.util.List<DataBulanan> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int kiri = 38;
            int kanan = getWidth() - 12;
            int atas = 12;
            int bawah = getHeight() - 30;

            g2.setColor(BORDER);

            for (int i = 0; i <= 4; i++) {
                int y = atas + (bawah - atas) * i / 4;
                g2.drawLine(kiri, y, kanan, y);
            }

            if (data.isEmpty()) {
                g2.setColor(MUTED);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.drawString(
                        "Belum ada data transaksi",
                        kiri + 20, (atas + bawah) / 2);
                g2.dispose();
                return;
            }

            double maksimum = 0;

            for (DataBulanan item : data) {
                double nilai = grafikUang
                        ? item.getPendapatan().doubleValue()
                        : item.getJumlahPenyewaan();

                maksimum = Math.max(maksimum, nilai);
            }

            if (maksimum <= 0) {
                maksimum = 1;
            }

            int jumlah = data.size();
            int jarak = (kanan - kiri) / Math.max(1, jumlah);

            if (grafikUang) {

                for (int i = 0; i < jumlah; i++) {

                    DataBulanan item = data.get(i);

                    double nilai = item.getPendapatan().doubleValue();

                    int tinggi = (int) (
                            (nilai / maksimum) * (bawah - atas - 12));

                    int lebarBar = Math.max(12, jarak / 2);

                    int x = kiri + i * jarak + jarak / 4;
                    int y = bawah - tinggi;

                    g2.setColor(AMBER);
                    g2.fillRoundRect(
                            x, y, lebarBar, tinggi, 9, 9);

                    gambarLabelBulan(
                            g2, item.getBulan(),
                            x + lebarBar / 2, bawah + 17);
                }

            } else {

                Path2D garis = new Path2D.Double();

                for (int i = 0; i < jumlah; i++) {

                    DataBulanan item = data.get(i);

                    double nilai = item.getJumlahPenyewaan();

                    int x = kiri + i * jarak + jarak / 2;
                    int y = bawah - (int) (
                            (nilai / maksimum) * (bawah - atas - 12));

                    if (i == 0) {
                        garis.moveTo(x, y);
                    } else {
                        garis.lineTo(x, y);
                    }
                }

                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(2.5f));
                g2.draw(garis);

                for (int i = 0; i < jumlah; i++) {

                    DataBulanan item = data.get(i);

                    double nilai = item.getJumlahPenyewaan();

                    int x = kiri + i * jarak + jarak / 2;
                    int y = bawah - (int) (
                            (nilai / maksimum) * (bawah - atas - 12));

                    g2.setColor(AMBER);
                    g2.fillOval(x - 4, y - 4, 8, 8);

                    gambarLabelBulan(
                            g2, item.getBulan(), x, bawah + 17);
                }
            }

            g2.dispose();
        }

        private void gambarLabelBulan(
                Graphics2D g2,
                String bulan,
                int x,
                int y) {

            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2.setColor(MUTED);

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(
                    bulan,
                    x - fm.stringWidth(bulan) / 2,
                    y);
        }
    }

    private static class PanelSementara extends JPanel {

        PanelSementara(String nama) {
            setLayout(new GridBagLayout());
            setBackground(CREAM);

            JLabel label = new JLabel(
                    "Modul " + nama + " sedang dikerjakan");

            label.setFont(new Font("SansSerif", Font.PLAIN, 14));
            label.setForeground(MUTED);

            add(label);
        }
    }
}
