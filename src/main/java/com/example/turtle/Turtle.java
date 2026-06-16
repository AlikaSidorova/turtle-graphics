package com.example.turtle;

import java.util.ArrayList;
import java.util.List;

public final class Turtle {

    private double x = 0;
    private double y = 0;
    private double angleDeg = 0;
    private String color = "black";

    private final List<Segment> segments = new ArrayList<>();

    public void forward(int dist) {
        double rad = Math.toRadians(angleDeg);
        double nx = x + dist * Math.cos(rad);
        double ny = y + dist * Math.sin(rad);
        segments.add(new Segment(x, y, nx, ny, color));
        x = nx;
        y = ny;
    }

    public void turn(int deg) {
        angleDeg += deg;
    }

    public void color(String name) {
        this.color = name;
    }

    public List<Segment> segments() {
        return segments;
    }
}
