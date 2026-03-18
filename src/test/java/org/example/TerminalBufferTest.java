package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TerminalBufferTest {
    @Test
    public void write_shouldOverwriteAndMoveCursor() {
        TerminalBuffer tb = new TerminalBuffer(5, 2, 2);

        tb.write("abc");

        assertEquals("abc  \n     ", tb.getScreenContent());
    }
}
