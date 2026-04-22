package com.automata.model;

import java.util.Objects;

public class Transition {
    private final String fromState;
    private final String inputSymbol;
    private final String toState;
    // PDA-specific fields
    private final String stackPop;
    private final String stackPush;

    // DFA/NFA transition
    public Transition(String fromState, String inputSymbol, String toState) {
        this(fromState, inputSymbol, toState, null, null);
    }

    // PDA transition: δ(fromState, inputSymbol, stackPop) = (toState, stackPush)
    public Transition(String fromState, String inputSymbol, String toState,
                      String stackPop, String stackPush) {
        this.fromState = fromState;
        this.inputSymbol = inputSymbol;
        this.toState = toState;
        this.stackPop = stackPop;
        this.stackPush = stackPush;
    }

    public String getFromState() {
        return fromState;
    }

    public String getInputSymbol() {
        return inputSymbol;
    }

    public String getToState() {
        return toState;
    }

    public String getStackPop() {
        return stackPop;
    }

    public String getStackPush() {
        return stackPush;
    }

    public boolean isPDATransition() {
        return stackPop != null || stackPush != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transition t = (Transition) o;
        return Objects.equals(fromState, t.fromState) &&
               Objects.equals(inputSymbol, t.inputSymbol) &&
               Objects.equals(toState, t.toState) &&
               Objects.equals(stackPop, t.stackPop) &&
               Objects.equals(stackPush, t.stackPush);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fromState, inputSymbol, toState, stackPop, stackPush);
    }

    @Override
    public String toString() {
        if (isPDATransition()) {
            return String.format("δ(%s, %s, %s) → (%s, %s)",
                    fromState,
                    inputSymbol == null || inputSymbol.isEmpty() ? "ε" : inputSymbol,
                    stackPop == null || stackPop.isEmpty() ? "ε" : stackPop,
                    toState,
                    stackPush == null || stackPush.isEmpty() ? "ε" : stackPush);
        }
        return String.format("δ(%s, %s) → %s", fromState, inputSymbol, toState);
    }
}
