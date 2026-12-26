package id.ac.polinema;

import id.ac.polinema.config.DatabaseConfig;
import id.ac.polinema.model.User;
import id.ac.polinema.repository.ContributionRepository;
import id.ac.polinema.repository.JdbcContributionRepository;
import id.ac.polinema.repository.JdbcMemberRepository;
import id.ac.polinema.repository.JdbcTaskRepository;
import id.ac.polinema.repository.JdbcTeamRepository;
import id.ac.polinema.repository.JdbcUserRepository;
import id.ac.polinema.repository.PostgresContributionRepository;
import id.ac.polinema.repository.PostgresUserRepository;
import id.ac.polinema.repository.UserRepository;
import id.ac.polinema.service.AuthService;
import id.ac.polinema.service.ContributionService;
import id.ac.polinema.ui.DashboardFrame;
import id.ac.polinema.ui.LoginFrame;
import javax.sql.DataSource;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point utama aplikasi FairShare Offline.
 * Menginisialisasi PostgreSQL lokal (fairshare_local) apabila db.properties valid
 * atau fallback otomatis ke SQLite lokal (fairshare.db), lalu meluncurkan LoginFrame.
 *
 * @author jopan
 */
public class FairshareOffline {

    public static final class AppContext {
        private final ContributionService contributionService;
        private final UserRepository userRepository;
        private final boolean postgresActive;

        public AppContext(
                ContributionService contributionService,
                UserRepository userRepository,
                boolean postgresActive
        ) {
            this.contributionService = contributionService;
            this.userRepository = userRepository;
            this.postgresActive = postgresActive;
        }

        public ContributionService getContributionService() {
            return contributionService;
        }

        public UserRepository getUserRepository() {
            return userRepository;
        }

        public boolean isPostgresActive() {
            return postgresActive;
        }
    }

    public static AppContext initializeAppContext() {
        ContributionRepository contributionRepo;
        UserRepository userRepo;
        boolean postgresActive = false;

        if (!DatabaseConfig.hasPropertiesFile()) {
            System.out.println("[DB] File db.properties tidak ditemukan. Fallback ke SQLite lokal (fairshare.db).");
            contributionRepo = new JdbcContributionRepository("fairshare.db");
            userRepo = new JdbcUserRepository("fairshare.db");
        } else {
            try {
                DataSource dataSource = DatabaseConfig.createPostgresDataSource();
                DatabaseConfig.verifyConnection(dataSource);
                System.out.println("[DB] Menggunakan PostgreSQL lokal (fairshare_local)");

                PostgresContributionRepository pgContributionRepo = new PostgresContributionRepository(dataSource);
                pgContributionRepo.ensureSampleParentReferencesExist();
                contributionRepo = pgContributionRepo;

                PostgresUserRepository pgUserRepo = new PostgresUserRepository(dataSource);
                pgUserRepo.seedDefaultUsers();
                userRepo = pgUserRepo;

                postgresActive = true;
            } catch (Exception e) {
                System.err.println("[DB] Koneksi PostgreSQL gagal: " + e.getMessage());
                System.err.println("[DB] Fallback ke SQLite lokal (fairshare.db).");
                contributionRepo = new JdbcContributionRepository("fairshare.db");
                userRepo = new JdbcUserRepository("fairshare.db");
            }
        }

        ContributionService contributionService;
        if (postgresActive) {
            // Modul Tim & Tugas memakai SQLite; mode PostgreSQL tetap memakai data referensi bawaannya.
            contributionService = new ContributionService(contributionRepo);
        } else {
            // Satu sumber data: dropdown kontribusi & laporan WEI membaca tim/anggota/task asli.
            contributionService = new ContributionService(
                    contributionRepo,
                    new JdbcTeamRepository("fairshare.db"),
                    new JdbcMemberRepository("fairshare.db"),
                    new JdbcTaskRepository("fairshare.db")
            );
            contributionService.seedAcademicDataIfEmpty();
        }
        contributionService.seedSampleContributionsIfEmpty();
        return new AppContext(contributionService, userRepo, postgresActive);
    }

    public static ContributionService initializeContributionService() {
        return initializeAppContext().getContributionService();
    }

    public static void showLogin(AppContext context) {
        AuthService authService = new AuthService(context.getUserRepository());
        LoginFrame loginFrame = new LoginFrame(
                authService,
                context.getUserRepository(),
                user -> showDashboard(user, context)
        );
        loginFrame.setVisible(true);
    }

    private static void showDashboard(User user, AppContext context) {
        DashboardFrame dashboard = new DashboardFrame(
                user,
                context.getContributionService(),
                () -> showLogin(context)
        );
        dashboard.setVisible(true);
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

        AppContext context = initializeAppContext();
        SwingUtilities.invokeLater(() -> showLogin(context));
    }
}
