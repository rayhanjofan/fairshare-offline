package id.ac.polinema.model;

/**
 * Kontribusi kategori pemrograman/coding dengan bobot 1.5x jam kerja.
 *
 * @author jopan
 */
public class CodingContribution extends ContributionItem {

    public static final String TYPE = "CODING";
    public static final double WEIGHT = 1.5;

    public CodingContribution(String memberName, String taskTitle, double hoursSpent, String reviewNote) {
        super(memberName, taskTitle, hoursSpent, reviewNote);
    }

    public CodingContribution(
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
