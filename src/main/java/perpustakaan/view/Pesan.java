package perpustakaan.view;

import java.awt.Component;

import javax.swing.JOptionPane;

import perpustakaan.util.AppException;

/** Pusat dialog pesan. Menangkap error validasi dan error database dengan pesan ramah. */
final class Pesan {

    private Pesan() {
    }

    static void jalankan(Component induk, Runnable aksi) {
        try {
            aksi.run();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(induk, e.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        } catch (AppException e) {
            JOptionPane.showMessageDialog(induk, e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(induk, "Terjadi kesalahan tak terduga: " + e,
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}