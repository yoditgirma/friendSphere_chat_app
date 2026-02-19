import javax.swing.*;
import java.awt.*;

public class ChatMessagesPanel extends JPanel {
    private JPanel messagesContainer;
    private String currentUser;
    private static final Color BACKGROUND_COLOR = new Color(210, 222, 245);
    private static final int MESSAGE_SPACING = 8;

    public ChatMessagesPanel(String currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout());
        setBackground(BACKGROUND_COLOR);
        
        
        messagesContainer = new JPanel();
        messagesContainer.setLayout(new BoxLayout(messagesContainer, BoxLayout.Y_AXIS));
        messagesContainer.setBackground(BACKGROUND_COLOR);
        
        
        JScrollPane scrollPane = new JScrollPane(messagesContainer);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        
        
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.setPreferredSize(new Dimension(10, 0));
        verticalScrollBar.setBackground(BACKGROUND_COLOR);
        verticalScrollBar.setForeground(new Color(200, 200, 200));
        
        add(scrollPane, BorderLayout.CENTER);
    }

    public void addMessage(String message, String sender, boolean showSender) {
        boolean isOwnMessage = sender.equals(currentUser);
        ChatBubblePanel bubble = new ChatBubblePanel(message, sender, isOwnMessage, showSender);
        
        // Create a wrapper panel for proper alignment
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new FlowLayout(isOwnMessage ? FlowLayout.RIGHT : FlowLayout.LEFT, 10, 5));
        wrapper.setBackground(BACKGROUND_COLOR);
        wrapper.add(bubble);
        
        messagesContainer.add(wrapper);
        messagesContainer.add(Box.createVerticalStrut(MESSAGE_SPACING));
        
        // Scroll to bottom
        SwingUtilities.invokeLater(() -> {
            messagesContainer.revalidate();
            messagesContainer.repaint();
            JScrollPane scrollPane = (JScrollPane) getComponent(0);
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    public void addMessage(String message, String sender) {
        addMessage(message, sender, false);
    }

    public void clear() {
        messagesContainer.removeAll();
        messagesContainer.revalidate();
        messagesContainer.repaint();
    }
} 