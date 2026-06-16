package com.example.turtle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public final class Parser {

    private static final Logger log = LoggerFactory.getLogger(Parser.class);

    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<Node> parseProgram() {
        List<Node> program = parseBlock();
        if (peek().kind() != Token.Kind.EOF) {
            Token t = peek();
            throw new TurtleException("Лишний символ ']' без открывающей скобки", t.pos());
        }
        return program;
    }

    private List<Node> parseBlock() {
        List<Node> body = new ArrayList<>();
        while (peek().kind() != Token.Kind.EOF && peek().kind() != Token.Kind.RBRACKET) {
            body.add(parseCommand());
        }
        return body;
    }

    private Node parseCommand() {
        Token t = peek();
        if (t.kind() != Token.Kind.KEYWORD) {
            throw new TurtleException("Ожидалась команда, получено '" + describe(t) + "'", t.pos());
        }
        return switch (t.text()) {
            case "вперед" -> {
                advance();
                yield new Node.Forward(expectNumber("вперед"));
            }
            case "поворот" -> {
                advance();
                yield new Node.Turn(expectNumber("поворот"));
            }
            case "цвет" -> {
                advance();
                yield new Node.SetColor(expectIdent("цвет"));
            }
            case "повтори" -> {
                advance();
                int times = expectNumber("повтори");
                expect(Token.Kind.LBRACKET, "Ожидалась '[' после количества повторов");
                List<Node> body = parseBlock();
                expect(Token.Kind.RBRACKET, "Не закрыта скобка ']' у команды 'повтори'");
                log.debug("Repeat x{} body={}", times, body.size());
                yield new Node.Repeat(times, body);
            }
            default -> throw new TurtleException("Неизвестная команда '" + t.text() + "'", t.pos());
        };
    }

    private int expectNumber(String command) {
        Token t = peek();
        if (t.kind() != Token.Kind.NUMBER) {
            throw new TurtleException("Команда '" + command + "' ожидает число, получено '" + describe(t) + "'", t.pos());
        }
        advance();
        return Integer.parseInt(t.text());
    }

    private String expectIdent(String command) {
        Token t = peek();
        if (t.kind() != Token.Kind.IDENT) {
            throw new TurtleException("Команда '" + command + "' ожидает имя цвета, получено '" + describe(t) + "'", t.pos());
        }
        advance();
        return t.text();
    }

    private void expect(Token.Kind kind, String message) {
        Token t = peek();
        if (t.kind() != kind) {
            throw new TurtleException(message, t.pos());
        }
        advance();
    }

    private Token peek() {
        return tokens.get(pos);
    }

    private void advance() {
        if (pos < tokens.size() - 1) {
            pos++;
        }
    }

    private static String describe(Token t) {
        return t.kind() == Token.Kind.EOF ? "конец ввода" : t.text();
    }
}
