package id.ac.polinema.model;

import java.util.UUID;

/**
 * Abstraksi dasar item kontribusi tim untuk audit dan perhitungan bobot poin.
 * Mendukung relasi tim/task, status verifikasi, dan constructor overloading
 * agar kompatibel dengan modul lama maupun modul audit lanjutan.
 *
 * @author jopan
 */
public abstract class ContributionItem implements Reviewable {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_VERIFIED = "VERIFIED";
    public static final String STATUS_REJECTED = "REJECTED";

    private String id;
    private String teamId;
    private String taskId;
    private String memberName;
    private String taskTitle;
    private double hoursSpent;
    private String reviewNote;
    private String verificationStatus;

    /**
     * Constructor kompatibel dengan Jobsheet 13/14 (default status PENDING).
     */
    public ContributionItem(String memberName, String taskTitle, double hoursSpent, String reviewNote) {
        this(null, "", "", memberName, taskTitle, hoursSpent, reviewNote, STATUS_PENDING);
    }

    /**
     * Constructor lengkap dengan relasi tim, task, dan status verifikasi.
     */
    public ContributionItem(
            String id,
            String teamId,
            String taskId,
            String memberName,
            String taskTitle,
            double hoursSpent,
            String reviewNote,
            String verificationStatus
    ) {
        this.id = (id == null || id.isBlank()) ? generateId() : id.trim();
        this.teamId = teamId == null ? "" : teamId.trim();
        this.taskId = taskId == null ? "" : taskId.trim();
        this.memberName = memberName == null ? "" : memberName.trim();
        this.taskTitle = taskTitle == null ? "" : taskTitle.trim();
        this.hoursSpent = hoursSpent;
        this.reviewNote = reviewNote == null ? "" : reviewNote.trim();
        this.verificationStatus = normalizeStatus(verificationStatus);
    }

    private static String generateId() {
        return "LOG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public static String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return STATUS_PENDING;
        }
        String normalized = status.trim().toUpperCase();
        return switch (normalized) {
            case STATUS_VERIFIED, STATUS_REJECTED, STATUS_PENDING -> normalized;
            default -> throw new IllegalArgumentException("Status verifikasi tidak valid: " + status);
        };
    }

    public abstract double calculatePoints();

    public abstract String getContributionType();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id != null && !id.isBlank()) {
            this.id = id.trim();
        }
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId == null ? "" : teamId.trim();
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId == null ? "" : taskId.trim();
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName == null ? "" : memberName.trim();
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle == null ? "" : taskTitle.trim();
    }

    public double getHoursSpent() {
        return hoursSpent;
    }

    public void setHoursSpent(double hoursSpent) {
        this.hoursSpent = hoursSpent;
    }

    @Override
    public String getReviewNote() {
        return reviewNote;
    }

    public void setReviewNote(String reviewNote) {
        this.reviewNote = reviewNote == null ? "" : reviewNote.trim();
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = normalizeStatus(verificationStatus);
    }

    @Override
    public boolean isVerified() {
        return STATUS_VERIFIED.equalsIgnoreCase(verificationStatus);
    }

    public boolean isRejected() {
        return STATUS_REJECTED.equalsIgnoreCase(verificationStatus);
    }
}
