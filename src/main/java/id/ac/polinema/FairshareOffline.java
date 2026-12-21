package id.ac.polinema;

import id.ac.polinema.model.User;
import id.ac.polinema.repository.JdbcContributionRepository;
import id.ac.polinema.service.ContributionService;
import id.ac.polinema.ui.DashboardFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point utama aplikasi FairShare Offline.
 *
 * @author jopan
 */
public class FairshareOffline {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            ContributionService service = new ContributionService(new JdbcContributionRepository("fairshare.db"));
            service.seedSampleContributionsIfEmpty();
            User demoDosen = new User("USR-01", "dosen1", "Dr. Andi Wijaya", User.Role.DOSEN);
            new DashboardFrame(demoDosen, service).setVisible(true);
        });
    }
}
