package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DatePickerDialog extends JDialog {

    private YearMonth bulanTampil;
    private LocalDate tanggalTerpilih;
    private JLabel lblBulan;
    private JPanel panelHari;

    private final Color NAVY = new Color(20, 33, 61);
    private final Color AMBER = new Color(242, 163, 58);
    private final Color WHITE = Color.WHITE;
    private final Color BORDER = new Color(230, 233, 238);

    public DatePickerDialog(Window owner, LocalDate tanggalAwal) {
        super(owner, "Pilih Tanggal", ModalityType.APPLICATION_MODAL);
        this.tanggalTerpilih = (tanggalAwal != null) ? tanggalAwal : LocalDate.now();
        this.bulanTampil = YearMonth.from(this.tanggalTerpilih);

        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(WHITE);
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Header bulan + tombol navigasi
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WHITE);

        JButton btnPrev = buatTombolNav("<");
        JButton btnNext = buatTombolNav(">");
        lblBulan = new JLabel("", SwingConstants.CENTER);
        lblBulan.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblBulan.setForeground(NAVY);

        btnPrev.addActionListener(e -> {
            bulanTampil = bulanTampil.minusMonths(1);
            renderKalender();
        });
        btnNext.addActionListener(e -> {
            bulanTampil = bulanTampil.plusMonths(1);
            renderKalender();
        });

        header.add(btnPrev, BorderLayout.WEST);
        header.add(lblBulan, BorderLayout.CENTER);
        header.add(btnNext, BorderLayout.EAST);

        // Panel grid hari
        panelHari = new JPanel(new GridLayout(0, 7, 4, 4));
        panelHari.setBackground(WHITE);

        // Footer tombol Hari Ini
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footer.setBackground(WHITE);
        JButton btnHariIni = new JButton("Hari Ini");
        btnHariIni.setBackground(AMBER);
        btnHariIni.setForeground(NAVY);
        btnHariIni.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnHariIni.setFocusPainted(false);
        btnHariIni.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btnHariIni.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnHariIni.addActionListener(e -> {
            tanggalTerpilih = LocalDate.now();
            dispose();
        });
        footer.add(btnHariIni);

        add(header, BorderLayout.NORTH);
        add(panelHari, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        renderKalender();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private JButton buatTombolNav(String teks) {
        JButton btn = new JButton(teks);
        btn.setBackground(NAVY);
        btn.setForeground(WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void renderKalender() {
        panelHari.removeAll();
        String namaBulan = bulanTampil.getMonth().getDisplayName(TextStyle.FULL, Locale.of("id", "ID"));
        lblBulan.setText(namaBulan + " " + bulanTampil.getYear());

        String[] namaHari = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
        for (String h : namaHari) {
            JLabel lbl = new JLabel(h, SwingConstants.CENTER);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            lbl.setForeground(new Color(120, 130, 145));
            panelHari.add(lbl);
        }

        LocalDate tanggal1 = bulanTampil.atDay(1);
        int offset = tanggal1.getDayOfWeek().getValue() - 1;
        for (int i = 0; i < offset; i++) {
            panelHari.add(new JLabel(""));
        }

        int jumlahHari = bulanTampil.lengthOfMonth();
        for (int d = 1; d <= jumlahHari; d++) {
            LocalDate tgl = bulanTampil.atDay(d);
            JButton btn = new JButton(String.valueOf(d));
            btn.setPreferredSize(new Dimension(38, 30));
            btn.setFont(new Font("SansSerif", Font.PLAIN, 11));
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setBorder(BorderFactory.createLineBorder(BORDER));

            if (tgl.equals(tanggalTerpilih)) {
                btn.setBackground(AMBER);
                btn.setForeground(NAVY);
                btn.setFont(new Font("SansSerif", Font.BOLD, 11));
            } else {
                btn.setBackground(WHITE);
                btn.setForeground(NAVY);
            }

            btn.addActionListener(e -> {
                tanggalTerpilih = tgl;
                dispose();
            });
            panelHari.add(btn);
        }

        panelHari.revalidate();
        panelHari.repaint();
        pack();
    }

    public LocalDate getTanggalTerpilih() {
        return tanggalTerpilih;
    }

    public static LocalDate pilihTanggal(Window owner, LocalDate awal) {
        DatePickerDialog dialog = new DatePickerDialog(owner, awal);
        dialog.setVisible(true);
        return dialog.getTanggalTerpilih();
    }
}
