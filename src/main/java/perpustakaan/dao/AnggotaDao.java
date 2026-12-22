package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import perpustakaan.model.Anggota;
import perpustakaan.model.Dosen;
import perpustakaan.model.Mahasiswa;
import perpustakaan.util.Koneksi;

public class AnggotaDao implements Dao<Anggota> {

    private static final String KOLOM = "id, jenis, nama, no_hp, nim, prodi, nidn, unit";

    @Override
    public void simpan(Anggota a) {
        String sql = "INSERT INTO anggota (jenis, nama, no_hp, nim, prodi, nidn, unit) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, a);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    @Override
    public void ubah(Anggota a) {
        String sql = "UPDATE anggota SET jenis=?, nama=?, no_hp=?, nim=?, prodi=?, nidn=?, unit=? WHERE id=?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, a);
            ps.setInt(8, a.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    @Override
    public void hapus(int id) {
        String sql = "DELETE FROM anggota WHERE id = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    @Override
    public List<Anggota> cariSemua() {
        return cari("");
    }

    /** Overloading 1: cari berdasarkan nama/NIM/NIDN pada semua jenis. */
    public List<Anggota> cari(String keyword) {
        return cari(keyword, "SEMUA");
    }

    /** Overloading 2: cari berdasarkan kata kunci dan jenis (SEMUA / MAHASISWA / DOSEN). */
    public List<Anggota> cari(String keyword, String jenis) {
        String sql = "SELECT " + KOLOM + " FROM anggota "
                + "WHERE (nama LIKE ? OR nim LIKE ? OR nidn LIKE ?) "
                + "AND (? = 'SEMUA' OR jenis = ?) ORDER BY id";
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String j = (jenis == null || jenis.isEmpty()) ? "SEMUA" : jenis;
        List<Anggota> hasil = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, j);
            ps.setString(5, j);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
        return hasil;
    }

    public Anggota cariById(int id) {
        String sql = "SELECT " + KOLOM + " FROM anggota WHERE id = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    /** Cek duplikat NIM/NIDN, mengabaikan baris dengan id tertentu (untuk mode ubah). */
    public boolean existsKode(String kode, int idDikecualikan) {
        String sql = "SELECT COUNT(*) FROM anggota WHERE (nim = ? OR nidn = ?) AND id <> ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, kode);
            ps.setInt(3, idDikecualikan);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    private void isiParameter(PreparedStatement ps, Anggota a) throws SQLException {
        boolean mhs = "MAHASISWA".equals(a.getJenis());
        ps.setString(1, a.getJenis());
        ps.setString(2, a.getNama());
        ps.setString(3, a.getNoHp());
        ps.setString(4, mhs ? a.getKode() : null);
        ps.setString(5, mhs ? a.getAfiliasi() : null);
        ps.setString(6, mhs ? null : a.getKode());
        ps.setString(7, mhs ? null : a.getAfiliasi());
    }

    private Anggota petakan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        if ("DOSEN".equals(rs.getString("jenis"))) {
            return new Dosen(id, nama, noHp, rs.getString("nidn"), rs.getString("unit"));
        }
        return new Mahasiswa(id, nama, noHp, rs.getString("nim"), rs.getString("prodi"));
    }
}