package com.example.turtle;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParserTest {

    private List<Node> parse(String src) {
        return new Parser(new Lexer().tokenize(src)).parseProgram();
    }

    @Test
    void nestedRepeatHasNonEmptyBody() {
        List<Node> program = parse("повтори 2 [ повтори 3 [ вперед 10 поворот 90 ] ]");
        assertEquals(1, program.size());
        assertInstanceOf(Node.Repeat.class, program.get(0));
        Node.Repeat outer = (Node.Repeat) program.get(0);
        assertEquals(2, outer.times());
        assertFalse(outer.body().isEmpty());
        assertInstanceOf(Node.Repeat.class, outer.body().get(0));
        Node.Repeat inner = (Node.Repeat) outer.body().get(0);
        assertEquals(3, inner.times());
        assertEquals(2, inner.body().size());
    }

    @Test
    void unclosedBracketThrows() {
        assertThrows(TurtleException.class, () -> parse("повтори 3 [ вперед 10"));
    }
}
