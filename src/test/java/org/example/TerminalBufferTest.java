package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerminalBufferTest {

    @Test
    void write_shouldOverwriteAndMoveCursor() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("abc");

        assertEquals("abc  \n     ", tb.getScreenContent());
    }

    @Test
    void insert_shouldShiftContent() {
        TerminalBuffer tb = new TerminalBuffer(5, 1, 0);

        tb.write("abc");
        tb.setCursor(0, 1);
        tb.insert("X");

        assertEquals("aXbc ", tb.getScreenContent());
    }

    @Test
    void write_shouldNotShiftContent() {
        TerminalBuffer tb = new TerminalBuffer(5, 1, 0);

        tb.write("abc");
        tb.setCursor(0, 1);
        tb.write("X");

        assertEquals("aXc  ", tb.getScreenContent());
    }

    @Test
    void write_shouldWrapToNextLine() {
        TerminalBuffer tb = new TerminalBuffer(3, 2, 0);

        tb.write("abcd");

        assertEquals("abc\nd  ", tb.getScreenContent());
    }

    @Test
    void insert_shouldWrapAndScroll() {
        TerminalBuffer tb = new TerminalBuffer(3, 2, 2);

        tb.insert("abcdef");

        String screen = tb.getScreenContent();

        assertEquals("def\n   ", screen.substring(4));
    }

    // ===== SCROLLING =====
    @Test
    void scroll_shouldPushLinesUp() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("11111");
        tb.moveCursorDown(1);
        tb.write("22222");
        tb.moveCursorDown(1);
        tb.write("33333");

        assertEquals("22222\n33333", tb.getScreenContent());
    }

    @Test
    void multipleScrolls_shouldKeepLatestScreen() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("11111");
        tb.moveCursorDown(1);
        tb.write("22222");
        tb.moveCursorDown(1);
        tb.write("33333");
        tb.moveCursorDown(1);
        tb.write("44444");

        assertEquals("33333\n44444", tb.getScreenContent());
    }

    @Test
    void scrollback_shouldBeLimited() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 1);

        tb.write("11111");
        tb.moveCursorDown(1);
        tb.write("22222");
        tb.moveCursorDown(1);
        tb.write("33333");
        tb.moveCursorDown(1);
        tb.write("44444");

        String all = tb.getAllContent();

        assertFalse(all.contains("11111"));
        assertTrue(all.contains("33333"));
        assertTrue(all.contains("44444"));
    }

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

        tb.write("11111");
        tb.moveCursorDown(1);
        tb.write("22222");
        tb.moveCursorDown(1);
        tb.write("33333");

        tb.clearAll();

        assertEquals("     \n     ", tb.getScreenContent());
        assertEquals("     \n     ", tb.getAllContent());
    }

    @Test
    void fillLine_shouldOverwriteEntireLine() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 0);

        tb.fillLine('x');

        assertEquals("xxxxx\n     ", tb.getScreenContent());
    }

    @Test
    void getChar_shouldReturnCorrectValue() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 0);

        tb.write("abc");

        assertEquals('b', tb.getChar(0, 1));
    }

    @Test
    void getAllContent_shouldContainScrollbackAndScreen() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("11111");
        tb.moveCursorDown(1);
        tb.write("22222");
        tb.moveCursorDown(1);
        tb.write("33333");

        String all = tb.getAllContent();

        assertTrue(all.contains("11111"));
        assertTrue(all.contains("22222"));
        assertTrue(all.contains("33333"));
    }

    @Test
    void stress_manyWrites_shouldNotBreakBuffer() {
        TerminalBuffer tb = new TerminalBuffer(10, 5, 10);

        for (int i = 0; i < 100; i++) {
            tb.write("line" + i);
            tb.moveCursorDown(1);
        }

        String screen = tb.getScreenContent();

        assertTrue(screen.contains("line9") || screen.contains("line99"));
    }
}
