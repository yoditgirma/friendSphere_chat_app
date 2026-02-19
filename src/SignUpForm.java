import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.regex.Pattern;
import javax.swing.*;

public class SignUpForm extends JFrame {
    private Font mainFont;
    private Font secondFont;
    // private Font thirdFont = new Font("Time New Romans", Font.PLAIN, 20);
    private JTextField UsernameField, emailField, phoneField;
    private JPasswordField passwordField;
    private JCheckBox termsCheckBox;
    private JLabel usernameError, emailError, passwordError, phoneError, termsError;
    private JButton togglePasswordButton;

    public SignUpForm() {
        try {
            mainFont = Font.createFont(Font.TRUETYPE_FONT, new File("Chocolate.ttf")).deriveFont(30f);
            secondFont = Font.createFont(Font.TRUETYPE_FONT, new File("SimpleHandmade.ttf")).deriveFont(Font.BOLD, 15f);
        } catch (FontFormatException | IOException e) {
            e.printStackTrace();
            mainFont = new Font("Serif", Font.PLAIN, 30);
            secondFont = new Font("Serif", Font.PLAIN, 15);
        }

        setTitle("Sign Up");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 500);
        setResizable(false);

        // sign up panel

        JPanel panel = new JPanel(new GridBagLayout());
        // panel.setBackground(new Color(245, 245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Create Your Account", JLabel.CENTER);
        title.setFont(mainFont);
        title.setForeground(new Color(66, 133, 244));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridy++;
        UsernameField = new JTextField();
        usernameError = new JLabel();
        panel.add(createLabeledTextField("Username", UsernameField, usernameError), gbc);

        gbc.gridy++;
        emailField = new JTextField();
        emailError = new JLabel();
        panel.add(createLabeledTextField("Email", emailField, emailError), gbc);

        gbc.gridy++;
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordField = new JPasswordField();
        togglePasswordButton = new JButton("👁");
        togglePasswordButton.setMargin(new Insets(2, 4, 2, 4));
        togglePasswordButton.addActionListener(e -> togglePasswordVisibility(passwordField, togglePasswordButton));
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(togglePasswordButton, BorderLayout.EAST);
        passwordError = new JLabel();
        panel.add(createLabeledTextField("Password", passwordPanel, passwordError), gbc);

        gbc.gridy++;
        phoneField = new JTextField();
        phoneError = new JLabel();

        phoneField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '\b') {
                    e.consume();
                }
            }
        });

        panel.add(createLabeledTextField("Phone Number", phoneField, phoneError), gbc);

        gbc.gridy++;
        termsCheckBox = new JCheckBox("I agree to the Terms andd Conditions");
        panel.add(termsCheckBox, gbc);

        gbc.gridy++;
        termsError = new JLabel();
        termsError.setForeground(Color.RED);
        panel.add(termsError, gbc);

        gbc.gridy++;
        // gbc.gridwidth = 2;

        JButton signUpButton = new JButton("Sign Up");
        signUpButton.setFont(secondFont);
        signUpButton.setBackground(new Color(66, 133, 244));
        signUpButton.setForeground(Color.WHITE);
        signUpButton.setFocusPainted(false);
        signUpButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panel.add(signUpButton, gbc);

        gbc.gridy++;
        JLabel loginLabel = new JLabel("Already have an account? Log in");
        loginLabel.setForeground(Color.BLACK);
        loginLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new LoginForm().initialize();
            }
        });
        panel.add(loginLabel, gbc);

        signUpButton.addActionListener(e -> handleSignUp());

        //signup frame
        add(panel);
        setLocationRelativeTo(null);
        setVisible(true);

        // background image
        ImageIcon image = new ImageIcon("image3.jpg");
        Image img = image.getImage().getScaledInstance(400, 500, Image.SCALE_SMOOTH);
        JLabel backgroundLable = new JLabel(new ImageIcon(img));
        backgroundLable.setLayout(new BorderLayout());
        setContentPane(backgroundLable);
        backgroundLable.add(panel);
        panel.setOpaque(false);
    }

    private JPanel createLabeledTextField(String labelText, JComponent field, JLabel errorLabel) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(secondFont);
        field.setPreferredSize(new Dimension(200, 30));
        if (field instanceof JTextField || field instanceof JPasswordField) {
            field.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 255)));
        }

        errorLabel.setForeground(Color.RED);
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        panel.add(errorLabel, BorderLayout.SOUTH);
        return panel;

    }

    private void togglePasswordVisibility(JPasswordField passwordField, JButton toggleButton) {
        boolean showing = passwordField.getEchoChar() == (char) 0;
        passwordField.setEchoChar((showing ? '•' : (char) 0));
        toggleButton.setText(showing ? "👁" : "🙈");
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    private void handleSignUp() {
        usernameError.setText("");
        emailError.setText("");
        passwordError.setText("");
        phoneError.setText("");
        termsError.setText("");

        String username = UsernameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());

        boolean hasError = false;

        if (username.isEmpty()) {
            usernameError.setText("Username is required.");
            hasError = true;
        }

        if (email.isEmpty()) {
            emailError.setText("Email is required.");
            hasError = true;
        } else if (!Pattern.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$", email)) {
            emailError.setText("Invalid email format.");
            hasError = true;
        }

        if (password.isEmpty()) {
            passwordError.setText("Password is required.");
            hasError = true;
        } else if (password.length() < 8 || password.length() > 12) {
            passwordError.setText("Password must be 8-12 characters long.");
            hasError = true;
        }

        if (phone.isEmpty()) {
            phoneError.setText("Phone number is required.");
            hasError = true;
        } else if (!phone.matches("\\d+")) {
            phoneError.setText("phone number must be numeric.");
            hasError = true;
        }

        if (!termsCheckBox.isSelected()) {
            termsError.setText("You must agree to the terms.");
            hasError = true;
        }

        if (hasError)
            return;

        final String DB_URL = "jdbc:mysql://localhost/friendsphere_db?serverTimezone=UTC";
        final String USERNAME = "root";
        final String PASSWORD = "";

        try {

            Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);

            String sql = "INSERT INTO users (username, email, phone, password) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setString(4, hashPassword(PASSWORD));

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Account created successfully");
                dispose();
                try {
                    new ChatClient("localhost", 1234, username);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Could not start chat: " + ex.getMessage());
                }
            }

            pstmt.close();
            conn.close();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(SignUpForm::new);
    }

}