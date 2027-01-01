package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JSplitPane;
import javax.swing.SwingWorker;
import javax.swing.border.Border;

import dao.PenggunaDAO;
import dao.PenggunaDAOImpl;
import model.Pengguna;
import util.Theme;
import util.Validator;

public class LoginFrame extends JFrame {

    private final PenggunaDAO penggunaDAO = new PenggunaDAOImpl();

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JCheckBox chkLihatSandi = new JCheckBox("Tampilkan kata sandi");
    private final JLabel lblPesan = new JLabel(" ");

    private final RoundedButton btnMasuk =
            new RoundedButton("Masuk", Theme.NAVY,
                    Theme.NAVY_SOFT, Theme.WHITE);

    public LoginFrame() {
        super("Roda Prima - Masuk");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setResizable(true);

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buatPanelMerek(),
                buatPanelForm()
        );

        split.setDividerSize(0);
        split.setBorder(null);
        split.setContinuousLayout(true);
        split.setResizeWeight(0.43);

        add(split, BorderLayout.CENTER);

        javax.swing.SwingUtilities.invokeLater(() -> {
            split.setDividerLocation(0.43);
        });

        getRootPane().setDefaultButton(btnMasuk);
        btnMasuk.addActionListener(e -> prosesLogin());
    }

    private JPanel buatPanelMerek() {
        PhotoPanel panel = new PhotoPanel(
                "assets/panel_kiri_roda_prima.png"
        );

        panel.setMinimumSize(new Dimension(350, 450));
        panel.setBackground(Theme.NAVY);

        return panel;
    }

    private class PhotoPanel extends JPanel {

        private final Image foto;

        public PhotoPanel(String lokasi) {
            ImageIcon icon = new ImageIcon(lokasi);

            if (icon.getIconWidth() > 0) {
                foto = icon.getImage();
            } else {
                foto = null;
            }

            setBackground(Theme.NAVY);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (foto == null) {
                g.setColor(Color.WHITE);
                g.drawString(
                        "Gambar panel kiri tidak ditemukan",
                        30, 50);
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            g2.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);

            int panelW = getWidth();
            int panelH = getHeight();

            double scale = Math.max(
                    (double) panelW / foto.getWidth(this),
                    (double) panelH / foto.getHeight(this));

            int imageW = (int) (foto.getWidth(this) * scale);
            int imageH = (int) (foto.getHeight(this) * scale);

            int x = (panelW - imageW) / 2;
            int y = (panelH - imageH) / 2;

            g2.drawImage(foto, x, y, imageW, imageH, this);
            g2.dispose();
        }
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(
                45, 55, 45, 55));

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setOpaque(false);
        isi.setPreferredSize(new Dimension(540, 445));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel identitas = new JLabel(
                "RODA PRIMA  |  RENTAL MANAGEMENT");
        identitas.setFont(
                Theme.FONT_SMALL.deriveFont(Font.BOLD, 12f));
        identitas.setForeground(Theme.AMBER);

        JLabel judul = new JLabel("Selamat Datang");
        judul.setFont(
                Theme.FONT_TITLE.deriveFont(Font.BOLD, 36f));
        judul.setForeground(Theme.NAVY);

        JLabel sub = new JLabel(
                "Masuk ke akun Anda untuk mengelola rental kendaraan.");
        sub.setFont(Theme.FONT_BODY.deriveFont(15f));
        sub.setForeground(Theme.TEXT_MUTED);

        JLabel lblUsername = label("USERNAME");
        JLabel lblPassword = label("KATA SANDI");

        styleField(txtUsername);
        styleField(txtPassword);

        char echoAsli = txtPassword.getEchoChar();

        chkLihatSandi.setOpaque(false);
        chkLihatSandi.setFocusPainted(false);
        chkLihatSandi.setFont(Theme.FONT_SMALL.deriveFont(13f));
        chkLihatSandi.setForeground(Theme.TEXT_MUTED);
        chkLihatSandi.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkLihatSandi.addActionListener(e -> {
            if (chkLihatSandi.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar(echoAsli);
            }
        });

        txtUsername.setPreferredSize(new Dimension(520, 54));
        txtPassword.setPreferredSize(new Dimension(520, 54));
        btnMasuk.setPreferredSize(new Dimension(520, 56));

        lblUsername.setFont(
                Theme.FONT_SMALL.deriveFont(Font.BOLD, 12f));
        lblPassword.setFont(
                Theme.FONT_SMALL.deriveFont(Font.BOLD, 12f));

        lblPesan.setFont(Theme.FONT_SMALL);
        lblPesan.setForeground(Theme.DANGER);

        g.gridy = 0;
        g.insets = new Insets(0, 0, 14, 0);
        isi.add(identitas, g);

        g.gridy = 1;
        g.insets = new Insets(0, 0, 8, 0);
        isi.add(judul, g);

        JPanel garis = new JPanel();
        garis.setBackground(Theme.AMBER);
        garis.setPreferredSize(new Dimension(95, 5));

        g.gridy = 2;
        g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(3, 0, 15, 0);
        isi.add(garis, g);

        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 3;
        g.insets = new Insets(0, 0, 35, 0);
        isi.add(sub, g);

        g.gridy = 4;
        g.insets = new Insets(5, 0, 9, 0);
        isi.add(lblUsername, g);

        g.gridy = 5;
        g.insets = new Insets(0, 0, 20, 0);
        isi.add(txtUsername, g);

        g.gridy = 6;
        g.insets = new Insets(5, 0, 9, 0);
        isi.add(lblPassword, g);

        g.gridy = 7;
        g.insets = new Insets(0, 0, 8, 0);
        isi.add(txtPassword, g);

        g.gridy = 8;
        g.insets = new Insets(0, 0, 10, 0);
        isi.add(chkLihatSandi, g);

        g.gridy = 9;
        g.insets = new Insets(0, 0, 12, 0);
        isi.add(lblPesan, g);

        g.gridy = 10;
        g.insets = new Insets(5, 0, 0, 0);
        isi.add(btnMasuk, g);

        panel.add(isi);
        return panel;
    }

    private JLabel label(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(Theme.FONT_SMALL.deriveFont(13f));
        label.setForeground(Theme.TEXT_MUTED);
        return label;
    }

    private void styleField(
            javax.swing.text.JTextComponent field) {

        field.setFont(Theme.FONT_BODY.deriveFont(15f));

        Border border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 14, 0, 14));

        field.setBorder(border);
    }

    private void prosesLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            lblPesan.setText(
                    "Username dan kata sandi wajib diisi.");
            return;
        }

        if (!Validator.wajibDiisi(user)) {
            lblPesan.setText("Username wajib diisi.");
            return;
        }

        lblPesan.setText(" ");
        btnMasuk.setEnabled(false);
        btnMasuk.setText("Memeriksa...");

        new SwingWorker<Pengguna, Void>() {

            @Override
            protected Pengguna doInBackground() throws Exception {
                return penggunaDAO.login(user, pass);
            }

            @Override
            protected void done() {
                btnMasuk.setEnabled(true);
                btnMasuk.setText("Masuk");

                try {
                    Pengguna pengguna = get();

                    if (pengguna == null) {
                        lblPesan.setText(
                                "Username atau kata sandi salah.");
                        txtPassword.setText("");
                        return;
                    }

                    new MainFrame(pengguna).setVisible(true);
                    dispose();

                } catch (Exception ex) {
                    Throwable sebab = ex.getCause() != null
                            ? ex.getCause() : ex;

                    lblPesan.setText(
                            "Tidak bisa terhubung ke database.");

                    System.err.println(
                            "Login gagal: " + sebab.getMessage());
                }
            }
        }.execute();
    }
}
