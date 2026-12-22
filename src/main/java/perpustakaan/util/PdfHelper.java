package perpustakaan.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import perpustakaan.model.DetailPeminjaman;
import perpustakaan.model.Koleksi;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.RekapAnggota;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Pembuat laporan: HTML untuk preview di layar dan PDF (OpenPDF) untuk ekspor/cetak. */
public final class PdfHelper {

    private static final Font F_JUDUL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
    private static final Font F_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font F_NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final DateTimeFormatter FMT_TGL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat FMT_RP = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));

    private PdfHelper() {
    }

    // ------------------------------------------------------------------
    // Format
    // ------------------------------------------------------------------
    public static String rupiah(int nilai) {
        return "Rp" + FMT_RP.format(nilai);
    }

    public static String tgl(LocalDate t) {
        return t == null ? "-" : t.format(FMT_TGL);
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ------------------------------------------------------------------
    // PREVIEW HTML
    // ------------------------------------------------------------------
    public static String htmlBukti(Peminjaman p) {
        StringBuilder h = new StringBuilder("<html><body style='font-family:sans-serif'>");
        h.append("<h2 align='center'>PERPUSTAKAAN PRODI SISTEM INFORMASI</h2>");
        h.append("<h3 align='center'>BUKTI PEMINJAMAN</h3><table cellpadding='2'>");
        barisHtml(h, "No. Peminjaman", p.getNoPeminjaman());
        barisHtml(h, "Tanggal Pinjam", tgl(p.getTanggal()));
        barisHtml(h, "Jatuh Tempo", tgl(p.getJatuhTempo()));
        barisHtml(h, "Anggota", p.getAnggota().getNama() + " (" + p.getAnggota().getKode() + ")");
        barisHtml(h, "Jenis Anggota", p.getAnggota().getJenis()
                + " - batas " + p.getAnggota().getBatasPinjam() + " unit, lama "
                + p.getAnggota().getLamaPinjam() + " hari");
        barisHtml(h, "Petugas", p.getPetugas().getNama());
        barisHtml(h, "Status", p.getStatus());
        h.append("</table><br><table border='1' cellpadding='4' cellspacing='0' width='100%'>");
        h.append("<tr bgcolor='#dddddd'><th>No</th><th>Kode</th><th>Judul</th><th>Jenis</th>"
                + "<th>Jml</th><th>Tgl Kembali</th><th>Denda</th></tr>");
        int no = 1;
        for (DetailPeminjaman d : p.getDetails()) {
            Koleksi k = d.getKoleksi();
            h.append("<tr><td align='center'>").append(no++).append("</td><td>").append(esc(k.getKode()))
                    .append("</td><td>").append(esc(k.getJudul())).append("</td><td>").append(k.getJenis())
                    .append("</td><td align='center'>").append(d.getJumlah())
                    .append("</td><td align='center'>").append(tgl(d.getTglKembali()))
                    .append("</td><td align='right'>").append(rupiah(d.getDenda())).append("</td></tr>");
        }
        h.append("</table><p align='right'><b>Total denda: ").append(rupiah(p.getTotalDenda()))
                .append("</b></p></body></html>");
        return h.toString();
    }

    public static String htmlRekap(List<RekapAnggota> data, LocalDate dari, LocalDate sampai) {
        StringBuilder h = new StringBuilder("<html><body style='font-family:sans-serif'>");
        h.append("<h2 align='center'>REKAP PEMINJAMAN PER ANGGOTA</h2>");
        h.append("<p align='center'>Periode ").append(tgl(dari)).append(" s.d. ").append(tgl(sampai)).append("</p>");
        h.append("<table border='1' cellpadding='4' cellspacing='0' width='100%'>");
        h.append("<tr bgcolor='#dddddd'><th>No</th><th>Nama Anggota</th><th>Jenis</th>"
                + "<th>Jumlah Pinjam</th><th>Total Unit</th><th>Total Denda</th></tr>");
        int no = 1;
        int totalDenda = 0;
        for (RekapAnggota r : data) {
            h.append("<tr><td align='center'>").append(no++).append("</td><td>").append(esc(r.getNama()))
                    .append("</td><td>").append(r.getJenis()).append("</td><td align='center'>")
                    .append(r.getJumlahPinjam()).append("</td><td align='center'>").append(r.getTotalUnit())
                    .append("</td><td align='right'>").append(rupiah(r.getTotalDenda())).append("</td></tr>");
            totalDenda += r.getTotalDenda();
        }
        h.append("</table><p align='right'><b>Total denda seluruh anggota: ").append(rupiah(totalDenda))
                .append("</b></p></body></html>");
        return h.toString();
    }

    private static void barisHtml(StringBuilder h, String kunci, String nilai) {
        h.append("<tr><td><b>").append(kunci).append("</b></td><td>: ").append(esc(nilai)).append("</td></tr>");
    }

    // ------------------------------------------------------------------
    // EKSPOR PDF (OpenPDF)
    // ------------------------------------------------------------------
    public static void eksporBukti(Peminjaman p, File berkas) {
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        try (FileOutputStream out = new FileOutputStream(berkas)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(tengah("PERPUSTAKAAN PRODI SISTEM INFORMASI", F_JUDUL));
            doc.add(tengah("BUKTI PEMINJAMAN", F_BOLD));
            doc.add(new Paragraph(" "));

            PdfPTable info = new PdfPTable(new float[]{1.3f, 3f});
            info.setWidthPercentage(100);
            barisInfo(info, "No. Peminjaman", p.getNoPeminjaman());
            barisInfo(info, "Tanggal Pinjam", tgl(p.getTanggal()));
            barisInfo(info, "Jatuh Tempo", tgl(p.getJatuhTempo()));
            barisInfo(info, "Anggota", p.getAnggota().getNama() + " (" + p.getAnggota().getKode() + ")");
            barisInfo(info, "Jenis Anggota", p.getAnggota().getJenis());
            barisInfo(info, "Petugas", p.getPetugas().getNama());
            barisInfo(info, "Status", p.getStatus());
            doc.add(info);
            doc.add(new Paragraph(" "));

            PdfPTable tbl = new PdfPTable(new float[]{0.6f, 1.2f, 3.4f, 1.3f, 0.9f, 1.6f, 1.6f});
            tbl.setWidthPercentage(100);
            for (String judul : new String[]{"No", "Kode", "Judul", "Jenis", "Jml", "Tgl Kembali", "Denda"}) {
                tbl.addCell(kepala(judul));
            }
            int no = 1;
            for (DetailPeminjaman d : p.getDetails()) {
                Koleksi k = d.getKoleksi();
                tbl.addCell(sel(String.valueOf(no++), Element.ALIGN_CENTER));
                tbl.addCell(sel(k.getKode(), Element.ALIGN_LEFT));
                tbl.addCell(sel(k.getJudul(), Element.ALIGN_LEFT));
                tbl.addCell(sel(k.getJenis(), Element.ALIGN_LEFT));
                tbl.addCell(sel(String.valueOf(d.getJumlah()), Element.ALIGN_CENTER));
                tbl.addCell(sel(tgl(d.getTglKembali()), Element.ALIGN_CENTER));
                tbl.addCell(sel(rupiah(d.getDenda()), Element.ALIGN_RIGHT));
            }
            doc.add(tbl);

            Paragraph total = new Paragraph("Total denda: " + rupiah(p.getTotalDenda()), F_BOLD);
            total.setAlignment(Element.ALIGN_RIGHT);
            total.setSpacingBefore(8);
            doc.add(total);

            Paragraph ttd = new Paragraph("\n\nPetugas,\n\n\n\n( " + p.getPetugas().getNama() + " )", F_NORMAL);
            ttd.setAlignment(Element.ALIGN_RIGHT);
            doc.add(ttd);
            doc.close();
        } catch (DocumentException | IOException e) {
            throw new AppException("Gagal membuat file PDF: " + e.getMessage(), e);
        }
    }

    public static void eksporRekap(List<RekapAnggota> data, LocalDate dari, LocalDate sampai, File berkas) {
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        try (FileOutputStream out = new FileOutputStream(berkas)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(tengah("REKAP PEMINJAMAN PER ANGGOTA", F_JUDUL));
            doc.add(tengah("Periode " + tgl(dari) + " s.d. " + tgl(sampai), F_NORMAL));
            doc.add(new Paragraph(" "));

            PdfPTable tbl = new PdfPTable(new float[]{0.6f, 3.2f, 1.5f, 1.4f, 1.2f, 1.8f});
            tbl.setWidthPercentage(100);
            for (String judul : new String[]{"No", "Nama Anggota", "Jenis", "Jml Pinjam", "Total Unit", "Total Denda"}) {
                tbl.addCell(kepala(judul));
            }
            int no = 1;
            int totalDenda = 0;
            for (RekapAnggota r : data) {
                tbl.addCell(sel(String.valueOf(no++), Element.ALIGN_CENTER));
                tbl.addCell(sel(r.getNama(), Element.ALIGN_LEFT));
                tbl.addCell(sel(r.getJenis(), Element.ALIGN_LEFT));
                tbl.addCell(sel(String.valueOf(r.getJumlahPinjam()), Element.ALIGN_CENTER));
                tbl.addCell(sel(String.valueOf(r.getTotalUnit()), Element.ALIGN_CENTER));
                tbl.addCell(sel(rupiah(r.getTotalDenda()), Element.ALIGN_RIGHT));
                totalDenda += r.getTotalDenda();
            }
            doc.add(tbl);
            Paragraph total = new Paragraph("Total denda seluruh anggota: " + rupiah(totalDenda), F_BOLD);
            total.setAlignment(Element.ALIGN_RIGHT);
            total.setSpacingBefore(8);
            doc.add(total);
            doc.close();
        } catch (DocumentException | IOException e) {
            throw new AppException("Gagal membuat file PDF: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------
    // Helper PDF
    // ------------------------------------------------------------------
    private static Paragraph tengah(String teks, Font font) {
        Paragraph pr = new Paragraph(teks, font);
        pr.setAlignment(Element.ALIGN_CENTER);
        return pr;
    }

    private static void barisInfo(PdfPTable t, String kunci, String nilai) {
        PdfPCell a = new PdfPCell(new Phrase(kunci, F_BOLD));
        a.setBorder(Rectangle.NO_BORDER);
        PdfPCell b = new PdfPCell(new Phrase(": " + nilai, F_NORMAL));
        b.setBorder(Rectangle.NO_BORDER);
        t.addCell(a);
        t.addCell(b);
    }

    private static PdfPCell kepala(String teks) {
        PdfPCell c = new PdfPCell(new Phrase(teks, F_BOLD));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setBackgroundColor(Color.LIGHT_GRAY);
        c.setPadding(4);
        return c;
    }

    private static PdfPCell sel(String teks, int rata) {
        PdfPCell c = new PdfPCell(new Phrase(teks, F_NORMAL));
        c.setHorizontalAlignment(rata);
        c.setPadding(4);
        return c;
    }
}