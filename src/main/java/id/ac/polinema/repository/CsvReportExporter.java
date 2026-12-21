package id.ac.polinema.repository;

import id.ac.polinema.model.WeiRow;
import java.util.Locale;

/** Ekspor ke CSV. */
public class CsvReportExporter extends AbstractReportExporter {

    @Override
    protected String header() {
        return "Kelompok,Anggota,Coding,Document,Design,Total Jam,Total Poin,Kontribusi (%),Status";
    }

    @Override
    protected String formatRow(WeiRow r) {
        return String.format(Locale.US, "%s,%s,%.1f,%.1f,%.1f,%.1f,%.1f,%.1f,%s",
                escape(r.getTeamName()), escape(r.getMemberName()),
                r.getPoints("CODING"), r.getPoints("DOCUMENT"), r.getPoints("DESIGN"),
                r.getTotalHours(), r.getPoints(), r.getSharePercent(), escape(r.getStatus().toString()));
    }

    @Override
    public String getExtension() {
        return "csv";
    }

    private String escape(String value) {
        // Cegah teks dibaca sebagai rumus saat dibuka di spreadsheet.
        String safe = value.matches("^[=+\\-@].*") ? "'" + value : value;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
