package id.ac.polinema.ui;

import id.ac.polinema.TaskService;
import id.ac.polinema.model.Task;
import id.ac.polinema.model.TaskCategory;
import id.ac.polinema.model.TaskStatus;
import id.ac.polinema.repository.JdbcTaskRepository;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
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
 * Layar manajemen task per kelompok: CRUD, update status progres,
 * filter kategori & status, dan ringkasan jam rencana per anggota.
 */
public class TaskManagementFrame extends JFrame {

    private static final String ALL_CATEGORIES = "Semua Kategori";
    private static final String ALL_STATUSES = "Semua Status";

    private final TaskService service;
    private final String groupId;
    private final List<Task> displayedTasks = new ArrayList<>();

    private JComboBox<Object> categoryFilterComboBox;
    private JComboBox<Object> statusFilterComboBox;
    private JButton applyFilterButton;
    private JButton resetFilterButton;

    private JTable taskTable;
    private DefaultTableModel taskTableModel;
    private JTable summaryTable;
    private DefaultTableModel summaryTableModel;

    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton advanceStatusButton;
    private JLabel totalLabel;

    public TaskManagementFrame() {
        this("KELOMPOK-1");
    }

    public TaskManagementFrame(String groupId) {
        this(groupId, new TaskService(new JdbcTaskRepository("fairshare.db")));
    }

    public TaskManagementFrame(String groupId, TaskService service) {
        this.groupId = groupId;
        this.service = service;
        initComponents();
        configureSelectionListener();
        loadTasks();
    }

    private void initComponents() {
        setTitle("FairShare Desk - Manajemen Task (" + groupId + ")");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Filter (atas)
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Task"));
        categoryFilterComboBox = new JComboBox<>(new DefaultComboBoxModel<>(categoryOptions()));
        statusFilterComboBox = new JComboBox<>(new DefaultComboBoxModel<>(statusOptions()));
        applyFilterButton = new JButton("Terapkan Filter");
        resetFilterButton = new JButton("Reset");
        filterPanel.add(new JLabel("Kategori:"));
        filterPanel.add(categoryFilterComboBox);
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilterComboBox);
        filterPanel.add(applyFilterButton);
        filterPanel.add(resetFilterButton);

        // Tabel task (tengah)
        taskTableModel = new DefaultTableModel(
                new Object[]{"ID", "Judul Task", "Kategori", "Estimasi (jam)", "NIM", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(taskTableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setRowHeight(24);
        JScrollPane taskScrollPane = new JScrollPane(taskTable);

        // Tabel ringkasan jam per anggota (kanan)
        summaryTableModel = new DefaultTableModel(new Object[]{"NIM", "Total Jam Rencana"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        summaryTable = new JTable(summaryTableModel);
        summaryTable.setRowHeight(24);
        JScrollPane summaryScrollPane = new JScrollPane(summaryTable);
        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Ringkasan Jam per Anggota"));
        summaryPanel.add(summaryScrollPane, BorderLayout.CENTER);
        summaryPanel.setPreferredSize(new Dimension(270, 0));

        // Bawah: tombol aksi + total
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 6));
        JPanel buttonsPanel = new JPanel(new GridLayout(1, 4, 8, 0));
        addButton = new JButton("Tambah...");
        editButton = new JButton("Edit...");
        deleteButton = new JButton("Hapus");
        advanceStatusButton = new JButton("Majukan Status");
        buttonsPanel.add(addButton);
        buttonsPanel.add(editButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(advanceStatusButton);
        totalLabel = new JLabel("Total Task: 0");
        bottomPanel.add(buttonsPanel, BorderLayout.WEST);
        bottomPanel.add(totalLabel, BorderLayout.EAST);

        addButton.setToolTipText("Tambah task baru untuk kelompok ini");
        editButton.setToolTipText("Edit task yang dipilih");
        deleteButton.setToolTipText("Hapus task yang dipilih");
        advanceStatusButton.setToolTipText("TODO -> IN_PROGRESS -> DONE");

        applyFilterButton.addActionListener(evt -> loadTasks());
        resetFilterButton.addActionListener(evt -> {
            categoryFilterComboBox.setSelectedIndex(0);
            statusFilterComboBox.setSelectedIndex(0);
            loadTasks();
        });
        addButton.addActionListener(this::addButtonActionPerformed);
        editButton.addActionListener(this::editButtonActionPerformed);
        deleteButton.addActionListener(this::deleteButtonActionPerformed);
        advanceStatusButton.addActionListener(this::advanceStatusButtonActionPerformed);

        rootPanel.add(filterPanel, BorderLayout.NORTH);
        rootPanel.add(taskScrollPane, BorderLayout.CENTER);
        rootPanel.add(summaryPanel, BorderLayout.EAST);
        rootPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(rootPanel);
        TaskTheme.apply(rootPanel);
        setSize(980, 460);
        setLocationRelativeTo(null);
    }

    private static Object[] categoryOptions() {
        List<Object> options = new ArrayList<>();
        options.add(ALL_CATEGORIES);
        options.addAll(List.of(TaskCategory.values()));
        return options.toArray();
    }

    private static Object[] statusOptions() {
        List<Object> options = new ArrayList<>();
        options.add(ALL_STATUSES);
        options.addAll(List.of(TaskStatus.values()));
        return options.toArray();
    }

    /** Tombol aksi nonaktif sampai ada baris yang dipilih. */
    private void configureSelectionListener() {
        updateActionButtons();
        taskTable.getSelectionModel().addListSelectionListener(evt -> {
            if (!evt.getValueIsAdjusting()) {
                updateActionButtons();
            }
        });
    }

    private void updateActionButtons() {
        Task selected = getSelectedTask();
        boolean hasSelection = selected != null;
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
        advanceStatusButton.setEnabled(hasSelection && !selected.getStatus().isFinal());
    }

    private Task getSelectedTask() {
        int row = taskTable.getSelectedRow();
        if (row < 0 || row >= displayedTasks.size()) {
            return null;
        }
        return displayedTasks.get(row);
    }

    private void loadTasks() {
        Object categoryItem = categoryFilterComboBox.getSelectedItem();
        Object statusItem = statusFilterComboBox.getSelectedItem();
        TaskCategory category = categoryItem instanceof TaskCategory c ? c : null;
        TaskStatus status = statusItem instanceof TaskStatus s ? s : null;

        taskTableModel.setRowCount(0);
        displayedTasks.clear();
        double totalHours = 0;

        for (Task task : service.filterTasks(groupId, category, status)) {
            displayedTasks.add(task);
            totalHours += task.getEstimatedHours();
            taskTableModel.addRow(new Object[]{
                task.getId(),
                task.getTitle(),
                task.getCategory(),
                task.getEstimatedHours(),
                task.getAssigneeNim(),
                task.getStatus()
            });
        }
        totalLabel.setText(String.format("Total Task: %d | Total Jam: %.1f", displayedTasks.size(), totalHours));

        loadSummary();
        updateActionButtons();
    }

    private void loadSummary() {
        summaryTableModel.setRowCount(0);
        for (Map.Entry<String, Double> entry : service.getPlannedHoursPerMember(groupId).entrySet()) {
            summaryTableModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }
    }

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {
        AddTaskDialog dialog = new AddTaskDialog(this, service, groupId);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadTasks();
        }
    }

    private void editButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Task selected = getSelectedTask();
        if (selected == null) {
            return;
        }
        AddTaskDialog dialog = new AddTaskDialog(this, service, groupId, selected);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadTasks();
        }
    }

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Task selected = getSelectedTask();
        if (selected == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus task \"" + selected.getTitle() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        service.deleteTask(selected.getId());
        loadTasks();
    }

    private void advanceStatusButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Task selected = getSelectedTask();
        if (selected == null) {
            return;
        }
        try {
            service.advanceStatus(selected.getId());
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Status Tidak Dapat Diubah", JOptionPane.WARNING_MESSAGE);
            return;
        }
        loadTasks();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new TaskManagementFrame().setVisible(true));
    }
}
