import java.util.LinkedList;
import java.util.Stack;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Project Title : Text Editor with Undo/Redo
 * Project Number: PS 78
 * Student      : Badal Raj
 * Branch       : CSE (AI & ML)
 * Class        : 3F
 * Instructor   : Mr. Suryamani Verma
 *
 * Description:
 * A console-based text editor that stores a document as a list of lines.
 * It supports adding lines, undo, redo, displaying the document,
 * searching for words, and counting word occurrences.
 *
 * Data structures used:
 * 1. LinkedList - stores document lines.
 * 2. Stack      - stores lines for undo.
 * 3. Stack      - stores lines for redo.
 * 4. HashMap    - stores word frequencies.
 *
 * Compile: javac Main.java
 * Run    : java Main
 */
public class Main {

    private static final Scanner INPUT = new Scanner(System.in);

    private static final String APP_NAME =
            "TEXT EDITOR WITH UNDO / REDO";

    private static final String SEPARATOR =
            "--------------------------------------------------";

    private static final String WORD_PATTERN =
            "[\\p{L}\\p{N}_']+";

    private static final LinkedList<String> document =
            new LinkedList<>();

    /*
     * undoStack stores lines that can be removed by Undo.
     * redoStack stores lines that were removed by Undo.
     */
    private static final Stack<String> undoStack =
            new Stack<>();

    private static final Stack<String> redoStack =
            new Stack<>();

    /*
     * wordCount stores each word in lowercase and its frequency.
     * Example: hello -> 2
     */
    private static final HashMap<String, Integer> wordCount =
            new HashMap<>();

    private static boolean running = true;

    public static void main(String[] args) {
        showWelcomeMessage();

        while (running) {
            showMainMenu();

            int choice = readInteger(
                    "Enter your choice: ",
                    0,
                    8
            );

            processChoice(choice);
        }

        closeApplication();
    }

    /**
     * Displays the application title and project information.
     */
    private static void showWelcomeMessage() {
        printLine();
        System.out.println("       " + APP_NAME);
        printLine();

        System.out.println("Project No. : PS 78");
        System.out.println("Language    : Java");
        System.out.println("Student     : Badal Raj");
        System.out.println("Branch      : CSE (AI & ML)");
        System.out.println("Class       : 3F");

        printLine();
        System.out.println("Welcome! Create and manage your document.");
        printLine();
    }

    /**
     * Displays all available operations.
     */
    private static void showMainMenu() {
        System.out.println();
        printLine();
        System.out.println("                  MAIN MENU");
        printLine();

        System.out.println("1. Add a new line");
        System.out.println("2. Undo last added line");
        System.out.println("3. Redo last undone line");
        System.out.println("4. Display document");
        System.out.println("5. Find a word");
        System.out.println("6. Count word occurrences");
        System.out.println("7. Show document statistics");
        System.out.println("8. Clear document");
        System.out.println("0. Exit");

        printLine();
        System.out.println("Document lines : " + document.size());
        System.out.println("Undo available : " + undoStack.size());
        System.out.println("Redo available : " + redoStack.size());
        printLine();
    }

    /**
     * Calls the method associated with the selected menu option.
     *
     * @param choice selected menu option
     */
    private static void processChoice(int choice) {
        switch (choice) {
            case 1:
                addLine();
                break;

            case 2:
                undo();
                break;

            case 3:
                redo();
                break;

            case 4:
                displayDocument();
                break;

            case 5:
                findWord();
                break;

            case 6:
                countWordOccurrences();
                break;

            case 7:
                showStatistics();
                break;

            case 8:
                clearDocument();
                break;

            case 0:
                running = false;
                break;

            default:
                showInvalidChoiceMessage();
        }
    }

    /**
     * Adds a new line at the end of the document.
     *
     * The new line is pushed onto the undo stack.
     * A new addition clears the redo history.
     * The word frequency map is updated afterwards.
     */
    private static void addLine() {
        System.out.println();
        printLine();
        System.out.println("                 ADD NEW LINE");
        printLine();

        System.out.print("Enter text: ");
        String line = INPUT.nextLine();

        if (line.trim().isEmpty()) {
            System.out.println("Empty lines are not allowed.");
            return;
        }

        document.addLast(line);
        undoStack.push(line);

        /*
         * A new action after Undo creates a new history.
         * Therefore, the old redo history must be cleared.
         */
        redoStack.clear();

        rebuildWordCount();

        System.out.println("Line added successfully.");
        System.out.println(
                "Line number: " + document.size()
        );
    }

    /**
     * Removes the most recently added line.
     *
     * The removed line is pushed onto the redo stack
     * so that it can be restored later.
     */
    private static void undo() {
        System.out.println();
        printLine();
        System.out.println("                    UNDO");
        printLine();

        if (document.isEmpty() || undoStack.isEmpty()) {
            System.out.println("Nothing to undo.");
            System.out.println("Document: (empty)");
            return;
        }

        String removedLine = undoStack.pop();

        if (!document.isEmpty()) {
            document.removeLast();
        }

        redoStack.push(removedLine);
        rebuildWordCount();

        System.out.println("Undo successful.");
        System.out.println("Removed line: " + removedLine);
        System.out.println(
                "Remaining lines: " + document.size()
        );
    }

    /**
     * Restores the last line removed by Undo.
     *
     * The restored line is pushed back onto the undo stack.
     */
    private static void redo() {
        System.out.println();
        printLine();
        System.out.println("                    REDO");
        printLine();

        if (redoStack.isEmpty()) {
            System.out.println("Nothing to redo.");
            return;
        }

        String restoredLine = redoStack.pop();

        document.addLast(restoredLine);
        undoStack.push(restoredLine);

        rebuildWordCount();

        System.out.println("Redo successful.");
        System.out.println("Restored line: " + restoredLine);
        System.out.println(
                "Total lines: " + document.size()
        );
    }

    /**
     * Displays all lines with line numbers.
     */
    private static void displayDocument() {
        System.out.println();
        printLine();
        System.out.println("                DOCUMENT CONTENT");
        printLine();

        if (document.isEmpty()) {
            System.out.println("Document: (empty)");
            printLine();
            return;
        }

        for (int i = 0; i < document.size(); i++) {
            System.out.println(
                    "Line " + (i + 1) + ": " + document.get(i)
            );
        }

        printLine();
        System.out.println(
                "Total lines: " + document.size()
        );
    }

    /**
     * Searches for a word in every document line.
     *
     * Linear Search is used to check each line.
     * Searching is case-insensitive.
     */
    private static void findWord() {
        System.out.println();
        printLine();
        System.out.println("                  FIND WORD");
        printLine();

        if (document.isEmpty()) {
            System.out.println("Document is empty.");
            return;
        }

        System.out.print("Enter word to find: ");
        String searchWord = INPUT.nextLine().trim();

        if (searchWord.isEmpty()) {
            System.out.println("Search word cannot be empty.");
            return;
        }

        String target = searchWord.toLowerCase(Locale.ROOT);
        boolean found = false;

        System.out.println();
        System.out.println("Search results:");

        /*
         * Each line is checked one by one.
         * This is the Linear Search operation.
         */
        for (int i = 0; i < document.size(); i++) {
            String currentLine = document.get(i);

            if (containsWord(currentLine, target)) {
                System.out.println(
                        "Found in Line " + (i + 1)
                                + ": " + currentLine
                );
                found = true;
            }
        }

        if (!found) {
            System.out.println(
                    "'" + searchWord + "' not found."
            );
        }
    }

    /**
     * Checks whether a complete word exists in a line.
     *
     * @param line line to search
     * @param target lowercase word to find
     * @return true if the complete word is present
     */
    private static boolean containsWord(
            String line,
            String target
    ) {
        Matcher matcher = Pattern
                .compile(WORD_PATTERN)
                .matcher(line.toLowerCase(Locale.ROOT));

        while (matcher.find()) {
            if (matcher.group().equals(target)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Counts how many times a word appears in the document.
     *
     * The HashMap is updated whenever a line is added,
     * undone, redone, or the document is cleared.
     */
    private static void countWordOccurrences() {
        System.out.println();
        printLine();
        System.out.println("             COUNT WORD OCCURRENCES");
        printLine();

        if (document.isEmpty()) {
            System.out.println("Document is empty.");
            return;
        }

        System.out.print("Enter word to count: ");
        String inputWord = INPUT.nextLine().trim();

        if (inputWord.isEmpty()) {
            System.out.println("Word cannot be empty.");
            return;
        }

        String target = inputWord.toLowerCase(Locale.ROOT);

        if (!isSingleWord(target)) {
            System.out.println(
                    "Please enter one word without spaces."
            );
            return;
        }

        int count = wordCount.getOrDefault(target, 0);

        System.out.println();
        System.out.println("Word: " + inputWord);
        System.out.println("Occurrences: " + count);
    }

    /**
     * Checks whether the supplied text contains exactly one word.
     */
    private static boolean isSingleWord(String value) {
        Matcher matcher = Pattern
                .compile(WORD_PATTERN)
                .matcher(value);

        if (!matcher.find()) {
            return false;
        }

        String firstWord = matcher.group();

        return firstWord.equals(value);
    }

    /**
     * Rebuilds the HashMap using the current document.
     *
     * Rebuilding keeps the word counts correct after Undo and Redo.
     */
    private static void rebuildWordCount() {
        wordCount.clear();

        for (String line : document) {
            addWordsToMap(line);
        }
    }

    /**
     * Extracts words from a line and updates their frequencies.
     *
     * All words are converted to lowercase before insertion.
     */
    private static void addWordsToMap(String line) {
        Matcher matcher = Pattern
                .compile(WORD_PATTERN)
                .matcher(line.toLowerCase(Locale.ROOT));

        while (matcher.find()) {
            String word = matcher.group();

            int oldCount = wordCount.getOrDefault(word, 0);
            wordCount.put(word, oldCount + 1);
        }
    }

    /**
     * Displays document and history statistics.
     */
    private static void showStatistics() {
        System.out.println();
        printLine();
        System.out.println("              DOCUMENT STATISTICS");
        printLine();

        int totalCharacters = calculateCharacterCount();
        int totalWords = calculateTotalWords();

        System.out.println(
                "Total lines       : " + document.size()
        );

        System.out.println(
                "Total words       : " + totalWords
        );

        System.out.println(
                "Total characters  : " + totalCharacters
        );

        System.out.println(
                "Unique words      : " + wordCount.size()
        );

        System.out.println(
                "Undo operations   : " + undoStack.size()
        );

        System.out.println(
                "Redo operations   : " + redoStack.size()
        );

        printLine();
    }

    /**
     * Calculates the total number of characters.
     * Spaces and punctuation are included.
     */
    private static int calculateCharacterCount() {
        int total = 0;

        for (String line : document) {
            total += line.length();
        }

        return total;
    }

    /**
     * Calculates the total word count using the HashMap.
     */
    private static int calculateTotalWords() {
        int total = 0;

        for (int count : wordCount.values()) {
            total += count;
        }

        return total;
    }

    /**
     * Displays all unique words and their frequencies.
     */
    private static void displayWordFrequency() {
        System.out.println();
        printLine();
        System.out.println("                WORD FREQUENCY");
        printLine();

        if (wordCount.isEmpty()) {
            System.out.println("No words available.");
            return;
        }

        for (Map.Entry<String, Integer> entry
                : wordCount.entrySet()) {

            System.out.printf(
                    "%-20s : %d%n",
                    entry.getKey(),
                    entry.getValue()
            );
        }

        printLine();
    }

    /**
     * Clears all document content and history.
     *
     * The user must confirm before clearing.
     */
    private static void clearDocument() {
        System.out.println();
        printLine();
        System.out.println("                CLEAR DOCUMENT");
        printLine();

        if (document.isEmpty()) {
            System.out.println("Document is already empty.");
            return;
        }

        System.out.print(
                "Are you sure you want to clear it? (yes/no): "
        );

        String answer = INPUT.nextLine().trim();

        if (answer.equalsIgnoreCase("yes")) {
            document.clear();
            undoStack.clear();
            redoStack.clear();
            wordCount.clear();

            System.out.println("Document cleared successfully.");
        } else {
            System.out.println("Clear operation cancelled.");
        }
    }

    /**
     * Reads an integer safely within a specified range.
     *
     * Invalid text and out-of-range values are rejected.
     *
     * @param message prompt shown to the user
     * @param minimum smallest allowed value
     * @param maximum largest allowed value
     * @return a valid integer
     */
    private static int readInteger(
            String message,
            int minimum,
            int maximum
    ) {
        while (true) {
            System.out.print(message);

            String input = INPUT.nextLine().trim();

            try {
                int value = Integer.parseInt(input);

                if (value < minimum || value > maximum) {
                    System.out.println(
                            "Please enter a number between "
                                    + minimum + " and " + maximum + "."
                    );
                    continue;
                }

                return value;

            } catch (NumberFormatException exception) {
                System.out.println(
                        "Invalid input. Please enter a number."
                );
            }
        }
    }

    /**
     * Displays a message for an invalid menu choice.
     */
    private static void showInvalidChoiceMessage() {
        System.out.println(
                "Invalid choice. Please select a menu option."
        );
    }

    /**
     * Prints a separator line for a clean console interface.
     */
    private static void printLine() {
        System.out.println(SEPARATOR);
    }

    /**
     * Displays a short help section.
     */
    private static void showHelp() {
        System.out.println();
        printLine();
        System.out.println("                     HELP");
        printLine();

        System.out.println(
                "Add Line : Adds a new line at the end."
        );

        System.out.println(
                "Undo     : Removes the most recently added line."
        );

        System.out.println(
                "Redo     : Restores the last undone line."
        );

        System.out.println(
                "Display  : Shows all document lines."
        );

        System.out.println(
                "Find     : Searches for a complete word."
        );

        System.out.println(
                "Count    : Shows the frequency of a word."
        );

        System.out.println(
                "Statistics: Shows document information."
        );

        printLine();
    }

    /**
     * Shows the current undo and redo history.
     *
     * This method does not change the document.
     */
    private static void showHistory() {
        System.out.println();
        printLine();
        System.out.println("                 OPERATION HISTORY");
        printLine();

        System.out.println("Undo stack:");

        if (undoStack.isEmpty()) {
            System.out.println("  (empty)");
        } else {
            for (int i = undoStack.size() - 1; i >= 0; i--) {
                System.out.println(
                        "  " + undoStack.get(i)
                );
            }
        }

        System.out.println();
        System.out.println("Redo stack:");

        if (redoStack.isEmpty()) {
            System.out.println("  (empty)");
        } else {
            for (int i = redoStack.size() - 1; i >= 0; i--) {
                System.out.println(
                        "  " + redoStack.get(i)
                );
            }
        }

        printLine();
    }

    /**
     * Displays the current word frequency map.
     */
    private static void showWordMap() {
        displayWordFrequency();
    }

    /**
     * Checks whether the document contains any text.
     */
    private static boolean isDocumentEmpty() {
        return document.isEmpty();
    }

    /**
     * Returns the current number of document lines.
     */
    private static int getLineCount() {
        return document.size();
    }

    /**
     * Returns the current number of unique words.
     */
    private static int getUniqueWordCount() {
        return wordCount.size();
    }

    /**
     * Returns the frequency of a word.
     */
    private static int getWordFrequency(String word) {
        if (word == null) {
            return 0;
        }
return wordCount.getOrDefault(
                word.toLowerCase(Locale.ROOT),
                0
        );
    }

    private static void printNumberedDocument() {
        if (document.isEmpty()) {
            System.out.println("Document: (empty)");
            return;
        }

        int number = 1;

        for (String line : document) {
            System.out.printf("%3d | %s%n", number, line);
            number++;
        }
    }

    private static void closeApplication() {
        System.out.println();
        printLine();
        System.out.println("APPLICATION CLOSED");
        printLine();

        System.out.println(
                "Final document lines: " + document.size()
        );

        System.out.println(
                "Final word count: " + calculateTotalWords()
        );

        System.out.println("Thank you for using the Text Editor!");
        printLine();

        INPUT.close();
    }
}