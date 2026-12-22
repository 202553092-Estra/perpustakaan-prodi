package perpustakaan.view;

import perpustakaan.model.Peminjaman;
import perpustakaan.model.RekapAnggota;
import perpustakaan.service.LaporanService;
import perpustakaan.util.PdfHelper;
import perpustakaan.util.Validasi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class LaporanFrame extends JFrame {

    private final LaporanService service = new LaporanService();

    private final JTextField txtNo = new JTextField(18);
    private final JTextField txtDari = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtSampai = new JTextField(LocalDate.now().toString(), 10);
    private final JButton btnPreviewBukti = new JButton("Preview Bukti");
    private final JButton btnPdfBukti = new JButton("Ekspor PDF Bukti");
    private final JButton btnPreviewRekap = new JButton("Preview Rekap");
    private final JButton btnPdfRekap = new JButton("Ekspor PDF Rekap");
    private final JEditorPane preview = new JEditorPane("text/html", "");

    private Peminjaman bukti;
    private List<RekapAnggota> rekap;
    private LocalDate rekapDari;
    private LocalDate rekapSampai;

    public LaporanFrame() {
        super("Laporan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        JPanel l1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        l1.setBorder(BorderFactory.createTitledBorder("L1 - Bukti Peminjaman"));
        l1.add(new JLabel("No. Peminjaman"));
        l1.add(txtNo);
        l1.add(btnPreviewBukti);
        l1.add(btnPdfBukti);

        JPanel l2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        l2.setBorder(BorderFactory.createTitledBorder("L2 - Rekap Peminjaman per Periode"));
        l2.add(new JLabel("Tanggal awal"));
        l2.add(txtDari);
        l2.add(new JLabel("Tanggal akhir"));
        l2.add(txtSampai);
        l2.add(btnPreviewRekap);
        l2.add(btnPdfRekap);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(l1, BorderLayout.NORTH);
        atas.add(l2, BorderLayout.SOUTH);

        preview.setEditable(false);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(preview), BorderLayout.CENTER);

        btnPreviewBukti.addActionListener(e -> Pesan.jalankan(this, this::previewBukti));
        btnPdfBukti.addActionListener(e -> Pesan.jalankan(this, this::eksporBukti));
        btnPreviewRekap.addActionListener(e -> Pesan.jalankan(this, this::previewRekap));
        btnPdfRekap.addActionListener(e -> Pesan.jalankan(this, this::eksporRekap));
    }

    private void previewBukti() {
        bukti = service.buktiPeminjaman(txtNo.getText());
        preview.setText(PdfHelper.htmlBukti(bukti));
        preview.setCaretPosition(0);
    }

    private void eksporBukti() {
        if (bukti == null) {
            throw new IllegalArgumentException("Lakukan Preview Bukti terlebih dahulu.");
        }
        File berkas = pilihBerkas("bukti-" + bukti.getNoPeminjaman() + ".pdf");
        if (berkas == null) {
            return;
        }
        PdfHelper.eksporBukti(bukti, berkas);
        selesai(berkas);
    }

    private void previewRekap() {
        rekapDari = Validasi.parseTanggal(txtDari.getText(), "Tanggal awal");
        rekapSampai = Validasi.parseTanggal(txtSampai.getText(), "Tanggal akhir");
        rekap = service.rekap(rekapDari, rekapSampai);
        preview.setText(PdfHelper.htmlRekap(rekap, rekapDari, rekapSampai));
        preview.setCaretPosition(0);
    }

    private void eksporRekap() {
        if (rekap == null) {
            throw new IllegalArgumentException("Lakukan Preview Rekap terlebih dahulu.");
        }
        File berkas = pilihBerkas("rekap-" + rekapDari + "_" + rekapSampai + ".pdf");
        if (berkas == null) {
            return;
        }
        PdfHelper.eksporRekap(rekap, rekapDari, rekapSampai, berkas);
        selesai(berkas);
    }

    private File pilihBerkas(String namaDefault) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(namaDefault));
        fc.setFileFilter(new FileNameExtensionFilter("Berkas PDF (*.pdf)", "pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".pdf")) {
            f = new File(f.getParentFile(), f.getName() + ".pdf");
        }
        return f;
    }

    private void selesai(File berkas) {
        Pesan.info(this, "PDF berhasil dibuat:\n" + berkas.getAbsolutePath());
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            try {
                Desktop.getDesktop().open(berkas);
            } catch (IOException e) {
                Pesan.info(this, "File tersimpan, tetapi tidak bisa dibuka otomatis. Buka manual dari lokasi di atas.");
            }
        }
    }
}