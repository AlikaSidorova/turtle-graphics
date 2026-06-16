package com.example.turtle;

import java.util.List;

public final class AsciiRenderer implements Renderer {

    private static final int DEFAULT_WIDTH = 80;
    private static final int MAX_HEIGHT = 40;
    private static final double Y_SQUEEZE = 0.5;

    private final int width;

    public AsciiRenderer() {
        this(DEFAULT_WIDTH);
    }

    public AsciiRenderer(int width) {
        this.width = width;
    }

    @Override
    public String render(List<Segment> segments) {
        if (segments.isEmpty()) {
            return "";
        }

        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        for (Segment s : segments) {
            minX = Math.min(minX, Math.min(s.x1(), s.x2()));
            maxX = Math.max(maxX, Math.max(s.x1(), s.x2()));
            minY = Math.min(minY, Math.min(s.y1(), s.y2()));
            maxY = Math.max(maxY, Math.max(s.y1(), s.y2()));
        }

        double spanX = Math.max(maxX - minX, 1e-9);
        double spanY = Math.max(maxY - minY, 1e-9);

        int cols = width;
        int rows = (int) Math.round((spanY / spanX) * cols * Y_SQUEEZE);
        rows = Math.max(1, Math.min(rows, MAX_HEIGHT));

        char[][] canvas = new char[rows][cols];
        for (char[] row : canvas) {
            java.util.Arrays.fill(row, ' ');
        }

        for (Segment s : segments) {
            int x1 = mapX(s.x1(), minX, spanX, cols);
            int y1 = mapY(s.y1(), minY, spanY, rows);
            int x2 = mapX(s.x2(), minX, spanX, cols);
            int y2 = mapY(s.y2(), minY, spanY, rows);
            line(canvas, x1, y1, x2, y2);
        }

        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            sb.append(canvas[r]);
            if (r < rows - 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    private static int mapX(double x, double minX, double spanX, int cols) {
        int c = (int) Math.round((x - minX) / spanX * (cols - 1));
        return Math.max(0, Math.min(cols - 1, c));
    }

    private static int mapY(double y, double minY, double spanY, int rows) {
        int r = (int) Math.round((y - minY) / spanY * (rows - 1));
        return Math.max(0, Math.min(rows - 1, r));
    }

    private static void line(char[][] canvas, int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0);
        int dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;

        while (true) {
            canvas[y0][x0] = '#';
            if (x0 == x1 && y0 == y1) {
                break;
            }
            int e2 = 2 * err;
            if (e2 >= dy) {
                err += dy;
                x0 += sx;
            }
            if (e2 <= dx) {
                err += dx;
                y0 += sy;
            }
        }
    }
}
