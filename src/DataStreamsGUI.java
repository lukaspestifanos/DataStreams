import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class DataStreamsGUI extends JFrame {

    private JTextArea originalArea, filteredArea;
    private JTextField searchField;
    private JButton loadBtn, searchBtn, quitBtn;
    private JLabel fileLabel;
    private Path loadedPath;
    private FileSearchProcessor processor = new FileSearchProcessor();

    public DataStreamsGUI() {
        setTitle("Data Streams File Search");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLayout(new BorderLayout(10, 10));

        // Top panel - controls
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        loadBtn = new JButton("Load File");
        searchBtn = new JButton("Search");
        quitBtn = new JButton("Quit");
        searchBtn.setEnabled(false);
        JLabel searchLabel = new JLabel("Search:");
        searchField = new JTextField(20);
        fileLabel = new JLabel("No file loaded.");

        topPanel.add(loadBtn);
        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(quitBtn);
        topPanel.add(fileLabel);
        add(topPanel, BorderLayout.NORTH);

        // Two parallel text areas
        originalArea = new JTextArea();
        originalArea.setEditable(false);
        originalArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        filteredArea = new JTextArea();
        filteredArea.setEditable(false);
        filteredArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(new JLabel("Original File:"), BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(originalArea), BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(new JLabel("Filtered Results:"), BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(filteredArea), BorderLayout.CENTER);

        centerPanel.add(leftPanel);
        centerPanel.add(rightPanel);
        add(centerPanel, BorderLayout.CENTER);

        // Button listeners
        loadBtn.addActionListener(e -> loadFile());
        searchBtn.addActionListener(e -> searchFile());
        quitBtn.addActionListener(e -> System.exit(0));

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            loadedPath = chooser.getSelectedFile().toPath();
            fileLabel.setText("Loaded: " + loadedPath.getFileName());
            try {
                List<String> lines = processor.getAllLines(loadedPath);
                originalArea.setText(String.join("\n", lines));
                filteredArea.setText("");
                searchBtn.setEnabled(true);
            } catch (IOException ex) {
                showError("Error loading file: " + ex.getMessage());
            }
        }
    }

    private void searchFile() {
        String term = searchField.getText().trim();
        if (term.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a search string.");
            return;
        }
        try {
            List<String> results = processor.searchLines(loadedPath, term);
            if (results.isEmpty()) {
                filteredArea.setText("No matches found for: " + term);
            } else {
                filteredArea.setText(String.join("\n", results));
            }
        } catch (IOException ex) {
            showError("Error searching file: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}