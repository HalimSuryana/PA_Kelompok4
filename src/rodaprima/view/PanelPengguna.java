
package view;

import dao.PenggunaDAO;
import dao.PenggunaDAOImpl;
import model.AkunPengguna;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class PanelPengguna extends JPanel {

    private final PenggunaDAO dao =
            new PenggunaDAOImpl();

    private final Color NAVY = new Color(20, 33, 61);
    private final Color AMBER = new Color(242, 163, 58);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(40, 48, 62);
    private final Color MUTED = new Color(125, 135, 150);
    private final Color BORDER = new Color(230, 233, 238);
    private final Color CREAM = new Color(247, 248, 250);

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new Object[]{
                        "ID",
                        "Username",
                        "Nama Lengkap",
                        "Role",
                        "Status"
                    }, 0) {

        @Override
        public boolean isCellEditable(
                int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);

    public PanelPengguna() {

        setLayout(new BorderLayout(0, 20));

        setBackground(CREAM);

        setBorder(
                BorderFactory.createEmptyBorder(
                        25, 28, 25, 28));

        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        aturTabel();

        add(buatHeader(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);
        add(buatPanelTombol(), BorderLayout.SOUTH);

        muatData();
    }

    private JPanel buatHeader() {

        JPanel panel = new JPanel(
                new BorderLayout());

        panel.setOpaque(false);

        JPanel judulArea = new JPanel();

        judulArea.setOpaque(false);

        judulArea.setLayout(
                new javax.swing.BoxLayout(
                        judulArea,
                        javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = new JLabel(
                "Manajemen Pengguna");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 25));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Kelola akun dan hak akses petugas aplikasi Roda Prima.");

        deskripsi.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        deskripsi.setForeground(MUTED);

        judulArea.add(judul);

        judulArea.add(
                javax.swing.Box.createVerticalStrut(6));

        judulArea.add(deskripsi);

        panel.add(judulArea, BorderLayout.WEST);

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

        JPanel informasi = new JPanel();

        informasi.setOpaque(false);

        informasi.setLayout(
                new javax.swing.BoxLayout(
                        informasi,
                        javax.swing.BoxLayout.Y_AXIS));

        JLabel judul = new JLabel(
                "Daftar Akun Petugas");

        judul.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Informasi akun pengguna yang terdaftar pada sistem.");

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
                new Font("SansSerif", Font.PLAIN, 12));

        tabel.setForeground(TEXT);
        tabel.setBackground(WHITE);

        tabel.setRowHeight(42);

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
                new Dimension(0, 43));

        tabel.getTableHeader().setReorderingAllowed(false);
    }

    private JPanel buatPanelTombol() {

        JPanel panel = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT, 10, 0));

        panel.setOpaque(false);

        RoundedButton btnTambah = new RoundedButton(
                "+ Tambah Petugas",
                AMBER,
                AMBER,
                NAVY);

        RoundedButton btnUbah = new RoundedButton(
                "Ubah Data",
                NAVY,
                NAVY,
                WHITE);

        RoundedButton btnNonaktif = new RoundedButton(
                "Nonaktifkan",
                WHITE,
                WHITE,
                NAVY);

        RoundedButton btnMuat = new RoundedButton(
                "Muat Ulang",
                WHITE,
                WHITE,
                NAVY);

        aturTombol(btnTambah);
        aturTombol(btnUbah);
        aturTombol(btnNonaktif);
        aturTombol(btnMuat);

        btnTambah.addActionListener(
                e -> tambah());

        btnUbah.addActionListener(
                e -> ubah());

        btnNonaktif.addActionListener(
                e -> nonaktifkan());

        btnMuat.addActionListener(
                e -> muatData());

        panel.add(btnTambah);
        panel.add(btnUbah);
        panel.add(btnNonaktif);
        panel.add(btnMuat);

        return panel;
    }

    private void aturTombol(JButton tombol) {

        tombol.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        tombol.setPreferredSize(
                new Dimension(145, 40));

        tombol.setFocusPainted(false);

        tombol.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR));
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

    private void muatData() {

        model.setRowCount(0);

        try {

            List<AkunPengguna> daftar =
                    dao.ambilSemuaPetugas();

            for (AkunPengguna akun : daftar) {

                model.addRow(new Object[]{
                    akun.getIdUser(),
                    akun.getUsername(),
                    akun.getNamaLengkap(),
                    akun.getRole(),
                    akun.isAktif() ? "Aktif" : "Nonaktif"
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil data pengguna:\n"
                    + e.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambah() {

        JTextField txtUsername = new JTextField();
        JTextField txtNama = new JTextField();
        JPasswordField txtPassword =
                new JPasswordField();

        JPanel form = buatForm(
                txtUsername,
                txtNama,
                txtPassword,
                true);

        int hasil = JOptionPane.showConfirmDialog(
                this,
                form,
                "Tambah Akun Petugas",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        String username =
                txtUsername.getText().trim();

        String nama =
                txtNama.getText().trim();

        String password =
                new String(txtPassword.getPassword());

        if (!validasi(
                username,
                nama,
                password,
                true)) {
            return;
        }

        try {

            dao.tambahPetugas(
                    username,
                    nama,
                    password);

            JOptionPane.showMessageDialog(
                    this,
                    "Akun Petugas berhasil ditambahkan.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);

            muatData();

        } catch (SQLIntegrityConstraintViolationException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username sudah digunakan. Silakan gunakan username lain.",
                    "Username Duplikat",
                    JOptionPane.WARNING_MESSAGE);

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void ubah() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih akun Petugas yang ingin diubah.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        int barisModel =
                tabel.convertRowIndexToModel(baris);

        int id = (int) model.getValueAt(
                barisModel, 0);

        if ("Nonaktif".equals(
                model.getValueAt(
                        barisModel, 4))) {

            JOptionPane.showMessageDialog(
                    this,
                    "Akun nonaktif tidak dapat diubah.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        JTextField txtUsername = new JTextField(
                model.getValueAt(
                        barisModel, 1).toString());

        JTextField txtNama = new JTextField(
                model.getValueAt(
                        barisModel, 2).toString());

        JPasswordField txtPassword =
                new JPasswordField();

        JPanel form = buatForm(
                txtUsername,
                txtNama,
                txtPassword,
                false);

        int hasil = JOptionPane.showConfirmDialog(
                this,
                form,
                "Ubah Akun Petugas",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        String username =
                txtUsername.getText().trim();

        String nama =
                txtNama.getText().trim();

        String password =
                new String(txtPassword.getPassword());

        if (!validasi(
                username,
                nama,
                password,
                false)) {
            return;
        }

        try {

            dao.ubahPetugas(
                    id,
                    username,
                    nama,
                    password);

            JOptionPane.showMessageDialog(
                    this,
                    "Data Petugas berhasil diperbarui.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);

            muatData();

        } catch (SQLIntegrityConstraintViolationException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username sudah digunakan oleh pengguna lain.",
                    "Username Duplikat",
                    JOptionPane.WARNING_MESSAGE);

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private void nonaktifkan() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih akun Petugas yang ingin dinonaktifkan.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        int barisModel =
                tabel.convertRowIndexToModel(baris);

        int id = (int) model.getValueAt(
                barisModel, 0);

        String status = model.getValueAt(
                barisModel, 4).toString();

        if ("Nonaktif".equals(status)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Akun tersebut sudah nonaktif.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        String nama = model.getValueAt(
                barisModel, 2).toString();

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Nonaktifkan akun Petugas "
                + nama + "?",
                "Konfirmasi Nonaktifkan",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            dao.nonaktifkanPetugas(id);

            JOptionPane.showMessageDialog(
                    this,
                    "Akun Petugas berhasil dinonaktifkan.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);

            muatData();

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    private JPanel buatForm(
            JTextField username,
            JTextField nama,
            JPasswordField password,
            boolean tambah) {

        JPanel form = new JPanel(
                new GridLayout(0, 1, 7, 7));

        form.setBackground(WHITE);

        form.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 18, 15, 18));

        aturInput(username);
        aturInput(nama);
        aturInput(password);

        form.add(labelForm("Username"));
        form.add(username);

        form.add(labelForm("Nama Lengkap"));
        form.add(nama);

        form.add(labelForm(
                tambah
                ? "Password (minimal 6 karakter)"
                : "Password Baru (kosongkan jika tidak diubah)"));

        form.add(password);

        return form;
    }

    private JLabel labelForm(String teks) {

        JLabel label = new JLabel(teks);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        label.setForeground(TEXT);

        return label;
    }

    private boolean validasi(
            String username,
            String nama,
            String password,
            boolean tambah) {

        if (username.isEmpty() || nama.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username dan nama lengkap wajib diisi.");

            return false;
        }

        if (username.length() < 6) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username minimal 6 karakter.");

            return false;
        }

        if (username.length() > 30) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username maksimal 30 karakter.");

            return false;
        }

        if (nama.length() > 80) {

            JOptionPane.showMessageDialog(
                    this,
                    "Nama lengkap maksimal 80 karakter.");

            return false;
        }

        if (tambah && password.length() < 6) {

            JOptionPane.showMessageDialog(
                    this,
                    "Password minimal 6 karakter.");

            return false;
        }

        if (!tambah
                && !password.isEmpty()
                && password.length() < 6) {

            JOptionPane.showMessageDialog(
                    this,
                    "Password baru minimal 6 karakter.");

            return false;
        }

        return true;
    }

    private void tampilkanError(SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Terjadi kesalahan database:\n"
                + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }
}
