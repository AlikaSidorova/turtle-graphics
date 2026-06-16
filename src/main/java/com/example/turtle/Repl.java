package com.example.turtle;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class Repl {

    private final Lexer lexer = new Lexer();
    private final Interpreter interpreter = new Interpreter();
    private final Renderer renderer = new AsciiRenderer();

    public void run() {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

        out.println("Черепашка REPL. Введите программу, пустая строка или 'выход' — завершить.");
        try {
            while (true) {
                out.print("> ");
                out.flush();
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                String trimmed = line.strip();
                if (trimmed.isEmpty() || trimmed.equals("выход")) {
                    break;
                }
                handle(line, out);
            }
        } catch (java.io.IOException ex) {
            out.println("Ошибка ввода: " + ex.getMessage());
        }
    }

    private void handle(String source, PrintStream out) {
        try {
            List<Token> tokens = lexer.tokenize(source);
            List<Node> program = new Parser(tokens).parseProgram();
            List<Segment> segments = interpreter.run(program);
            out.println(renderer.render(segments));
        } catch (TurtleException e) {
            out.println(ErrorFormatter.format(source, e));
        }
    }
}
