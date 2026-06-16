package com.example.turtle;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LexerTest {

    private final Lexer lexer = new Lexer();

    @Test
    void tokenizesBasicProgram() {
        List<Token> tokens = lexer.tokenize("вперед 100 поворот 90");
        assertEquals(Token.Kind.KEYWORD, tokens.get(0).kind());
        assertEquals("вперед", tokens.get(0).text());
        assertEquals(Token.Kind.NUMBER, tokens.get(1).kind());
        assertEquals("100", tokens.get(1).text());
        assertEquals(Token.Kind.KEYWORD, tokens.get(2).kind());
        assertEquals("поворот", tokens.get(2).text());
        assertEquals(Token.Kind.NUMBER, tokens.get(3).kind());
        assertEquals("90", tokens.get(3).text());
        assertEquals(Token.Kind.EOF, tokens.get(4).kind());
    }

    @Test
    void handlesNegativeNumber() {
        List<Token> tokens = lexer.tokenize("поворот -90");
        assertEquals(Token.Kind.NUMBER, tokens.get(1).kind());
        assertEquals("-90", tokens.get(1).text());
    }

    @Test
    void unknownCharacterThrows() {
        TurtleException e = assertThrows(TurtleException.class, () -> lexer.tokenize("вперед @"));
        assertEquals(7, e.position());
    }
}
