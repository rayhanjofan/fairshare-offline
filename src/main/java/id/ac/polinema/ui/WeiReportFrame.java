package id.ac.polinema.ui;

import id.ac.polinema.model.Team;
import id.ac.polinema.model.User;
import id.ac.polinema.model.WeiRow;
import id.ac.polinema.model.WorkloadStatus;
import id.ac.polinema.repository.CsvReportExporter;
import id.ac.polinema.repository.InMemoryContributionRepository;
import id.ac.polinema.repository.ReportExporter;
import id.ac.polinema.repository.TxtReportExporter;
import id.ac.polinema.service.ContributionService;
import id.ac.polinema.service.WeiService;
import id.ac.polinema.service.WeiSummaryFormatter;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Rekap log TERVERIFIKASI per anggota per kategori, persentase kontribusi,
 * dan status beban kerja. Perhitungan ada di WeiService, bukan di frame ini.
 */
public class WeiReportFrame extends javax.swing.JFrame {

    private static final String ALL_TEAMS = "Semua Kelompok";

    private final WeiService weiService;
    private final WeiSummaryFormatter formatter = new WeiSummaryFormatter();
    private final List<WeiRow> displayedRows = new ArrayList<>();
    private final List<Team> teams = new ArrayList<>();
    private DefaultTableModel tableModel;
    private boolean updatingFilter;

    /** Standalone: data contoh in-memory, tanpa user. */
    public WeiReportFrame() {
        this(createDemoService(), null);
    }

    /** OVERLOADING: standalone dengan user yang sedang login. */
    public WeiReportFrame(User user) {
        this(createDemoService(), user);
    }

    /** OVERLOADING: memakai ContributionService milik Dashboard supaya datanya sama. */
    public WeiReportFrame(ContributionService service, User user) {
        this.weiService = new WeiService(service);
        initComponents();
        userLabel.setText(user == null ? "Login sebagai: -" : "Login sebagai: " + user);
        configureTable();
        configureFilters();
        refreshTable();
        setLocationRelativeTo(null);
    }

    private static ContributionService createDemoService() {
        ContributionService service = new ContributionService(new InMemoryContributionRepository());
        service.seedSampleContributionsIfEmpty();
        return service;
    }

    private void configureTable() {
        tableModel = new DefaultTableModel(new Object[]{"Kelompok", "Anggota", "Coding", "Document",
            "Design", "Total Jam", "Total Poin", "Kontribusi (%)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        weiTable.setModel(tableModel);
        weiTable.setRowHeight(24);
        weiTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        weiTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        weiTable.getColumnModel().getColumn(8).setPreferredWidth(110);
        weiTable.getSelectionModel().addListSelectionListener(evt -> {
            if (!evt.getValueIsAdjusting()) {
                detailButton.setEnabled(weiTable.getSelectedRow() >= 0);
            }
        });
    }

    private void configureFilters() {
        updatingFilter = true;
        teams.clear();
        teams.addAll(weiService.getTeams());
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement(ALL_TEAMS);
        for (Team team : teams) {
            model.addElement(team.getTeamName() + " (" + team.getClassName() + ")");
        }
        teamComboBox.setModel(model);
        updatingFilter = false;
    }

    private void refreshTable() {
        if (updatingFilter) {
            return;
        }
        int teamIndex = teamComboBox.getSelectedIndex();
        List<WeiRow> rows = teamIndex <= 0
                ? weiService.buildReport()
                : weiService.buildReport(teams.get(teamIndex - 1).getTeamId());

        displayedRows.clear();
        tableModel.setRowCount(0);
        for (WeiRow row : rows) {
            if (onlyAttentionCheckBox.isSelected() && row.getStatus() == WorkloadStatus.SEIMBANG) {
                continue;
            }
            displayedRows.add(row);
            tableModel.addRow(new Object[]{
                row.getTeamName(), row.getMemberName(),
                String.format("%.1f", row.getPoints("CODING")),
                String.format("%.1f", row.getPoints("DOCUMENT")),
                String.format("%.1f", row.getPoints("DESIGN")),
                String.format("%.1f", row.getTotalHours()),
                String.format("%.1f", row.getPoints()),
                String.format("%.1f", row.getSharePercent()),
                row.getStatus().toString()
            });
        }
        totalLabel.setText("Ditampilkan: " + displayedRows.size() + " anggota");
        detailButton.setEnabled(false);
    }

    private boolean hasNoRows() {
        if (displayedRows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data yang cocok dengan filter.",
                    "Data Kosong", JOptionPane.WARNING_MESSAGE);
            return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titleLabel = new javax.swing.JLabel();
        userLabel = new javax.swing.JLabel();
        filterPanel = new javax.swing.JPanel();
        teamLabel = new javax.swing.JLabel();
        teamComboBox = new javax.swing.JComboBox<>();
        onlyAttentionCheckBox = new javax.swing.JCheckBox();
        resetButton = new javax.swing.JButton();
        tableScrollPane = new javax.swing.JScrollPane();
        weiTable = new javax.swing.JTable();
        infoLabel = new javax.swing.JLabel();
        totalLabel = new javax.swing.JLabel();
        detailButton = new javax.swing.JButton();
        summaryButton = new javax.swing.JButton();
        exportButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        closeButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("FairShare Desk - Laporan WEI");

        titleLabel.setFont(new java.awt.Font("SansSerif", 1, 18));
        titleLabel.setText("Laporan Kontribusi / WEI per Anggota");

        userLabel.setText("Login sebagai: -");

        filterPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Filter Laporan"));
        javax.swing.GroupLayout filterPanelLayout = new javax.swing.GroupLayout(filterPanel);
        filterPanel.setLayout(filterPanelLayout);
        filterPanelLayout.setHorizontalGroup(
            filterPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(filterPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(teamLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(teamComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(onlyAttentionCheckBox)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(resetButton)
                .addContainerGap())
        );
        filterPanelLayout.setVerticalGroup(
            filterPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(filterPanelLayout.createSequentialGroup()
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(filterPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(teamLabel)
                    .addComponent(teamComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(onlyAttentionCheckBox)
                    .addComponent(resetButton))
                .addContainerGap())
        );
        teamLabel.setText("Kelompok:");
        teamComboBox.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    teamChanged(evt);
                }
        });
        onlyAttentionCheckBox.setText("Hanya Dominan / Perlu Perhatian");
        onlyAttentionCheckBox.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    attentionChanged(evt);
                }
        });
        resetButton.setText("Reset");
        resetButton.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    resetButtonActionPerformed(evt);
                }
        });

        tableScrollPane.setViewportView(weiTable);

        infoLabel.setText("Hanya log TERVERIFIKASI. Poin = jam x bobot kategori. Dominan > 1,5x porsi adil, Perlu Perhatian < 0,5x.");

        totalLabel.setText("Ditampilkan: 0 anggota");

        detailButton.setText("Detail Anggota");
        detailButton.setEnabled(false);
        detailButton.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    detailButtonActionPerformed(evt);
                }
        });

        summaryButton.setText("Ringkasan");
        summaryButton.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    summaryButtonActionPerformed(evt);
                }
        });

        exportButton.setText("Ekspor...");
        exportButton.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    exportButtonActionPerformed(evt);
                }
        });

        refreshButton.setText("Refresh");
        refreshButton.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    refreshButtonActionPerformed(evt);
                }
        });

        closeButton.setText("Tutup");
        closeButton.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    closeButtonActionPerformed(evt);
                }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(titleLabel)
                    .addComponent(userLabel)
                    .addComponent(filterPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tableScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 900, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(infoLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(totalLabel))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(detailButton)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(summaryButton)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(exportButton)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(refreshButton)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(closeButton)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titleLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(userLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(filterPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(tableScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(infoLabel)
                    .addComponent(totalLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(detailButton)
                    .addComponent(summaryButton)
                    .addComponent(exportButton)
                    .addComponent(refreshButton)
                    .addComponent(closeButton))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void teamChanged(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_teamChanged
        refreshTable();
    }//GEN-LAST:event_teamChanged

    private void attentionChanged(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_attentionChanged
        refreshTable();
    }//GEN-LAST:event_attentionChanged

    private void resetButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetButtonActionPerformed
        updatingFilter = true;
        teamComboBox.setSelectedIndex(0);
        onlyAttentionCheckBox.setSelected(false);
        updatingFilter = false;
        refreshTable();
    }//GEN-LAST:event_resetButtonActionPerformed

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshButtonActionPerformed
        configureFilters();
        refreshTable();
    }//GEN-LAST:event_refreshButtonActionPerformed

    private void detailButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_detailButtonActionPerformed
        int selected = weiTable.getSelectedRow();
        if (selected < 0) {
            return;
        }
        WeiRow row = displayedRows.get(weiTable.convertRowIndexToModel(selected));
        String detail = String.format(
                "Anggota: %s%nKelompok: %s%nLog terverifikasi: %d%nTotal jam: %.1f%n%n"
                + "Poin Coding: %.1f%nPoin Document: %.1f%nPoin Design: %.1f%nTotal poin: %.1f%n%n"
                + "Kontribusi di kelompok: %.1f%%%nStatus beban kerja: %s",
                row.getMemberName(), row.getTeamName(), row.getVerifiedLogs(), row.getTotalHours(),
                row.getPoints("CODING"), row.getPoints("DOCUMENT"), row.getPoints("DESIGN"), row.getPoints(),
                row.getSharePercent(), row.getStatus());
        JOptionPane.showMessageDialog(this, detail, "Detail Anggota", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_detailButtonActionPerformed

    private void summaryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_summaryButtonActionPerformed
        if (hasNoRows()) {
            return;
        }
        JOptionPane.showMessageDialog(this, formatter.format(displayedRows), "Ringkasan WEI",
                JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_summaryButtonActionPerformed

    private void exportButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportButtonActionPerformed
        if (hasNoRows()) {
            return;
        }
        String[] options = {"CSV", "TXT", "Batal"};
        int choice = JOptionPane.showOptionDialog(this, "Pilih format ekspor laporan:", "Ekspor Laporan",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice < 0 || choice > 1) {
            return;
        }
        ReportExporter exporter = choice == 0 ? new CsvReportExporter() : new TxtReportExporter();

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan-wei." + exporter.getExtension()));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        if (target.exists() && JOptionPane.showConfirmDialog(this,
                "File " + target.getName() + " sudah ada. Timpa?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            exporter.export(displayedRows, target.toPath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage(),
                    "Ekspor Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Laporan tersimpan di:\n" + target.getAbsolutePath(),
                "Ekspor Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_exportButtonActionPerformed

    private void closeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_closeButtonActionPerformed
        dispose();
    }//GEN-LAST:event_closeButtonActionPerformed

    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // tetap memakai tampilan bawaan
        }
        java.awt.EventQueue.invokeLater(() -> new WeiReportFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton closeButton;
    private javax.swing.JButton detailButton;
    private javax.swing.JButton exportButton;
    private javax.swing.JPanel filterPanel;
    private javax.swing.JLabel infoLabel;
    private javax.swing.JCheckBox onlyAttentionCheckBox;
    private javax.swing.JButton refreshButton;
    private javax.swing.JButton resetButton;
    private javax.swing.JButton summaryButton;
    private javax.swing.JScrollPane tableScrollPane;
    private javax.swing.JComboBox<String> teamComboBox;
    private javax.swing.JLabel teamLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel totalLabel;
    private javax.swing.JLabel userLabel;
    private javax.swing.JTable weiTable;
    // End of variables declaration//GEN-END:variables
}
