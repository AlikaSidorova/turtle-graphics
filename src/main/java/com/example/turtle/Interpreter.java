package com.example.turtle;

import java.util.List;

public final class Interpreter {

    public List<Segment> run(List<Node> program) {
        Turtle turtle = new Turtle();
        for (Node node : program) {
            exec(node, turtle);
        }
        return turtle.segments();
    }

    private void exec(Node node, Turtle turtle) {
        switch (node) {
            case Node.Forward(int dist) -> turtle.forward(dist);
            case Node.Turn(int deg) -> turtle.turn(deg);
            case Node.SetColor(String name) -> turtle.color(name);
            case Node.Repeat(int times, List<Node> body) -> {
                for (int i = 0; i < times; i++) {
                    for (Node child : body) {
                        exec(child, turtle);
                    }
                }
            }
        }
    }
}
