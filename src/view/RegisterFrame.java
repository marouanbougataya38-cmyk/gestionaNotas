package view;

import util.PasswordUtil;
import util.PersistenceUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Registration frame for new users.
 */
public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;
    private JButton backButton;
    private JLabel messageLabel;
    
    private LoginFrame loginFrame;
    
    public RegisterFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        initComponents();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Gestor de Notas - Registro");
        setSize(400, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        mainPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Crear Cuenta");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(70, 130, 180));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Registrate para continuar");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel usernamePanel = new JPanel(new BorderLayout(5, 5));
        usernamePanel.setBackground(Color.WHITE);
        JLabel usernameLabel = new JLabel("Usuario:");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        
        JLabel usernameHint = new JLabel("Minimo 3 caracteres, solo letras, numeros y _");
        usernameHint.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        usernameHint.setForeground(Color.GRAY);
        
        JPanel passwordPanel = new JPanel(new BorderLayout(5, 5));
        passwordPanel.setBackground(Color.WHITE);
        JLabel passwordLabel = new JLabel("Contrasena:");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        
        JPanel confirmPanel = new JPanel(new BorderLayout(5, 5));
        confirmPanel.setBackground(Color.WHITE);
        JLabel confirmLabel = new JLabel("Confirmar Contrasena:");
        confirmLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        confirmPasswordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonsPanel.setBackground(Color.WHITE);
        
        registerButton = new JButton("Registrarse");
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerButton.setBackground(new Color(70, 130, 180));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        backButton = new JButton("Volver");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        backButton.setBackground(new Color(240, 240, 240));
        backButton.setForeground(new Color(70, 130, 180));
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180)),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        
        buttonsPanel.add(registerButton);
        buttonsPanel.add(backButton);
        
        messageLabel = new JLabel(" ");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        messageLabel.setForeground(Color.RED);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        usernamePanel.add(usernameLabel, BorderLayout.NORTH);
        usernamePanel.add(usernameField, BorderLayout.CENTER);
        
        passwordPanel.add(passwordLabel, BorderLayout.NORTH);
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        
        confirmPanel.add(confirmLabel, BorderLayout.NORTH);
        confirmPanel.add(confirmPasswordField, BorderLayout.CENTER);
        
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(titleLabel);
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(usernamePanel);
        mainPanel.add(usernameHint);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(passwordPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(confirmPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(messageLabel);
        mainPanel.add(buttonsPanel);
        
        add(mainPanel);
        
        registerButton.addActionListener(e -> handleRegister());
        backButton.addActionListener(e -> goBack());
        
        KeyAdapter enterKeyHandler = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleRegister();
                }
            }
        };
        usernameField.addKeyListener(enterKeyHandler);
        passwordField.addKeyListener(enterKeyHandler);
        confirmPasswordField.addKeyListener(enterKeyHandler);
    }
    
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        // Validate username
        String usernameError = PasswordUtil.validateUsername(username);
        if (usernameError != null) {
            showMessage(usernameError);
            usernameField.requestFocus();
            return;
        }
        
        // Check if user exists
        if (PersistenceUtil.userExists(username)) {
            showMessage("El usuario ya existe");
            usernameField.requestFocus();
            return;
        }
        
        // Validate password
        String passwordError = PasswordUtil.validatePassword(password);
        if (passwordError != null) {
            showMessage(passwordError);
            passwordField.requestFocus();
            return;
        }
        
        // Check password match
        if (!password.equals(confirmPassword)) {
            showMessage("Las contrasenas no coinciden");
            confirmPasswordField.setText("");
            confirmPasswordField.requestFocus();
            return;
        }
        
        // Register user
        String hashedPassword = PasswordUtil.hashPassword(password);
        boolean success = PersistenceUtil.registerUser(username, hashedPassword);
        
        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Registro exitoso. Ahora puedes iniciar sesion.",
                    "Registro Completo",
                    JOptionPane.INFORMATION_MESSAGE);
            goBack();
        } else {
            showMessage("Error al registrar el usuario");
        }
    }
    
    private void goBack() {
        this.dispose();
        if (loginFrame != null) {
            loginFrame.setVisible(true);
        }
    }
    
    private void showMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setForeground(Color.RED);
    }
    
    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        messageLabel.setText(" ");
    }
}

