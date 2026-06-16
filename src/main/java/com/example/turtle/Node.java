package com.example.turtle;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeInfo.Id;

import java.util.List;

@JsonTypeInfo(use = Id.SIMPLE_NAME, property = "node")
public sealed interface Node permits Node.Forward, Node.Turn, Node.SetColor, Node.Repeat {

    record Forward(int dist) implements Node {}

    record Turn(int deg) implements Node {}

    record SetColor(String name) implements Node {}

    record Repeat(int times, List<Node> body) implements Node {}
}
