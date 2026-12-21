package id.ac.polinema.model;

/**
 * Kontribusi kategori dokumentasi dengan bobot 1.0x jam kerja.
 *
 * @author jopan
 */
public class DocumentContribution extends ContributionItem {

    public static final String TYPE = "DOCUMENT";
    public static final double WEIGHT = 1.0;

    public DocumentContribution(String memberName, String taskTitle, double hoursSpent, String reviewNote) {
        super(memberName, taskTitle, hoursSpent, reviewNote);
    }

    public DocumentContribution(
            String id,
            String teamId,
            String taskId,
            String memberName,
            String taskTitle,
            double hoursSpent,
            String reviewNote,
            String verificationStatus
    ) {
        super(id, teamId, taskId, memberName, taskTitle, hoursSpent, reviewNote, verificationStatus);
    }

    @Override
    public double calculatePoints() {
        return getHoursSpent() * WEIGHT;
    }

    @Override
    public String getContributionType() {
        return TYPE;
    }
}
