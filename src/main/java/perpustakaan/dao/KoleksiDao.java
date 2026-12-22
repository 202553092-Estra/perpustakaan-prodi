package perpustakaan.dao;

import perpustakaan.model.Buku;
import perpustakaan.model.Koleksi;
import perpustakaan.model.Skripsi;
import perpustakaan.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class KoleksiDao implements Dao<Koleksi> {

    private static final String KOLOM = "id, jenis, kode, judul, stok";

    @Override
    public void simpan(Koleksi k) {
        String sql = "INSERT INTO koleksi (jenis, kode, judul, stok) VALUES (?,?,?,?)";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getJenis());
            ps.setString(2, k.getKode());
            ps.setString(3, k.getJudul());
            ps.setInt(4, k.getStok());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    k.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    @Override
    public void ubah(Koleksi k) {
        String sql = "UPDATE koleksi SET jenis=?, kode=?, judul=?, stok=? WHERE id=?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, k.getJenis());
            ps.setString(2, k.getKode());
            ps.setString(3, k.getJudul());
            ps.setInt(4, k.getStok());
            ps.setInt(5, k.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    @Override
    public void hapus(int id) {
        String sql = "DELETE FROM koleksi WHERE id = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    @Override
    public List<Koleksi> cariSemua() {
        return cari("");
    }

    /** Overloading 1: cari berdasarkan kode/judul pada semua jenis. */
    public List<Koleksi> cari(String keyword) {
        return cari(keyword, "SEMUA");
    }

    /** Overloading 2: cari berdasarkan kata kunci dan jenis (SEMUA / BUKU / SKRIPSI). */
    public List<Koleksi> cari(String keyword, String jenis) {
        String sql = "SELECT " + KOLOM + " FROM koleksi "
                + "WHERE (kode LIKE ? OR judul LIKE ?) AND (? = 'SEMUA' OR jenis = ?) ORDER BY id";
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String j = (jenis == null || jenis.isEmpty()) ? "SEMUA" : jenis;
        List<Koleksi> hasil = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, j);
            ps.setString(4, j);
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

    public Koleksi cariById(int id) {
        String sql = "SELECT " + KOLOM + " FROM koleksi WHERE id = ?";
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

    public boolean existsKode(String kode, int idDikecualikan) {
        String sql = "SELECT COUNT(*) FROM koleksi WHERE kode = ? AND id <> ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setInt(2, idDikecualikan);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    /** Dipakai di dalam transaksi (koneksi dari pemanggil). false bila stok tidak cukup. */
    public boolean kurangiStok(Connection con, int idKoleksi, int jumlah) throws SQLException {
        String sql = "UPDATE koleksi SET stok = stok - ? WHERE id = ? AND stok >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, idKoleksi);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() == 1;
        }
    }

    /** Dipakai di dalam transaksi pengembalian. */
    public void tambahStok(Connection con, int idKoleksi, int jumlah) throws SQLException {
        String sql = "UPDATE koleksi SET stok = stok + ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, idKoleksi);
            ps.executeUpdate();
        }
    }

    private Koleksi petakan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String kode = rs.getString("kode");
        String judul = rs.getString("judul");
        int stok = rs.getInt("stok");
        if ("SKRIPSI".equals(rs.getString("jenis"))) {
            return new Skripsi(id, kode, judul, stok);
        }
        return new Buku(id, kode, judul, stok);
    }
}