package com.example.turtle;

public final class ErrorFormatter {

    private ErrorFormatter() {
    }

    public static String format(String source, TurtleException e) {
        int pos = Math.max(0, Math.min(e.position(), source.length()));

        int lineStart = source.lastIndexOf('\n', pos - 1) + 1;
        int lineEnd = source.indexOf('\n', pos);
        if (lineEnd < 0) {
            lineEnd = source.length();
        }

        int lineNo = 1;
        for (int i = 0; i < lineStart; i++) {
            if (source.charAt(i) == '\n') {
                lineNo++;
            }
        }
        int col = pos - lineStart;

        String lineText = source.substring(lineStart, lineEnd);
        String caret = " ".repeat(col) + "^";

        return "Ошибка (строка " + lineNo + ", колонка " + (col + 1) + "): " + e.getMessage()
                + "\n" + lineText
                + "\n" + caret;
    }
}
