import javax.swing.*;
import java.awt.*;

public class ContactListCellRenderer extends JPanel implements ListCellRenderer<String> {
    public ContactListCellRenderer() {
        setOpaque(false);
        setLayout(new BorderLayout(10, 0));
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends String> list, String value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        setBackground(new Color(255, 255, 255, 0));

        // Profile icon (colored circle with initial)
        JLabel iconLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(getWidth(), getHeight()) - 2;
                Color[] colors = {new Color(0,120,215), new Color(255,87,34), new Color(76,175,80), new Color(255,193,7)};
                Color color = colors[Math.abs(value.hashCode()) % colors.length];
                g2.setColor(color);
                g2.fillOval(1, 1, size, size);
                g2.setColor(Color.WHITE);
                String initial = value.length() > 0 ? value.substring(0, 1).toUpperCase() : "?";
                Font font = getFont().deriveFont(Font.BOLD, size * 0.6f);
                g2.setFont(font);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (size - fm.stringWidth(initial)) / 2;
                int ty = (size + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(initial, tx + 1, ty);
                g2.dispose();
            }
        };
        iconLabel.setPreferredSize(new Dimension(36, 36));

        // Username label
        JLabel nameLabel = new JLabel(value);
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        nameLabel.setForeground(new Color(51, 51, 51));

        // Rounded box panel
        JPanel roundedPanel = new JPanel(new BorderLayout());
        roundedPanel.setOpaque(false);
        roundedPanel.add(nameLabel, BorderLayout.CENTER);
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        // Main layout
        add(iconLabel, BorderLayout.WEST);
        add(roundedPanel, BorderLayout.CENTER);

        // Draw rounded background for the whole cell
        setBackground(isSelected ? new Color(220, 235, 252) : Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
        g2.dispose();
        super.paintComponent(g);
    }
} 