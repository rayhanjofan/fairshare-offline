package id.ac.polinema.model;

/**
 * Kontribusi kategori desain UI/UX atau sistem dengan bobot 1.2x jam kerja.
 *
 * @author jopan
 */
public class DesignContribution extends ContributionItem {

    public static final String TYPE = "DESIGN";
    public static final double WEIGHT = 1.2;

    public DesignContribution(String memberName, String taskTitle, double hoursSpent, String reviewNote) {
        super(memberName, taskTitle, hoursSpent, reviewNote);
    }

    public DesignContribution(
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
