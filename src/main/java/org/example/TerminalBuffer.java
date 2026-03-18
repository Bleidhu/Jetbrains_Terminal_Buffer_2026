package org.example;

import java.util.ArrayList;

public class TerminalBuffer {

    private ArrayList<ArrayList<TerminalCell>> screen;
    private int cursorX;
    private int cursorY;
    private int width;
    private int height;
    private int scrollbackSize;

    public TerminalBuffer(int width, int height, int scrollbackSize) {
        screen = new ArrayList<ArrayList<TerminalCell>>();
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
    }

    public void setCursor(int row, int col) {
    }

    public void moveCursor(int dRow, int dCol) {
    }

    private int clamp(int v, int min, int max) {
    }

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

    private ArrayList<TerminalCell> copyLine(ArrayList<TerminalCell> line) {
    }

    public void insertEmptyLineBottom() {
    }

    public void clearScreen() {

    }

    public void clearAll() {
    }

    private ArrayList<ArrayList<TerminalCell>> allLines() {
    }

    public char getChar(int row, int col) {
    }
    public String getLine(int row) {
    }

    public String getScreenContent() {
    }

    public String getAllContent() {
    }

    private String linesToString(ArrayList<ArrayList<TerminalCell>> lines) {
    }
}



}

class TerminalCell {
    int Char;
    int fgCol;
    int bgCol;
    int styleFlags;
}