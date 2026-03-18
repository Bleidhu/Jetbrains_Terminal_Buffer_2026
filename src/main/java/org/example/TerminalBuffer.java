package org.example;

import java.util.ArrayList;
enum Color {
    DEFAULT, BLACK, RED, GREEN, YELLOW, BLUE, MAGENTA, CYAN, WHITE
}
//denote styles as bit activations -> could be easily edited via binary oparations

public class TerminalBuffer {

    private ArrayList<ArrayList<TerminalCell>> buffer;
    private int cursorRow;
    private int cursorCol;
    private int width;
    private int height;
    private int capacity;
    private int size;
    private int maxScrollback;
    private int head = 0;

    public TerminalBuffer(int width, int height, int maxScrollback) {
        this.width = width;
        this.height = height;
        this.maxScrollback = maxScrollback;
        this.capacity = height+maxScrollback;
        this.buffer = new ArrayList<>();

        for (int i = 0; i < capacity; i++) {
            buffer.add(createEmptyLine());
        }
        this.size = height;

    }
    //circular buffer indexing
    private int physicalIndex(int logicalIndex) {
        return (head + logicalIndex) % capacity;
    }

    private int screenStart() {
        return size - height;
    }
    // lines
    public ArrayList<TerminalCell> getLine(int row) {
        int logicalIndex = screenStart() + row;
        return buffer.get(physicalIndex(logicalIndex));
    }
    private ArrayList<TerminalCell> createEmptyLine() {
        ArrayList<TerminalCell> cells = new ArrayList<>(width);
        for (int i = 0; i < width; i++) {
            cells.add(emptyCell());
        }
        return cells;
    }
    // cells
    private TerminalCell emptyCell() {
        return new TerminalCell(' ', Color.DEFAULT, Color.DEFAULT, 0);
    }

//    private TerminalCell newCell(char ch) {
////        return new TerminalCell(ch, currentFg, currentBg, currentStyles.clone());
//    }

    // Cursor handling
    public void setCursor(int row, int col) {
        cursorRow = clamp(row, 0, height - 1);
        cursorCol = clamp(col, 0, width - 1);
    }

    public void moveCursor(int dRow, int dCol) {
        setCursor(cursorRow + dRow, cursorCol + dCol);
    }

    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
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

    public void write(String text) {
        for (char ch : text.toCharArray()) {
            if (cursorCol >= width) break;

            getLine(cursorRow).set(cursorCol,
                    new TerminalCell(ch, Color.DEFAULT, Color.DEFAULT, 0));
            cursorCol++;
        }
    }

    public void insert(String text) {
        for (char ch : text.toCharArray()) {
            insertChar(ch);
        }
    }

    private void insertChar(char ch) {
        ArrayList<TerminalCell> line = getLine(cursorRow);

        for (int i = width - 1; i > cursorCol; i--) {
            line.set(i, line.get(i - 1));
        }

        line.set(cursorCol, new TerminalCell(ch, Color.DEFAULT, Color.DEFAULT, 0));
        cursorCol++;

        if (cursorCol >= width) {
            cursorCol = 0;
            newLine();
        }
    }

    public void fillLine(char ch) {
        ArrayList<TerminalCell> line = getLine(cursorRow);

        for (int i = 0; i < width; i++) {
            line.set(i, new TerminalCell(ch, Color.DEFAULT, Color.DEFAULT, 0));
        }
    }

    private void newLine() {
        if (cursorRow == height - 1) {
            scrollUp();
        } else {
            cursorRow++;
        }

    }

    private void scrollUp() {
        if (size == capacity) {
            head = (head + 1) % capacity;
            size--;
        }
        int insertIndex = physicalIndex(size);
        buffer.set(insertIndex, createEmptyLine());
        size++;
    }


//    private ArrayList<TerminalCell> copyLine(ArrayList<TerminalCell> line) {
//    }

    public void insertEmptyLineBottom() {
        scrollUp();
    }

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
        size = height;
        setCursor(0, 0);
    }

//    private ArrayList<ArrayList<TerminalCell>> allLines() {
//    }
//
//    public char getChar(int row, int col) {
//    }

//    public String getScreenContent() {
//    }
//
//    public String getAllContent() {
//    }
//
//    private String linesToString(ArrayList<ArrayList<TerminalCell>> lines) {
//
//    }

    public String render() {
        StringBuilder sb = new StringBuilder();

        for (int r = 0; r < height; r++) {
            ArrayList<TerminalCell> line = getLine(r);

            for (int c = 0; c < width; c++) {
                if (r == cursorRow && c == cursorCol) {
                    sb.append('▮');
                } else {
                    char ch = line.get(c).ch;
                    sb.append(ch == 0 ? ' ' : ch);
                }
            }

            if (r < height - 1) {
                sb.append('\n');
            }
        }

        return sb.toString();
    }
}

class TerminalCell {
    char ch;
    Color fgCol;
    Color bgCol;
    int styleFlags;

    public TerminalCell(char aChar, Color fgCol, Color bgCol, int styleFlags) {
        ch = aChar;
        this.fgCol = fgCol;
        this.bgCol = bgCol;
        this.styleFlags = styleFlags;
    }

    public TerminalCell() {
        ch = ' ';
        fgCol = Color.DEFAULT;
        bgCol = Color.DEFAULT;
        styleFlags = 0;
    }
}