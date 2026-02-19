import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Notepad extends JFrame {
    private JTabbedPane tabbedPane;
    private JFileChooser fileChooser;
    private Map<JTextArea, String> filePaths;
    private boolean wordWrap = false;
    private boolean statusBar = true;
    private JLabel statusLabel;
    private JDialog findDialog;
    private JDialog replaceDialog;
    private JDialog goToDialog;
    private JTextField findField;
    private JTextField replaceField;
    private JTextField goToField;
    private int lastFindPosition = 0;

    public Notepad() {
        // Set up the frame
        setTitle("Simple Notepad");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialize components
        fileChooser = new JFileChooser();
        filePaths = new HashMap<>();
        tabbedPane = new JTabbedPane();
        tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);

        // Create status bar
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        statusLabel.setPreferredSize(new Dimension(getWidth(), 20));

        // Create menu bar
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem newMenuItem = new JMenuItem("New", new ImageIcon("icons/new.png"));
        JMenuItem openMenuItem = new JMenuItem("Open", new ImageIcon("icons/open.png"));
        JMenuItem saveMenuItem = new JMenuItem("Save", new ImageIcon("icons/save.png"));
        JMenuItem saveAsMenuItem = new JMenuItem("Save As");
        JMenuItem closeTabMenuItem = new JMenuItem("Close Tab");
        JMenuItem exitMenuItem = new JMenuItem("Exit");

        // Set keyboard shortcuts
        newMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        openMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        saveMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveAsMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        closeTabMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, InputEvent.CTRL_DOWN_MASK));
        exitMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, InputEvent.ALT_DOWN_MASK));

        fileMenu.add(newMenuItem);
        fileMenu.add(openMenuItem);
        fileMenu.add(saveMenuItem);
        fileMenu.add(saveAsMenuItem);
        fileMenu.add(closeTabMenuItem);
        fileMenu.addSeparator();
        fileMenu.add(exitMenuItem);

        // Edit menu
        JMenu editMenu = new JMenu("Edit");
        JMenuItem undoMenuItem = new JMenuItem("Undo");
        JMenuItem cutMenuItem = new JMenuItem("Cut");
        JMenuItem copyMenuItem = new JMenuItem("Copy");
        JMenuItem pasteMenuItem = new JMenuItem("Paste");
        JMenuItem deleteMenuItem = new JMenuItem("Delete");
        JMenuItem findMenuItem = new JMenuItem("Find");
        JMenuItem findNextMenuItem = new JMenuItem("Find Next");
        JMenuItem replaceMenuItem = new JMenuItem("Replace");
        JMenuItem goToMenuItem = new JMenuItem("Go To");
        JMenuItem selectAllMenuItem = new JMenuItem("Select All");
        JMenuItem timeDateMenuItem = new JMenuItem("Time/Date");

        // Set keyboard shortcuts for Edit menu
        undoMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        cutMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        copyMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        pasteMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK));
        deleteMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        findMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK));
        findNextMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0));
        replaceMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK));
        goToMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK));
        selectAllMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK));
        timeDateMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));

        editMenu.add(undoMenuItem);
        editMenu.addSeparator();
        editMenu.add(cutMenuItem);
        editMenu.add(copyMenuItem);
        editMenu.add(pasteMenuItem);
        editMenu.add(deleteMenuItem);
        editMenu.addSeparator();
        editMenu.add(findMenuItem);
        editMenu.add(findNextMenuItem);
        editMenu.add(replaceMenuItem);
        editMenu.add(goToMenuItem);
        editMenu.addSeparator();
        editMenu.add(selectAllMenuItem);
        editMenu.add(timeDateMenuItem);

        // Format menu
        JMenu formatMenu = new JMenu("Format");
        JMenuItem wordWrapMenuItem = new JMenuItem("Word Wrap");
        JMenuItem fontMenuItem = new JMenuItem("Font");

        formatMenu.add(wordWrapMenuItem);
        formatMenu.add(fontMenuItem);

        // View menu
        JMenu viewMenu = new JMenu("View");
        JCheckBoxMenuItem statusBarItem = new JCheckBoxMenuItem("Status Bar");

        viewMenu.add(statusBarItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(formatMenu);
        menuBar.add(viewMenu);
        setJMenuBar(menuBar);

        // Add components to frame
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        // Add action listeners
        newMenuItem.addActionListener(e -> newFile());
        openMenuItem.addActionListener(e -> openFile());
        saveMenuItem.addActionListener(e -> saveFile());
        saveAsMenuItem.addActionListener(e -> saveFileAs());
        closeTabMenuItem.addActionListener(e -> closeCurrentTab());
        exitMenuItem.addActionListener(e -> exitApplication());

        undoMenuItem.addActionListener(e -> undo());
        cutMenuItem.addActionListener(e -> getCurrentTextArea().cut());
        copyMenuItem.addActionListener(e -> getCurrentTextArea().copy());
        pasteMenuItem.addActionListener(e -> getCurrentTextArea().paste());
        deleteMenuItem.addActionListener(e -> getCurrentTextArea().replaceSelection(""));
        findMenuItem.addActionListener(e -> showFindDialog());
        findNextMenuItem.addActionListener(e -> findNext());
        replaceMenuItem.addActionListener(e -> showReplaceDialog());
        goToMenuItem.addActionListener(e -> showGoToDialog());
        selectAllMenuItem.addActionListener(e -> getCurrentTextArea().selectAll());
        timeDateMenuItem.addActionListener(e -> insertTimeDate());

        wordWrapMenuItem.addActionListener(e -> {
            wordWrap = !wordWrap;
            if (tabbedPane.getTabCount() > 0) {
                getCurrentTextArea().setLineWrap(wordWrap);
                getCurrentTextArea().setWrapStyleWord(wordWrap);
            }
        });

        fontMenuItem.addActionListener(e -> showFontDialog());

        statusBarItem.setSelected(true);
        statusBarItem.addActionListener(e -> {
            statusBar = statusBarItem.isSelected();
            statusLabel.setVisible(statusBar);
        });

        // Create initial tab
        newFile();
    }

    private JTextArea getCurrentTextArea() {
        return (JTextArea) ((JScrollPane) tabbedPane.getSelectedComponent()).getViewport().getView();
    }

    private void newFile() {
        JTextArea textArea = new JTextArea();
        textArea.setFont(new Font("Arial", Font.PLAIN, 14));
        textArea.setLineWrap(wordWrap);
        textArea.setWrapStyleWord(wordWrap);
        JScrollPane scrollPane = new JScrollPane(textArea);
        
        String tabTitle = "Untitled " + (tabbedPane.getTabCount() + 1);
        int index = tabbedPane.getTabCount();
        tabbedPane.addTab(tabTitle, scrollPane);
        tabbedPane.setSelectedComponent(scrollPane);
        
        filePaths.put(textArea, null);
        updateTitle();
        updateStatusBar("New file created");
    }

    private void openFile() {
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                JTextArea textArea = new JTextArea();
                textArea.setFont(new Font("Arial", Font.PLAIN, 14));
                textArea.setLineWrap(wordWrap);
                textArea.setWrapStyleWord(wordWrap);
                JScrollPane scrollPane = new JScrollPane(textArea);

                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line;
                while ((line = reader.readLine()) != null) {
                    textArea.append(line + "\n");
                }
                reader.close();

                tabbedPane.addTab(file.getName(), scrollPane);
                tabbedPane.setSelectedComponent(scrollPane);
                filePaths.put(textArea, file.getPath());
                updateTitle();
                updateStatusBar("File opened: " + file.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error reading file",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveFile() {
        JTextArea textArea = getCurrentTextArea();
        String currentPath = filePaths.get(textArea);
        
        if (currentPath == null) {
            saveFileAs();
        } else {
            try {
                FileWriter writer = new FileWriter(currentPath);
                writer.write(textArea.getText());
                writer.close();
                updateTitle();
                updateStatusBar("File saved: " + new File(currentPath).getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error saving file",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveFileAs() {
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".txt")) {
                    file = new File(file.getPath() + ".txt");
                }
                FileWriter writer = new FileWriter(file);
                writer.write(getCurrentTextArea().getText());
                writer.close();
                
                filePaths.put(getCurrentTextArea(), file.getPath());
                int index = tabbedPane.getSelectedIndex();
                tabbedPane.setTitleAt(index, file.getName());
                updateTitle();
                updateStatusBar("File saved as: " + file.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error saving file",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void closeCurrentTab() {
        if (tabbedPane.getTabCount() == 0) return;

        JTextArea textArea = getCurrentTextArea();
        if (textArea.getText().length() > 0) {
            int response = JOptionPane.showConfirmDialog(this,
                    "Do you want to save changes?",
                    "Save Changes",
                    JOptionPane.YES_NO_CANCEL_OPTION);
            
            if (response == JOptionPane.YES_OPTION) {
                saveFile();
            } else if (response == JOptionPane.CANCEL_OPTION) {
                return;
            }
        }

        filePaths.remove(textArea);
        tabbedPane.remove(tabbedPane.getSelectedComponent());
        updateTitle();
        updateStatusBar("Tab closed");
    }

    private void exitApplication() {
        while (tabbedPane.getTabCount() > 0) {
            closeCurrentTab();
        }
        System.exit(0);
    }

    private void updateTitle() {
        if (tabbedPane.getTabCount() == 0) {
            setTitle("Simple Notepad");
            return;
        }

        JTextArea textArea = getCurrentTextArea();
        String filePath = filePaths.get(textArea);
        String title = filePath != null ? filePath : "Untitled";
        setTitle("Simple Notepad - " + title);
    }

    private void updateStatusBar(String message) {
        if (statusBar) {
            statusLabel.setText(message);
        }
    }

    private void undo() {
        if (tabbedPane.getTabCount() > 0) {
            getCurrentTextArea().undo();
        }
    }

    private void showFindDialog() {
        if (findDialog == null) {
            findDialog = new JDialog(this, "Find", false);
            findDialog.setLayout(new BorderLayout());
            
            JPanel panel = new JPanel(new FlowLayout());
            findField = new JTextField(20);
            JButton findButton = new JButton("Find Next");
            JButton cancelButton = new JButton("Cancel");
            
            panel.add(new JLabel("Find what:"));
            panel.add(findField);
            panel.add(findButton);
            panel.add(cancelButton);
            
            findDialog.add(panel, BorderLayout.CENTER);
            
            findButton.addActionListener(e -> findNext());
            cancelButton.addActionListener(e -> findDialog.dispose());
            
            findDialog.pack();
            findDialog.setLocationRelativeTo(this);
        }
        findDialog.setVisible(true);
    }

    private void showReplaceDialog() {
        if (replaceDialog == null) {
            replaceDialog = new JDialog(this, "Replace", false);
            replaceDialog.setLayout(new BorderLayout());
            
            JPanel panel = new JPanel(new FlowLayout());
            findField = new JTextField(20);
            replaceField = new JTextField(20);
            JButton findButton = new JButton("Find Next");
            JButton replaceButton = new JButton("Replace");
            JButton replaceAllButton = new JButton("Replace All");
            JButton cancelButton = new JButton("Cancel");
            
            panel.add(new JLabel("Find what:"));
            panel.add(findField);
            panel.add(findButton);
            panel.add(new JLabel("Replace with:"));
            panel.add(replaceField);
            panel.add(replaceButton);
            panel.add(replaceAllButton);
            panel.add(cancelButton);
            
            replaceDialog.add(panel, BorderLayout.CENTER);
            
            findButton.addActionListener(e -> findNext());
            replaceButton.addActionListener(e -> replace());
            replaceAllButton.addActionListener(e -> replaceAll());
            cancelButton.addActionListener(e -> replaceDialog.dispose());
            
            replaceDialog.pack();
            replaceDialog.setLocationRelativeTo(this);
        }
        replaceDialog.setVisible(true);
    }

    private void showGoToDialog() {
        if (goToDialog == null) {
            goToDialog = new JDialog(this, "Go To Line", false);
            goToDialog.setLayout(new BorderLayout());
            
            JPanel panel = new JPanel(new FlowLayout());
            goToField = new JTextField(10);
            JButton goButton = new JButton("Go To");
            JButton cancelButton = new JButton("Cancel");
            
            panel.add(new JLabel("Line number:"));
            panel.add(goToField);
            panel.add(goButton);
            panel.add(cancelButton);
            
            goToDialog.add(panel, BorderLayout.CENTER);
            
            goButton.addActionListener(e -> goToLine());
            cancelButton.addActionListener(e -> goToDialog.dispose());
            
            goToDialog.pack();
            goToDialog.setLocationRelativeTo(this);
        }
        goToDialog.setVisible(true);
    }

    private void findNext() {
        if (findField == null || findField.getText().isEmpty()) {
            showFindDialog();
            return;
        }

        String searchText = findField.getText();
        JTextArea textArea = getCurrentTextArea();
        String content = textArea.getText();
        
        int index = content.indexOf(searchText, lastFindPosition);
        if (index != -1) {
            textArea.setSelectionStart(index);
            textArea.setSelectionEnd(index + searchText.length());
            lastFindPosition = index + 1;
        } else {
            lastFindPosition = 0;
            JOptionPane.showMessageDialog(this, "Cannot find \"" + searchText + "\"", "Notepad", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void replace() {
        if (findField == null || replaceField == null) return;
        
        JTextArea textArea = getCurrentTextArea();
        String selectedText = textArea.getSelectedText();
        
        if (selectedText != null && selectedText.equals(findField.getText())) {
            textArea.replaceSelection(replaceField.getText());
        }
        findNext();
    }

    private void replaceAll() {
        if (findField == null || replaceField == null) return;
        
        JTextArea textArea = getCurrentTextArea();
        String content = textArea.getText();
        String findText = findField.getText();
        String replaceText = replaceField.getText();
        
        content = content.replace(findText, replaceText);
        textArea.setText(content);
    }

    private void goToLine() {
        try {
            int lineNumber = Integer.parseInt(goToField.getText());
            JTextArea textArea = getCurrentTextArea();
            String content = textArea.getText();
            String[] lines = content.split("\n");
            
            if (lineNumber > 0 && lineNumber <= lines.length) {
                int position = 0;
                for (int i = 0; i < lineNumber - 1; i++) {
                    position += lines[i].length() + 1;
                }
                textArea.setCaretPosition(position);
                goToDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid line number", "Notepad", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid line number", "Notepad", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void insertTimeDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss dd/MM/yyyy");
        String timeDate = sdf.format(new Date());
        getCurrentTextArea().replaceSelection(timeDate);
    }

    private void showFontDialog() {
        JTextArea textArea = getCurrentTextArea();
        Font currentFont = textArea.getFont();
        
        JFontChooser fontChooser = new JFontChooser();
        fontChooser.setSelectedFont(currentFont);
        
        int result = JOptionPane.showConfirmDialog(this, fontChooser, "Font", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            Font newFont = fontChooser.getSelectedFont();
            textArea.setFont(newFont);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Notepad().setVisible(true);
        });
    }
}

// Font Chooser Dialog
class JFontChooser extends JPanel {
    private JList<String> fontNameList;
    private JList<String> fontStyleList;
    private JList<String> fontSizeList;
    private JTextField sampleText;
    private Font selectedFont;

    public JFontChooser() {
        setLayout(new BorderLayout());
        
        // Get available fonts
        String[] fontNames = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        String[] fontStyles = {"Plain", "Bold", "Italic", "Bold Italic"};
        String[] fontSizes = {"8", "9", "10", "11", "12", "14", "16", "18", "20", "22", "24", "26", "28", "36", "48", "72"};
        
        fontNameList = new JList<>(fontNames);
        fontStyleList = new JList<>(fontStyles);
        fontSizeList = new JList<>(fontSizes);
        
        JPanel listsPanel = new JPanel(new GridLayout(1, 3));
        listsPanel.add(new JScrollPane(fontNameList));
        listsPanel.add(new JScrollPane(fontStyleList));
        listsPanel.add(new JScrollPane(fontSizeList));
        
        sampleText = new JTextField("AaBbYyZz");
        sampleText.setHorizontalAlignment(JTextField.CENTER);
        
        add(listsPanel, BorderLayout.CENTER);
        add(sampleText, BorderLayout.SOUTH);
        
        // Add listeners
        ListSelectionListener listener = e -> updateSample();
        fontNameList.addListSelectionListener(listener);
        fontStyleList.addListSelectionListener(listener);
        fontSizeList.addListSelectionListener(listener);
        
        // Set initial selections
        fontNameList.setSelectedValue("Arial", true);
        fontStyleList.setSelectedIndex(0);
        fontSizeList.setSelectedValue("12", true);
    }

    private void updateSample() {
        String fontName = fontNameList.getSelectedValue();
        int fontStyle = fontStyleList.getSelectedIndex();
        int fontSize = Integer.parseInt(fontSizeList.getSelectedValue());
        
        selectedFont = new Font(fontName, fontStyle, fontSize);
        sampleText.setFont(selectedFont);
    }

    public Font getSelectedFont() {
        return selectedFont;
    }

    public void setSelectedFont(Font font) {
        selectedFont = font;
        fontNameList.setSelectedValue(font.getFamily(), true);
        fontStyleList.setSelectedIndex(font.getStyle());
        fontSizeList.setSelectedValue(String.valueOf(font.getSize()), true);
        sampleText.setFont(font);
    }
} 