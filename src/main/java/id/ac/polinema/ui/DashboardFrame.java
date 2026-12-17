package id.ac.polinema.ui;

import id.ac.polinema.FairShareService;
import id.ac.polinema.model.CodingContribution;
import id.ac.polinema.model.ContributionItem;
import id.ac.polinema.repository.InMemoryContributionRepository;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/**
 * Hub navigasi dan ringkasan statistik tim untuk FairShare Desk
 * dengan tampilan standar Java Swing.
 *
 * @author jopan
 */
public class DashboardFrame extends JFrame {

    private final FairShareService service;

    private JLabel totalLogsValueLabel;
    private JLabel totalPointsValueLabel;
    private JLabel verifiedLogsValueLabel;

    private JButton auditButton;
    private JButton teamButton;
    private JButton taskButton;
    private JButton weiReportButton;

    private JButton refreshButton;
    private JButton addContributionButton;

    public DashboardFrame() {
        this(createDefaultService());
    }

    public DashboardFrame(FairShareService service) {
        this.service = Objects.requireNonNull(service, "FairShareService must not be null");
        initComponents();
        configureWindow();
        refreshStatistics();
    }

    private static FairShareService createDefaultService() {
        FairShareService defaultService = new FairShareService(new InMemoryContributionRepository());
        defaultService.recordContribution(new CodingContribution(
                "Rayhan Jofan", "Integrasi Login OAuth", 4.5, "Terverifikasi PM - kode rapi"
        ));
        defaultService.recordContribution(new CodingContribution(
                "Nadia Putri", "Desain Skema Tabel Audit", 3.0, "Sesuai spesifikasi ERD"
        ));
        defaultService.recordContribution(new CodingContribution(
                "Rian Pratama", "Refactor Repository In-Memory", 2.5, ""
        ));
        defaultService.recordContribution(new CodingContribution(
                "Sari Dewi", "Validasi Input Form Dialog", 3.5, ""
        ));
        return defaultService;
    }

    private void initComponents() {
        setTitle("FairShare Desk — Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel rootPanel = new JPanel(new BorderLayout(12, 12));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("FairShare Desk — Dashboard");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel subtitleLabel = new JLabel("Ringkasan statistik kontribusi tim dan navigasi modul FairShare Offline.");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitleLabel.setForeground(Color.DARK_GRAY);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitleLabel);

        // Konten Tengah: 3 Kartu Statistik + Deretan Tombol Navigasi
        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        totalLogsValueLabel = new JLabel("0", SwingConstants.CENTER);
        totalPointsValueLabel = new JLabel("0.0", SwingConstants.CENTER);
        verifiedLogsValueLabel = new JLabel("0", SwingConstants.CENTER);

        cardsPanel.add(createStatCard("Total Log Kontribusi", totalLogsValueLabel, "Jumlah seluruh log tercatat"));
        cardsPanel.add(createStatCard("Total Effort Points", totalPointsValueLabel, "Akumulasi poin kontribusi"));
        cardsPanel.add(createStatCard("Log Terverifikasi", verifiedLogsValueLabel, "Log dengan catatan review PM"));

        JPanel navPanel = new JPanel(new GridLayout(1, 4, 8, 0));
        navPanel.setBorder(BorderFactory.createTitledBorder("Navigasi Modul"));

        auditButton = new JButton("Audit Kontribusi");
        teamButton = new JButton("Tim & Anggota");
        taskButton = new JButton("Tugas & Milestone");
        weiReportButton = new JButton("Laporan WEI");

        navPanel.add(auditButton);
        navPanel.add(teamButton);
        navPanel.add(taskButton);
        navPanel.add(weiReportButton);

        centerPanel.add(cardsPanel, BorderLayout.CENTER);
        centerPanel.add(navPanel, BorderLayout.SOUTH);

        // Bagian Bawah: Refresh Data & Tambah Kontribusi
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        refreshButton = new JButton("Refresh Data");
        addContributionButton = new JButton("Tambah Kontribusi");

        bottomPanel.add(refreshButton);
        bottomPanel.add(addContributionButton);

        // Event Listeners
        auditButton.addActionListener(evt -> openAuditFrame());
        teamButton.addActionListener(evt -> showModuleInProgress("Tim & Anggota", "feat/team-management"));
        taskButton.addActionListener(evt -> showModuleInProgress("Tugas & Milestone", "feat/task-management"));
        weiReportButton.addActionListener(evt -> showModuleInProgress("Laporan WEI", "feat/login-wei-report"));
        refreshButton.addActionListener(evt -> refreshStatistics());
        addContributionButton.addActionListener(this::addContributionButtonActionPerformed);

        rootPanel.add(headerPanel, BorderLayout.NORTH);
        rootPanel.add(centerPanel, BorderLayout.CENTER);
        rootPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(rootPanel);
        pack();
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String description) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(Color.BLACK);

        JLabel descLabel = new JLabel(description, SwingConstants.CENTER);
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        descLabel.setForeground(Color.DARK_GRAY);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(descLabel, BorderLayout.SOUTH);
        return card;
    }

    private void configureWindow() {
        setMinimumSize(new Dimension(700, 320));
        setLocationRelativeTo(null);
        refreshButton.setMnemonic('R');
        addContributionButton.setMnemonic('T');
    }

    public final void refreshStatistics() {
        int totalLogs = 0;
        double totalPoints = 0.0;
        int verifiedLogs = 0;

        for (ContributionItem item : service.getAllContributions()) {
            totalLogs++;
            totalPoints += item.calculatePoints();
            if (item.isVerified()) {
                verifiedLogs++;
            }
        }

        totalLogsValueLabel.setText(String.valueOf(totalLogs));
        totalPointsValueLabel.setText(String.format("%.1f", totalPoints));
        verifiedLogsValueLabel.setText(String.valueOf(verifiedLogs));
    }

    private void openAuditFrame() {
        ContributionAuditFrame auditFrame = new ContributionAuditFrame(service);
        auditFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refreshStatistics();
            }
        });
        auditFrame.setVisible(true);
    }

    private void showModuleInProgress(String moduleName, String branchName) {
        JOptionPane.showMessageDialog(
                this,
                "Modul " + moduleName + " sedang dikerjakan pada branch " + branchName + ".",
                "Modul Dalam Pengembangan",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void addContributionButtonActionPerformed(java.awt.event.ActionEvent evt) {
        AddContributionDialog dialog = new AddContributionDialog(this, service);
        dialog.setVisible(true);
        refreshStatistics();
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
        java.awt.EventQueue.invokeLater(() -> new DashboardFrame().setVisible(true));
    }
}
