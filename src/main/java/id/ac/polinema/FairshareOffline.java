package id.ac.polinema;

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
        SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));
    }
}
