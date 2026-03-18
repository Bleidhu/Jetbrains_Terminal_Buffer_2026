package org.example;

import java.util.ArrayList;
enum Color {
    DEFAULT, BLACK, RED, GREEN, YELLOW, BLUE, MAGENTA, CYAN, WHITE
}

public class TerminalBuffer {

    private ArrayList<ArrayList<TerminalCell>> screen;
    private int cursorRow;
    private int cursorCol;
    private int width;
    private int height;
    private int maxScrollback;

    public TerminalBuffer(int width, int height, int maxScrollback) {
        this.width = width;
        this.height = height;
        this.maxScrollback = maxScrollback;

        this.screen = new ArrayList<>();

        for (int i = 0; i < height+maxScrollback; i++) {
            screen.add(createEmptyLine());
        }
    }
    public void moveCursorUp(int amount) {

    }
    public void moveCursorDown(int amount) {

    }
    public void moveCursorLeft(int amount) {

    }
    public void moveCursorRight(int amount) {

    }

    private ArrayList<TerminalCell> createEmptyLine() {
        ArrayList<TerminalCell> cells = new ArrayList<>(width);
        for (int i = 0; i < width; i++) {
            cells.add(emptyCell());
        }
        return cells;
    }
    private TerminalCell emptyCell() {
        return new TerminalCell(' ', Color.DEFAULT, Color.DEFAULT, 0);
    }

//    private TerminalCell newCell(char ch) {
////        return new TerminalCell(ch, currentFg, currentBg, currentStyles.clone());
//    }

    public void setCursor(int row, int col) {
    }

    public void moveCursor(int dRow, int dCol) {
    }

//    private int clamp(int v, int min, int max) {
//    }

    public void insert(String text) {
        for (char ch : text.toCharArray()) {
            insertChar(ch);
        }
    }

    private void insertChar(char ch) {
    }

    public void fillLine(char ch) {
    }

    private void newLine() {

    }

    private void scrollUp() {
    }

//    private ArrayList<TerminalCell> copyLine(ArrayList<TerminalCell> line) {
//    }

    public void insertEmptyLineBottom() {
    }

    public void clearScreen() {

    }

    public void clearAll() {
    }

//    private ArrayList<ArrayList<TerminalCell>> allLines() {
//    }
//
//    public char getChar(int row, int col) {
//    }
    public ArrayList<TerminalCell> getLine(int row) {
        return screen.get(row);
    }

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