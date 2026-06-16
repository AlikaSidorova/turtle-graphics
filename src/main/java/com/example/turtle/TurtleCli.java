package com.example.turtle;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "turtle", mixinStandardHelpOptions = true, version = "turtle 1.0.0",
        description = "Интерпретатор крошечного языка черепашьей графики.")
public final class TurtleCli implements Callable<Integer> {

    @Parameters(index = "0", arity = "0..1", description = "Путь к .turtle файлу.")
    private Path file;

    @Option(names = {"-o", "--output"}, description = "Путь вывода.")
    private Path output;

    @Option(names = {"--format"}, description = "Формат вывода: svg или ascii (по умолчанию svg).",
            defaultValue = "svg")
    private String format;

    @Option(names = {"--repl"}, description = "Интерактивный режим (ASCII).")
    private boolean repl;

    @Option(names = {"--dump-ast"}, description = "Напечатать JSON дерева и выйти.")
    private boolean dumpAst;

    @Option(names = {"-v", "--verbose"}, description = "Уровень логирования DEBUG.")
    private boolean verbose;

    @Override
    public Integer call() throws Exception {
        if (verbose) {
            LoggerContext ctx = (LoggerContext) LoggerFactory.getILoggerFactory();
            ctx.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME).setLevel(Level.DEBUG);
        }

        PrintStream stdout = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream stderr = new PrintStream(System.err, true, StandardCharsets.UTF_8);

        if (repl) {
            new Repl().run();
            return 0;
        }

        if (file == null) {
            stderr.println("Не задан входной файл. Укажите путь к .turtle или используйте --repl.");
            return 1;
        }

        String source;
        try {
            source = Files.readString(file, StandardCharsets.UTF_8);
        } catch (java.io.IOException ex) {
            stderr.println("Не удалось прочитать файл '" + file + "': " + ex.getMessage());
            return 1;
        }
        if (!source.isEmpty() && source.charAt(0) == '\uFEFF') {
            source = source.substring(1);
        }

        try {
            List<Token> tokens = new Lexer().tokenize(source);
            List<Node> program = new Parser(tokens).parseProgram();

            if (dumpAst) {
                ObjectMapper mapper = new ObjectMapper();
                var listType = mapper.getTypeFactory().constructCollectionType(List.class, Node.class);
                stdout.println(mapper.writerFor(listType).withDefaultPrettyPrinter().writeValueAsString(program));
                return 0;
            }

            List<Segment> segments = new Interpreter().run(program);
            Renderer renderer = "ascii".equalsIgnoreCase(format) ? new AsciiRenderer() : new SvgRenderer();
            String result = renderer.render(segments);

            if ("ascii".equalsIgnoreCase(format)) {
                if (output != null) {
                    Files.writeString(output, result, StandardCharsets.UTF_8);
                } else {
                    stdout.println(result);
                }
            } else {
                Path target = output != null ? output : Path.of("out.svg");
                Files.writeString(target, result, StandardCharsets.UTF_8);
                stdout.println("SVG записан в " + target);
            }
            return 0;
        } catch (TurtleException e) {
            stderr.println(ErrorFormatter.format(source, e));
            return 1;
        }
    }

    public static void main(String[] args) {
        int code = new CommandLine(new TurtleCli()).execute(args);
        System.exit(code);
    }
}
