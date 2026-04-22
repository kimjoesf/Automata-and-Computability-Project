package com.automata.model;

import java.util.Objects;

public class State {
    private final String name;
    private final boolean accepting;

    public State(String name, boolean accepting) {
        this.name = name;
        this.accepting = accepting;
    }

    public State(String name) {
        this(name, false);
    }

    public String getName() {
        return name;
    }

    public boolean isAccepting() {
        return accepting;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        State state = (State) o;
        return Objects.equals(name, state.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return accepting ? "(" + name + ")" : name;
    }
}
