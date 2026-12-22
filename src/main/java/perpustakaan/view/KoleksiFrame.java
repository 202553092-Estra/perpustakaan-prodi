package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import perpustakaan.model.Koleksi;
import perpustakaan.service.KoleksiService;
import perpustakaan.util.Validasi;

public class KoleksiFrame extends JFrame {

    private final KoleksiService service = new KoleksiService();

    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"BUKU", "SKRIPSI"});
    private final JTextField txtKode = new JTextField(22);
    private final JTextField txtJudul = new JTextField(22);
    private final JTextField txtStok = new JTextField(22);

    private final JTextField txtCari = new JTextField(16);
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[]{"SEMUA", "BUKU", "SKRIPSI"});

    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersih = new JButton("Bersihkan");
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnReset = new JButton("Reset");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Jenis", "Kode", "Judul", "Stok"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private List<Koleksi> data = new ArrayList<>();
    private int idTerpilih = 0;

    public KoleksiFrame() {
        super("Data Koleksi");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(950, 580);
        setLocationRelativeTo(null);
        susunTampilan();
        pasangAksi();
        Pesan.jalankan(this, this::muat);
    }

    private void susunTampilan() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Koleksi"));
        baris(form, 0, new JLabel("Jenis"), cbJenis);
        baris(form, 1, new JLabel("Kode"), txtKode);
        baris(form, 2, new JLabel("Judul"), txtJudul);
        baris(form, 3, new JLabel("Stok"), txtStok);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari (kode/judul):"));
        cari.add(txtCari);
        cari.add(new JLabel("Jenis:"));
        cari.add(cbFilter);
        cari.add(btnCari);
        cari.add(btnReset);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
    }

    private void pasangAksi() {
        btnSimpan.addActionListener(e -> Pesan.jalankan(this, this::simpan));
        btnUbah.addActionListener(e -> Pesan.jalankan(this, this::ubah));
        btnHapus.addActionListener(e -> Pesan.jalankan(this, this::hapus));
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> Pesan.jalankan(this, this::muat));
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            cbFilter.setSelectedIndex(0);
            Pesan.jalankan(this, this::muat);
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    private Koleksi dariForm(int id) {
        int stok = Validasi.parseInt(txtStok.getText(), "Stok");
        return service.buat(id, (String) cbJenis.getSelectedItem(),
                txtKode.getText(), txtJudul.getText(), stok);
    }

    private void simpan() {
        service.simpan(dariForm(0));
        Pesan.info(this, "Data koleksi berhasil disimpan.");
        bersihkan();
        muat();
    }

    private void ubah() {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu.");
        }
        service.ubah(dariForm(idTerpilih));
        Pesan.info(this, "Data koleksi berhasil diubah.");
        bersihkan();
        muat();
    }

    private void hapus() {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu.");
        }
        if (!Pesan.konfirmasi(this, "Hapus koleksi terpilih?")) {
            return;
        }
        service.hapus(idTerpilih);
        Pesan.info(this, "Data koleksi berhasil dihapus.");
        bersihkan();
        muat();
    }

    private void muat() {
        String kata = txtCari.getText();
        String filter = (String) cbFilter.getSelectedItem();
        data = "SEMUA".equals(filter) ? service.cari(kata) : service.cari(kata, filter);
        model.setRowCount(0);
        for (Koleksi k : data) {
            model.addRow(new Object[]{k.getId(), k.getJenis(), k.getKode(), k.getJudul(), k.getStok()});
        }
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= data.size()) {
            return;
        }
        Koleksi k = data.get(baris);
        idTerpilih = k.getId();
        cbJenis.setSelectedItem(k.getJenis());
        txtKode.setText(k.getKode());
        txtJudul.setText(k.getJudul());
        txtStok.setText(String.valueOf(k.getStok()));
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtKode.setText("");
        txtJudul.setText("");
        txtStok.setText("");
        cbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }

    private void baris(JPanel p, int y, Component label, Component isi) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 6, 3, 6);
        c.gridy = y;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        p.add(label, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(isi, c);
    }
}