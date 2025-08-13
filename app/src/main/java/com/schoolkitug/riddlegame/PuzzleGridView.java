package com.schoolkitug.riddlegame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import java.util.ArrayList;
import java.util.List;

public class PuzzleGridView extends View {
    private static final int GRID_SIZE = 12;
    private Paint cellPaint, textPaint, linePaint, selectionPaint, foundPaint, highlightPaint;
    private char[][] grid;
    private float cellSize;
    private boolean isSelecting = false;
    private int startRow = -1, startCol = -1, endRow = -1, endCol = -1;
    private List<WordSearchPuzzle.WordPosition> foundWords;
    private OnWordSelectedListener listener;
    private String currentSelection = "";
    private List<GridCell> selectionPath;
    private Paint pathPaint;

    public interface OnWordSelectedListener {
        void onWordSelected(int startRow, int startCol, int endRow, int endCol, String selectedWord);
        void onSelectionChanged(String currentWord);
        void onSelectionComplete(String finalWord);
    }

    private static class GridCell {
        int row, col;
        GridCell(int row, int col) {
            this.row = row;
            this.col = col;
        }
    }

    public PuzzleGridView(Context context) {
        super(context);
        init();
    }

    public PuzzleGridView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        foundWords = new ArrayList<>();
        selectionPath = new ArrayList<>();

        // Initialize paints
        cellPaint = new Paint();
        cellPaint.setColor(Color.WHITE);
        cellPaint.setStyle(Paint.Style.FILL);

        textPaint = new Paint();
        textPaint.setColor(Color.BLACK);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setAntiAlias(true);
        textPaint.setTextSize(24);
        textPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);

        linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#E0E0E0"));
        linePaint.setStrokeWidth(2);

        selectionPaint = new Paint();
        selectionPaint.setColor(Color.parseColor("#80FF9800")); // Semi-transparent orange
        selectionPaint.setStyle(Paint.Style.FILL);

        foundPaint = new Paint();
        foundPaint.setColor(Color.parseColor("#8066BB6A")); // Semi-transparent green
        foundPaint.setStyle(Paint.Style.FILL);

        highlightPaint = new Paint();
        highlightPaint.setColor(Color.parseColor("#804CAF50")); // Semi-transparent green
        highlightPaint.setStyle(Paint.Style.FILL);

        pathPaint = new Paint();
        pathPaint.setColor(Color.parseColor("#FF9800")); // Orange
        pathPaint.setStrokeWidth(8);
        pathPaint.setStyle(Paint.Style.STROKE);
        pathPaint.setStrokeCap(Paint.Cap.ROUND);
        pathPaint.setAntiAlias(true);
    }

    public void setGrid(char[][] grid) {
        this.grid = grid;
        invalidate();
    }

    public void setFoundWords(List<WordSearchPuzzle.WordPosition> foundWords) {
        this.foundWords = foundWords;
        invalidate();
    }

    public void setOnWordSelectedListener(OnWordSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int size = Math.min(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.getSize(heightMeasureSpec));
        setMeasuredDimension(size, size);
        cellSize = size / (float) GRID_SIZE;
        textPaint.setTextSize(cellSize * 0.5f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (grid == null) return;

        // Draw found words background first
        drawFoundWords(canvas);

        // Draw current selection path
        if (isSelecting && !selectionPath.isEmpty()) {
            drawSelectionPath(canvas);
        }

        // Draw grid cells and letters
        drawGrid(canvas);
    }

    private void drawFoundWords(Canvas canvas) {
        for (WordSearchPuzzle.WordPosition wp : foundWords) {
            if (wp.found) {
                drawWordCells(canvas, wp.startRow, wp.startCol, wp.endRow, wp.endCol, foundPaint);
            }
        }
    }

    private void drawSelectionPath(Canvas canvas) {
        // Draw background for selected cells
        for (GridCell cell : selectionPath) {
            drawCell(canvas, cell.row, cell.col, selectionPaint);
        }

        // Draw connecting line through selection path
        if (selectionPath.size() > 1) {
            Path path = new Path();
            boolean firstPoint = true;

            for (GridCell cell : selectionPath) {
                float centerX = cell.col * cellSize + cellSize / 2;
                float centerY = cell.row * cellSize + cellSize / 2;

                if (firstPoint) {
                    path.moveTo(centerX, centerY);
                    firstPoint = false;
                } else {
                    path.lineTo(centerX, centerY);
                }
            }

            canvas.drawPath(path, pathPaint);
        }
    }

    private void drawGrid(Canvas canvas) {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                float left = j * cellSize;
                float top = i * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;

                // Draw cell background (only if not already colored)
                if (!isCellSelected(i, j) && !isCellFound(i, j)) {
                    canvas.drawRect(left, top, right, bottom, cellPaint);
                }

                // Draw cell border
                canvas.drawRect(left, top, right, bottom, linePaint);

                // Draw letter
                String letter = String.valueOf(grid[i][j]);
                float textX = left + cellSize / 2;
                float textY = top + cellSize / 2 + textPaint.getTextSize() / 3;
                canvas.drawText(letter, textX, textY, textPaint);
            }
        }
    }

    private void drawCell(Canvas canvas, int row, int col, Paint paint) {
        float left = col * cellSize;
        float top = row * cellSize;
        float right = left + cellSize;
        float bottom = top + cellSize;
        canvas.drawRect(left, top, right, bottom, paint);
    }

    private void drawWordCells(Canvas canvas, int startRow, int startCol, int endRow, int endCol, Paint paint) {
        List<GridCell> cells = getLineCells(startRow, startCol, endRow, endCol);
        for (GridCell cell : cells) {
            drawCell(canvas, cell.row, cell.col, paint);
        }
    }

    private boolean isCellSelected(int row, int col) {
        for (GridCell cell : selectionPath) {
            if (cell.row == row && cell.col == col) {
                return true;
            }
        }
        return false;
    }

    private boolean isCellFound(int row, int col) {
        for (WordSearchPuzzle.WordPosition wp : foundWords) {
            if (wp.found) {
                List<GridCell> cells = getLineCells(wp.startRow, wp.startCol, wp.endRow, wp.endCol);
                for (GridCell cell : cells) {
                    if (cell.row == row && cell.col == col) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // CRITICAL: Request parent to not intercept touch events
                requestParentDisallowInterceptTouchEvent(true);
                startSelection(event.getX(), event.getY());
                return true;

            case MotionEvent.ACTION_MOVE:
                // CRITICAL: Continue to prevent parent scrolling
                requestParentDisallowInterceptTouchEvent(true);
                updateSelection(event.getX(), event.getY());
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                // CRITICAL: Allow parent to intercept touch events again
                requestParentDisallowInterceptTouchEvent(false);
                endSelection();
                return true;
        }
        return super.onTouchEvent(event);
    }

    /**
     * CRITICAL METHOD: Prevents ScrollView from intercepting touch events
     * This is what stops the page from scrolling when dragging in the grid
     */
    private void requestParentDisallowInterceptTouchEvent(boolean disallow) {
        ViewParent parent = getParent();
        if (parent != null) {
            parent.requestDisallowInterceptTouchEvent(disallow);
        }
    }

    private void startSelection(float x, float y) {
        int row = (int) (y / cellSize);
        int col = (int) (x / cellSize);

        if (isValidCell(row, col)) {
            startRow = endRow = row;
            startCol = endCol = col;
            isSelecting = true;

            selectionPath.clear();
            selectionPath.add(new GridCell(row, col));

            updateCurrentSelection();
            invalidate();
        }
    }

    private void updateSelection(float x, float y) {
        if (!isSelecting) return;

        int row = (int) (y / cellSize);
        int col = (int) (x / cellSize);

        if (isValidCell(row, col)) {
            endRow = row;
            endCol = col;

            // Update selection path based on current start and end
            updateSelectionPath();
            updateCurrentSelection();
            invalidate();
        }
    }

    private void updateSelectionPath() {
        selectionPath.clear();
        List<GridCell> path = getLineCells(startRow, startCol, endRow, endCol);
        selectionPath.addAll(path);
    }

    private List<GridCell> getLineCells(int startRow, int startCol, int endRow, int endCol) {
        List<GridCell> cells = new ArrayList<>();

        int deltaRow = endRow - startRow;
        int deltaCol = endCol - startCol;

        // Determine if this is a valid line (horizontal, vertical, or diagonal)
        if (!isValidLine(deltaRow, deltaCol)) {
            cells.add(new GridCell(startRow, startCol));
            return cells;
        }

        int steps = Math.max(Math.abs(deltaRow), Math.abs(deltaCol));

        if (steps == 0) {
            cells.add(new GridCell(startRow, startCol));
            return cells;
        }

        float stepRow = (float) deltaRow / steps;
        float stepCol = (float) deltaCol / steps;

        for (int i = 0; i <= steps; i++) {
            int row = Math.round(startRow + i * stepRow);
            int col = Math.round(startCol + i * stepCol);

            if (isValidCell(row, col)) {
                cells.add(new GridCell(row, col));
            }
        }

        return cells;
    }

    private boolean isValidLine(int deltaRow, int deltaCol) {
        // Valid lines: horizontal, vertical, or perfect diagonal
        return deltaRow == 0 || deltaCol == 0 || Math.abs(deltaRow) == Math.abs(deltaCol);
    }

    private boolean isValidCell(int row, int col) {
        return row >= 0 && row < GRID_SIZE && col >= 0 && col < GRID_SIZE;
    }

    private void updateCurrentSelection() {
        if (grid == null || selectionPath.isEmpty()) {
            currentSelection = "";
            return;
        }

        StringBuilder word = new StringBuilder();
        for (GridCell cell : selectionPath) {
            if (isValidCell(cell.row, cell.col)) {
                word.append(grid[cell.row][cell.col]);
            }
        }

        currentSelection = word.toString();

        // Notify listener about selection change (real-time checking)
        if (listener != null && currentSelection.length() > 0) {
            listener.onSelectionChanged(currentSelection);
        }
    }

    private void endSelection() {
        if (!isSelecting) return;

        isSelecting = false;

        // Notify listener about final selection
        if (listener != null && !currentSelection.isEmpty()) {
            listener.onSelectionComplete(currentSelection);
            listener.onWordSelected(startRow, startCol, endRow, endCol, currentSelection);
        }

        // Clear selection
        startRow = startCol = endRow = endCol = -1;
        selectionPath.clear();
        currentSelection = "";
        invalidate();
    }

    // Method to highlight a found word with animation
    public void highlightFoundWord(WordSearchPuzzle.WordPosition wordPosition) {
        invalidate();
    }
}
