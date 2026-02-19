import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import javax.swing.*;

public class LoginForm extends JFrame {
    private Font mainFont;
    private Font secondFont;
    private Font thirdFont = new Font("Time New Romans", Font.PLAIN, 20);

    JTextField tfEmail;
    JPasswordField pfPassoword;

    public void initialize() {

        try {
            mainFont = Font.createFont(Font.TRUETYPE_FONT, new File("Chocolate.ttf")).deriveFont(40f);
            secondFont = Font.createFont(Font.TRUETYPE_FONT, new File("SimpleHandmade.ttf")).deriveFont(Font.BOLD, 25f);
        } catch (FontFormatException | IOException e) {
            e.printStackTrace();
            mainFont = new Font("Serif", Font.PLAIN, 40);
            secondFont = new Font("Serif", Font.PLAIN, 25);
        }

        /* Form panel */

        JLabel lbLoginForm = new JLabel("Login Form", SwingConstants.CENTER);
        lbLoginForm.setFont(mainFont);
        lbLoginForm.setForeground(new Color(66, 133, 244));

        JLabel lbEmail = new JLabel("Email");
        lbEmail.setFont(secondFont);
        lbEmail.setForeground(Color.BLACK);

        tfEmail = new JTextField();
        tfEmail.setFont(thirdFont);
        tfEmail.setBorder(null);

        JLabel lbPassword = new JLabel("Password");
        lbPassword.setFont(secondFont);
        lbPassword.setForeground(Color.BLACK);

        pfPassoword = new JPasswordField();
        pfPassoword.setFont(thirdFont);
        pfPassoword.setBorder(null);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(0, 1, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        formPanel.add(lbLoginForm);
        formPanel.add(lbEmail);
        formPanel.add(tfEmail);
        formPanel.add(lbPassword);
        formPanel.add(pfPassoword);

        /* Buttons Panel */

        JButton btnLogin = new JButton("Login");
        btnLogin.setFont(secondFont);
        btnLogin.setBackground(new Color(66, 133, 244));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBorderPainted(false);
        
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String email = tfEmail.getText().trim();
                String password = String.valueOf(pfPassoword.getPassword()).trim();

                User user = getAuthenticatedUser(email, password);

                if (user != null) {
                    dispose();
                    try {
                        new ChatClient("localhost", 1234, user.name);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(LoginForm.this, "Could not start chat: " + ex.getMessage());
                    }
                } else {
                    JOptionPane.showMessageDialog(LoginForm.this,
                            "Email or Password Invalid",
                            "Try again",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(secondFont);
        btnCancel.setBackground(new Color(255, 0, 0));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setBorderPainted(false);
        btnCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridLayout(1, 2, 10, 0));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        buttonsPanel.add(btnLogin);
        buttonsPanel.add(btnCancel);

        JLabel signupPanel = new JLabel(
                "<html><div style='width: 250px;text-align: center; padding-bottom: 5px'>Don't have an account? Sign up</div></html>");
        signupPanel.setForeground(Color.BLACK);
        signupPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signupPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new SignUpForm();
            }
        });

        // background image
        ImageIcon image = new ImageIcon("image3.jpg");
        Image img = image.getImage().getScaledInstance(400, 500, Image.SCALE_SMOOTH);
        JLabel backgroundLable = new JLabel(new ImageIcon(img));
        backgroundLable.setLayout(new BorderLayout());
        setContentPane(backgroundLable);

        /* Initialize the frame */

        formPanel.setOpaque(false);
        buttonsPanel.setOpaque(false);
        signupPanel.setOpaque(false);
        backgroundLable.add(formPanel, BorderLayout.NORTH);
        backgroundLable.add(buttonsPanel, BorderLayout.CENTER);
        backgroundLable.add(signupPanel, BorderLayout.SOUTH);

        setTitle("Login form");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(400, 500);
        setMinimumSize(new Dimension(350, 450));
        setLocationRelativeTo(null);
        setVisible(true);
    }


      private String hashPassword(String password){
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for(byte b : hashedBytes){
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

     private User getAuthenticatedUser(String email, String password) {
        User user = null;
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
            PreparedStatement preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setString(1, email);
            preparedStatement.setString(2, hashPassword(password));
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                user = new User();
                user.name = resultSet.getString("username");
                user.email = resultSet.getString("email");
                user.phone = resultSet.getString("phone");
                user.password = resultSet.getString("password");
            }
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
        return user;
    }

    public static void main(String[] args) {
        LoginForm loginForm = new LoginForm();
        loginForm.initialize();
    }
}


