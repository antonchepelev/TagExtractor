import javax.swing.JFileChooser;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class TagExtractor {
    static File defaultDir = new File("C:\\Users\\anton\\IdeaProjects\\TagExtractor\\");
    static Map<String, Integer> tagFrequencies = new TreeMap<>();


    public static Set<String> loadStopWordsFromFile(String stopWordsPath) {


        return loadStopWords(stopWordsPath);
    }

    public static ArrayList<String> loadWordsFromFile(String textFilePath){

        return loadWords(textFilePath);

    }






    public static Map<String, Integer> addTagFrequencies(String textFilePath, String stopWordsPath) {
        tagFrequencies.clear(); // ← clear old results

        // Count words (ignoring stop words)
        ArrayList<String> wordlist = loadWordsFromFile(textFilePath);
        Set<String> stopWords = loadStopWordsFromFile(stopWordsPath);
        for (String word : wordlist) {
            String cleaned = word.toLowerCase();

            if (cleaned.matches(".*\\d.*")) continue;

            cleaned = cleaned.replaceAll("[^a-z]", "");

            if (!cleaned.isEmpty() && !stopWords.contains(cleaned)) {
                tagFrequencies.put(cleaned, tagFrequencies.getOrDefault(cleaned, 0) + 1);
            }
        }

        return tagFrequencies;
    }



    // Helper method to load stop words from file
    private static Set<String> loadStopWords(String filePath) {
        Set<String> stopWords = new HashSet<>();
        try (Scanner scanner = new Scanner(new File(filePath))) {
            while (scanner.hasNextLine()) {
                String word = scanner.nextLine().trim().toLowerCase();
                if (!word.isEmpty()) {
                    stopWords.add(word);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Stop words file not found: " + e.getMessage());
        }
        return stopWords;
    }

    // Helper method to load stop words from file
    private static ArrayList<String> loadWords(String filePath) {
        ArrayList<String> wordlist = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File(filePath))) {
            while (scanner.hasNext()) {
                String word = scanner.next().trim().toLowerCase();
                if (!word.isEmpty()) wordlist.add(word);
            }

        } catch (FileNotFoundException e) {
            System.out.println("Word file not found: " + e.getMessage());
        }
        return wordlist;
    }
    protected static String chooseFilePath(File defaultDir, String dialogTitle) {
        JFileChooser chooser = new JFileChooser(defaultDir);
        chooser.setDialogTitle(dialogTitle);
        int result = chooser.showOpenDialog(null);
        if (result == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile().getAbsolutePath();
        }
        return null; // User canceled
    }

    protected static String chooseFileName(String filePath) {

        if (filePath != null) {
            File file = new File(filePath);
            return file.getName(); // just the name
        }
        return null;
    }


}
