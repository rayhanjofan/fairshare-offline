package id.ac.polinema.ui;

import id.ac.polinema.model.ContributionItem;
import id.ac.polinema.model.User;
import id.ac.polinema.repository.JdbcContributionRepository;
import id.ac.polinema.service.ContributionService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/**
 * Layar utama Audit & Monitoring Kontribusi dengan dukungan CRUD penuh,
 * filter status verifikasi, dan kontrol akses berbasis User.Role.
 *
 * @author jopan
 */
public class ContributionAuditFrame extends JFrame {

    private final User currentUser;
    private final ContributionService service;
    private final List<ContributionItem> displayedItems = new ArrayList<>();

    private JLabel userInfoLabel;
    private JComboBox<String> statusFilterComboBox;
    private JCheckBox reviewNoteCheckBox;
    private JButton applyFilterButton;

    private JTable contributionTable;
    private DefaultTableModel tableModel;

    private JButton addContributionButton;
    private JButton detailButton;
    private JButton verifyButton;
    private JButton rejectButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JLabel summaryLabel;

    public ContributionAuditFrame() {
        this(createDefaultUser(), createDefaultService(), EXIT_ON_CLOSE);
    }

    public ContributionAuditFrame(String username) {
        this(createUserFromUsername(username), createDefaultService(), EXIT_ON_CLOSE);
    }

    public ContributionAuditFrame(ContributionService service) {
        this(createDefaultUser(), service, DISPOSE_ON_CLOSE);
    }

    public ContributionAuditFrame(User currentUser, ContributionService service) {
        this(currentUser, service, DISPOSE_ON_CLOSE);
    }

    private ContributionAuditFrame(User currentUser, ContributionService service, int closeOperation) {
        this.currentUser = (currentUser != null) ? currentUser : createDefaultUser();
        this.service = (service != null) ? service : createDefaultService();
        this.service.seedSampleContributionsIfEmpty();

        initComponents();
        setDefaultCloseOperation(closeOperation);
        configureWindow();
        configureSelectionListener();
        loadContributions();
    }

    private static User createDefaultUser() {
        return new User("USR-DOSEN", "dosen1", "Dosen Pengampu", User.Role.DOSEN);
    }

    private static User createUserFromUsername(String username) {
        if (username == null || username.isBlank()) {
            return createDefaultUser();
        }
        String trimmed = username.trim();
        User.Role role = trimmed.toLowerCase().startsWith("dosen")
                ? User.Role.DOSEN
                : (trimmed.toLowerCase().startsWith("pm") ? User.Role.PM : User.Role.MAHASISWA);
        return new User(trimmed, trimmed, trimmed, role);
    }

    private static ContributionService createDefaultService() {
        ContributionService defaultService = new ContributionService(new JdbcContributionRepository("fairshare.db"));
        defaultService.seedSampleContributionsIfEmpty();
        return defaultService;
    }

    private void initComponents() {
        setTitle("FairShare Offline - Audit & Monitoring Kontribusi");

        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Header + Filter Panel (bagian atas)
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));

        JPanel userBarPanel = new JPanel(new BorderLayout());
        JLabel headingLabel = new JLabel("Audit & Verifikasi Log Kontribusi");
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        userInfoLabel = new JLabel();
        userInfoLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        userInfoLabel.setForeground(Color.DARK_GRAY);
        userBarPanel.add(headingLabel, BorderLayout.WEST);
        userBarPanel.add(userInfoLabel, BorderLayout.EAST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Data Kontribusi"));

        statusFilterComboBox = new JComboBox<>(new DefaultComboBoxModel<>(
                new String[]{"SEMUA", "PENDING", "VERIFIED", "REJECTED"}
        ));
        reviewNoteCheckBox = new JCheckBox("Hanya yang ada catatan review");
        applyFilterButton = new JButton("Terapkan Filter");

        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilterComboBox);
        filterPanel.add(reviewNoteCheckBox);
        filterPanel.add(applyFilterButton);

        topPanel.add(userBarPanel, BorderLayout.NORTH);
        topPanel.add(filterPanel, BorderLayout.CENTER);

        // Tabel Kontribusi (bagian tengah)
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Anggota", "Tugas", "Kategori", "Jam", "Effort Points", "Status", "Catatan Review"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        contributionTable = new JTable(tableModel);
        contributionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contributionTable.setRowHeight(24);
        contributionTable.getColumnModel().getColumn(0).setPreferredWidth(85);
        contributionTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        contributionTable.getColumnModel().getColumn(2).setPreferredWidth(210);
        contributionTable.getColumnModel().getColumn(3).setPreferredWidth(85);
        contributionTable.getColumnModel().getColumn(4).setPreferredWidth(55);
        contributionTable.getColumnModel().getColumn(5).setPreferredWidth(85);
        contributionTable.getColumnModel().getColumn(6).setPreferredWidth(85);
        contributionTable.getColumnModel().getColumn(7).setPreferredWidth(200);

        JScrollPane contributionScrollPane = new JScrollPane(contributionTable);

        // Panel Bawah: tombol aksi + ringkasan total log
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 6));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        addContributionButton = new JButton("Tambah Log");
        detailButton = new JButton("Detail");
        verifyButton = new JButton("Verifikasi");
        rejectButton = new JButton("Tolak");
        deleteButton = new JButton("Hapus");
        refreshButton = new JButton("Refresh");

        buttonsPanel.add(addContributionButton);
        buttonsPanel.add(detailButton);
        buttonsPanel.add(verifyButton);
        buttonsPanel.add(rejectButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(refreshButton);

        summaryLabel = new JLabel("Total Log: 0");

        bottomPanel.add(buttonsPanel, BorderLayout.WEST);
        bottomPanel.add(summaryLabel, BorderLayout.EAST);

        // Event handlers
        applyFilterButton.addActionListener(evt -> loadContributions());
        addContributionButton.addActionListener(this::addContributionButtonActionPerformed);
        detailButton.addActionListener(this::detailButtonActionPerformed);
        verifyButton.addActionListener(this::verifyButtonActionPerformed);
        rejectButton.addActionListener(this::rejectButtonActionPerformed);
        deleteButton.addActionListener(this::deleteButtonActionPerformed);
        refreshButton.addActionListener(this::refreshButtonActionPerformed);

        rootPanel.add(topPanel, BorderLayout.NORTH);
        rootPanel.add(contributionScrollPane, BorderLayout.CENTER);
        rootPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(rootPanel);
        setSize(960, 480);
    }

    private void configureWindow() {
        setTitle("FairShare Desk - Audit Kontribusi [" + currentUser.getFullName() + " | " + currentUser.getRole() + "]");
        userInfoLabel.setText("Aktif: " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        setLocationRelativeTo(null);

        addContributionButton.setMnemonic('T');
        detailButton.setMnemonic('D');
        verifyButton.setMnemonic('V');
        rejectButton.setMnemonic('K');
        deleteButton.setMnemonic('H');
        refreshButton.setMnemonic('R');

        addContributionButton.setToolTipText("Buka dialog untuk menambah log kontribusi baru");
        detailButton.setToolTipText("Lihat detail kontribusi pada baris yang dipilih");
        deleteButton.setToolTipText("Hapus log kontribusi pada baris yang dipilih");
        refreshButton.setToolTipText("Muat ulang seluruh data kontribusi");

        if (canModerate()) {
            verifyButton.setToolTipText("Verifikasi log kontribusi yang dipilih");
            rejectButton.setToolTipText("Tolak log kontribusi yang dipilih dengan catatan wajib");
        } else {
            verifyButton.setToolTipText("Hanya role DOSEN atau PM yang dapat memverifikasi kontribusi");
            rejectButton.setToolTipText("Hanya role DOSEN atau PM yang dapat menolak kontribusi");
        }
    }

    private boolean canModerate() {
        return currentUser.getRole() != User.Role.MAHASISWA;
    }

    private void configureSelectionListener() {
        updateActionButtonsState();
        contributionTable.getSelectionModel().addListSelectionListener(evt -> {
            if (!evt.getValueIsAdjusting()) {
                updateActionButtonsState();
            }
        });
    }

    private void updateActionButtonsState() {
        boolean hasSelection = contributionTable.getSelectedRow() >= 0
                && contributionTable.getSelectedRow() < displayedItems.size();
        detailButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
        verifyButton.setEnabled(hasSelection && canModerate());
        rejectButton.setEnabled(hasSelection && canModerate());
    }

    private void loadContributions() {
        String selectedStatus = (String) statusFilterComboBox.getSelectedItem();
        boolean onlyWithNote = reviewNoteCheckBox.isSelected();

        tableModel.setRowCount(0);
        displayedItems.clear();
        double totalPoints = 0.0;
        int verifiedCount = 0;

        for (ContributionItem item : service.filterContributions(selectedStatus, onlyWithNote)) {
            displayedItems.add(item);
            double points = item.calculatePoints();
            totalPoints += points;
            if (item.isVerified()) {
                verifiedCount++;
            }

            String note = item.getReviewNote() == null ? "" : item.getReviewNote().trim();
            tableModel.addRow(new Object[]{
                item.getId(),
                item.getMemberName(),
                item.getTaskTitle(),
                item.getContributionType(),
                String.format("%.1f", item.getHoursSpent()),
                String.format("%.1f", points),
                item.getVerificationStatus(),
                note.isEmpty() ? "-" : note
            });
        }

        summaryLabel.setText(String.format(
                "Total Log: %d | Terverifikasi: %d | Effort Points: %.1f",
                displayedItems.size(),
                verifiedCount,
                totalPoints
        ));
        updateActionButtonsState();
    }

    private ContributionItem getSelectedContribution() {
        int selectedRow = contributionTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedItems.size()) {
            return null;
        }
        return displayedItems.get(selectedRow);
    }

    private void addContributionButtonActionPerformed(java.awt.event.ActionEvent evt) {
        AddContributionDialog dialog = new AddContributionDialog(this, service);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadContributions();
        }
    }

    private void detailButtonActionPerformed(java.awt.event.ActionEvent evt) {
        ContributionItem item = getSelectedContribution();
        if (item == null) {
            return;
        }
        String note = (item.getReviewNote() == null || item.getReviewNote().isBlank())
                ? "(Tidak ada catatan)"
                : item.getReviewNote();
        String teamInfo = item.getTeamId().isBlank() ? "-" : item.getTeamId();
        String taskInfo = item.getTaskId().isBlank() ? "-" : item.getTaskId();

        String message = String.format(
                "ID Log: %s%nTim: %s | Task ID: %s%nAnggota: %s%nJudul Task: %s%nKategori: %s%nDurasi: %.1f jam%nEffort Points: %.1f%nStatus: %s%nCatatan Review: %s",
                item.getId(),
                teamInfo,
                taskInfo,
                item.getMemberName(),
                item.getTaskTitle(),
                item.getContributionType(),
                item.getHoursSpent(),
                item.calculatePoints(),
                item.getVerificationStatus(),
                note
        );
        JOptionPane.showMessageDialog(this, message, "Detail Kontribusi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void verifyButtonActionPerformed(java.awt.event.ActionEvent evt) {
        if (!canModerate()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Akses ditolak: role MAHASISWA tidak dapat memverifikasi kontribusi.",
                    "Akses Terbatas",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        ContributionItem item = getSelectedContribution();
        if (item == null) {
            return;
        }

        String defaultNote = item.getReviewNote().isBlank() ? "Terverifikasi oleh " + currentUser.getRole() : item.getReviewNote();
        String note = (String) JOptionPane.showInputDialog(
                this,
                "Masukkan catatan review verifikasi untuk \"" + item.getTaskTitle() + "\":",
                "Verifikasi Kontribusi",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                defaultNote
        );
        if (note == null) {
            return;
        }

        service.verifyContribution(item.getId(), note);
        loadContributions();
    }

    private void rejectButtonActionPerformed(java.awt.event.ActionEvent evt) {
        if (!canModerate()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Akses ditolak: role MAHASISWA tidak dapat menolak kontribusi.",
                    "Akses Terbatas",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        ContributionItem item = getSelectedContribution();
        if (item == null) {
            return;
        }

        String note = JOptionPane.showInputDialog(
                this,
                "Masukkan alasan penolakan (wajib diisi) untuk \"" + item.getTaskTitle() + "\":",
                "Tolak Kontribusi",
                JOptionPane.WARNING_MESSAGE
        );
        if (note == null) {
            return;
        }
        if (note.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Catatan review wajib diisi saat menolak log kontribusi.",
                    "Validasi Penolakan",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        service.rejectContribution(item.getId(), note.trim());
        loadContributions();
    }

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {
        ContributionItem item = getSelectedContribution();
        if (item == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("Hapus log kontribusi [%s] \"%s\" oleh %s?",
                        item.getId(), item.getTaskTitle(), item.getMemberName()),
                "Konfirmasi Hapus Log",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        service.deleteContribution(item.getId());
        loadContributions();
    }

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {
        statusFilterComboBox.setSelectedIndex(0);
        reviewNoteCheckBox.setSelected(false);
        loadContributions();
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
        java.awt.EventQueue.invokeLater(() -> new ContributionAuditFrame().setVisible(true));
    }
}
