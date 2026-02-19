import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ChatClient {
    private ChatMessagesPanel chatPanel;
    private JTextField inputField = new JTextField();
    private DefaultListModel<String> contactListModel = new DefaultListModel<>();
    private JList<String> contactList = new JList<>(contactListModel);
    private JComboBox<String> groupSelector = new JComboBox<>();
    private String currentUser;
    private String currentTarget = "";
    private String currentGroup = "";
    private PrintWriter out;
    private BufferedReader in;
    private boolean isLoggingOut = false;

    public ChatClient(String serverAddress, int port, String userName) throws IOException {
        this.currentUser = userName;
        Socket socket = new Socket(serverAddress, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out.println(userName);

        JFrame frame = new JFrame("FriendSphere Chat - " + userName);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        chatPanel = new ChatMessagesPanel(userName);
        frame.add(chatPanel, BorderLayout.CENTER);

        // === CONTACT LIST (PRIVATE CHATS) ===
        JPanel contactListPanel = new JPanel(new BorderLayout());
        contactListPanel.setBorder(BorderFactory.createTitledBorder("Contacts"));
        contactListPanel.setPreferredSize(new Dimension(200, 0));
        contactList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        contactList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactList.setBackground(new Color(250, 250, 250));
        contactList.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        contactList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                currentTarget = contactList.getSelectedValue();
                currentGroup = "";
                groupSelector.setSelectedIndex(-1);
                chatPanel.clear();
                out.println("GETCHAT:" + currentTarget);
            }
        });
        contactList.setCellRenderer(new ContactListCellRenderer());
        contactListPanel.add(new JScrollPane(contactList), BorderLayout.CENTER);
        frame.add(contactListPanel, BorderLayout.EAST);

        // === TOP PANEL: GROUP CONTROLS ===
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // === PROFILE pic
        final Image[] profileImage = {null};
        JPanel profilePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = 36;
                if (profileImage[0] != null) {
                    g2.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, size, size));
                    g2.drawImage(profileImage[0], 0, 0, size, size, this);
                } else {
                    g2.setColor(new Color(0, 120, 215));
                    g2.fillOval(0, 0, size, size);
                    g2.setColor(Color.WHITE);
                    String initial = currentUser.length() > 0 ? currentUser.substring(0, 1).toUpperCase() : "?";
                    Font font = getFont().deriveFont(Font.BOLD, 18f);
                    g2.setFont(font);
                    FontMetrics fm = g2.getFontMetrics();
                    int tx = (size - fm.stringWidth(initial)) / 2;
                    int ty = (size + fm.getAscent() - fm.getDescent()) / 2;
                    g2.drawString(initial, tx, ty);
                }
                g2.dispose();
            }
        };
        profilePanel.setPreferredSize(new Dimension(36, 36));
        profilePanel.setOpaque(false);
        profilePanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profilePanel.setToolTipText("Click to view status or set profile picture");
        profilePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                JPanel dialogPanel = new JPanel(new BorderLayout(10, 10));
                dialogPanel.add(new JLabel("Username: " + currentUser), BorderLayout.NORTH);
                dialogPanel.add(new JLabel("Status: Online"), BorderLayout.CENTER);

                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
                JButton setPicBtn = new JButton("Set Profile Picture");
                JButton removePicBtn = new JButton("Remove Picture");
                buttonPanel.add(setPicBtn);
                buttonPanel.add(removePicBtn);

                dialogPanel.add(buttonPanel, BorderLayout.SOUTH);

                JDialog dialog = new JDialog(frame, "Profile", true);
                dialog.setContentPane(dialogPanel);
                dialog.setSize(300, 150);
                dialog.setLocationRelativeTo(frame);

                setPicBtn.addActionListener(ev -> {
                    JFileChooser chooser = new JFileChooser();
                    chooser.setFileFilter(new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif"));
                    int result = chooser.showOpenDialog(dialog);
                    if (result == JFileChooser.APPROVE_OPTION) {
                        ImageIcon icon = new ImageIcon(chooser.getSelectedFile().getAbsolutePath());
                        profileImage[0] = icon.getImage().getScaledInstance(36, 36, Image.SCALE_SMOOTH);
                        profilePanel.repaint();
                        dialog.dispose();
                    }
                });

                removePicBtn.addActionListener(ev -> {
                    profileImage[0] = null;
                    profilePanel.repaint();
                    dialog.dispose();
                });

                dialog.setVisible(true);
            }
        });
        topPanel.add(profilePanel);
        topPanel.add(Box.createHorizontalStrut(10));

        groupSelector.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        groupSelector.addItem("General");
        groupSelector.setSelectedItem("General");
        topPanel.add(new JLabel("Group:"));
        topPanel.add(groupSelector);

        JButton createGroupBtn = new JButton("Create Group");
        JButton joinGroupBtn = new JButton("Join Group");
        JButton logoutBtn = new JButton("Logout");
        // Style buttons
        Font buttonFont = new Font("Segoe UI", Font.PLAIN, 14);
        Color buttonColor = new Color(0, 120, 215);
        Color buttonTextColor = Color.WHITE;
        for (JButton btn : new JButton[]{createGroupBtn, joinGroupBtn, logoutBtn}) {
            btn.setFont(buttonFont);
            btn.setBackground(buttonColor);
            btn.setForeground(buttonTextColor);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        logoutBtn.setBackground(new Color(220, 53, 69));
        topPanel.add(createGroupBtn);
        topPanel.add(joinGroupBtn);
        topPanel.add(logoutBtn);
        frame.add(topPanel, BorderLayout.NORTH);

        // bottom panel
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        JButton sendBtn = new JButton("Send");
        sendBtn.setFont(buttonFont);
        sendBtn.setBackground(buttonColor);
        sendBtn.setForeground(buttonTextColor);
        sendBtn.setFocusPainted(false);
        sendBtn.setBorderPainted(false);
        sendBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendBtn, BorderLayout.EAST);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        // send 
        ActionListener sendAction = e -> {
            String text = inputField.getText().trim();
            if (!text.isEmpty()) {
                if (!currentTarget.isEmpty()) {
                    out.println("@" + currentTarget + ":" + text); // Private
                } else if (!currentGroup.isEmpty()) {
                    out.println("SENDGROUP:" + currentGroup + ":" + text); // Group
                } else {
                    out.println(text); // General
                }
                inputField.setText("");
            }
        };
        sendBtn.addActionListener(sendAction);
        inputField.addActionListener(sendAction);

        // group select
        groupSelector.addActionListener(e -> {
            if (groupSelector.getSelectedIndex() != -1) {
                currentGroup = (String) groupSelector.getSelectedItem();
                currentTarget = "";
                chatPanel.clear();
                out.println("GETGROUPCHAT:" + currentGroup);
            }
        });

        // creat group
        createGroupBtn.addActionListener(e -> {
            String gName = JOptionPane.showInputDialog(frame, "Enter new group name:");
            if (gName != null && !gName.trim().isEmpty()) {
                out.println("CREATEGROUP:" + gName.trim());
            }
        });

        //join group
        joinGroupBtn.addActionListener(e -> {
            String gName = JOptionPane.showInputDialog(frame, "Enter group name to join:");
            if (gName != null && !gName.trim().isEmpty()) {
                out.println("JOINGROUP:" + gName.trim());
            }
        });


        //logout btn
        logoutBtn.addActionListener(e -> {
            try {
                isLoggingOut = true;
                out.println("LOGOUT");
                in.close();
                out.close();
                frame.dispose();
                Welcome welcome = new Welcome();
                welcome.setVisible(true);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        // server listener thread
        new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.startsWith("CONTACTS:")) {
                        String[] users = line.substring(9).split(",");
                        SwingUtilities.invokeLater(() -> {
                            contactListModel.clear();
                            for (String user : users)
                                contactListModel.addElement(user);
                        });
                    } else if (line.startsWith("GROUPS:")) {
                        String[] groups = line.substring(7).split(",");
                        SwingUtilities.invokeLater(() -> {
                            groupSelector.removeAllItems();
                            groupSelector.addItem("General");
                            for (String g : groups)
                                groupSelector.addItem(g);
                        });
                    } else if (line.startsWith("HISTORY:")) {
                        String msg = line.substring(8);
                        String[] parts = msg.split(":", 2);
                        if (parts.length == 2) {
                            String sender = parts[0];
                            String message = parts[1];
                            SwingUtilities.invokeLater(() -> chatPanel.addMessage(message, sender, false));
                        }
                    } else if (line.startsWith("GROUPHISTORY:")) {
                        String msg = line.substring(13);
                        String[] parts = msg.split(":", 2);
                        if (parts.length == 2) {
                            String sender = parts[0];
                            String message = parts[1];
                            SwingUtilities.invokeLater(() -> chatPanel.addMessage(message, sender, true));
                        }
                    } else if (line.startsWith("GROUPCREATED:")) {
                        String gName = line.substring(13);
                        JOptionPane.showMessageDialog(frame, "Group created: " + gName);
                        groupSelector.addItem(gName);
                    } else if (line.startsWith("GROUPERROR:")) {
                        JOptionPane.showMessageDialog(frame, "Error: " + line.substring(11));
                    } else if (line.startsWith("JOINEDGROUP:")) {
                        String gName = line.substring(12);
                        JOptionPane.showMessageDialog(frame, "You joined group: " + gName);
                        groupSelector.addItem(gName);
                    } else {
                        // Handle general or private messages
                        if (line.startsWith("[Private from ")) {
                            String[] parts = line.substring(14).split("]: ", 2);
                            if (parts.length == 2) {
                                String sender = parts[0];
                                String message = parts[1];
                                SwingUtilities.invokeLater(() -> chatPanel.addMessage(message, sender));
                            }
                        } else if (line.startsWith("[Private to ")) {
                            String[] parts = line.substring(12).split("]: ", 2);
                            if (parts.length == 2) {
                                String recipient = parts[0];
                                String message = parts[1];
                                SwingUtilities.invokeLater(() -> chatPanel.addMessage(message, currentUser));
                            }
                        } else if (line.startsWith("[") && line.contains("]")) {
                            String[] parts = line.substring(1).split("] ", 2);
                            if (parts.length == 2) {
                                String[] senderParts = parts[1].split(": ", 2);
                                if (senderParts.length == 2) {
                                    String sender = senderParts[0];
                                    String message = senderParts[1];
                                    boolean isGroup = line.startsWith("[General]") ? true
                                            : line.startsWith("[") && !line.startsWith("[Private");
                                    SwingUtilities.invokeLater(() -> chatPanel.addMessage(message, sender, isGroup));
                                }
                            }
                        }
                    }
                }
            } catch (IOException e) {
                if (!isLoggingOut) {
                    JOptionPane.showMessageDialog(frame, "Disconnected from server.");
                }
            }
        }).start();

        
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    public static void main(String[] args) throws IOException {
        String username = JOptionPane.showInputDialog("Enter your username:");
        new ChatClient("localhost", 1234, username);
    }
}