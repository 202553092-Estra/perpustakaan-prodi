package perpustakaan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import perpustakaan.model.Anggota;
import perpustakaan.model.DetailPeminjaman;
import perpustakaan.model.Koleksi;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.Petugas;
import perpustakaan.util.Koneksi;

public class PeminjamanDao {

    private static final String KOLOM_HEADER = "id, no_peminjaman, tanggal, id_anggota, id_petugas, status";

    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();
    private final PetugasDao petugasDao = new PetugasDao();

    public String buatNomor(LocalDate tanggal) {
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE tanggal = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return String.format("PJM-%s-%03d",
                        tanggal.format(DateTimeFormatter.BASIC_ISO_DATE), rs.getInt(1) + 1);
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    /** Jumlah unit yang sedang dipinjam anggota (detail yang belum dikembalikan). */
    public int hitungUnitAktif(int idAnggota) {
        String sql = "SELECT COALESCE(SUM(d.jumlah), 0) FROM detail_peminjaman d "
                + "JOIN peminjaman p ON p.id = d.id_peminjaman "
                + "WHERE p.id_anggota = ? AND d.tgl_kembali IS NULL";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    /** TRANSAKSI JDBC: header + semua detail + pengurangan stok, semuanya commit atau semuanya rollback. */
    public void simpan(Peminjaman p) {
        String sqlHeader = "INSERT INTO peminjaman (no_peminjaman, tanggal, id_anggota, id_petugas, status) "
                + "VALUES (?,?,?,?,?)";
        String sqlDetail = "INSERT INTO detail_peminjaman (id_peminjaman, id_koleksi, jumlah, tgl_kembali, denda) "
                + "VALUES (?,?,?,NULL,0)";
        try (Connection con = Koneksi.getConnection()) {
            try {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, p.getNoPeminjaman());
                    ps.setDate(2, Date.valueOf(p.getTanggal()));
                    ps.setInt(3, p.getAnggota().getId());
                    ps.setInt(4, p.getPetugas().getId());
                    ps.setString(5, p.getStatus());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            p.setId(rs.getInt(1));
                        }
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(sqlDetail)) {
                    for (DetailPeminjaman d : p.getDetails()) {
                        ps.setInt(1, p.getId());
                        ps.setInt(2, d.getKoleksi().getId());
                        ps.setInt(3, d.getJumlah());
                        ps.executeUpdate();
                        if (!koleksiDao.kurangiStok(con, d.getKoleksi().getId(), d.getJumlah())) {
                            throw new IllegalArgumentException(
                                    "Stok '" + d.getKoleksi().getJudul() + "' tidak mencukupi.");
                        }
                    }
                }
                con.commit();
            } catch (SQLException e) {
                rollbackAman(con);
                throw Koneksi.terjemahkan(e);
            } catch (RuntimeException e) {
                rollbackAman(con);
                throw e;
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    /** TRANSAKSI JDBC: isi tgl_kembali + denda tiap detail, kembalikan stok, ubah status header. */
    public void kembalikan(Peminjaman p) {
        String sqlDetail = "UPDATE detail_peminjaman SET tgl_kembali = ?, denda = ? WHERE id = ?";
        String sqlHeader = "UPDATE peminjaman SET status = ? WHERE id = ?";
        try (Connection con = Koneksi.getConnection()) {
            try {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(sqlDetail)) {
                    for (DetailPeminjaman d : p.getDetails()) {
                        ps.setDate(1, Date.valueOf(d.getTglKembali()));
                        ps.setInt(2, d.getDenda());
                        ps.setInt(3, d.getId());
                        ps.executeUpdate();
                        koleksiDao.tambahStok(con, d.getKoleksi().getId(), d.getJumlah());
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(sqlHeader)) {
                    ps.setString(1, p.getStatus());
                    ps.setInt(2, p.getId());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                rollbackAman(con);
                throw Koneksi.terjemahkan(e);
            } catch (RuntimeException e) {
                rollbackAman(con);
                throw e;
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    /** Memuat header dan seluruh detail. Mengembalikan null bila nomor tidak ada. */
    public Peminjaman cariByNomor(String noPeminjaman) {
        String sql = "SELECT " + KOLOM_HEADER + " FROM peminjaman WHERE no_peminjaman = ?";
        Peminjaman hasil = null;
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, noPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    hasil = petakan(rs, new HashMap<>(), new HashMap<>());
                }
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
        if (hasil != null) {
            muatDetail(hasil);
        }
        return hasil;
    }

    /** Daftar header. Parameter boleh null / "SEMUA" untuk tidak memfilter. */
    public List<Peminjaman> cariDaftar(String status, LocalDate dari, LocalDate sampai) {
        StringBuilder sql = new StringBuilder("SELECT " + KOLOM_HEADER + " FROM peminjaman WHERE 1=1");
        List<Object> param = new ArrayList<>();
        if (status != null && !"SEMUA".equals(status)) {
            sql.append(" AND status = ?");
            param.add(status);
        }
        if (dari != null) {
            sql.append(" AND tanggal >= ?");
            param.add(Date.valueOf(dari));
        }
        if (sampai != null) {
            sql.append(" AND tanggal <= ?");
            param.add(Date.valueOf(sampai));
        }
        sql.append(" ORDER BY tanggal DESC, id DESC");

        List<Peminjaman> hasil = new ArrayList<>();
        Map<Integer, Anggota> cacheAnggota = new HashMap<>();
        Map<Integer, Petugas> cachePetugas = new HashMap<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < param.size(); i++) {
                ps.setObject(i + 1, param.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs, cacheAnggota, cachePetugas));
                }
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
        return hasil;
    }

    private Peminjaman petakan(ResultSet rs, Map<Integer, Anggota> cacheAnggota,
                               Map<Integer, Petugas> cachePetugas) throws SQLException {
        Anggota a = cacheAnggota.computeIfAbsent(rs.getInt("id_anggota"), anggotaDao::cariById);
        Petugas pt = cachePetugas.computeIfAbsent(rs.getInt("id_petugas"), petugasDao::cariById);
        return new Peminjaman(rs.getInt("id"), rs.getString("no_peminjaman"),
                rs.getDate("tanggal").toLocalDate(), a, pt, rs.getString("status"));
    }

    private void muatDetail(Peminjaman p) {
        String sql = "SELECT id, id_koleksi, jumlah, tgl_kembali, denda "
                + "FROM detail_peminjaman WHERE id_peminjaman = ? ORDER BY id";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Koleksi k = koleksiDao.cariById(rs.getInt("id_koleksi"));
                    Date tgl = rs.getDate("tgl_kembali");
                    p.tambahDetail(new DetailPeminjaman(rs.getInt("id"), k, rs.getInt("jumlah"),
                            tgl == null ? null : tgl.toLocalDate(), rs.getInt("denda")));
                }
            }
        } catch (SQLException e) {
            throw Koneksi.terjemahkan(e);
        }
    }

    private void rollbackAman(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignored) {
            // koneksi sudah bermasalah; tidak ada yang bisa dilakukan
        }
    }
}