package id.ac.polinema.ui;

import id.ac.polinema.FairShareService;
import id.ac.polinema.model.CodingContribution;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Dialog modal untuk menambahkan log kontribusi baru ke FairShareService.
 *
 * @author jopan
 */
public class AddContributionDialog extends JDialog {

    private final FairShareService service;
    private boolean saved = false;

    private JTextField memberNameField;
    private JTextField taskTitleField;
    private JTextField hoursField;
    private JPasswordField pmPinField;
    private JTextArea noteArea;
    private JButton saveButton;
    private JButton cancelButton;

    public AddContributionDialog(Frame parent, FairShareService service) {
        super(parent, true);
        this.service = service;
        initComponents();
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

        memberNameField = new JTextField(20);
        taskTitleField = new JTextField(20);
        hoursField = new JTextField(10);
        pmPinField = new JPasswordField(10);
        noteArea = new JTextArea(4, 20);
        JScrollPane noteScrollPane = new JScrollPane(noteArea);

        // Baris 0: Nama Anggota
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Nama Anggota:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(memberNameField, gbc);

        // Baris 1: Judul Task
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Judul Task / Fitur:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(taskTitleField, gbc);

        // Baris 2: Durasi Kerja
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Durasi Kerja (Jam):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(hoursField, gbc);

        // Baris 3: PIN PM
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        formPanel.add(new JLabel("PIN Verifikasi PM:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(pmPinField, gbc);

        // Baris 4: Catatan Review
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Catatan Review:"), gbc);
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

        saveButton.addActionListener(this::saveButtonActionPerformed);
        cancelButton.addActionListener(evt -> dispose());

        contentPanel.add(formPanel, BorderLayout.CENTER);
        contentPanel.add(buttonsPanel, BorderLayout.SOUTH);
        setContentPane(contentPanel);
        pack();
    }

    private void configureDialog(Frame parent) {
        setResizable(false);
        setLocationRelativeTo(parent);
        saveButton.setMnemonic('S');
        saveButton.setToolTipText("Validasi dan simpan log kontribusi baru");
        cancelButton.setToolTipText("Tutup dialog tanpa menyimpan");

        memberNameField.setToolTipText("Masukkan nama lengkap anggota tim");
        taskTitleField.setToolTipText("Masukkan judul task atau fitur yang dikerjakan");
        hoursField.setToolTipText("Masukkan durasi kerja dalam angka jam (contoh: 2.5)");
        pmPinField.setToolTipText("Masukkan PIN rahasia PM (minimal 4 karakter)");
        pmPinField.setEchoChar('*');
        pmPinField.setText("");

        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
    }

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {
        String memberName = memberNameField.getText().trim();
        String taskTitle = taskTitleField.getText().trim();
        String hoursText = hoursField.getText().trim();
        String pmPin = new String(pmPinField.getPassword()).trim();
        String reviewNote = noteArea.getText().trim();

        // Validasi 1: Isian wajib tidak boleh kosong
        if (memberName.isEmpty() || taskTitle.isEmpty() || hoursText.isEmpty() || pmPin.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nama anggota, judul task, durasi kerja, dan PIN PM wajib diisi.",
                    "Input Tidak Valid",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Validasi 2: Durasi harus berupa angka dalam rentang wajar (0 < jam <= 24)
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

        // Validasi 3: Panjang PIN PM minimal 4 karakter
        if (pmPin.length() < 4) {
            JOptionPane.showMessageDialog(
                    this,
                    "PIN Verifikasi PM minimal terdiri dari 4 karakter.",
                    "Input Tidak Valid",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Dialog konfirmasi sebelum menyimpan data penting
        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("Simpan kontribusi \"%s\" oleh %s (%.1f jam)?", taskTitle, memberName, hours),
                "Konfirmasi Simpan Kontribusi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        CodingContribution contribution = new CodingContribution(memberName, taskTitle, hours, reviewNote);
        service.recordContribution(contribution);
        saved = true;
        dispose();
    }
}
