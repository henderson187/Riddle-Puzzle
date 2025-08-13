package com.schoolkitug.riddlegame;

import java.util.*;

public class WordSearchPuzzle {
    // EXPLICITLY SET TO 12x12 - DO NOT CHANGE
    public static final int GRID_SIZE = 12; // Make this public so PuzzleGridView can use it
    private char[][] grid;
    private List<WordPosition> hiddenWords;
    private List<String> wordList;
    private boolean[][] occupiedCells;

    // All 8 directions for fallback placement
    private static final int[][] ALL_DIRECTIONS = {
            {0, 1},   // Horizontal (left to right)
            {0, -1},  // Horizontal (right to left)
            {1, 0},   // Vertical (top to bottom)
            {-1, 0},  // Vertical (bottom to top)
            {1, 1},   // Diagonal (top-left to bottom-right)
            {-1, -1}, // Diagonal (bottom-right to top-left)
            {-1, 1},  // Diagonal (bottom-left to top-right)
            {1, -1}   // Diagonal (top-right to bottom-left)
    };

    // Easy word list - shorter, common words
    private static final String[] EASY_WORDS = {
            "CAT", "DOG", "SUN", "MOON", "STAR", "TREE", "BOOK", "GAME",
            "LOVE", "HOPE", "HAPPY", "SMILE", "PEACE", "DREAM", "MUSIC",
            "HOUSE", "WATER", "LIGHT", "HEART", "MAGIC", "FRIEND", "LEARN",
            "BIRD", "FISH", "WIND", "FIRE", "EARTH", "OCEAN", "RIVER", "CLOUD"
    };

    public static class WordPosition {
        public String word;
        public int startRow, startCol;
        public int endRow, endCol;
        public boolean found;

        public WordPosition(String word, int startRow, int startCol, int endRow, int endCol) {
            this.word = word.toUpperCase();
            this.startRow = startRow;
            this.startCol = startCol;
            this.endRow = endRow;
            this.endCol = endCol;
            this.found = false;
        }

        public boolean isWordAt(int sRow, int sCol, int eRow, int eCol) {
            return (startRow == sRow && startCol == sCol && endRow == eRow && endCol == eCol) ||
                    (startRow == eRow && startCol == eCol && endRow == sRow && endCol == sCol);
        }

        @Override
        public String toString() {
            return word + " at (" + startRow + "," + startCol + ") to (" + endRow + "," + endCol + ")";
        }
    }

    public WordSearchPuzzle() {
        // FORCE 12x12 GRID CREATION
        grid = new char[GRID_SIZE][GRID_SIZE];
        occupiedCells = new boolean[GRID_SIZE][GRID_SIZE];
        hiddenWords = new ArrayList<>();
        wordList = new ArrayList<>();

        System.out.println("=== CREATING 12x12 PUZZLE ===");
        System.out.println("Grid initialized as: " + GRID_SIZE + "x" + GRID_SIZE);

        generatePuzzle();

        // VERIFY GRID SIZE AFTER CREATION
        System.out.println("Final grid size: " + grid.length + "x" + grid[0].length);
        if (grid.length != 12 || grid[0].length != 12) {
            System.err.println("ERROR: Grid is not 12x12!");
        } else {
            System.out.println("✅ Successfully created 12x12 grid");
        }
    }

    private void generatePuzzle() {
        // Initialize 12x12 grid with spaces
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                grid[i][j] = ' ';
                occupiedCells[i][j] = false;
            }
        }

        // Target more words for larger 12x12 grid
        int targetWordCount = 8 + new Random().nextInt(3); // 8-10 words for 12x12
        int maxAttempts = 20;
        int attempts = 0;

        System.out.println("Target words for 12x12 grid: " + targetWordCount);

        while (wordList.size() < targetWordCount && attempts < maxAttempts) {
            if (attempts > 0) {
                clearGrid();
                hiddenWords.clear();
                wordList.clear();
                System.out.println("Clearing 12x12 grid for attempt " + (attempts + 1));
            }

            List<String> selectedWords = selectRandomWords(targetWordCount + 4);
            System.out.println("Attempt " + (attempts + 1) + " - Selected words: " + selectedWords);

            for (String word : selectedWords) {
                if (wordList.size() >= targetWordCount) break;

                if (placeWordInGrid(word)) {
                    wordList.add(word);
                    System.out.println("Placed: " + word + " (Total: " + wordList.size() + "/" + targetWordCount + ")");
                }
            }

            attempts++;
        }

        // Flexible placement if needed
        if (wordList.size() < targetWordCount) {
            System.out.println("Using flexible placement for 12x12 grid...");
            fillRemainingWordsFlexibly(targetWordCount - wordList.size());
        }

        // Fill empty cells
        fillEmptyCells();

        System.out.println("=== 12x12 PUZZLE COMPLETE ===");
        System.out.println("Final word count: " + hiddenWords.size());
        System.out.println("Grid dimensions: " + grid.length + "x" + grid[0].length);
        for (WordPosition wp : hiddenWords) {
            System.out.println("- " + wp.toString());
        }
    }

    private void clearGrid() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                grid[i][j] = ' ';
                occupiedCells[i][j] = false;
            }
        }
    }

    private void fillRemainingWordsFlexibly(int wordsNeeded) {
        List<String> remainingWords = new ArrayList<>(Arrays.asList(EASY_WORDS));
        remainingWords.removeAll(wordList);
        Collections.shuffle(remainingWords);

        for (String word : remainingWords) {
            if (wordList.size() >= wordList.size() + wordsNeeded) break;

            if (placeWordFlexibly(word)) {
                wordList.add(word);
                System.out.println("Flexibly placed in 12x12: " + word);
            }
        }
    }

    private boolean placeWordFlexibly(String word) {
        word = word.toUpperCase();
        Random random = new Random();

        for (int attempts = 0; attempts < 300; attempts++) {
            int startRow = random.nextInt(GRID_SIZE);
            int startCol = random.nextInt(GRID_SIZE);

            List<int[]> dirList = new ArrayList<>(Arrays.asList(ALL_DIRECTIONS));
            Collections.shuffle(dirList);

            for (int[] direction : dirList) {
                int dRow = direction[0];
                int dCol = direction[1];

                if (canPlaceWordFlexibly(word, startRow, startCol, dRow, dCol)) {
                    placeWord(word, startRow, startCol, dRow, dCol);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean canPlaceWordFlexibly(String word, int startRow, int startCol, int dRow, int dCol) {
        int len = word.length();

        int endRow = startRow + (len - 1) * dRow;
        int endCol = startCol + (len - 1) * dCol;

        if (endRow < 0 || endRow >= GRID_SIZE || endCol < 0 || endCol >= GRID_SIZE) {
            return false;
        }

        int overlaps = 0;
        for (int i = 0; i < len; i++) {
            int row = startRow + i * dRow;
            int col = startCol + i * dCol;

            if (occupiedCells[row][col]) {
                overlaps++;
                if (overlaps > len * 0.3) {
                    return false;
                }
            }
        }

        return true;
    }

    private List<String> selectRandomWords(int count) {
        List<String> availableWords = new ArrayList<>(Arrays.asList(EASY_WORDS));
        Collections.shuffle(availableWords);

        List<String> selected = new ArrayList<>();
        for (int i = 0; i < Math.min(count, availableWords.size()); i++) {
            selected.add(availableWords.get(i));
        }

        return selected;
    }

    private boolean placeWordInGrid(String word) {
        word = word.toUpperCase();
        List<int[]> attempts = new ArrayList<>();

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                for (int[] direction : ALL_DIRECTIONS) {
                    attempts.add(new int[]{row, col, direction[0], direction[1]});
                }
            }
        }

        Collections.shuffle(attempts);

        for (int[] attempt : attempts) {
            int startRow = attempt[0];
            int startCol = attempt[1];
            int dRow = attempt[2];
            int dCol = attempt[3];

            if (canPlaceWord(word, startRow, startCol, dRow, dCol)) {
                placeWord(word, startRow, startCol, dRow, dCol);
                return true;
            }
        }

        return false;
    }

    private boolean canPlaceWord(String word, int startRow, int startCol, int dRow, int dCol) {
        int len = word.length();

        int endRow = startRow + (len - 1) * dRow;
        int endCol = startCol + (len - 1) * dCol;

        if (endRow < 0 || endRow >= GRID_SIZE || endCol < 0 || endCol >= GRID_SIZE) {
            return false;
        }

        for (int i = 0; i < len; i++) {
            int row = startRow + i * dRow;
            int col = startCol + i * dCol;

            if (occupiedCells[row][col]) {
                return false;
            }
        }

        return true;
    }

    private void placeWord(String word, int startRow, int startCol, int dRow, int dCol) {
        int len = word.length();
        int endRow = startRow + (len - 1) * dRow;
        int endCol = startCol + (len - 1) * dCol;

        for (int i = 0; i < len; i++) {
            int row = startRow + i * dRow;
            int col = startCol + i * dCol;
            grid[row][col] = word.charAt(i);
            occupiedCells[row][col] = true;
        }

        hiddenWords.add(new WordPosition(word, startRow, startCol, endRow, endCol));
    }

    private void fillEmptyCells() {
        Random random = new Random();
        String commonLetters = "AEIOURSTLNBCDGHMPY";

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (grid[i][j] == ' ') {
                    grid[i][j] = commonLetters.charAt(random.nextInt(commonLetters.length()));
                }
            }
        }
    }

    public WordPosition checkWordSelection(int startRow, int startCol, int endRow, int endCol) {
        for (WordPosition wordPos : hiddenWords) {
            if (!wordPos.found && wordPos.isWordAt(startRow, startCol, endRow, endCol)) {
                wordPos.found = true;
                return wordPos;
            }
        }
        return null;
    }

    public WordPosition checkWordSelectionWithTolerance(int startRow, int startCol, int endRow, int endCol) {
        WordPosition exactMatch = checkWordSelection(startRow, startCol, endRow, endCol);
        if (exactMatch != null) {
            return exactMatch;
        }

        for (WordPosition wordPos : hiddenWords) {
            if (wordPos.found) continue;

            if (isWithinTolerance(startRow, startCol, endRow, endCol, wordPos, 1)) {
                wordPos.found = true;
                return wordPos;
            }
        }

        return null;
    }

    private boolean isWithinTolerance(int selStartRow, int selStartCol, int selEndRow, int selEndCol,
                                      WordPosition wordPos, int tolerance) {
        return (Math.abs(selStartRow - wordPos.startRow) <= tolerance &&
                Math.abs(selStartCol - wordPos.startCol) <= tolerance &&
                Math.abs(selEndRow - wordPos.endRow) <= tolerance &&
                Math.abs(selEndCol - wordPos.endCol) <= tolerance) ||
                (Math.abs(selStartRow - wordPos.endRow) <= tolerance &&
                        Math.abs(selStartCol - wordPos.endCol) <= tolerance &&
                        Math.abs(selEndRow - wordPos.startRow) <= tolerance &&
                        Math.abs(selEndCol - wordPos.startCol) <= tolerance);
    }

    // Getters
    public char[][] getGrid() { return grid; }
    public List<WordPosition> getHiddenWords() { return hiddenWords; }
    public List<String> getWordList() { return wordList; }

    public int getFoundWordsCount() {
        int count = 0;
        for (WordPosition word : hiddenWords) {
            if (word.found) count++;
        }
        return count;
    }

    public boolean isGameComplete() {
        return getFoundWordsCount() == hiddenWords.size();
    }

    public void printGrid() {
        System.out.println("12x12 Grid:");
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                System.out.print(grid[i][j] + " ");
            }
            System.out.println();
        }
    }

    // Helper method to get grid size
    public static int getGridSize() {
        return GRID_SIZE;
    }
}