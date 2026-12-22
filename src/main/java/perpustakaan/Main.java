package perpustakaan;

import perpustakaan.model.Anggota;
import perpustakaan.model.Buku;
import perpustakaan.model.Dosen;
import perpustakaan.model.Mahasiswa;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.Petugas;
import perpustakaan.model.Skripsi;
import perpustakaan.view.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            demoPolimorfisme();
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // memakai tampilan bawaan Swing
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    /** Demo konsol untuk bukti polymorphism: mvn exec:java "-Dexec.args=--demo" */
    private static void demoPolimorfisme() {
        Mahasiswa mhs = new Mahasiswa(1, "Andi Prasetyo", "081234567801", "202352001", "Sistem Informasi");
        Dosen dsn = new Dosen(2, "Dr. Siti Nurhaliza", "081234567804", "0601018801", "Prodi SI");
        List<Anggota> daftar = List.of(mhs, dsn);
        for (Anggota a : daftar) {
            System.out.printf("%-10s batas %d unit, lama %d hari%n",
                    a.getJenis(), a.getBatasPinjam(), a.getLamaPinjam());
        }

        Peminjaman p = new Peminjaman(1, "PJM-DEMO-001", LocalDate.of(2026, 12, 1), mhs,
                new Petugas(1, "admin", "x", "Petugas"), Peminjaman.STATUS_DIPINJAM);
        p.tambahDetail(new Buku(1, "BK001", "Pemrograman Java Dasar", 10), 1);
        p.tambahDetail(new Skripsi(4, "SK001", "Sistem Informasi Akademik", 2), 1);
        p.prosesPengembalian(LocalDate.of(2026, 12, 6)); // jatuh tempo 04 Des, terlambat 2 hari
        System.out.println("Total denda (harus 14000): " + p.getTotalDenda());
    }
}