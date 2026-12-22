package perpustakaan.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import perpustakaan.dao.PetugasDao;
import perpustakaan.model.Petugas;
import perpustakaan.util.AppException;
import perpustakaan.util.Validasi;

public class AuthService {

    private final PetugasDao dao = new PetugasDao();

    public Petugas login(String username, String password) {
        String user = Validasi.wajibIsi(username, "Username");
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        Petugas petugas = dao.cariByUsername(user);
        if (petugas == null || !petugas.getPassword().equalsIgnoreCase(sha256(password))) {
            throw new IllegalArgumentException("Username atau password salah.");
        }
        return petugas;
    }

    private static String sha256(String teks) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(teks.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new AppException("Algoritma SHA-256 tidak tersedia.", e);
        }
    }
}