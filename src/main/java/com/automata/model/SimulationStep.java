package com.automata.model;

import java.util.List;

public class SimulationStep {
    private final int stepNumber;
    private final String currentState;
    private final String remainingInput;
    private final List<String> stack; // for PDA, null for DFA
    private final String transitionUsed;
    private final boolean accepted;

    public SimulationStep(int stepNumber, String currentState, String remainingInput,
                          List<String> stack, String transitionUsed, boolean accepted) {
        this.stepNumber = stepNumber;
        this.currentState = currentState;
        this.remainingInput = remainingInput;
        this.stack = stack;
        this.transitionUsed = transitionUsed;
        this.accepted = accepted;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public String getCurrentState() {
        return currentState;
    }

    public String getRemainingInput() {
        return remainingInput;
    }

    public List<String> getStack() {
        return stack;
    }

    public String getTransitionUsed() {
        return transitionUsed;
    }

    public boolean isAccepted() {
        return accepted;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Step %d: State=%s, Input='%s'",
                stepNumber, currentState, remainingInput));
        if (stack != null) {
            sb.append(String.format(", Stack=%s", stack));
        }
        if (transitionUsed != null) {
            sb.append(String.format(" [%s]", transitionUsed));
        }
        return sb.toString();
    }
}
