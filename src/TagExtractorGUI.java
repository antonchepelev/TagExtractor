import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Map;

public class TagExtractorGUI {

    private final JFrame frame;
    private JButton openTextFileButton;
    private JButton openStopWordsButton;
    private JButton generateButton;
    private JButton saveResultsButton;
    private JTextArea resultArea;
    private String textFilePath;
    private String stopWordsPath;
    private Map<String, Integer> tagFrequenciesMap;

    public TagExtractorGUI() {
        frame = new JFrame("Tag / Keyword Extractor");
        frame.setSize(600, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        // Add main panels
        frame.add(createTopPanel(), BorderLayout.NORTH);
        frame.add(createCenterPanel(), BorderLayout.CENTER);
    }

    // === Panel Creation Methods ===
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new GridLayout(1, 4, 10, 10));

        openTextFileButton = new JButton("Open Text File");
        openStopWordsButton = new JButton("Open Stop Words File");
        generateButton = new JButton("Generate");
        saveResultsButton = new JButton("Save Results");


        setupFileButton(openTextFileButton, "Select a Text File");
        setupFileButton(openStopWordsButton, "Select a Stop Words File");
        setupGenerateButton(generateButton);
        setupSaveResultsButton(saveResultsButton);



        topPanel.add(openTextFileButton);
        topPanel.add(openStopWordsButton);
        topPanel.add(generateButton);
        topPanel.add(saveResultsButton);


        return topPanel;
    }

    private void setupFileButton(JButton button, String dialogTitle){
        button.addActionListener(_ -> {
            String filePath = TagExtractor.chooseFilePath(TagExtractor.defaultDir, dialogTitle);
            if (filePath != null) {
                button.setText(TagExtractor.chooseFileName(filePath));

                // Store the path in the right variable
                if (button == openTextFileButton) {
                    textFilePath = filePath;
                } else if (button == openStopWordsButton) {
                    stopWordsPath = filePath;
                }
            }
        });

    }
    private void setupGenerateButton(JButton button){
        button.addActionListener(_ -> {
            try {
                if (textFilePath == null || textFilePath.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please select a text file first.");
                    return;
                }
                if (stopWordsPath == null || stopWordsPath.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please select a stop words file first.");
                    return;
                }


                tagFrequenciesMap = TagExtractor.addTagFrequencies(textFilePath, stopWordsPath);

                if (tagFrequenciesMap != null) {
                    resultArea.setText(""); // clear old text
                    for (Map.Entry<String, Integer> entry : tagFrequenciesMap.entrySet()) {
                        resultArea.append(entry.getKey() + ": " + entry.getValue() + "\n");
                    }
                }

                // your processing logic here
            } catch (Exception ex) {

                JOptionPane.showMessageDialog(null, "An error occurred: " + ex.getMessage());
            }
        });
    }
    private void setupSaveResultsButton(JButton button){
        button.addActionListener(_ -> {
            //makes sure to check whether the map is empty or not
            if (tagFrequenciesMap == null || tagFrequenciesMap.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "No tags to save. Generate first.", "Nothing to save",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JFileChooser saver = new JFileChooser(TagExtractor.defaultDir);
            saver.setDialogTitle("Save tags and frequencies");
            saver.setSelectedFile(new File("tags.txt")); // default filename
            int choice = saver.showSaveDialog(frame);
            if (choice != JFileChooser.APPROVE_OPTION) return;

            File outFile = saver.getSelectedFile();

            //make sure the extension placeholder ends with .txt
            if (!outFile.getName().contains(".")) {
                outFile = new File(outFile.getAbsolutePath() + ".txt");
            }

            try (java.io.PrintWriter pw = new java.io.PrintWriter(outFile)) {

                for (Map.Entry<String, Integer> entry : tagFrequenciesMap.entrySet()) {
                    pw.println(entry.getKey() + ": " + entry.getValue());
                }


                JOptionPane.showMessageDialog(frame, "Saved results to: " + outFile.getName(), "Saved",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {

                JOptionPane.showMessageDialog(frame, "Error saving file: " + ex.getMessage(), "Save Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }


    private JScrollPane createCenterPanel() {
        resultArea = new JTextArea();
        resultArea.setEditable(false);



        return new JScrollPane(resultArea);
    }

    // === Display ===
    public void show() {
        frame.setVisible(true);
    }


    // === Main ===
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TagExtractorGUI().show());
    }
}
