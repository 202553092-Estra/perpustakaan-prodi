package perpustakaan.model;

import perpustakaan.util.Validasi;

public class Petugas {

    private int id;
    private String username;
    private String password; // hash SHA-256
    private String nama;

    public Petugas() {
    }

    public Petugas(int id, String username, String password, String nama) {
        setId(id);
        setUsername(username);
        setPassword(password);
        setNama(nama);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID tidak valid.");
        }
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = Validasi.wajibIsi(username, "Username");
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = Validasi.wajibIsi(password, "Password");
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.wajibIsi(nama, "Nama petugas");
    }
}