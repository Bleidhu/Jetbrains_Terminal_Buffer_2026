package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerminalBufferTest {

    // ===== BASIC WRITE =====
    @Test
    void write_shouldOverwriteAndMoveCursor() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("abc");

        assertEquals("abc  \n     ", tb.getScreenContent());
    }

    @Test
    void write_shouldWrapToNextLine() {
        TerminalBuffer tb = new TerminalBuffer(3, 2, 0);

        tb.write("abcd");

        assertEquals("abc\nd  ", tb.getScreenContent());
    }

    @Test
    void write_shouldHandleNewline() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 0);

        tb.write("abc\ndef");

        assertEquals("abc  \ndef  ", tb.getScreenContent());
    }

    // ===== INSERT =====
    @Test
    void insert_shouldShiftContent() {
        TerminalBuffer tb = new TerminalBuffer(5, 1, 0);

        tb.write("abc");
        tb.setCursor(0, 1);
        tb.insert("X");

        assertEquals("aXbc ", tb.getScreenContent());
    }

    @Test
    void insert_shouldWrapProperly() {
        TerminalBuffer tb = new TerminalBuffer(3, 2, 0);

        tb.insert("abcd");

        assertEquals("abc\nd  ", tb.getScreenContent());
    }

    // ===== SCROLLING =====
    @Test
    void write_shouldScrollWhenOverflowingHeight() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("11111\n22222\n33333");

        assertEquals("22222\n33333", tb.getScreenContent());
    }

    @Test
    void multipleScrolls_shouldKeepLatestScreen() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("11111\n22222\n33333\n44444");

        assertEquals("33333\n44444", tb.getScreenContent());
    }

    @Test
    void scrollback_shouldBeLimited() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 1);

        tb.write("11111\n22222\n33333\n44444");

        String all = tb.getAllContent();

        assertFalse(all.contains("11111"));
        assertTrue(all.contains("33333"));
        assertTrue(all.contains("44444"));
    }

    // ===== CURSOR =====
    @Test
    void cursor_shouldClampWithinBounds() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 0);

        tb.setCursor(100, 100);
        tb.write("X");

        assertTrue(tb.getScreenContent().contains("X"));
    }

    @Test
    void cursorMovement_shouldRespectBounds() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 0);

        tb.moveCursorUp(10);
        tb.moveCursorLeft(10);

        tb.write("A");

        assertEquals("A    \n     ", tb.getScreenContent());
    }

    // ===== CLEAR =====
    @Test
    void clearScreen_shouldResetVisibleArea() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("hello");
        tb.clearScreen();

        assertEquals("     \n     ", tb.getScreenContent());
    }

    @Test
    void clearAll_shouldResetEverything() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("11111\n22222\n33333");

        tb.clearAll();
        System.out.println(tb.toString());
        assertEquals("     \n     ", tb.getScreenContent());
        assertEquals("     \n     \n     \n     ", tb.getAllContent());
    }

    @Test
    void clearLine_shouldOnlyClearCurrentLine() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 0);

        tb.write("helloworld");
        tb.setCursor(1, 0);
        tb.clearLine();
        System.out.println(tb.getScreenContent());
        assertEquals("hello\n     ", tb.getScreenContent());
    }

    // ===== FILL =====
    @Test
    void fillLine_shouldOverwriteEntireLine() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 0);

        tb.fillLine('x');

        assertEquals("xxxxx\n     ", tb.getScreenContent());
    }

    // ===== ACCESS =====
    @Test
    void getChar_shouldReturnCorrectValue() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 0);

        tb.write("abc");

        assertEquals('b', tb.getChar(0, 1));
    }

    @Test
    void getAllContent_shouldContainScrollbackAndScreen() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("11111\n22222\n33333");

        String all = tb.getAllContent();

        assertTrue(all.contains("11111"));
        assertTrue(all.contains("22222"));
        assertTrue(all.contains("33333"));
    }

    // ===== STYLES =====
    @Test
    void styles_shouldBeStoredInCells() {
        TerminalBuffer tb = new TerminalBuffer(5, 1, 0);

        tb.addStyle(TerminalBuffer.STYLE_BOLD);
        tb.write("a");

        TerminalCell cell = tb.getLine(0).get(0);

        assertTrue(TerminalBuffer.hasStyle(cell.styleFlags, TerminalBuffer.STYLE_BOLD));
    }

    @Test
    void styles_shouldNotAffectPreviousCells() {
        TerminalBuffer tb = new TerminalBuffer(5, 1, 0);

        tb.write("a");
        tb.addStyle(TerminalBuffer.STYLE_BOLD);
        tb.write("b");

        TerminalCell first = tb.getLine(0).get(0);
        TerminalCell second = tb.getLine(0).get(1);

        assertFalse(TerminalBuffer.hasStyle(first.styleFlags, TerminalBuffer.STYLE_BOLD));
        assertTrue(TerminalBuffer.hasStyle(second.styleFlags, TerminalBuffer.STYLE_BOLD));
    }

    // ===== STRESS =====
    @Test
    void stress_manyWrites_shouldNotBreakBuffer() {
        TerminalBuffer tb = new TerminalBuffer(10, 5, 10);

        for (int i = 0; i < 100; i++) {
            tb.write("line" + i + "\n");
        }

        String screen = tb.getScreenContent();

        assertTrue(screen.contains("line9") || screen.contains("line99"));
    }
}