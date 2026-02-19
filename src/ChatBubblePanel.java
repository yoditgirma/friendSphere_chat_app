import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ChatBubblePanel extends JPanel {
    private String message;
    private String sender;
    private boolean isOwnMessage;
    private boolean showSender;
    private static final int ARC_WIDTH = 15;
    private static final int ARC_HEIGHT = 15;
    private static final int PADDING = 12;
    private static final int MAX_WIDTH = 350;
    private static final Color OWN_BUBBLE_COLOR = new Color(0, 120, 215);
    private static final Color OTHER_BUBBLE_COLOR = new Color(240, 242, 245);
    private static final Color OWN_TEXT_COLOR = Color.WHITE;
    private static final Color OTHER_TEXT_COLOR = new Color(51, 51, 51);

    public ChatBubblePanel(String message, String sender, boolean isOwnMessage) {
        this(message, sender, isOwnMessage, false);
    }

    public ChatBubblePanel(String message, String sender, boolean isOwnMessage, boolean showSender) {
        this.message = message;
        this.sender = sender;
        this.isOwnMessage = isOwnMessage;
        this.showSender = showSender;
        setOpaque(false);
        setLayout(new BorderLayout());
        
        // Calculate dimensions
        FontMetrics metrics = getFontMetrics(getFont());
        int messageWidth = Math.min(metrics.stringWidth(message), MAX_WIDTH);
        int messageHeight = metrics.getHeight() * ((messageWidth / MAX_WIDTH) + 1);
        int totalHeight = messageHeight + PADDING * 2 + (showSender ? metrics.getHeight() : 0);
        setPreferredSize(new Dimension(messageWidth + PADDING * 2, totalHeight));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Set colors based on message type
        Color bubbleColor = isOwnMessage ? OWN_BUBBLE_COLOR : OTHER_BUBBLE_COLOR;
        Color textColor = isOwnMessage ? OWN_TEXT_COLOR : OTHER_TEXT_COLOR;

        // Draw bubble
        g2d.setColor(bubbleColor);
        RoundRectangle2D bubble = new RoundRectangle2D.Float(
            isOwnMessage ? getWidth() - getPreferredSize().width : 0,
            0,
            getPreferredSize().width - 1,
            getPreferredSize().height - 1,
            ARC_WIDTH,
            ARC_HEIGHT
        );
        g2d.fill(bubble);

        // Draw sender (if needed)
        int x = isOwnMessage ? getWidth() - getPreferredSize().width + PADDING : PADDING;
        int y = PADDING;
        FontMetrics metrics = g2d.getFontMetrics();
        if (showSender) {
            g2d.setColor(new Color(120, 120, 120));
            g2d.setFont(getFont().deriveFont(Font.BOLD, 13f));
            g2d.drawString(sender, x, y + metrics.getAscent());
            y += metrics.getHeight();
            g2d.setFont(getFont());
        }

        // Draw text
        g2d.setColor(textColor);
        y += metrics.getAscent();
        String[] words = message.split(" ");
        StringBuilder line = new StringBuilder();
        int lineWidth = 0;
        
        for (String word : words) {
            int wordWidth = metrics.stringWidth(word + " ");
            if (lineWidth + wordWidth > MAX_WIDTH) {
                g2d.drawString(line.toString(), x, y);
                line = new StringBuilder(word + " ");
                lineWidth = wordWidth;
                y += metrics.getHeight();
            } else {
                line.append(word).append(" ");
                lineWidth += wordWidth;
            }
        }
        g2d.drawString(line.toString(), x, y);

        g2d.dispose();
    }
}