package perpustakaan.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Helper validasi input yang dipakai oleh model, service, dan view. */
public final class Validasi {

    private Validasi() {
    }

    public static String wajibIsi(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return nilai.trim();
    }

    public static int parseInt(String nilai, String namaField) {
        String s = wajibIsi(nilai, namaField);
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka bulat.");
        }
    }

    public static LocalDate parseTanggal(String nilai, String namaField) {
        String s = wajibIsi(nilai, namaField);
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(namaField + " harus berformat yyyy-MM-dd (contoh 2026-12-20).");
        }
    }
}