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

import perpustakaan.model.Anggota;
import perpustakaan.service.AnggotaService;

public class AnggotaFrame extends JFrame {

    private final AnggotaService service = new AnggotaService();

    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"MAHASISWA", "DOSEN"});
    private final JTextField txtNama = new JTextField(22);
    private final JTextField txtNoHp = new JTextField(22);
    private final JLabel lblKode = new JLabel("NIM");
    private final JTextField txtKode = new JTextField(22);
    private final JLabel lblAfiliasi = new JLabel("Prodi");
    private final JTextField txtAfiliasi = new JTextField(22);

    private final JTextField txtCari = new JTextField(16);
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[]{"SEMUA", "MAHASISWA", "DOSEN"});

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Jenis", "NIM/NIDN", "Nama", "No HP", "Prodi/Unit"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private List<Anggota> data = new ArrayList<>();
    private int idTerpilih = 0;

    public AnggotaFrame() {
        super("Data Anggota");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        susunTampilan();
        pasangAksi();
        Pesan.jalankan(this, this::muat);
    }

    private void susunTampilan() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Anggota"));
        baris(form, 0, new JLabel("Jenis"), cbJenis);
        baris(form, 1, new JLabel("Nama"), txtNama);
        baris(form, 2, new JLabel("No HP"), txtNoHp);
        baris(form, 3, lblKode, txtKode);
        baris(form, 4, lblAfiliasi, txtAfiliasi);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari (nama/NIM/NIDN):"));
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

    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersih = new JButton("Bersihkan");
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnReset = new JButton("Reset");

    private void pasangAksi() {
        cbJenis.addActionListener(e -> {
            boolean mhs = "MAHASISWA".equals(cbJenis.getSelectedItem());
            lblKode.setText(mhs ? "NIM" : "NIDN");
            lblAfiliasi.setText(mhs ? "Prodi" : "Unit");
        });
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

    private void simpan() {
        Anggota a = service.buat(0, jenis(), txtNama.getText(), txtNoHp.getText(),
                txtKode.getText(), txtAfiliasi.getText());
        service.simpan(a);
        Pesan.info(this, "Data anggota berhasil disimpan.");
        bersihkan();
        muat();
    }

    private void ubah() {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu.");
        }
        Anggota a = service.buat(idTerpilih, jenis(), txtNama.getText(), txtNoHp.getText(),
                txtKode.getText(), txtAfiliasi.getText());
        service.ubah(a);
        Pesan.info(this, "Data anggota berhasil diubah.");
        bersihkan();
        muat();
    }

    private void hapus() {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu.");
        }
        if (!Pesan.konfirmasi(this, "Hapus anggota terpilih?")) {
            return;
        }
        service.hapus(idTerpilih);
        Pesan.info(this, "Data anggota berhasil dihapus.");
        bersihkan();
        muat();
    }

    /** Memakai kedua overloading service: cari(keyword) dan cari(keyword, jenis). */
    private void muat() {
        String kata = txtCari.getText();
        String filter = (String) cbFilter.getSelectedItem();
        data = "SEMUA".equals(filter) ? service.cari(kata) : service.cari(kata, filter);
        model.setRowCount(0);
        for (Anggota a : data) {
            model.addRow(new Object[]{a.getId(), a.getJenis(), a.getKode(), a.getNama(),
                    a.getNoHp(), a.getAfiliasi()});
        }
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= data.size()) {
            return;
        }
        Anggota a = data.get(baris);
        idTerpilih = a.getId();
        cbJenis.setSelectedItem(a.getJenis());
        txtNama.setText(a.getNama());
        txtNoHp.setText(a.getNoHp());
        txtKode.setText(a.getKode());
        txtAfiliasi.setText(a.getAfiliasi());
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtNama.setText("");
        txtNoHp.setText("");
        txtKode.setText("");
        txtAfiliasi.setText("");
        cbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }

    private String jenis() {
        return (String) cbJenis.getSelectedItem();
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