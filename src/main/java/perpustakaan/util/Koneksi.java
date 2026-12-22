package perpustakaan.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class yang membuat koneksi JDBC. Konfigurasi dibaca dari db.properties. */
public final class Koneksi {

    private static final Properties PROPS = new Properties();
    private static boolean dimuat = false;

    private Koneksi() {
    }

    private static synchronized void muatKonfigurasi() {
        if (dimuat) {
            return;
        }
        try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new AppException("File db.properties tidak ditemukan di src/main/resources.");
            }
            PROPS.load(in);
            dimuat = true;
        } catch (IOException e) {
            throw new AppException("Gagal membaca db.properties: " + e.getMessage(), e);
        }
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getConnection() {
        muatKonfigurasi();
        try {
            return DriverManager.getConnection(
                    PROPS.getProperty("db.url"),
                    PROPS.getProperty("db.user", "root"),
                    PROPS.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new AppException("Tidak dapat terhubung ke database.\n"
                    + "Pastikan MySQL pada XAMPP sudah di-Start dan database "
                    + "'perpustakaan_prodi' sudah di-import.\n\nDetail: " + e.getMessage(), e);
        }
    }

    /** Mengubah SQLException menjadi AppException dengan pesan yang mudah dipahami. */
    public static AppException terjemahkan(SQLException e) {
        switch (e.getErrorCode()) {
            case 1062:
                return new AppException("Data duplikat: kode/nomor tersebut sudah digunakan.", e);
            case 1451:
                return new AppException("Data tidak dapat dihapus karena masih dipakai pada transaksi peminjaman.", e);
            case 1452:
                return new AppException("Data referensi tidak ditemukan (relasi tidak valid).", e);
            default:
                return new AppException("Terjadi kesalahan database: " + e.getMessage(), e);
        }
    }
}