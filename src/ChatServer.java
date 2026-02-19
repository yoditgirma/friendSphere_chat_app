import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;

public class ChatServer {
    private static Map<String, PrintWriter> clientWriters = new HashMap<>();

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(1234);
        System.out.println("Chat Server started...");

        while (true) {
            Socket socket = serverSocket.accept();
            new ClientHandler(socket).start();
        }
    }

    static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String userName;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        private boolean groupExists(String groupName) {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "SELECT id FROM `groups` WHERE name = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, groupName);
                ResultSet rs = stmt.executeQuery();
                return rs.next();
            } catch (SQLException e) {
                System.out.println("Group existence check failed: " + e.getMessage());
                return false;
            }
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                userName = in.readLine();
                synchronized (clientWriters) {
                    clientWriters.put(userName, out);
                }
                sendContactList();

                String msg;
                while ((msg = in.readLine()) != null) {
                    if (msg.startsWith("@")) {
                        String[] parts = msg.split(":", 2);
                        if (parts.length == 2) {
                            String recipient = parts[0].substring(1);
                            String message = parts[1];
                            saveMessage(userName, recipient, message);
                            PrintWriter recipientOut = clientWriters.get(recipient);
                            if (recipientOut != null) {
                                recipientOut.println("[Private from " + userName + "]: " + message);
                            }
                            out.println("[Private to " + recipient + "]: " + message);
                        }
                    } else if (msg.startsWith("GETCHAT:")) {
                        String contact = msg.split(":", 2)[1];
                        List<String> chats = getChatHistory(userName, contact);
                        for (String c : chats) {
                            out.println("HISTORY:" + c);
                        }
                    } else if (msg.startsWith("GETGROUPCHAT:")) {
                        String groupName = msg.split(":", 2)[1];
                        List<String> groupChats = getGroupChatHistory(groupName);
                        for (String c : groupChats) {
                            out.println("GROUPHISTORY:" + c);
                        }
                    } else if (msg.startsWith("CREATEGROUP:")) {
                        String groupName = msg.split(":", 2)[1].trim();
                        if (!groupExists(groupName)) {
                            boolean created = createGroup(groupName);
                            if (created) {
                                addUserToGroup(groupName, userName);
                                out.println("GROUPCREATED:" + groupName);
                                sendContactList();
                            } else {
                                out.println("GROUPERROR:Failed to create group due to DB error.");
                            }
                        } else {
                            out.println("GROUPERROR:Group '" + groupName + "' already exists.");
                        }
                    } else if (msg.startsWith("JOINGROUP:")) {
                        String groupName = msg.split(":", 2)[1];
                        if (groupExists(groupName)) {
                            addUserToGroup(groupName, userName);
                            out.println("JOINEDGROUP:" + groupName);
                            sendContactList();
                        } else {
                            out.println("GROUPERROR:Group '" + groupName
                                    + "' does not exist. Please ask someone to create it first.");
                        }
                    } else if (msg.startsWith("SENDGROUP:")) {
                        String[] parts = msg.split(":", 3);
                        if (parts.length >= 3) {
                            String groupName = parts[1];
                            String groupMsg = parts[2];

                            saveMessage(userName, groupName, groupMsg);
                            List<String> members = getGroupMembers(groupName);

                            for (String member : members) {
                                PrintWriter writer = clientWriters.get(member);
                                if (writer != null) {
                                    writer.println("[" + groupName + "] " + userName + ": " + groupMsg);
                                }
                            }
                        }
                    } else {
                        saveMessage(userName, "General", msg);
                        for (Map.Entry<String, PrintWriter> entry : clientWriters.entrySet()) {
                            entry.getValue().println("[General] " + userName + ": " + msg);
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Client disconnected: " + userName + " - " + e.getMessage());
            } finally {
                synchronized (clientWriters) {
                    clientWriters.remove(userName);
                }
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }

        private void sendContactList() {
            try (Connection conn = DBUtil.getConnection()) {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT username FROM users");
                StringBuilder sb = new StringBuilder("CONTACTS:");
                while (rs.next()) {
                    String user = rs.getString("username");
                    if (!user.equals(userName)) {
                        sb.append(user).append(",");
                    }
                }
                if (sb.length() > 9 && sb.charAt(sb.length() - 1) == ',')
                    sb.setLength(sb.length() - 1);
                out.println(sb.toString());

                // Group list
                String sql = "SELECT name FROM `groups` g JOIN group_members gm ON g.id = gm.group_id WHERE gm.username = ?";
                PreparedStatement stmt2 = conn.prepareStatement(sql);
                stmt2.setString(1, userName);
                ResultSet rsGroups = stmt2.executeQuery();
                StringBuilder groups = new StringBuilder("GROUPS:");
                while (rsGroups.next()) {
                    groups.append(rsGroups.getString("name")).append(",");
                }
                if (groups.length() > 7 && groups.charAt(groups.length() - 1) == ',')
                    groups.setLength(groups.length() - 1);
                out.println(groups.toString());

            } catch (SQLException e) {
                out.println("Failed to fetch contact/group list.");
                System.out.println("SQL Error in sendContactList(): " + e.getMessage());
            }
        }

        private void saveMessage(String sender, String recipient, String message) {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "INSERT INTO messages (sender, receiver, content) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, sender);
                stmt.setString(2, recipient);
                stmt.setString(3, message);
                stmt.executeUpdate();
            } catch (SQLException e) {
                System.out.println("Message DB error: " + e.getMessage());
            }
        }

        private List<String> getChatHistory(String user1, String user2) {
            List<String> chat = new ArrayList<>();
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "SELECT sender, content FROM messages " +
                        "WHERE (sender=? AND receiver=?) OR (sender=? AND receiver=?) " +
                        "ORDER BY id ASC";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, user1);
                stmt.setString(2, user2);
                stmt.setString(3, user2);
                stmt.setString(4, user1);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    chat.add(rs.getString("sender") + ": " + rs.getString("content"));
                }
            } catch (SQLException e) {
                chat.add("Failed to load chat history.");
                System.out.println("SQL Error in getChatHistory(): " + e.getMessage());
            }
            return chat;
        }

        private List<String> getGroupChatHistory(String groupName) {
            List<String> chat = new ArrayList<>();
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "SELECT sender, content FROM messages WHERE receiver = ? ORDER BY id ASC";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, groupName);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    chat.add(rs.getString("sender") + ": " + rs.getString("content"));
                }
            } catch (SQLException e) {
                chat.add("Failed to load group chat.");
                System.out.println("SQL Error in getGroupChatHistory(): " + e.getMessage());
            }
            return chat;
        }

        private boolean createGroup(String groupName) {
            try (Connection conn = DBUtil.getConnection()) {
                String insertSql = "INSERT INTO `groups` (name) VALUES (?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setString(1, groupName);
                int rowsAffected = insertStmt.executeUpdate();
                return rowsAffected > 0;
            } catch (SQLException e) {
                System.out.println("Group creation failed: " + e.getMessage());
                out.println("GROUPERROR:" + e.getMessage());
                return false;
            }
        }

        private void addUserToGroup(String groupName, String user) {
            try (Connection conn = DBUtil.getConnection()) {
                String checkSQL = "SELECT id FROM `groups` WHERE name = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkSQL);
                checkStmt.setString(1, groupName);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next()) {
                    int groupId = rs.getInt("id");

                    // Check if already a member
                    String existSQL = "SELECT * FROM group_members WHERE group_id = ? AND username = ?";
                    PreparedStatement existStmt = conn.prepareStatement(existSQL);
                    existStmt.setInt(1, groupId);
                    existStmt.setString(2, user);
                    ResultSet existRs = existStmt.executeQuery();

                    if (!existRs.next()) {
                        String insertSQL = "INSERT INTO group_members (group_id, username) VALUES (?, ?)";
                        PreparedStatement insertStmt = conn.prepareStatement(insertSQL);
                        insertStmt.setInt(1, groupId);
                        insertStmt.setString(2, user);
                        insertStmt.executeUpdate();
                    }
                }
            } catch (SQLException e) {
                System.out.println("Join group error: " + e.getMessage());
            }
        }

        private List<String> getGroupMembers(String groupName) {
            List<String> members = new ArrayList<>();
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "SELECT username FROM group_members WHERE group_id = (SELECT id FROM `groups` WHERE name = ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, groupName);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    members.add(rs.getString("username"));
                }
            } catch (SQLException e) {
                System.out.println("Get group members error: " + e.getMessage());
            }
            return members;
        }
    }
}