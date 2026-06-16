package com.example.turtle;

public class TurtleException extends RuntimeException {

    private final int position;

    public TurtleException(String message, int position) {
        super(message);
        this.position = position;
    }

    public int position() {
        return position;
    }
}
