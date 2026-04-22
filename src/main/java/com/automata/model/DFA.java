package com.automata.model;

import java.util.*;

public class DFA {
    private final Set<State> states;
    private final Set<String> alphabet;
    private final List<Transition> transitions;
    private final State startState;
    private final Set<State> acceptStates;

    public DFA(Set<State> states, Set<String> alphabet, List<Transition> transitions,
               State startState, Set<State> acceptStates) {
        this.states = states;
        this.alphabet = alphabet;
        this.transitions = transitions;
        this.startState = startState;
        this.acceptStates = acceptStates;
    }

    public Set<State> getStates() {
        return states;
    }

    public Set<String> getAlphabet() {
        return alphabet;
    }

    public List<Transition> getTransitions() {
        return transitions;
    }

    public State getStartState() {
        return startState;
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

    public String getNextState(String currentState, String input) {
        return transitions.stream()
                .filter(t -> t.getFromState().equals(currentState) && t.getInputSymbol().equals(input))
                .map(Transition::getToState)
                .findFirst()
                .orElse(null);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("DFA:\n");
        sb.append("  States: ").append(states).append("\n");
        sb.append("  Alphabet: ").append(alphabet).append("\n");
        sb.append("  Start State: ").append(startState).append("\n");
        sb.append("  Accept States: ").append(acceptStates).append("\n");
        sb.append("  Transitions:\n");
        for (Transition t : transitions) {
            sb.append("    ").append(t).append("\n");
        }
        return sb.toString();
    }
}
