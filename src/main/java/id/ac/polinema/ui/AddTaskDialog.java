package id.ac.polinema.ui;

import id.ac.polinema.TaskService;
import id.ac.polinema.model.Task;
import id.ac.polinema.model.TaskCategory;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Dialog modal untuk menambah task baru atau mengedit task yang sudah ada.
 */
public class AddTaskDialog extends JDialog {

    private final TaskService service;
    private final String groupId;
    private final Task editedTask; // null = mode tambah
    private boolean saved = false;

    private JTextField titleField;
    private JComboBox<TaskCategory> categoryComboBox;
    private JTextField hoursField;
    private JTextField nimField;
    private JButton saveButton;
    private JButton cancelButton;

    /** Mode tambah. */
    public AddTaskDialog(Frame parent, TaskService service, String groupId) {
        this(parent, service, groupId, null);
    }

    /** Mode edit bila editedTask tidak null. */
    public AddTaskDialog(Frame parent, TaskService service, String groupId, Task editedTask) {
        super(parent, true);
        this.service = service;
        this.groupId = groupId;
        this.editedTask = editedTask;
        initComponents();
        fillFormIfEditing();
        TaskTheme.apply(getContentPane());
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    public boolean isSaved() {
        return saved;
    }

    private void initComponents() {
        setTitle(editedTask == null ? "Tambah Task" : "Edit Task");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Data Task - " + groupId));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        titleField = new JTextField(22);
        categoryComboBox = new JComboBox<>(TaskCategory.values());
        hoursField = new JTextField(10);
        nimField = new JTextField(14);

        addRow(formPanel, gbc, 0, "Judul Task:", titleField);
        addRow(formPanel, gbc, 1, "Kategori:", categoryComboBox);
        addRow(formPanel, gbc, 2, "Estimasi Jam:", hoursField);
        addRow(formPanel, gbc, 3, "NIM Penanggung Jawab:", nimField);

        saveButton = new JButton("Simpan");
        cancelButton = new JButton("Batal");
        saveButton.setMnemonic('S');
        saveButton.addActionListener(this::saveButtonActionPerformed);
        cancelButton.addActionListener(evt -> dispose());

        JPanel buttonGrid = new JPanel(new GridLayout(1, 2, 8, 0));
        buttonGrid.add(saveButton);
        buttonGrid.add(cancelButton);
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonsPanel.add(buttonGrid);

        contentPanel.add(formPanel, BorderLayout.CENTER);
        contentPanel.add(buttonsPanel, BorderLayout.SOUTH);
        setContentPane(contentPanel);
        getRootPane().setDefaultButton(saveButton);
        pack();
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label,
                        java.awt.Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void fillFormIfEditing() {
        if (editedTask == null) {
            return;
        }
        titleField.setText(editedTask.getTitle());
        categoryComboBox.setSelectedItem(editedTask.getCategory());
        hoursField.setText(String.valueOf(editedTask.getEstimatedHours()));
        nimField.setText(editedTask.getAssigneeNim());
    }

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {
        String title = titleField.getText().trim();
        String hoursText = hoursField.getText().trim().replace(',', '.');
        String nim = nimField.getText().trim();
        TaskCategory category = (TaskCategory) categoryComboBox.getSelectedItem();

        if (title.isEmpty() || hoursText.isEmpty() || nim.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Judul task, estimasi jam, dan NIM penanggung jawab wajib diisi.",
                    "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double hours;
        try {
            hours = Double.parseDouble(hoursText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Estimasi jam harus berupa angka yang valid (contoh: 2.5).",
                    "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (Double.isNaN(hours) || Double.isInfinite(hours) || hours <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Estimasi jam harus lebih dari 0.",
                    "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (editedTask == null) {
                service.addTask(groupId, title, category, hours, nim);
            } else {
                service.updateTask(editedTask.getId(), title, category, hours, nim);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Gagal Menyimpan", JOptionPane.ERROR_MESSAGE);
            return;
        }
        saved = true;
        dispose();
    }
}
