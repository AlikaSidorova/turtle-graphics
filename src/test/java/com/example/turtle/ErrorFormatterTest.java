package com.example.turtle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ErrorFormatterTest {

    @Test
    void caretPointsAtCorrectColumn() {
        String source = "вперед 100\nповорот @";
        int pos = source.indexOf('@');
        String formatted = ErrorFormatter.format(source, new TurtleException("Неизвестный символ '@'", pos));

        String[] lines = formatted.split("\n");
        String sourceLine = lines[lines.length - 2];
        String caretLine = lines[lines.length - 1];

        assertEquals("поворот @", sourceLine);
        assertEquals(caretLine.indexOf('^'), sourceLine.indexOf('@'));
        assertTrue(formatted.contains("строка 2"));
    }
}
