package com.automata.service;

import com.automata.model.*;

import java.util.*;

public class PDAService {

    /**
     * Builds the specific PDA for L = { aⁿbⁿ | n ≥ 0 }.
     *
     * PDA = ({q0, q1, q2, qf}, {a, b}, {Z, A}, δ, q0, Z, {qf})
     *
     * Transitions:
     *   δ(q0, ε, Z) → (qf, Z)       — accept empty string
     *   δ(q0, a, Z) → (q1, AZ)      — first 'a', push A onto Z
     *   δ(q1, a, A) → (q1, AA)      — more 'a's, push A
     *   δ(q1, b, A) → (q2, ε)       — start matching, pop A
     *   δ(q2, b, A) → (q2, ε)       — continue matching, pop A
     *   δ(q2, ε, Z) → (qf, Z)      — all matched, accept
     */
    public PDA buildPDA() {
        State q0 = new State("q0", false);
        State q1 = new State("q1", false);
        State q2 = new State("q2", false);
        State qf = new State("qf", true);

        Set<State> states = new LinkedHashSet<>(List.of(q0, q1, q2, qf));
        Set<String> inputAlphabet = new LinkedHashSet<>(List.of("a", "b"));
        Set<String> stackAlphabet = new LinkedHashSet<>(List.of("Z", "A"));
        Set<State> acceptStates = new LinkedHashSet<>(List.of(qf));

        List<Transition> transitions = new ArrayList<>();
        transitions.add(new Transition("q0", "ε", "qf", "Z", "Z"));    // accept ε
        transitions.add(new Transition("q0", "a", "q1", "Z", "AZ"));   // first a
        transitions.add(new Transition("q1", "a", "q1", "A", "AA"));   // more a's
        transitions.add(new Transition("q1", "b", "q2", "A", "ε"));    // first b
        transitions.add(new Transition("q2", "b", "q2", "A", "ε"));    // more b's
        transitions.add(new Transition("q2", "ε", "qf", "Z", "Z"));   // accept

        return new PDA(states, inputAlphabet, stackAlphabet, transitions, q0, "Z", acceptStates);
    }

    /**
     * Simulate the PDA on a given input string using backtracking (nondeterministic).
     * Returns the step-by-step trace of an accepting path, or a rejecting trace.
     */
    public List<SimulationStep> simulate(PDA pda, String input) {
        List<SimulationStep> trace = new ArrayList<>();
        Deque<String> stack = new ArrayDeque<>();
        stack.push(pda.getInitialStackSymbol());

        trace.add(new SimulationStep(0, pda.getStartState().getName(), input,
                new ArrayList<>(stack), "Start", false));

        boolean accepted = simulateRecursive(pda, input, 0,
                pda.getStartState().getName(), stack, trace, 1);

        if (!accepted && !trace.isEmpty()) {
            SimulationStep last = trace.get(trace.size() - 1);
            if (!last.isAccepted()) {
                trace.set(trace.size() - 1, new SimulationStep(
                        last.getStepNumber(), last.getCurrentState(),
                        last.getRemainingInput(), last.getStack(),
                        last.getTransitionUsed(), false));
            }
        }

        return trace;
    }

    private boolean simulateRecursive(PDA pda, String input, int pos,
                                       String currentState, Deque<String> stack,
                                       List<SimulationStep> trace, int stepNum) {
        // Check if we're in an accept state with all input consumed
        State stateObj = pda.getState(currentState);
        if (pos == input.length() && stateObj != null && stateObj.isAccepting()) {
            return true;
        }

        // Prevent infinite loops
        if (stepNum > input.length() * 3 + 10) return false;

        // Try ε-transitions first
        for (Transition t : pda.getTransitions()) {
            if (!t.getFromState().equals(currentState)) continue;
            if (!"ε".equals(t.getInputSymbol())) continue;

            String stackTop = stack.isEmpty() ? null : stack.peek();
            if (t.getStackPop() != null && !"ε".equals(t.getStackPop())) {
                if (stackTop == null || !stackTop.equals(t.getStackPop())) continue;
            }

            // Save stack state
            Deque<String> savedStack = new ArrayDeque<>(stack);

            // Pop
            if (t.getStackPop() != null && !"ε".equals(t.getStackPop()) && !stack.isEmpty()) {
                stack.pop();
            }

            // Push (in reverse order for multi-character push)
            if (t.getStackPush() != null && !"ε".equals(t.getStackPush())) {
                String pushStr = t.getStackPush();
                for (int i = pushStr.length() - 1; i >= 0; i--) {
                    stack.push(String.valueOf(pushStr.charAt(i)));
                }
            }

            String remaining = (pos < input.length()) ? input.substring(pos) : "";
            String transDesc = t.toString();
            State nextState = pda.getState(t.getToState());
            boolean isAccepted = remaining.isEmpty() && nextState != null && nextState.isAccepting();

            trace.add(new SimulationStep(stepNum, t.getToState(), remaining,
                    new ArrayList<>(stack), transDesc, isAccepted));

            if (isAccepted) return true;

            if (simulateRecursive(pda, input, pos, t.getToState(), stack, trace, stepNum + 1)) {
                return true;
            }

            // Backtrack: restore stack and remove added trace steps
            stack.clear();
            for (String s : savedStack) stack.addLast(s);
            while (trace.size() > stepNum) {
                trace.remove(trace.size() - 1);
            }
        }

        // Try input-consuming transitions
        if (pos < input.length()) {
            String symbol = String.valueOf(input.charAt(pos));
            for (Transition t : pda.getTransitions()) {
                if (!t.getFromState().equals(currentState)) continue;
                if (!symbol.equals(t.getInputSymbol())) continue;

                String stackTop = stack.isEmpty() ? null : stack.peek();
                if (t.getStackPop() != null && !"ε".equals(t.getStackPop())) {
                    if (stackTop == null || !stackTop.equals(t.getStackPop())) continue;
                }

                Deque<String> savedStack = new ArrayDeque<>(stack);

                // Pop
                if (t.getStackPop() != null && !"ε".equals(t.getStackPop()) && !stack.isEmpty()) {
                    stack.pop();
                }

                // Push
                if (t.getStackPush() != null && !"ε".equals(t.getStackPush())) {
                    String pushStr = t.getStackPush();
                    for (int i = pushStr.length() - 1; i >= 0; i--) {
                        stack.push(String.valueOf(pushStr.charAt(i)));
                    }
                }

                String remaining = (pos + 1 < input.length()) ? input.substring(pos + 1) : "";
                String transDesc = t.toString();
                State nextState = pda.getState(t.getToState());
                boolean isAccepted = remaining.isEmpty() && nextState != null && nextState.isAccepting();

                trace.add(new SimulationStep(stepNum, t.getToState(), remaining,
                        new ArrayList<>(stack), transDesc, isAccepted));

                if (isAccepted) return true;

                if (simulateRecursive(pda, input, pos + 1, t.getToState(), stack, trace, stepNum + 1)) {
                    return true;
                }

                stack.clear();
                for (String s : savedStack) stack.addLast(s);
                while (trace.size() > stepNum) {
                    trace.remove(trace.size() - 1);
                }
            }
        }

        return false;
    }

    public boolean accepts(PDA pda, String input) {
        List<SimulationStep> steps = simulate(pda, input);
        if (steps.isEmpty()) return false;
        return steps.get(steps.size() - 1).isAccepted();
    }

    public String getDescription() {
        return "PDA for L = { aⁿbⁿ | n ≥ 0 }\n\n" +
               "States: {q0, q1, q2, qf}\n" +
               "Input Alphabet: {a, b}\n" +
               "Stack Alphabet: {Z, A}\n" +
               "Start State: q0\n" +
               "Initial Stack Symbol: Z\n" +
               "Accept States: {qf}\n\n" +
               "Transitions:\n" +
               "  δ(q0, ε, Z) → (qf, Z)     — accept empty string\n" +
               "  δ(q0, a, Z) → (q1, AZ)    — first 'a'\n" +
               "  δ(q1, a, A) → (q1, AA)    — push for each 'a'\n" +
               "  δ(q1, b, A) → (q2, ε)     — start matching 'b's\n" +
               "  δ(q2, b, A) → (q2, ε)     — pop for each 'b'\n" +
               "  δ(q2, ε, Z) → (qf, Z)    — all matched\n";
    }
}
