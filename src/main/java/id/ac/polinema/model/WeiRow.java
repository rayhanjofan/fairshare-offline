package id.ac.polinema.model;

import java.util.Map;

/**
 * Satu baris laporan WEI: rekap log TERVERIFIKASI satu anggota.
 * Immutable (enkapsulasi): semua field private final, hanya ada getter.
 */
public class WeiRow {

    private final String teamId;
    private final String teamName;
    private final String memberName;
    private final Map<String, Double> pointsByCategory;
    private final double totalHours;
    private final int verifiedLogs;
    private final double sharePercent;
    private final WorkloadStatus status;

    public WeiRow(String teamId, String teamName, String memberName,
            Map<String, Double> pointsByCategory, double totalHours, int verifiedLogs,
            double sharePercent, WorkloadStatus status) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.memberName = memberName;
        this.pointsByCategory = Map.copyOf(pointsByCategory);
        this.totalHours = totalHours;
        this.verifiedLogs = verifiedLogs;
        this.sharePercent = sharePercent;
        this.status = status;
    }

    public String getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public String getMemberName() { return memberName; }
    public double getTotalHours() { return totalHours; }
    public int getVerifiedLogs() { return verifiedLogs; }
    public double getSharePercent() { return sharePercent; }
    public WorkloadStatus getStatus() { return status; }

    /** OVERLOADING: poin pada satu kategori (CODING / DOCUMENT / DESIGN). */
    public double getPoints(String category) {
        return pointsByCategory.getOrDefault(category, 0.0);
    }

    /** OVERLOADING: total poin semua kategori. */
    public double getPoints() {
        return pointsByCategory.values().stream().mapToDouble(Double::doubleValue).sum();
    }
}
