package com.automata.model;

import java.util.*;

public class PDA {
    private final Set<State> states;
    private final Set<String> inputAlphabet;
    private final Set<String> stackAlphabet;
    private final List<Transition> transitions;
    private final State startState;
    private final String initialStackSymbol;
    private final Set<State> acceptStates;

    public PDA(Set<State> states, Set<String> inputAlphabet, Set<String> stackAlphabet,
               List<Transition> transitions, State startState, String initialStackSymbol,
               Set<State> acceptStates) {
        this.states = states;
        this.inputAlphabet = inputAlphabet;
        this.stackAlphabet = stackAlphabet;
        this.transitions = transitions;
        this.startState = startState;
        this.initialStackSymbol = initialStackSymbol;
        this.acceptStates = acceptStates;
    }

    public Set<State> getStates() {
        return states;
    }

    public Set<String> getInputAlphabet() {
        return inputAlphabet;
    }

    public Set<String> getStackAlphabet() {
        return stackAlphabet;
    }

    public List<Transition> getTransitions() {
        return transitions;
    }

    public State getStartState() {
        return startState;
    }

    public String getInitialStackSymbol() {
        return initialStackSymbol;
    }

    public Set<State> getAcceptStates() {
        return acceptStates;
    }

    public State getState(String name) {
        return states.stream()
                .filter(s -> s.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("PDA:\n");
        sb.append("  States: ").append(states).append("\n");
        sb.append("  Input Alphabet: ").append(inputAlphabet).append("\n");
        sb.append("  Stack Alphabet: ").append(stackAlphabet).append("\n");
        sb.append("  Start State: ").append(startState).append("\n");
        sb.append("  Initial Stack Symbol: ").append(initialStackSymbol).append("\n");
        sb.append("  Accept States: ").append(acceptStates).append("\n");
        sb.append("  Transitions:\n");
        for (Transition t : transitions) {
            sb.append("    ").append(t).append("\n");
        }
        return sb.toString();
    }
}
