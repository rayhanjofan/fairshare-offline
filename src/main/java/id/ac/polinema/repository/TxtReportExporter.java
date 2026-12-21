package id.ac.polinema.repository;

import id.ac.polinema.model.WeiRow;
import java.util.Locale;

/** Ekspor ke teks rata kolom. */
public class TxtReportExporter extends AbstractReportExporter {

    private static final String FORMAT = "%-14s %-18s %8s %8s %8s %8s %8s %8s  %s";

    @Override
    protected String header() {
        return String.format(FORMAT, "Kelompok", "Anggota", "Coding", "Document", "Design", "Jam", "Poin", "Kontr.%", "Status");
    }

    @Override
    protected String formatRow(WeiRow r) {
        return String.format(Locale.US, "%-14s %-18s %8.1f %8.1f %8.1f %8.1f %8.1f %8.1f  %s",
                r.getTeamName(), r.getMemberName(),
                r.getPoints("CODING"), r.getPoints("DOCUMENT"), r.getPoints("DESIGN"),
                r.getTotalHours(), r.getPoints(), r.getSharePercent(), r.getStatus());
    }

    @Override
    public String getExtension() {
        return "txt";
    }
}
