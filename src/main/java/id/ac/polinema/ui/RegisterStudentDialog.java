package id.ac.polinema.ui;

import id.ac.polinema.model.User;
import id.ac.polinema.repository.UserRepository;
import id.ac.polinema.service.AuthService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Dialog pendaftaran akun mahasiswa baru (role otomatis dikunci sebagai MAHASISWA).
 *
 * @author jopan
 */
public class RegisterStudentDialog extends JDialog {

    private final AuthService authService;
    private String registeredUsername;

    private JTextField usernameField;
    private JTextField fullNameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;
    private JButton cancelButton;

    public RegisterStudentDialog(Frame parent, UserRepository userRepository) {
        this(parent, new AuthService(Objects.requireNonNull(userRepository, "UserRepository must not be null")));
    }

    public RegisterStudentDialog(Frame parent, AuthService authService) {
        super(parent, true);
        this.authService = Objects.requireNonNull(authService, "AuthService must not be null");
        initComponents();
        configureDialog(parent);
    }

    public String getRegisteredUsername() {
        return registeredUsername;
    }

    private void initComponents() {
        setTitle("Daftar Akun Mahasiswa");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Registrasi Akun Baru (Role: MAHASISWA)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(20);
        fullNameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        JTextField lockedRoleField = new JTextField(User.Role.MAHASISWA.name(), 20);
        lockedRoleField.setEditable(false);

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(usernameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Nama Lengkap:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(fullNameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(passwordField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Konfirmasi Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(confirmPasswordField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(lockedRoleField, gbc);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        registerButton = new JButton("Daftar");
        cancelButton = new JButton("Batal");
        buttonsPanel.add(cancelButton);
        buttonsPanel.add(registerButton);

        registerButton.addActionListener(evt -> handleRegister());
        cancelButton.addActionListener(evt -> dispose());

        rootPanel.add(formPanel, BorderLayout.CENTER);
        rootPanel.add(buttonsPanel, BorderLayout.SOUTH);

        setContentPane(rootPanel);
        pack();
    }

    private void configureDialog(Frame parent) {
        setResizable(false);
        setLocationRelativeTo(parent);
        getRootPane().setDefaultButton(registerButton);
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();
        char[] password = passwordField.getPassword();
        char[] confirmPassword = confirmPasswordField.getPassword();

        try {
            if (username.isEmpty() || fullName.isEmpty() || password.length == 0 || confirmPassword.length == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Username, nama lengkap, password, dan konfirmasi password wajib diisi.",
                        "Input Tidak Valid",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            if (!Arrays.equals(password, confirmPassword)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Password dan konfirmasi password tidak cocok.",
                        "Input Tidak Valid",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            User created = authService.registerStudent(username, fullName, password);
            this.registeredUsername = created.getUsername();
            JOptionPane.showMessageDialog(
                    this,
                    "Akun mahasiswa '" + created.getUsername() + "' berhasil didaftarkan. Silakan login.",
                    "Registrasi Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Registrasi Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmPassword, '\0');
        }
    }
}
