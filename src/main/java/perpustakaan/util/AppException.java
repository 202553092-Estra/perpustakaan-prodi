package perpustakaan.util;

/** Exception aplikasi dengan pesan yang ramah untuk ditampilkan kepada pengguna. */
public class AppException extends RuntimeException {

    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}