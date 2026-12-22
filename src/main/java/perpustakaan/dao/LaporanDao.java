package perpustakaan.dao;

import perpustakaan.model.RekapAnggota;
import perpustakaan.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaporanDao {

    /** L2: JOIN 3 tabel (peminjaman, anggota, detail_peminjaman) + COUNT, SUM, GROUP BY. */
    public List<RekapAnggota> rekapPeriode(LocalDate dari, LocalDate sampai) {
        String sql = "SELECT a.id, a.nama, a.jenis, "
                + "COUNT(DISTINCT p.id) AS jumlah_pinjam, "
                + "SUM(d.jumlah) AS total_unit, "
                + "SUM(d.denda) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN detail_peminjaman d ON d.id_peminjaman = p.id "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id, a.nama, a.jenis "
                + "ORDER BY total_denda DESC, a.nama";
        List<RekapAnggota> hasil = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapAnggota(rs.getInt("id"), rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("jumlah_pinjam"), rs.getInt("total_unit"), rs.getInt("total_denda")));
                }
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
        return hasil;
    }
}