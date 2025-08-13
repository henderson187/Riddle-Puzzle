package com.schoolkitug.riddlegame;

import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.Calendar;

public class RiddleOfTheDayFragment extends Fragment implements PuzzleGridView.OnWordSelectedListener {

    private TextView dateText, wordsFoundText, instructionText;
    private Button newPuzzleButton, showRiddleButton;
    private PuzzleGridView puzzleGridView;
    private RecyclerView wordListRecyclerView;
    private MaterialCardView riddleCard, selectionFeedbackCard;
    private TextView riddleText, answerText, selectionFeedbackText;
    private Button revealButton, nextRiddleButton;
    private long puzzleStartTime;
    private boolean puzzleCompleted = false;

    private WordSearchPuzzle puzzle;
    private WordListAdapter wordListAdapter;
    private RiddleData riddleData;
    private Riddle currentRiddle;
    private Handler feedbackHandler;
    private Runnable hideFeedbackRunnable;
    private String lastCheckedWord = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_riddle_puzzle_improved, container, false);

        initViews(view);
        setupPuzzle();
        setupRiddle();
        setupClickListeners();

        feedbackHandler = new Handler();

        return view;
    }

    private void initViews(View view) {
        dateText = view.findViewById(R.id.date_text);
        wordsFoundText = view.findViewById(R.id.words_found_text);
        instructionText = view.findViewById(R.id.instruction_text);
        newPuzzleButton = view.findViewById(R.id.new_puzzle_button);
        showRiddleButton = view.findViewById(R.id.show_riddle_button);
        puzzleGridView = view.findViewById(R.id.puzzle_grid_view);
        wordListRecyclerView = view.findViewById(R.id.word_list_recycler);
        riddleCard = view.findViewById(R.id.riddle_card);
        selectionFeedbackCard = view.findViewById(R.id.selection_feedback_card);
        riddleText = view.findViewById(R.id.riddle_text);
        answerText = view.findViewById(R.id.answer_text);
        revealButton = view.findViewById(R.id.reveal_button);
        nextRiddleButton = view.findViewById(R.id.next_riddle_button);
        selectionFeedbackText = view.findViewById(R.id.selection_feedback_text);

        // Set current date
        Calendar calendar = Calendar.getInstance();
        String date = String.format("Today - %tB %te, %tY", calendar, calendar, calendar);
        dateText.setText(date);

        puzzleGridView.setOnWordSelectedListener(this);
    }

    private void setupPuzzle() {
        puzzle = new WordSearchPuzzle();
        puzzleGridView.setGrid(puzzle.getGrid());

        // Track puzzle start time
        puzzleStartTime = System.currentTimeMillis();
        puzzleCompleted = false;

        // Get the actual words that were placed in the puzzle
        java.util.List<String> actualWords = puzzle.getWordList();

        // Debug: Print puzzle info
        System.out.println("=== 12x12 PUZZLE DEBUG INFO ===");
        System.out.println("Grid size: " + puzzle.getGrid().length + "x" + puzzle.getGrid()[0].length);
        System.out.println("Words to find: " + actualWords);
        System.out.println("Total hidden words: " + puzzle.getHiddenWords().size());
        for (WordSearchPuzzle.WordPosition wp : puzzle.getHiddenWords()) {
            System.out.println("- " + wp.toString());
        }

        // Verify all words in wordList are actually in hiddenWords
        boolean allWordsPresent = true;
        for (String word : actualWords) {
            boolean found = false;
            for (WordSearchPuzzle.WordPosition wp : puzzle.getHiddenWords()) {
                if (wp.word.equals(word.toUpperCase())) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                System.err.println("WARNING: Word '" + word + "' is in wordList but not in hiddenWords!");
                allWordsPresent = false;
            }
        }

        if (allWordsPresent) {
            System.out.println("✅ All words in list are present in puzzle grid");
        } else {
            System.err.println("❌ Some words are missing from puzzle grid!");
        }

        // Setup word list adapter with better layout for 12x12 grid
        wordListAdapter = new WordListAdapter(actualWords);

        int columnCount = calculateOptimalColumns(actualWords.size());
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), columnCount);

        wordListRecyclerView.setLayoutManager(layoutManager);
        wordListRecyclerView.setAdapter(wordListAdapter);

        ViewGroup.LayoutParams params = wordListRecyclerView.getLayoutParams();
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        wordListRecyclerView.setLayoutParams(params);

        wordListRecyclerView.setNestedScrollingEnabled(false);

        updateProgress();
        riddleCard.setVisibility(View.GONE);
        selectionFeedbackCard.setVisibility(View.GONE);
    }

    private int calculateOptimalColumns(int wordCount) {
        // Optimized for 12x12 grid - can handle more words
        if (wordCount <= 2) return 1;
        if (wordCount <= 4) return 2;
        if (wordCount <= 8) return 3;
        return 4; // For 8+ words, use 4 columns to better utilize screen space
    }

    private void setupRiddle() {
        riddleData = new RiddleData(getContext());
        loadRandomRiddle();
    }

    private void loadRandomRiddle() {
        Calendar calendar = Calendar.getInstance();
        int dayOfYear = calendar.get(Calendar.DAY_OF_YEAR);
        currentRiddle = riddleData.getRiddleByIndex(dayOfYear % riddleData.getRiddles().size());
    }

    private void setupClickListeners() {
        newPuzzleButton.setOnClickListener(v -> {
            setupPuzzle();
            showFeedback("🔄 New 12x12 puzzle generated!", Color.parseColor("#2196F3"), 2000);
        });

        showRiddleButton.setOnClickListener(v -> {
            if (puzzle.isGameComplete()) {
                showRiddle();
            } else {
                int remaining = puzzle.getHiddenWords().size() - puzzle.getFoundWordsCount();
                showFeedback("🔍 Find " + remaining + " more words to unlock the riddle!",
                        Color.parseColor("#FF9800"), 3000);
            }
        });

        revealButton.setOnClickListener(v -> revealAnswer());
        nextRiddleButton.setOnClickListener(v -> {
            loadRandomRiddle();
            displayNewRiddle();
        });
    }

    // ================== WORD CHECKING IMPLEMENTATION ==================

    @Override
    public void onSelectionChanged(String currentWord) {
        if (currentWord == null || currentWord.length() < 2) {
            hideFeedback();
            return;
        }

        if (currentWord.equals(lastCheckedWord)) {
            return;
        }
        lastCheckedWord = currentWord;

        if (hideFeedbackRunnable != null) {
            feedbackHandler.removeCallbacks(hideFeedbackRunnable);
        }

        checkWordInRealTime(currentWord);
    }

    @Override
    public void onSelectionComplete(String finalWord) {
        lastCheckedWord = "";

        if (finalWord == null || finalWord.trim().isEmpty()) {
            hideFeedback();
            return;
        }

        feedbackHandler.postDelayed(() -> {
            validateFinalSelection(finalWord);
        }, 100);
    }

    @Override
    public void onWordSelected(int startRow, int startCol, int endRow, int endCol, String selectedWord) {
        // Debug: Log selection coordinates for 12x12 grid
        System.out.println("Selection: (" + startRow + "," + startCol + ") to (" + endRow + "," + endCol + ") = '" + selectedWord + "'");

        // Validate coordinates are within 12x12 bounds
        if (startRow < 0 || startRow >= 12 || startCol < 0 || startCol >= 12 ||
                endRow < 0 || endRow >= 12 || endCol < 0 || endCol >= 12) {
            System.err.println("WARNING: Selection coordinates out of 12x12 bounds!");
            return;
        }

        // Try with tolerance for easier word finding
        WordSearchPuzzle.WordPosition foundWord = puzzle.checkWordSelectionWithTolerance(startRow, startCol, endRow, endCol);

        if (foundWord != null) {
            handleCorrectWordFound(foundWord);
        } else {
            // If still not found, try the exact method as fallback
            foundWord = puzzle.checkWordSelection(startRow, startCol, endRow, endCol);
            if (foundWord != null) {
                handleCorrectWordFound(foundWord);
            } else {
                // Only show error feedback if word is long enough and not found
                if (selectedWord != null && selectedWord.length() >= 3) {
                    handleIncorrectSelection(selectedWord);
                }
            }
        }
    }

    private void checkWordInRealTime(String word) {
        boolean isTargetWord = false;
        boolean isAlreadyFound = false;

        for (WordSearchPuzzle.WordPosition wp : puzzle.getHiddenWords()) {
            if (wp.word.equalsIgnoreCase(word.trim())) {
                isTargetWord = true;
                isAlreadyFound = wp.found;
                break;
            }
        }

        if (isTargetWord && !isAlreadyFound) {
            showRealtimeFeedback("✨ " + word.toUpperCase() + " - Perfect! Keep going!",
                    Color.parseColor("#4CAF50"), false);
        } else if (isTargetWord && isAlreadyFound) {
            showRealtimeFeedback("✅ " + word.toUpperCase() + " - Already found!",
                    Color.parseColor("#2196F3"), false);
        } else if (word.length() >= 3) {
            // Less discouraging feedback for 12x12 grid (more space to search)
            showRealtimeFeedback("🔍 " + word.toUpperCase() + " - Keep searching the 12x12 grid...",
                    Color.parseColor("#FF9800"), false);
        }
    }

    private void validateFinalSelection(String finalWord) {
        boolean isTargetWord = false;
        boolean isAlreadyFound = false;

        for (WordSearchPuzzle.WordPosition wp : puzzle.getHiddenWords()) {
            if (wp.word.equalsIgnoreCase(finalWord.trim())) {
                isTargetWord = true;
                isAlreadyFound = wp.found;
                break;
            }
        }

        if (isTargetWord && !isAlreadyFound) {
            showRealtimeFeedback("🎯 " + finalWord.toUpperCase() + " - Checking position...",
                    Color.parseColor("#FF9800"), true);
        } else if (!isTargetWord) {
            handleIncorrectSelection(finalWord);
        }
    }

    private void handleCorrectWordFound(WordSearchPuzzle.WordPosition foundWord) {
        showSuccessFeedback("🎉 CORRECT! Found: " + foundWord.word.toUpperCase() + "!");

        puzzleGridView.setFoundWords(puzzle.getHiddenWords());
        puzzleGridView.highlightFoundWord(foundWord);
        wordListAdapter.updateFoundWords(puzzle.getHiddenWords());
        updateProgress();

        if (puzzle.isGameComplete() && !puzzleCompleted) {
            puzzleCompleted = true;
            long completionTime = System.currentTimeMillis() - puzzleStartTime;

            // Record puzzle completion in progress
            ProgressTracker.updatePuzzleProgress(getContext(),
                    puzzle.getFoundWordsCount(),
                    puzzle.getHiddenWords().size(),
                    completionTime);

            feedbackHandler.postDelayed(() -> {
                showSuccessFeedback("🏆 12x12 PUZZLE COMPLETE! All words found!");

                feedbackHandler.postDelayed(() -> {
                    showFeedback("🎯 Riddle unlocked! Check your progress stats!",
                            Color.parseColor("#4CAF50"), 4000);
                    enableRiddleButton();
                }, 2000);
            }, 1500);
        }
    }

    // ================== FEEDBACK DISPLAY SYSTEM ==================

    private void showRealtimeFeedback(String message, int color, boolean autoHide) {
        if (getActivity() == null) return;

        getActivity().runOnUiThread(() -> {
            selectionFeedbackText.setText(message);
            selectionFeedbackCard.setCardBackgroundColor(color);

            if (selectionFeedbackCard.getVisibility() != View.VISIBLE) {
                selectionFeedbackCard.setVisibility(View.VISIBLE);
                selectionFeedbackCard.setAlpha(0f);
                ObjectAnimator.ofFloat(selectionFeedbackCard, "alpha", 0f, 1f)
                        .setDuration(200)
                        .start();
            }

            if (autoHide) {
                hideFeedbackRunnable = this::hideFeedback;
                feedbackHandler.postDelayed(hideFeedbackRunnable, 2000);
            }
        });
    }

    private void showSuccessFeedback(String message) {
        showFeedback(message, Color.parseColor("#4CAF50"), 3000);

        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                ObjectAnimator scaleX = ObjectAnimator.ofFloat(selectionFeedbackCard, "scaleX", 1f, 1.1f, 1f);
                ObjectAnimator scaleY = ObjectAnimator.ofFloat(selectionFeedbackCard, "scaleY", 1f, 1.1f, 1f);
                scaleX.setDuration(300);
                scaleY.setDuration(300);
                scaleX.start();
                scaleY.start();
            });
        }
    }

    private void showFeedback(String message, int color, int duration) {
        if (getActivity() == null) return;

        getActivity().runOnUiThread(() -> {
            selectionFeedbackText.setText(message);
            selectionFeedbackCard.setCardBackgroundColor(color);
            selectionFeedbackCard.setVisibility(View.VISIBLE);
            selectionFeedbackCard.setAlpha(0f);

            ObjectAnimator.ofFloat(selectionFeedbackCard, "alpha", 0f, 1f)
                    .setDuration(300)
                    .start();

            hideFeedbackRunnable = this::hideFeedback;
            feedbackHandler.postDelayed(hideFeedbackRunnable, duration);
        });
    }

    private void hideFeedback() {
        if (getActivity() == null) return;

        getActivity().runOnUiThread(() -> {
            if (selectionFeedbackCard.getVisibility() == View.VISIBLE) {
                ObjectAnimator fadeOut = ObjectAnimator.ofFloat(selectionFeedbackCard, "alpha", 1f, 0f);
                fadeOut.setDuration(200);
                fadeOut.addListener(new android.animation.AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(android.animation.Animator animation) {
                        selectionFeedbackCard.setVisibility(View.GONE);
                    }
                });
                fadeOut.start();
            }
        });
    }

    private void handleIncorrectSelection(String word) {
        // Enhanced feedback for 12x12 grid
        if (word.length() >= 3) {
            showFeedback("❌ " + word.toUpperCase() + " - Not found in this 12x12 puzzle",
                    Color.parseColor("#F44336"), 2000);
        } else {
            showFeedback("🔍 Try selecting longer words (3+ letters) in the 12x12 grid",
                    Color.parseColor("#FF9800"), 2000);
        }

        // Optional: Add haptic feedback for better UX
        if (getContext() != null) {
            android.os.Vibrator vibrator = (android.os.Vibrator) getContext().getSystemService(android.content.Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                // Short vibration for incorrect selection
                vibrator.vibrate(100);
            }
        }
    }

    // ================== UI UPDATES ==================

    private void updateProgress() {
        int found = puzzle.getFoundWordsCount();
        int total = puzzle.getHiddenWords().size();
        wordsFoundText.setText(String.format("Words Found: %d/%d", found, total));

        if (found == total) {
            instructionText.setText("🎉 All words found in the 12x12 grid! Tap below to unlock your riddle!");
        } else {
            instructionText.setText("Drag your finger to select words in the 12x12 grid. " + (total - found) + " words remaining!");
        }
    }

    private void enableRiddleButton() {
        showRiddleButton.setEnabled(true);
        showRiddleButton.setText("🎯 Show Riddle");

        ObjectAnimator.ofFloat(showRiddleButton, "alpha", 0.5f, 1f)
                .setDuration(500)
                .start();
    }

    private void showRiddle() {
        riddleText.setText(currentRiddle.getQuestion());
        riddleCard.setVisibility(View.VISIBLE);
        riddleCard.setAlpha(0f);

        ObjectAnimator.ofFloat(riddleCard, "alpha", 0f, 1f)
                .setDuration(500)
                .start();

        revealButton.setVisibility(View.VISIBLE);
        nextRiddleButton.setVisibility(View.GONE);
        answerText.setVisibility(View.GONE);

        hideFeedback();
    }

    private void revealAnswer() {
        answerText.setText("💡 Answer: " + currentRiddle.getAnswer());
        answerText.setVisibility(View.VISIBLE);
        answerText.setAlpha(0f);

        ObjectAnimator.ofFloat(answerText, "alpha", 0f, 1f)
                .setDuration(300)
                .start();

        revealButton.setVisibility(View.GONE);
        nextRiddleButton.setVisibility(View.VISIBLE);
    }

    private void displayNewRiddle() {
        riddleText.setText(currentRiddle.getQuestion());
        answerText.setVisibility(View.GONE);
        revealButton.setVisibility(View.VISIBLE);
        nextRiddleButton.setVisibility(View.GONE);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        // Track partial completion if user leaves without finishing
        if (!puzzleCompleted && puzzle != null && puzzle.getFoundWordsCount() > 0) {
            long completionTime = System.currentTimeMillis() - puzzleStartTime;
            ProgressTracker.updatePuzzleProgress(getContext(),
                    puzzle.getFoundWordsCount(),
                    puzzle.getHiddenWords().size(),
                    completionTime);
        }

        if (feedbackHandler != null && hideFeedbackRunnable != null) {
            feedbackHandler.removeCallbacks(hideFeedbackRunnable);
        }
    }
}