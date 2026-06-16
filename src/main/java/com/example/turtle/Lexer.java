package com.example.turtle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class Lexer {

    private static final Logger log = LoggerFactory.getLogger(Lexer.class);

    private static final Set<String> KEYWORDS = Set.of("вперед", "поворот", "цвет", "повтори");

    public List<Token> tokenize(String source) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        int n = source.length();

        while (i < n) {
            char c = source.charAt(i);

            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            if (c == '[') {
                tokens.add(new Token(Token.Kind.LBRACKET, "[", i));
                i++;
                continue;
            }
            if (c == ']') {
                tokens.add(new Token(Token.Kind.RBRACKET, "]", i));
                i++;
                continue;
            }

            if (Character.isDigit(c) || (c == '-' && i + 1 < n && Character.isDigit(source.charAt(i + 1)))) {
                int start = i;
                if (c == '-') {
                    i++;
                }
                while (i < n && Character.isDigit(source.charAt(i))) {
                    i++;
                }
                String text = source.substring(start, i);
                tokens.add(new Token(Token.Kind.NUMBER, text, start));
                log.debug("NUMBER '{}' @ {}", text, start);
                continue;
            }

            if (Character.isLetter(c)) {
                int start = i;
                while (i < n && (Character.isLetter(source.charAt(i)) || source.charAt(i) == '_')) {
                    i++;
                }
                String text = source.substring(start, i);
                Token.Kind kind = KEYWORDS.contains(text) ? Token.Kind.KEYWORD : Token.Kind.IDENT;
                tokens.add(new Token(kind, text, start));
                log.debug("{} '{}' @ {}", kind, text, start);
                continue;
            }

            throw new TurtleException("Неизвестный символ '" + c + "'", i);
        }

        tokens.add(new Token(Token.Kind.EOF, "", n));
        return tokens;
    }
}
