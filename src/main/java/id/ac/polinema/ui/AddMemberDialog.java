package id.ac.polinema.ui;

import id.ac.polinema.model.Member;
import id.ac.polinema.model.Team;
import id.ac.polinema.repository.MemberRepository;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Dialog modal sederhana untuk menambahkan anggota tim baru.
 */
public class AddMemberDialog extends JDialog {

    private final MemberRepository memberRepository;
    private boolean saved = false;

    private JComboBox<Team> teamComboBox;
    private JTextField nimField;
    private JTextField nameField;
    private JComboBox<String> roleComboBox;
    private JButton saveButton;
    private JButton cancelButton;

    public AddMemberDialog(Frame parent, MemberRepository memberRepository, List<Team> teams) {
        super(parent, true);
        this.memberRepository = memberRepository;
        initComponents(teams);
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    public boolean isSaved() {
        return saved;
    }

    private void initComponents(List<Team> teams) {
        setTitle("Tambah Anggota Tim");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Data Anggota Tim"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        DefaultComboBoxModel<Team> teamModel = new DefaultComboBoxModel<>();
        for (Team team : teams) {
            teamModel.addElement(team);
        }
        teamComboBox = new JComboBox<>(teamModel);
        nimField = new JTextField(20);
        nameField = new JTextField(20);
        roleComboBox = new JComboBox<>(new String[]{"Anggota", "PM"});

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Kelompok:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(teamComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formPanel.add(new JLabel("NIM:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(nimField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Nama Lengkap:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Role Tim:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(roleComboBox, gbc);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JPanel buttonGrid = new JPanel(new GridLayout(1, 2, 8, 0));
        saveButton = new JButton("Simpan");
        cancelButton = new JButton("Batal");
        buttonGrid.add(saveButton);
        buttonGrid.add(cancelButton);
        buttonsPanel.add(buttonGrid);

        saveButton.addActionListener(evt -> saveMember());
        cancelButton.addActionListener(evt -> dispose());

        contentPanel.add(formPanel, BorderLayout.CENTER);
        contentPanel.add(buttonsPanel, BorderLayout.SOUTH);
        setContentPane(contentPanel);
        getRootPane().setDefaultButton(saveButton);
        pack();
    }

    private void saveMember() {
        Team selectedTeam = (Team) teamComboBox.getSelectedItem();
        String nim = nimField.getText().trim();
        String name = nameField.getText().trim();
        String role = (String) roleComboBox.getSelectedItem();

        // Validasi 1: Input wajib tidak boleh kosong
        if (selectedTeam == null || nim.isEmpty() || name.isEmpty() || role == null || role.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Kelompok, NIM, Nama Lengkap, dan Role Tim wajib diisi.",
                    "Input Tidak Valid",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Validasi 2: NIM tidak boleh duplikat
        if (memberRepository.existsByNim(nim)) {
            JOptionPane.showMessageDialog(
                    this,
                    "NIM \"" + nim + "\" sudah terdaftar. Gunakan NIM yang lain.",
                    "NIM Duplikat",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Validasi 3: 1 kelompok maksimal hanya boleh memiliki 1 PM
        if ("PM".equals(role) && memberRepository.hasPmInTeam(selectedTeam.getId())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Kelompok \"" + selectedTeam.getTeamName() + "\" sudah memiliki PM (maksimal 1 PM per kelompok).",
                    "Batas PM Kelompok",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Simpan anggota \"" + name + "\" (" + nim + ") sebagai " + role + "?",
                "Konfirmasi Simpan",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        memberRepository.save(new Member(selectedTeam.getId(), nim, name, role));
        saved = true;
        dispose();
    }
}
