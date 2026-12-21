package id.ac.polinema;

import id.ac.polinema.config.DatabaseConfig;
import id.ac.polinema.model.User;
import id.ac.polinema.repository.ContributionRepository;
import id.ac.polinema.repository.JdbcContributionRepository;
import id.ac.polinema.repository.PostgresContributionRepository;
import id.ac.polinema.service.ContributionService;
import id.ac.polinema.ui.DashboardFrame;
import javax.sql.DataSource;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point utama aplikasi FairShare Offline.
 * Menghubungkan aplikasi ke PostgreSQL lokal (fairshare_local) apabila db.properties tersedia
 * dan koneksi berhasil, atau fallback otomatis ke SQLite lokal (fairshare.db).
 *
 * @author jopan
 */
public class FairshareOffline {

    public static ContributionService initializeContributionService() {
        ContributionRepository repository = createContributionRepository();
        ContributionService service = new ContributionService(repository);
        if (repository instanceof PostgresContributionRepository pgRepo) {
            pgRepo.ensureSampleParentReferencesExist();
        }
        service.seedSampleContributionsIfEmpty();
        return service;
    }

    public static ContributionRepository createContributionRepository() {
        if (!DatabaseConfig.hasPropertiesFile()) {
            System.out.println("[DB] File db.properties tidak ditemukan. Fallback ke SQLite lokal (fairshare.db).");
            return new JdbcContributionRepository("fairshare.db");
        }
        try {
            DataSource dataSource = DatabaseConfig.createPostgresDataSource();
            DatabaseConfig.verifyConnection(dataSource);
            System.out.println("[DB] Menggunakan PostgreSQL lokal (fairshare_local)");
            return new PostgresContributionRepository(dataSource);
        } catch (Exception e) {
            System.err.println("[DB] Koneksi PostgreSQL gagal: " + e.getMessage());
            System.err.println("[DB] Fallback ke SQLite lokal (fairshare.db).");
            return new JdbcContributionRepository("fairshare.db");
        }
    }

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

        ContributionService service = initializeContributionService();
        SwingUtilities.invokeLater(() -> {
            User demoDosen = new User("USR-01", "dosen1", "Dr. Andi Wijaya", User.Role.DOSEN);
            new DashboardFrame(demoDosen, service).setVisible(true);
        });
    }
}
