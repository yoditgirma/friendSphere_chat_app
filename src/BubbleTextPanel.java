import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;


public class BubbleTextPanel extends JPanel {
    private final String txt = "FriendSphere Chat";
    private int currentIndex = 0;
    private float[] fontSizes;
    private Font mainFont;

    public BubbleTextPanel(){

         try{
            mainFont = Font.createFont(Font.TRUETYPE_FONT, new File("Loverine.otf")).deriveFont(Font.BOLD, 40f);
        } catch(FontFormatException | IOException e){
            e.printStackTrace();
            mainFont = new Font("Comoic Sans MS", Font.BOLD, 40);
        }


        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, 150));
        fontSizes = new float[txt.length()];
        for(int i = 0; i < fontSizes.length; i++) fontSizes[i] = 0f;

        Timer timer = new Timer(150, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                if(currentIndex < txt.length()) {
                    fontSizes[currentIndex] = 55f;
                    currentIndex++;
                    repaint();
                } else {
                    ((Timer) e.getSource()).stop();
                }
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(66, 133, 244));

        int x = 20;
        for(int i = 0; i < currentIndex; i++){
            g2.setFont(mainFont.deriveFont(fontSizes[i]));
            g2.drawString(String.valueOf(txt.charAt(i)), x, 100);
            x += g2.getFontMetrics().stringWidth(String.valueOf(txt.charAt(i))) + 5;
        }
    }
}
