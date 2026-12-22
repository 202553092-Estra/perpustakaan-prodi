package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import perpustakaan.model.Petugas;
import perpustakaan.util.Koneksi;

public class PetugasDao {

    public Petugas cariByUsername(String username) {
        return ambil("SELECT id, username, password, nama FROM petugas WHERE username = ?", username);
    }

    public Petugas cariById(int id) {
        return ambil("SELECT id, username, password, nama FROM petugas WHERE id = ?", id);
    }

    private Petugas ambil(String sql, Object parameter) {
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }
}