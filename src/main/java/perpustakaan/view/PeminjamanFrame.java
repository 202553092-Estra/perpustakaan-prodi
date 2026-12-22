package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import perpustakaan.model.Anggota;
import perpustakaan.model.DetailPeminjaman;
import perpustakaan.model.Koleksi;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.Petugas;
import perpustakaan.service.AnggotaService;
import perpustakaan.service.KoleksiService;
import perpustakaan.service.PeminjamanService;
import perpustakaan.util.PdfHelper;
import perpustakaan.util.Validasi;

public class PeminjamanFrame extends JFrame {

    private final Petugas petugas;
    private final PeminjamanService service = new PeminjamanService();
    private final AnggotaService anggotaService = new AnggotaService();
    private final KoleksiService koleksiService = new KoleksiService();

    // ---- Tab 1: peminjaman baru ----
    private final JComboBox<Anggota> cbAnggota = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString(), 10);
    private final JLabel lblAturan = new JLabel(" ");
    private final JComboBox<Koleksi> cbKoleksi = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField("1", 5);
    private final JButton btnTambah = new JButton("Tambah ke Daftar");
    private final JButton btnHapusItem = new JButton("Hapus Item");
    private final JButton btnSimpan = new JButton("Simpan Peminjaman");
    private final DefaultTableModel modelKeranjang = new DefaultTableModel(
            new String[]{"Kode", "Judul", "Jenis", "Jumlah"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblKeranjang = new JTable(modelKeranjang);
    private final List<DetailPeminjaman> keranjang = new ArrayList<>();

    // ---- Tab 2: daftar & pengembalian ----
    private final JComboBox<String> cbStatus = new JComboBox<>(new String[]{"SEMUA", "DIPINJAM", "KEMBALI"});
    private final JTextField txtDari = new JTextField(10);
    private final JTextField txtSampai = new JTextField(10);
    private final JButton btnTampil = new JButton("Tampilkan");
    private final DefaultTableModel modelDaftar = new DefaultTableModel(
            new String[]{"No. Peminjaman", "Tanggal", "Anggota", "Jatuh Tempo", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblDaftar = new JTable(modelDaftar);
    private final JTextArea areaDetail = new JTextArea(8, 40);
    private final JTextField txtTglKembali = new JTextField(LocalDate.now().toString(), 10);
    private final JButton btnKembali = new JButton("Proses Pengembalian");
    private List<Peminjaman> daftar = new ArrayList<>();

    public PeminjamanFrame(Petugas petugas) {
        super("Transaksi Peminjaman / Pengembalian");
        this.petugas = petugas;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Peminjaman Baru", buatTabBaru());
        tab.addTab("Daftar & Pengembalian", buatTabDaftar());
        add(tab, BorderLayout.CENTER);

        pasangAksi();
        Pesan.jalankan(this, () -> {
            muatMaster();
            muatDaftar();
        });
    }

    // =================================================================
    // Tampilan
    // =================================================================
    private JPanel buatTabBaru() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Peminjaman"));
        baris(form, 0, "Anggota", cbAnggota);
        baris(form, 1, "Tanggal pinjam (yyyy-MM-dd)", txtTanggal);
        baris(form, 2, "Aturan anggota", lblAturan);

        cbKoleksi.setPreferredSize(new Dimension(420, 26));
        JPanel pilih = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pilih.add(new JLabel("Koleksi"));
        pilih.add(cbKoleksi);
        pilih.add(new JLabel("Jumlah"));
        pilih.add(txtJumlah);
        pilih.add(btnTambah);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.NORTH);
        atas.add(pilih, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnHapusItem);
        bawah.add(btnSimpan);

        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatTabDaftar() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Status"));
        filter.add(cbStatus);
        filter.add(new JLabel("Dari (yyyy-MM-dd)"));
        filter.add(txtDari);
        filter.add(new JLabel("Sampai"));
        filter.add(txtSampai);
        filter.add(btnTampil);

        areaDetail.setEditable(false);
        JSplitPane pisah = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tblDaftar), new JScrollPane(areaDetail));
        pisah.setResizeWeight(0.55);

        JPanel kembali = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        kembali.add(new JLabel("Tanggal kembali (yyyy-MM-dd)"));
        kembali.add(txtTglKembali);
        kembali.add(btnKembali);

        panel.add(filter, BorderLayout.NORTH);
        panel.add(pisah, BorderLayout.CENTER);
        panel.add(kembali, BorderLayout.SOUTH);
        return panel;
    }

    private void pasangAksi() {
        cbAnggota.addActionListener(e -> tampilkanAturan());
        btnTambah.addActionListener(e -> Pesan.jalankan(this, this::tambahItem));
        btnHapusItem.addActionListener(e -> Pesan.jalankan(this, this::hapusItem));
        btnSimpan.addActionListener(e -> Pesan.jalankan(this, this::simpanPeminjaman));
        btnTampil.addActionListener(e -> Pesan.jalankan(this, this::muatDaftar));
        btnKembali.addActionListener(e -> Pesan.jalankan(this, this::prosesKembali));
        tblDaftar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Pesan.jalankan(this, this::tampilkanDetail);
            }
        });
    }

    // =================================================================
    // Tab 1
    // =================================================================
    private void muatMaster() {
        cbAnggota.removeAllItems();
        for (Anggota a : anggotaService.cariSemua()) {
            cbAnggota.addItem(a);
        }
        cbKoleksi.removeAllItems();
        for (Koleksi k : koleksiService.cariSemua()) {
            cbKoleksi.addItem(k);
        }
        tampilkanAturan();
    }

    private void tampilkanAturan() {
        Anggota a = (Anggota) cbAnggota.getSelectedItem();
        if (a == null) {
            lblAturan.setText(" ");
            return;
        }
        // getBatasPinjam() dan getLamaPinjam() dipilih oleh subclass (dynamic binding)
        lblAturan.setText(a.getJenis() + " | batas pinjam " + a.getBatasPinjam()
                + " unit | lama pinjam " + a.getLamaPinjam() + " hari");
    }

    private void tambahItem() {
        Koleksi k = (Koleksi) cbKoleksi.getSelectedItem();
        if (k == null) {
            throw new IllegalArgumentException("Pilih koleksi terlebih dahulu.");
        }
        int jumlah = Validasi.parseInt(txtJumlah.getText(), "Jumlah");
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pinjam harus lebih dari 0.");
        }
        for (DetailPeminjaman d : keranjang) {
            if (d.getKoleksi().getId() == k.getId()) {
                d.setJumlah(d.getJumlah() + jumlah);
                segarkanKeranjang();
                return;
            }
        }
        keranjang.add(new DetailPeminjaman(k, jumlah));
        segarkanKeranjang();
    }

    private void hapusItem() {
        int baris = tblKeranjang.getSelectedRow();
        if (baris < 0) {
            throw new IllegalArgumentException("Pilih item yang akan dihapus dari daftar.");
        }
        keranjang.remove(baris);
        segarkanKeranjang();
    }

    private void segarkanKeranjang() {
        modelKeranjang.setRowCount(0);
        for (DetailPeminjaman d : keranjang) {
            Koleksi k = d.getKoleksi();
            modelKeranjang.addRow(new Object[]{k.getKode(), k.getJudul(), k.getJenis(), d.getJumlah()});
        }
    }

    private void simpanPeminjaman() {
        Anggota a = (Anggota) cbAnggota.getSelectedItem();
        if (a == null) {
            throw new IllegalArgumentException("Pilih anggota terlebih dahulu.");
        }
        LocalDate tanggal = Validasi.parseTanggal(txtTanggal.getText(), "Tanggal pinjam");
        Peminjaman p = service.pinjam(a.getId(), petugas, tanggal, keranjang);
        Pesan.info(this, "Peminjaman berhasil disimpan.\nNo. Peminjaman : " + p.getNoPeminjaman()
                + "\nJatuh tempo : " + PdfHelper.tgl(p.getJatuhTempo()));
        keranjang.clear();
        segarkanKeranjang();
        muatMaster();
        muatDaftar();
    }

    // =================================================================
    // Tab 2
    // =================================================================
    private void muatDaftar() {
        LocalDate dari = txtDari.getText().trim().isEmpty()
                ? null : Validasi.parseTanggal(txtDari.getText(), "Tanggal awal");
        LocalDate sampai = txtSampai.getText().trim().isEmpty()
                ? null : Validasi.parseTanggal(txtSampai.getText(), "Tanggal akhir");
        daftar = service.daftar((String) cbStatus.getSelectedItem(), dari, sampai);
        modelDaftar.setRowCount(0);
        for (Peminjaman p : daftar) {
            modelDaftar.addRow(new Object[]{p.getNoPeminjaman(), PdfHelper.tgl(p.getTanggal()),
                    p.getAnggota().getNama(), PdfHelper.tgl(p.getJatuhTempo()), p.getStatus()});
        }
        areaDetail.setText("");
    }

    private void tampilkanDetail() {
        int baris = tblDaftar.getSelectedRow();
        if (baris < 0 || baris >= daftar.size()) {
            areaDetail.setText("");
            return;
        }
        Peminjaman p = service.cariByNomor(daftar.get(baris).getNoPeminjaman());
        if (p == null) {
            areaDetail.setText("Data tidak ditemukan.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("No. Peminjaman : ").append(p.getNoPeminjaman()).append('\n');
        sb.append("Anggota        : ").append(p.getAnggota().getNama())
                .append(" (").append(p.getAnggota().getJenis()).append(")\n");
        sb.append("Tanggal pinjam : ").append(PdfHelper.tgl(p.getTanggal()))
                .append(" | Jatuh tempo: ").append(PdfHelper.tgl(p.getJatuhTempo())).append('\n');
        sb.append("Petugas        : ").append(p.getPetugas().getNama()).append("\n\nDetail:\n");
        for (DetailPeminjaman d : p.getDetails()) {
            sb.append(" - ").append(d.getKoleksi().getKode()).append(" ").append(d.getKoleksi().getJudul())
                    .append(" x").append(d.getJumlah())
                    .append(" | kembali: ").append(PdfHelper.tgl(d.getTglKembali()))
                    .append(" | denda: ").append(PdfHelper.rupiah(d.getDenda())).append('\n');
        }
        sb.append("\nTotal denda: ").append(PdfHelper.rupiah(p.getTotalDenda()));
        areaDetail.setText(sb.toString());
        areaDetail.setCaretPosition(0);
    }

    private void prosesKembali() {
        int baris = tblDaftar.getSelectedRow();
        if (baris < 0 || baris >= daftar.size()) {
            throw new IllegalArgumentException("Pilih transaksi yang akan dikembalikan.");
        }
        String no = daftar.get(baris).getNoPeminjaman();
        LocalDate tgl = Validasi.parseTanggal(txtTglKembali.getText(), "Tanggal kembali");
        if (!Pesan.konfirmasi(this, "Proses pengembalian untuk " + no + " pada " + PdfHelper.tgl(tgl) + "?")) {
            return;
        }
        Peminjaman p = service.kembalikan(no, tgl);
        Pesan.info(this, "Pengembalian berhasil diproses.\nTotal denda: " + PdfHelper.rupiah(p.getTotalDenda()));
        muatDaftar();
        muatMaster();
    }

    private void baris(JPanel p, int y, String label, Component isi) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 6, 3, 6);
        c.gridy = y;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(isi, c);
    }
}