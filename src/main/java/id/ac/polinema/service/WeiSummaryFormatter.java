package id.ac.polinema.service;

import id.ac.polinema.model.WeiRow;
import id.ac.polinema.model.WorkloadStatus;
import java.util.List;

/** Menyusun teks ringkasan laporan (Single Responsibility: hanya format teks). */
public class WeiSummaryFormatter {

    public String format(List<WeiRow> rows) {
        double points = 0;
        double hours = 0;
        int logs = 0;
        StringBuilder dominant = new StringBuilder();
        StringBuilder attention = new StringBuilder();
        for (WeiRow row : rows) {
            points += row.getPoints();
            hours += row.getTotalHours();
            logs += row.getVerifiedLogs();
            if (row.getStatus() == WorkloadStatus.DOMINAN) {
                dominant.append(String.format("%n - %s (%.1f%%)", row.getMemberName(), row.getSharePercent()));
            } else if (row.getStatus() == WorkloadStatus.PERLU_PERHATIAN) {
                attention.append(String.format("%n - %s (%.1f%%)", row.getMemberName(), row.getSharePercent()));
            }
        }
        return String.format("Anggota ditampilkan: %d%nLog terverifikasi: %d%nTotal jam: %.1f%nTotal poin: %.1f%n"
                + "Dominan: %s%nPerlu perhatian: %s",
                rows.size(), logs, hours, points,
                dominant.length() == 0 ? "tidak ada" : dominant.toString(),
                attention.length() == 0 ? "tidak ada" : attention.toString());
    }
}
