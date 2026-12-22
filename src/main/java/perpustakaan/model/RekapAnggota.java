package perpustakaan.model;

/** Baris hasil agregasi laporan rekap periode (hanya baca). */
public class RekapAnggota {

    private final int idAnggota;
    private final String nama;
    private final String jenis;
    private final int jumlahPinjam;
    private final int totalUnit;
    private final int totalDenda;

    public RekapAnggota(int idAnggota, String nama, String jenis,
                        int jumlahPinjam, int totalUnit, int totalDenda) {
        this.idAnggota = idAnggota;
        this.nama = nama;
        this.jenis = jenis;
        this.jumlahPinjam = jumlahPinjam;
        this.totalUnit = totalUnit;
        this.totalDenda = totalDenda;
    }

    public int getIdAnggota() {
        return idAnggota;
    }

    public String getNama() {
        return nama;
    }

    public String getJenis() {
        return jenis;
    }

    public int getJumlahPinjam() {
        return jumlahPinjam;
    }

    public int getTotalUnit() {
        return totalUnit;
    }

    public int getTotalDenda() {
        return totalDenda;
    }
}