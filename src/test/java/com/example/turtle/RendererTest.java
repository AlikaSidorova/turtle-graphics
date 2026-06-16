package com.example.turtle;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class RendererTest {

    private List<Segment> run(String src) {
        List<Node> program = new Parser(new Lexer().tokenize(src)).parseProgram();
        return new Interpreter().run(program);
    }

    @Test
    void svgContainsSvgTagAndCorrectLineCount() {
        List<Segment> segments = run("повтори 4 [ вперед 100 поворот 90 ]");
        String svg = new SvgRenderer().render(segments);
        assertTrue(svg.contains("<svg"));

        Matcher m = Pattern.compile("<line ").matcher(svg);
        int count = 0;
        while (m.find()) {
            count++;
        }
        assertEquals(4, count);
    }

    @Test
    void asciiSquareIsNonEmptyAndContainsHash() {
        List<Segment> segments = run("повтори 4 [ вперед 100 поворот 90 ]");
        String ascii = new AsciiRenderer().render(segments);
        assertFalse(ascii.isBlank());
        assertTrue(ascii.indexOf('#') >= 0);
    }
}
