package id.ac.polinema.ui;

import id.ac.polinema.model.User;
import id.ac.polinema.repository.InMemoryUserRepository;
import id.ac.polinema.repository.UserRepository;
import id.ac.polinema.service.AuthService;
import id.ac.polinema.service.Authenticator;
import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;

/**
 * Layar login (DOSEN / PM / MAHASISWA) beserta opsi Daftar Akun Mahasiswa.
 * Password dicek sebagai hash SHA-256 dan objek User diteruskan ke layar berikutnya.
 */
public class LoginFrame extends javax.swing.JFrame {

    private final Authenticator authenticator;
    private final UserRepository userRepository;
    private final Consumer<User> onSuccess;

    /** Standalone: setelah login membuka Laporan WEI. */
    public LoginFrame() {
        this(user -> {
            WeiReportFrame report = new WeiReportFrame(user);
            report.setDefaultCloseOperation(EXIT_ON_CLOSE);
            report.setVisible(true);
        });
    }

    /** OVERLOADING: layar tujuan setelah login ditentukan pemanggil (mis. DashboardFrame). */
    public LoginFrame(Consumer<User> onSuccess) {
        this(new InMemoryUserRepository(), onSuccess);
    }

    /** OVERLOADING: memakai UserRepository tertentu (mis. PostgresUserRepository / JdbcUserRepository). */
    public LoginFrame(UserRepository userRepository, Consumer<User> onSuccess) {
        this(new AuthService(userRepository), userRepository, onSuccess);
    }

    /** OVERLOADING: penyedia autentikasi juga bisa diganti (Dependency Inversion). */
    public LoginFrame(Authenticator authenticator, Consumer<User> onSuccess) {
        this(authenticator, extractUserRepository(authenticator), onSuccess);
    }

    /** OVERLOADING: penyedia autentikasi dan UserRepository eksplisit. */
    public LoginFrame(Authenticator authenticator, UserRepository userRepository, Consumer<User> onSuccess) {
        this.authenticator = authenticator;
        this.userRepository = userRepository;
        this.onSuccess = onSuccess;
        initComponents();
        DefaultComboBoxModel<String> roles = new DefaultComboBoxModel<>();
        for (User.Role role : User.Role.values()) {
            roles.addElement(role.name());
        }
        roleComboBox.setModel(roles);
        registerButton.setEnabled(this.userRepository != null);
        getRootPane().setDefaultButton(loginButton);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private static UserRepository extractUserRepository(Authenticator authenticator) {
        if (authenticator instanceof AuthService authService) {
            return authService.getUserRepository();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        usernameLabel = new javax.swing.JLabel();
        usernameField = new javax.swing.JTextField();
        passwordLabel = new javax.swing.JLabel();
        passwordField = new javax.swing.JPasswordField();
        roleLabel = new javax.swing.JLabel();
        roleComboBox = new javax.swing.JComboBox<>();
        showPasswordCheckBox = new javax.swing.JCheckBox();
        hintLabel = new javax.swing.JLabel();
        registerButton = new javax.swing.JButton();
        exitButton = new javax.swing.JButton();
        loginButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FairShare Desk - Login");

        titleLabel.setFont(new java.awt.Font("SansSerif", 1, 20));
        titleLabel.setText("FairShare Desk");

        subtitleLabel.setText("Masuk untuk melihat kontribusi tim");

        usernameLabel.setText("Username:");

        passwordLabel.setText("Password:");

        roleLabel.setText("Masuk sebagai:");

        showPasswordCheckBox.setText("Tampilkan password");
        showPasswordCheckBox.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    showPasswordCheckBoxActionPerformed(evt);
                }
        });

        hintLabel.setText("Akun demo: dosen, jofan, mhs1");

        registerButton.setText("Daftar Mahasiswa");
        registerButton.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    registerButtonActionPerformed(evt);
                }
        });

        exitButton.setText("Keluar");
        exitButton.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    exitButtonActionPerformed(evt);
                }
        });

        loginButton.setText("Login");
        loginButton.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    loginButtonActionPerformed(evt);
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
                    .addComponent(subtitleLabel)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(usernameLabel)
                            .addComponent(passwordLabel)
                            .addComponent(roleLabel))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(usernameField, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(passwordField, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(roleComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(showPasswordCheckBox)))
                    .addComponent(hintLabel)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(registerButton)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(exitButton)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(loginButton)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titleLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(subtitleLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(usernameLabel)
                    .addComponent(usernameField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(passwordLabel)
                    .addComponent(passwordField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(roleLabel)
                    .addComponent(roleComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(showPasswordCheckBox)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(hintLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(registerButton)
                    .addComponent(loginButton)
                    .addComponent(exitButton))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void showPasswordCheckBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showPasswordCheckBoxActionPerformed
        passwordField.setEchoChar(showPasswordCheckBox.isSelected() ? (char) 0 : '*');
    }//GEN-LAST:event_showPasswordCheckBoxActionPerformed

    private void registerButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerButtonActionPerformed
        if (userRepository == null) {
            JOptionPane.showMessageDialog(this, "Repository pengguna tidak tersedia untuk pendaftaran.",
                    "Tidak Tersedia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        RegisterStudentDialog dialog = (authenticator instanceof AuthService authService)
                ? new RegisterStudentDialog(this, authService)
                : new RegisterStudentDialog(this, userRepository);
        dialog.setVisible(true);
        if (dialog.getRegisteredUsername() != null) {
            usernameField.setText(dialog.getRegisteredUsername());
            passwordField.setText("");
            roleComboBox.setSelectedItem(User.Role.MAHASISWA.name());
            passwordField.requestFocusInWindow();
        }
    }//GEN-LAST:event_registerButtonActionPerformed

    private void exitButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exitButtonActionPerformed
        dispose();
    }//GEN-LAST:event_exitButtonActionPerformed

    private void loginButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_loginButtonActionPerformed
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User.Role role = User.Role.valueOf((String) roleComboBox.getSelectedItem());
        User user = authenticator.authenticate(username, password, role);
        Arrays.fill(password, '\0');
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Username, password, atau role salah.",
                    "Login Gagal", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }

        dispose();
        onSuccess.accept(user);
    }//GEN-LAST:event_loginButtonActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton exitButton;
    private javax.swing.JLabel hintLabel;
    private javax.swing.JButton loginButton;
    private javax.swing.JPasswordField passwordField;
    private javax.swing.JLabel passwordLabel;
    private javax.swing.JButton registerButton;
    private javax.swing.JComboBox<String> roleComboBox;
    private javax.swing.JLabel roleLabel;
    private javax.swing.JCheckBox showPasswordCheckBox;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JTextField usernameField;
    private javax.swing.JLabel usernameLabel;
    // End of variables declaration//GEN-END:variables
}
