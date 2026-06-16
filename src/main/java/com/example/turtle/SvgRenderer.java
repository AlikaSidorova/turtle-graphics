package com.example.turtle;

import java.util.List;
import java.util.Locale;

public final class SvgRenderer implements Renderer {

    private static final double MARGIN = 10;

    @Override
    public String render(List<Segment> segments) {
        double minX = 0, minY = 0, maxX = 0, maxY = 0;
        boolean first = true;
        for (Segment s : segments) {
            for (double[] p : new double[][]{{s.x1(), s.y1()}, {s.x2(), s.y2()}}) {
                double px = p[0], py = p[1];
                if (first) {
                    minX = maxX = px;
                    minY = maxY = py;
                    first = false;
                } else {
                    minX = Math.min(minX, px);
                    minY = Math.min(minY, py);
                    maxX = Math.max(maxX, px);
                    maxY = Math.max(maxY, py);
                }
            }
        }

        double vbX = minX - MARGIN;
        double vbY = minY - MARGIN;
        double vbW = (maxX - minX) + 2 * MARGIN;
        double vbH = (maxY - minY) + 2 * MARGIN;
        if (vbW <= 0) vbW = 2 * MARGIN;
        if (vbH <= 0) vbH = 2 * MARGIN;

        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append(String.format(Locale.ROOT,
                "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"%s %s %s %s\">\n",
                fmt(vbX), fmt(vbY), fmt(vbW), fmt(vbH)));
        sb.append(String.format(Locale.ROOT,
                "  <rect x=\"%s\" y=\"%s\" width=\"%s\" height=\"%s\" fill=\"white\"/>\n",
                fmt(vbX), fmt(vbY), fmt(vbW), fmt(vbH)));
        for (Segment s : segments) {
            sb.append(String.format(Locale.ROOT,
                    "  <line x1=\"%s\" y1=\"%s\" x2=\"%s\" y2=\"%s\" stroke=\"%s\" stroke-width=\"2\"/>\n",
                    fmt(s.x1()), fmt(s.y1()), fmt(s.x2()), fmt(s.y2()), s.color()));
        }
        sb.append("</svg>\n");
        return sb.toString();
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }
}
