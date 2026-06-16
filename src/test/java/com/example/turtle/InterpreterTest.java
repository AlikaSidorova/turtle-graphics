package com.example.turtle;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InterpreterTest {

    private List<Segment> run(String src) {
        List<Node> program = new Parser(new Lexer().tokenize(src)).parseProgram();
        return new Interpreter().run(program);
    }

    @Test
    void squareHasFourSegments() {
        assertEquals(4, run("повтори 4 [ вперед 100 поворот 90 ]").size());
    }

    @Test
    void rosetteHas144Segments() {
        assertEquals(144, run("повтори 36 [ повтори 4 [ вперед 100 поворот 90 ] поворот 10 ]").size());
    }
}
