package id.ac.polinema.ui;

import id.ac.polinema.FairShareService;
import id.ac.polinema.model.CodingContribution;
import id.ac.polinema.model.ContributionItem;
import id.ac.polinema.repository.JdbcContributionRepository;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
import javax.swing.table.DefaultTableModel;

/**
 * Layar utama Audit & Monitoring Kontribusi untuk Jobsheet 14.
 *
 * @author jopan
 */
public class ContributionAuditFrame extends JFrame {

    private final FairShareService service;
    private final List<ContributionItem> displayedItems = new ArrayList<>();

    private JComboBox<String> statusFilterComboBox;
    private JCheckBox reviewNoteCheckBox;
    private JButton applyFilterButton;

    private JScrollPane contributionScrollPane;
    private JTable contributionTable;
    private DefaultTableModel tableModel;

    private JButton addContributionButton;
    private JButton detailButton;
    private JButton refreshButton;
    private JLabel totalLogLabel;

    public ContributionAuditFrame() {
        this(null, null, EXIT_ON_CLOSE);
    }

    public ContributionAuditFrame(String username) {
        this(null, username, EXIT_ON_CLOSE);
    }

    public ContributionAuditFrame(FairShareService service) {
        this(service, null, DISPOSE_ON_CLOSE);
    }

    private ContributionAuditFrame(FairShareService service, String username, int closeOperation) {
        this.service = (service != null)
                ? service
                : new FairShareService(new JdbcContributionRepository("fairshare.db"));
        initComponents();
        setDefaultCloseOperation(closeOperation);
        configureWindow(username);
        seedSampleContributionsIfEmpty();
        loadContributions();
        configureSelectionListener();
    }

    private void initComponents() {
        setTitle("FairShare Offline - Audit & Monitoring Kontribusi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Panel Filter (bagian atas)
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Data Kontribusi"));

        statusFilterComboBox = new JComboBox<>(new DefaultComboBoxModel<>(
                new String[]{"Semua Status", "Terverifikasi", "Belum Terverifikasi"}
        ));
        reviewNoteCheckBox = new JCheckBox("Hanya yang ada catatan review");
        applyFilterButton = new JButton("Terapkan Filter");

        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilterComboBox);
        filterPanel.add(reviewNoteCheckBox);
        filterPanel.add(applyFilterButton);

        // Tabel Kontribusi (bagian tengah)
        tableModel = new DefaultTableModel(
                new Object[]{"Anggota", "Judul Task", "Jam", "Poin", "Status", "Catatan Review"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        contributionTable = new JTable(tableModel);
        contributionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contributionTable.setRowHeight(24);
        contributionScrollPane = new JScrollPane(contributionTable);

        // Panel Bawah: tombol aksi + ringkasan total log
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 6));

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 3, 8, 0));
        addContributionButton = new JButton("Tambah Kontribusi...");
        detailButton = new JButton("Detail");
        detailButton.setEnabled(false);
        refreshButton = new JButton("Refresh");

        buttonsPanel.add(addContributionButton);
        buttonsPanel.add(detailButton);
        buttonsPanel.add(refreshButton);

        totalLogLabel = new JLabel("Total Log: 0");

        bottomPanel.add(buttonsPanel, BorderLayout.WEST);
        bottomPanel.add(totalLogLabel, BorderLayout.EAST);

        // Event handlers
        applyFilterButton.addActionListener(evt -> loadContributions());
        addContributionButton.addActionListener(this::addContributionButtonActionPerformed);
        detailButton.addActionListener(this::detailButtonActionPerformed);
        refreshButton.addActionListener(this::refreshButtonActionPerformed);

        rootPanel.add(filterPanel, BorderLayout.NORTH);
        rootPanel.add(contributionScrollPane, BorderLayout.CENTER);
        rootPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(rootPanel);
        setSize(780, 440);
    }

    private void configureWindow(String username) {
        if (username != null && !username.isBlank()) {
            setTitle("FairShare Desk - Logged in as: " + username);
        }
        setLocationRelativeTo(null);
        addContributionButton.setMnemonic('T');
        detailButton.setMnemonic('D');
        refreshButton.setMnemonic('R');

        addContributionButton.setToolTipText("Buka dialog untuk menambah log kontribusi baru");
        detailButton.setToolTipText("Lihat detail kontribusi pada baris yang dipilih");
        refreshButton.setToolTipText("Muat ulang seluruh data kontribusi");
    }

    private void seedSampleContributionsIfEmpty() {
        if (!service.getAllContributions().isEmpty()) {
            return;
        }
        service.recordContribution(new CodingContribution(
                "Rayhan Jofan", "Integrasi Login OAuth", 4.5, "Terverifikasi PM - kode rapi"
        ));
        service.recordContribution(new CodingContribution(
                "Nadia Putri", "Desain Skema Tabel Audit", 3.0, "Sesuai spesifikasi ERD"
        ));
        service.recordContribution(new CodingContribution(
                "Rian Pratama", "Refactor Repository In-Memory", 2.5, ""
        ));
        service.recordContribution(new CodingContribution(
                "Sari Dewi", "Validasi Input Form Dialog", 3.5, ""
        ));
    }

    private void configureSelectionListener() {
        detailButton.setEnabled(false);
        contributionTable.getSelectionModel().addListSelectionListener(evt -> {
            if (!evt.getValueIsAdjusting()) {
                detailButton.setEnabled(contributionTable.getSelectedRow() >= 0);
            }
        });
    }

    private void loadContributions() {
        String selectedStatus = (String) statusFilterComboBox.getSelectedItem();
        boolean onlyWithNote = reviewNoteCheckBox.isSelected();

        tableModel.setRowCount(0);
        displayedItems.clear();
        double totalPoints = 0;

        for (ContributionItem item : service.getAllContributions()) {
            boolean verified = item.isVerified();
            if ("Terverifikasi".equals(selectedStatus) && !verified) {
                continue;
            }
            if ("Belum Terverifikasi".equals(selectedStatus) && verified) {
                continue;
            }
            String note = item.getReviewNote() == null ? "" : item.getReviewNote().trim();
            if (onlyWithNote && note.isEmpty()) {
                continue;
            }

            displayedItems.add(item);
            double points = item.calculatePoints();
            totalPoints += points;

            tableModel.addRow(new Object[]{
                item.getMemberName(),
                item.getTaskTitle(),
                item.getHoursSpent(),
                points,
                verified ? "Terverifikasi" : "Belum Terverifikasi",
                note.isEmpty() ? "-" : note
            });
        }

        totalLogLabel.setText(String.format("Total Log: %d | Total Poin: %.1f", displayedItems.size(), totalPoints));
        detailButton.setEnabled(contributionTable.getSelectedRow() >= 0);
    }

    private void addContributionButtonActionPerformed(java.awt.event.ActionEvent evt) {
        AddContributionDialog dialog = new AddContributionDialog(this, service);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadContributions();
        }
    }

    private void detailButtonActionPerformed(java.awt.event.ActionEvent evt) {
        int selectedRow = contributionTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedItems.size()) {
            return;
        }
        ContributionItem item = displayedItems.get(selectedRow);
        String note = (item.getReviewNote() == null || item.getReviewNote().isBlank())
                ? "(Tidak ada catatan)"
                : item.getReviewNote();
        String status = item.isVerified() ? "Terverifikasi" : "Belum Terverifikasi";

        String message = String.format(
                "Anggota: %s%nJudul Task: %s%nDurasi: %.1f jam%nPoin Kontribusi: %.1f%nStatus: %s%nCatatan Review: %s",
                item.getMemberName(),
                item.getTaskTitle(),
                item.getHoursSpent(),
                item.calculatePoints(),
                status,
                note
        );
        JOptionPane.showMessageDialog(this, message, "Detail Kontribusi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {
        statusFilterComboBox.setSelectedIndex(0);
        reviewNoteCheckBox.setSelected(false);
        loadContributions();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new ContributionAuditFrame().setVisible(true));
    }
}
