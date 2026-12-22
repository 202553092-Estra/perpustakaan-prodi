package perpustakaan.view;

import perpustakaan.model.Petugas;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class MenuUtamaFrame extends JFrame {

    public MenuUtamaFrame(Petugas petugas) {
        super("Menu Utama - Perpustakaan Prodi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel sapa = new JLabel("Selamat datang, " + petugas.getNama(), JLabel.CENTER);
        sapa.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        JButton btnAnggota = new JButton("Data Anggota");
        JButton btnKoleksi = new JButton("Data Koleksi");
        JButton btnPinjam = new JButton("Transaksi Peminjaman / Pengembalian");
        JButton btnLaporan = new JButton("Laporan");
        JButton btnLogout = new JButton("Logout");

        JPanel menu = new JPanel(new GridLayout(0, 1, 8, 8));
        menu.setBorder(BorderFactory.createEmptyBorder(8, 40, 20, 40));
        menu.add(btnAnggota);
        menu.add(btnKoleksi);
        menu.add(btnPinjam);
        menu.add(btnLaporan);
        menu.add(btnLogout);

        add(sapa, BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);

        btnAnggota.addActionListener(e -> new AnggotaFrame().setVisible(true));
        btnKoleksi.addActionListener(e -> new KoleksiFrame().setVisible(true));
        btnPinjam.addActionListener(e -> new PeminjamanFrame(petugas).setVisible(true));
        btnLaporan.addActionListener(e -> new LaporanFrame().setVisible(true));
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        pack();
        setSize(Math.max(getWidth(), 420), getHeight());
        setLocationRelativeTo(null);
    }
}