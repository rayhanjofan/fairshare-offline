package id.ac.polinema.ui;

import id.ac.polinema.model.CodingContribution;
import id.ac.polinema.model.ContributionItem;
import id.ac.polinema.model.DesignContribution;
import id.ac.polinema.model.DocumentContribution;
import id.ac.polinema.model.Member;
import id.ac.polinema.model.Task;
import id.ac.polinema.model.Team;
import id.ac.polinema.service.ContributionService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Dialog modal untuk menambahkan log kontribusi baru ke ContributionService
 * dengan dukungan kategori polimorfik (CODING, DOCUMENT, DESIGN) serta relasi Team, Member, Task.
 *
 * @author jopan
 */
public class AddContributionDialog extends JDialog {

    private final ContributionService service;
    private boolean saved = false;

    private JComboBox<Team> teamComboBox;
    private JComboBox<Member> memberComboBox;
    private JComboBox<Task> taskComboBox;

    private JRadioButton codingRadioButton;
    private JRadioButton documentRadioButton;
    private JRadioButton designRadioButton;
    private ButtonGroup categoryGroup;

    private JTextField taskTitleField;
    private JTextField hoursField;
    private JTextArea noteArea;
    private JButton saveButton;
    private JButton cancelButton;

    public AddContributionDialog(Frame parent, ContributionService service) {
        super(parent, true);
        this.service = Objects.requireNonNull(service, "ContributionService must not be null");
        initComponents();
        loadSeedDropdowns();
        configureDialog(parent);
    }

    public boolean isSaved() {
        return saved;
    }

    private void initComponents() {
        setTitle("Tambah Log Kontribusi");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Data Kontribusi Anggota"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        teamComboBox = new JComboBox<>();
        memberComboBox = new JComboBox<>();
        taskComboBox = new JComboBox<>();

        codingRadioButton = new JRadioButton("CODING (1.5x)", true);
        documentRadioButton = new JRadioButton("DOCUMENT (1.0x)");
        designRadioButton = new JRadioButton("DESIGN (1.2x)");
        categoryGroup = new ButtonGroup();
        categoryGroup.add(codingRadioButton);
        categoryGroup.add(documentRadioButton);
        categoryGroup.add(designRadioButton);

        JPanel categoryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        categoryPanel.add(codingRadioButton);
        categoryPanel.add(documentRadioButton);
        categoryPanel.add(designRadioButton);

        taskTitleField = new JTextField(22);
        hoursField = new JTextField(10);
        noteArea = new JTextArea(4, 22);
        JScrollPane noteScrollPane = new JScrollPane(noteArea);

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Tim Proyek:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(teamComboBox, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Anggota:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(memberComboBox, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Task Terkait:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(taskComboBox, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Kategori Kontribusi:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(categoryPanel, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Judul Task / Aktivitas:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(taskTitleField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Durasi Kerja (Jam):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(hoursField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Catatan Awal / Review:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(noteScrollPane, gbc);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JPanel buttonGrid = new JPanel(new GridLayout(1, 2, 8, 0));
        saveButton = new JButton("Simpan");
        cancelButton = new JButton("Batal");
        buttonGrid.add(saveButton);
        buttonGrid.add(cancelButton);
        buttonsPanel.add(buttonGrid);

        teamComboBox.addActionListener(evt -> onTeamChanged());
        taskComboBox.addActionListener(evt -> onTaskChanged());
        saveButton.addActionListener(this::saveButtonActionPerformed);
        cancelButton.addActionListener(evt -> dispose());

        contentPanel.add(formPanel, BorderLayout.CENTER);
        contentPanel.add(buttonsPanel, BorderLayout.SOUTH);
        setContentPane(contentPanel);
        pack();
    }

    private void loadSeedDropdowns() {
        List<Team> teams = service.getAvailableTeams();
        teamComboBox.setModel(new DefaultComboBoxModel<>(teams.toArray(Team[]::new)));
        if (!teams.isEmpty()) {
            teamComboBox.setSelectedIndex(0);
            onTeamChanged();
        }
    }

    private void onTeamChanged() {
        Team selectedTeam = (Team) teamComboBox.getSelectedItem();
        String teamId = selectedTeam == null ? "" : selectedTeam.getTeamId();

        List<Member> members = service.getMembersForTeam(teamId);
        memberComboBox.setModel(new DefaultComboBoxModel<>(members.toArray(Member[]::new)));

        List<Task> tasks = service.getTasksForTeam(teamId);
        taskComboBox.setModel(new DefaultComboBoxModel<>(tasks.toArray(Task[]::new)));
        if (!tasks.isEmpty()) {
            taskComboBox.setSelectedIndex(0);
            onTaskChanged();
        }
    }

    private void onTaskChanged() {
        Task selectedTask = (Task) taskComboBox.getSelectedItem();
        if (selectedTask == null) {
            return;
        }
        taskTitleField.setText(selectedTask.getTitle());
        String category = selectedTask.getCategory().name();
        switch (category) {
            case DocumentContribution.TYPE -> documentRadioButton.setSelected(true);
            case DesignContribution.TYPE -> designRadioButton.setSelected(true);
            default -> codingRadioButton.setSelected(true);
        }
    }

    private void configureDialog(Frame parent) {
        setResizable(false);
        setLocationRelativeTo(parent);
        saveButton.setMnemonic('S');
        saveButton.setToolTipText("Validasi dan simpan log kontribusi baru");
        cancelButton.setToolTipText("Tutup dialog tanpa menyimpan");

        taskTitleField.setToolTipText("Judul aktivitas atau task yang dikerjakan");
        hoursField.setToolTipText("Masukkan durasi kerja dalam angka jam (contoh: 2.5)");

        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
    }

    private String getSelectedCategory() {
        if (documentRadioButton.isSelected()) {
            return DocumentContribution.TYPE;
        }
        if (designRadioButton.isSelected()) {
            return DesignContribution.TYPE;
        }
        return CodingContribution.TYPE;
    }

    private ContributionItem buildPolymorphicContribution(
            String category,
            String teamId,
            String taskId,
            String memberName,
            String taskTitle,
            double hours,
            String reviewNote
    ) {
        return switch (category) {
            case DocumentContribution.TYPE -> new DocumentContribution(
                    null, teamId, taskId, memberName, taskTitle, hours, reviewNote, ContributionItem.STATUS_PENDING);
            case DesignContribution.TYPE -> new DesignContribution(
                    null, teamId, taskId, memberName, taskTitle, hours, reviewNote, ContributionItem.STATUS_PENDING);
            default -> new CodingContribution(
                    null, teamId, taskId, memberName, taskTitle, hours, reviewNote, ContributionItem.STATUS_PENDING);
        };
    }

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Team selectedTeam = (Team) teamComboBox.getSelectedItem();
        Member selectedMember = (Member) memberComboBox.getSelectedItem();
        Task selectedTask = (Task) taskComboBox.getSelectedItem();

        if (selectedTeam == null || selectedMember == null || selectedTask == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tim, anggota, dan task terkait wajib dipilih.",
                    "Input Tidak Valid",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String taskTitle = taskTitleField.getText().trim();
        String hoursText = hoursField.getText().trim();
        String reviewNote = noteArea.getText().trim();

        if (taskTitle.isEmpty() || hoursText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Judul task dan durasi kerja wajib diisi.",
                    "Input Tidak Valid",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        double hours;
        try {
            hours = Double.parseDouble(hoursText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Durasi kerja harus berupa angka yang valid (contoh: 2.5).",
                    "Input Tidak Valid",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (hours <= 0 || hours > 24) {
            JOptionPane.showMessageDialog(
                    this,
                    "Durasi kerja harus lebih dari 0 dan maksimal 24 jam.",
                    "Input Tidak Valid",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String category = getSelectedCategory();
        ContributionItem contribution = buildPolymorphicContribution(
                category,
                selectedTeam.getTeamId(),
                String.valueOf(selectedTask.getId()),
                selectedMember.getName(),
                taskTitle,
                hours,
                reviewNote
        );

        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format(
                        "Simpan kontribusi [%s] \"%s\" oleh %s (%.1f jam = %.1f poin)?",
                        contribution.getContributionType(),
                        contribution.getTaskTitle(),
                        contribution.getMemberName(),
                        contribution.getHoursSpent(),
                        contribution.calculatePoints()
                ),
                "Konfirmasi Simpan Kontribusi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        service.recordContribution(contribution);
        saved = true;
        dispose();
    }
}
