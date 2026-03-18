package org.example;

import java.util.ArrayList;

enum Color {
    DEFAULT, BLACK, RED, GREEN, YELLOW, BLUE, MAGENTA, CYAN, WHITE
}

public class TerminalBuffer {

    public static final int STYLE_NONE = 0;
    public static final int STYLE_BOLD = 1 << 0;
    public static final int STYLE_ITALIC = 1 << 1;
    public static final int STYLE_UNDERLINE = 1 << 2;

    private final ArrayList<ArrayList<TerminalCell>> buffer;
    private int cursorRow;
    private int cursorCol;

    private final int width;
    private final int height;
    private final int capacity;
    private int head = 0;

    private boolean wrapPending = false;

    private Color currentFg = Color.DEFAULT;
    private Color currentBg = Color.DEFAULT;
    private int currentStyleFlags = STYLE_NONE;

    public TerminalBuffer(int width, int height, int maxScrollback) {
        this.width = width;
        this.height = height;
        this.capacity = height + maxScrollback;

        this.buffer = new ArrayList<>();

        for (int i = 0; i < capacity; i++) {
            buffer.add(createEmptyLine());
        }
    }

    // ===== INDEXING =====

    private int physicalIndex(int logicalIndex) {
        return (head + logicalIndex) % capacity;
    }

    private int screenStart() {
        return capacity - height;
    }

    public ArrayList<TerminalCell> getLine(int row) {
        int logicalIndex = screenStart() + row;
        return buffer.get(physicalIndex(logicalIndex));
    }

    // ===== CELL =====

    private TerminalCell emptyCell() {
        return new TerminalCell(' ', Color.DEFAULT, Color.DEFAULT, STYLE_NONE);
    }

    private TerminalCell newCell(char ch) {
        return new TerminalCell(ch, currentFg, currentBg, currentStyleFlags);
    }

    private ArrayList<TerminalCell> createEmptyLine() {
        ArrayList<TerminalCell> line = new ArrayList<>(width);
        for (int i = 0; i < width; i++) {
            line.add(emptyCell());
        }
        return line;
    }

    // ===== CURSOR =====

    public void setCursor(int row, int col) {
        cursorRow = clamp(row, 0, height - 1);
        cursorCol = clamp(col, 0, width - 1);
        wrapPending = false;
    }

    public void moveCursor(int dRow, int dCol) {
        setCursor(cursorRow + dRow, cursorCol + dCol);
    }

    public void moveCursorUp(int amount) {
        moveCursor(-amount, 0);
    }

    public void moveCursorDown(int amount) {
        moveCursor(amount, 0);
    }

    public void moveCursorLeft(int amount) {
        moveCursor(0, -amount);
    }

    public void moveCursorRight(int amount) {
        moveCursor(0, amount);
    }

    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    // ===== WRITE =====

    public void write(String text) {
        for (char ch : text.toCharArray()) {

            if (ch == '\n') {
                cursorCol = 0;
                newLine();
                wrapPending = false;
                continue;
            }

            if (ch == '\r') {
                cursorCol = 0;
                wrapPending = false;
                continue;
            }

            if (wrapPending) {
                cursorCol = 0;

                if (cursorRow == height - 1) {
                    scrollUp();
                } else {
                    cursorRow++;
                }

                wrapPending = false;
            }

            // write
            getLine(cursorRow).set(cursorCol, newCell(ch));

            // update cursor
            if (cursorCol == width - 1) {
                wrapPending = true;
            } else {
                cursorCol++;
            }
        }
    }

    // ===== INSERT =====

    public void insert(String text) {
        for (char ch : text.toCharArray()) {
            insertChar(ch);
        }
    }

    public void insertChar(char ch) {
        if (wrapPending) {
            cursorCol = 0;

            if (cursorRow == height - 1) {
                scrollUp();
            } else {
                cursorRow++;
            }

            wrapPending = false;
        }

        ArrayList<TerminalCell> line = getLine(cursorRow);

        for (int i = width - 1; i > cursorCol; i--) {
            line.set(i, line.get(i - 1));
        }

        line.set(cursorCol, newCell(ch));

        if (cursorCol == width - 1) {
            wrapPending = true;
        } else {
            cursorCol++;
        }
    }

    // ===== LINE OPS =====

    public void fillLine(char ch) {
        ArrayList<TerminalCell> line = getLine(cursorRow);
        for (int i = 0; i < width; i++) {
            line.set(i, newCell(ch));
        }
        wrapPending = false;
    }

    public void clearLine() {
        ArrayList<TerminalCell> line = getLine(cursorRow);
        for (int i = 0; i < width; i++) {
            line.set(i, emptyCell());
        }
        wrapPending = false;
    }

    // ===== SCROLL =====

    public void newLine() {
        if (cursorRow == height - 1) {
            scrollUp();
            cursorRow = height - 1;
        } else {
            cursorRow++;
        }
        wrapPending = false;
    }

    public void scrollUp() {
        head = (head + 1) % capacity;

        int insertIndex = (head + capacity - 1) % capacity;
        buffer.set(insertIndex, createEmptyLine());
    }

    public void insertEmptyLineBottom() {
        scrollUp();
    }

    // ===== CLEAR =====

    public void clearScreen() {
        for (int i = 0; i < height; i++) {
            int logical = screenStart() + i;
            buffer.set(physicalIndex(logical), createEmptyLine());
        }
        setCursor(0, 0);
    }

    public void clearAll() {
        for (int i = 0; i < capacity; i++) {
            buffer.set(i, createEmptyLine());
        }
        head = 0;
        setCursor(0, 0);
    }

    // ===== ACCESS =====

    public char getChar(int row, int col) {
        return getLine(row).get(col).ch;
    }

    public String getLineAsString(int row) {
        StringBuilder sb = new StringBuilder(width);
        for (TerminalCell c : getLine(row)) {
            sb.append(c.ch);
        }
        return sb.toString();
    }

    public String getScreenContent() {
        StringBuilder sb = new StringBuilder();

        for (int r = 0; r < height; r++) {
            sb.append(getLineAsString(r));
            if (r < height - 1) sb.append('\n');
        }
        return sb.toString();
    }

    public String getAllContent() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < capacity; i++) {
            ArrayList<TerminalCell> line = buffer.get(physicalIndex(i));
            for (TerminalCell c : line) {
                sb.append(c.ch);
            }
            if (i < capacity - 1) sb.append('\n');
        }

        return sb.toString();
    }

    // ===== RENDER =====

    public String render() {
        StringBuilder sb = new StringBuilder();

        int safeCursorCol = Math.min(cursorCol, width - 1);

        for (int r = 0; r < height; r++) {
            ArrayList<TerminalCell> line = getLine(r);

            for (int c = 0; c < width; c++) {
                if (r == cursorRow && c == safeCursorCol) {
                    sb.append('▮');
                } else {
                    sb.append(line.get(c).ch);
                }
            }

            if (r < height - 1) sb.append('\n');
        }

        return sb.toString();
    }

    @Override
    public String toString() {
        return getScreenContent();
    }

    // ===== STYLE =====

    public void setStyle(int styleFlags) {
        this.currentStyleFlags = styleFlags;
    }

    public void addStyle(int style) {
        currentStyleFlags |= style;
    }

    public void removeStyle(int style) {
        currentStyleFlags &= ~style;
    }

    public void clearStyles() {
        currentStyleFlags = STYLE_NONE;
    }

    public static boolean hasStyle(int flags, int style) {
        return (flags & style) != 0;
    }
}

class TerminalCell {
    char ch;
    Color fgCol;
    Color bgCol;
    int styleFlags;

    public TerminalCell(char ch, Color fgCol, Color bgCol, int styleFlags) {
        this.ch = ch;
        this.fgCol = fgCol;
        this.bgCol = bgCol;
        this.styleFlags = styleFlags;
    }
}