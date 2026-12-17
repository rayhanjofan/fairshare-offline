package id.ac.polinema.ui;

import id.ac.polinema.PasswordHasher;
import id.ac.polinema.model.User;
import id.ac.polinema.repository.JdbcUserRepository;
import id.ac.polinema.repository.UserRepository;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Layar login sederhana dengan validasi username dan password ter-hash (SHA-256).
 *
 * @author jopan
 */
public class LoginFrame extends JFrame {

    private final UserRepository userRepository;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {
        this.userRepository = new JdbcUserRepository("fairshare.db");
        initComponents();
        configureWindow();
    }

    private void initComponents() {
        setTitle("FairShare Desk - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(18);
        passwordField = new JPasswordField(18);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(passwordField, gbc);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        loginButton = new JButton("Login");
        loginButton.addActionListener(this::loginButtonActionPerformed);
        buttonsPanel.add(loginButton);

        rootPanel.add(formPanel, BorderLayout.CENTER);
        rootPanel.add(buttonsPanel, BorderLayout.SOUTH);

        setContentPane(rootPanel);
        pack();
    }

    private void configureWindow() {
        setResizable(false);
        setLocationRelativeTo(null);
        passwordField.setEchoChar('*');
        passwordField.setText("");
        getRootPane().setDefaultButton(loginButton);
    }

    private void loginButtonActionPerformed(java.awt.event.ActionEvent evt) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        User user = userRepository.findByUsername(username);
        if (user == null || !user.getPasswordHash().equals(PasswordHasher.hash(password))) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password.",
                    "Login failed",
                    JOptionPane.ERROR_MESSAGE
            );
            passwordField.setText("");
            return;
        }

        dispose();
        new ContributionAuditFrame(username).setVisible(true);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
