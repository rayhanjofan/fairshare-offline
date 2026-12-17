package id.ac.polinema.ui;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Perbandingan penyusunan panel filter secara manual lewat kode menggunakan GridLayout
 * (Langkah 3 Jobsheet 14).
 *
 * @author jopan
 */
public class FilterPanelByCodeExample extends JFrame {

    public FilterPanelByCodeExample() {
        setTitle("Filter Panel (By Code - GridLayout)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3, 2, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Filter Audit Kontribusi"));

        panel.add(new JLabel("Status Verifikasi:"));
        panel.add(new JComboBox<>(new String[]{"Semua Status", "Terverifikasi", "Belum Terverifikasi"}));

        panel.add(new JLabel("Catatan Review:"));
        panel.add(new JCheckBox("Hanya yang ada catatan"));

        panel.add(new JLabel("Aksi:"));
        panel.add(new JButton("Terapkan Filter"));

        add(panel);
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new FilterPanelByCodeExample().setVisible(true));
    }
}
