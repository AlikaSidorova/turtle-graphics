package com.example.turtle;

public record Token(Token.Kind kind, String text, int pos) {

    public enum Kind {
        KEYWORD, NUMBER, IDENT, LBRACKET, RBRACKET, EOF
    }
}
