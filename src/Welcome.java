import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Welcome extends JFrame {
    private Font mainFont;
    private Font secondFont;
    public Welcome() {

         try{
            mainFont = Font.createFont(Font.TRUETYPE_FONT, new File("Loverine.otf")).deriveFont(40f);
            secondFont = Font.createFont(Font.TRUETYPE_FONT, new File("Nathania.ttf")).deriveFont(30f);

        } catch(FontFormatException | IOException e){
            e.printStackTrace();
            mainFont = new Font("Serif", Font.PLAIN, 40);
            secondFont = new Font("Serif", Font.PLAIN, 30);
        }

        setTitle("FriendSphere Welcome Page");
        setSize(600, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(false);


        BubbleTextPanel animatedTitle = new BubbleTextPanel();

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JLabel text = new JLabel("<html><div style='text-align: center; width: 450px; margin-left: 50px'>☺️☺️Welcome to FriendSphere☺️☺️! Your space to chat, share, and connect!</div></html>");
        text.setAlignmentX(Component.CENTER_ALIGNMENT);
        text.setFont(secondFont);
        text.setForeground(Color.darkGray);

        JButton startbtn = new JButton("Get Started");
        startbtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        startbtn.setFocusPainted(false);
        startbtn.setFont(mainFont);
        startbtn.setBackground(new Color(66, 133, 244));
        startbtn.setForeground(Color.WHITE);

        startbtn.addActionListener(e -> {
            dispose();
            LoginForm loginForm = new LoginForm();
            loginForm.initialize();
        });

        center.add(Box.createRigidArea(new Dimension(0, 10)));
        center.add(text);
        center.add(Box.createRigidArea(new Dimension(0, 20)));
        center.add(startbtn);


        //Background Image
        JLabel background;
        try{
            BufferedImage image = ImageIO.read(new File("image.png"));
            Image modifiedImage = image.getScaledInstance(600, 450, Image.SCALE_SMOOTH);

            BufferedImage darkBack = new BufferedImage(600, 450,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = darkBack.createGraphics();
            g2d.drawImage(modifiedImage, 0,0, null);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
            g2d.fillRect(0, 0, 600, 450);
            g2d.dispose();

            background = new JLabel(new ImageIcon(darkBack));
        }catch(IOException e){
            System.out.println("Image load Failed: " + e.getMessage());
            background = new JLabel();
            background.setBackground(Color.GRAY);
            background.setOpaque(true);
        }

        background.setLayout(new BorderLayout());
        background.add(animatedTitle, BorderLayout.NORTH);
        background.add(center, BorderLayout.CENTER);
        setContentPane(background);
        
    }

    public static void main(String[] args) {
        Welcome welcome = new Welcome();
        welcome.setVisible(true);
    }
}
