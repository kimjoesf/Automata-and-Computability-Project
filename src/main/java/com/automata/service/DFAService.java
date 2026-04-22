package com.automata.service;

import com.automata.model.*;

import java.util.*;

public class DFAService {

    /**
     * Builds the specific DFA over {0,1} that accepts strings where:
     * - the number of 1s is divisible by 3, AND
     * - the string ends with 0.
     *
     * States encode (count_of_1s mod 3, last_symbol):
     *   q0 = (0 mod 3, last=start/0) — start state
     *   q1 = (1 mod 3, last=0)
     *   q2 = (2 mod 3, last=0)
     *   q3 = (0 mod 3, last=1)
     *   q4 = (1 mod 3, last=1)
     *   q5 = (2 mod 3, last=1)
     *
     * Accept state: q0 (0 mod 3 and last symbol was 0) — but only after reading input.
     * Actually, we need to be careful: empty string has 0 ones (divisible by 3) but
     * does NOT end with 0. So we use a separate accept state.
     *
     * Revised design with 7 states:
     *   qS  = start state (no input read yet) — not accepting
     *   q0_0 = (0 mod 3, last=0) — ACCEPTING
     *   q1_0 = (1 mod 3, last=0)
     *   q2_0 = (2 mod 3, last=0)
     *   q0_1 = (0 mod 3, last=1)
     *   q1_1 = (1 mod 3, last=1)
     *   q2_1 = (2 mod 3, last=1)
     */
    public DFA buildDFA() {
        State qS   = new State("qS", false);
        State q0_0 = new State("q0_0", true);   // mod3=0, last=0 → ACCEPT
        State q1_0 = new State("q1_0", false);   // mod3=1, last=0
        State q2_0 = new State("q2_0", false);   // mod3=2, last=0
        State q0_1 = new State("q0_1", false);   // mod3=0, last=1
        State q1_1 = new State("q1_1", false);   // mod3=1, last=1
        State q2_1 = new State("q2_1", false);   // mod3=2, last=1

        Set<State> states = new LinkedHashSet<>(List.of(qS, q0_0, q1_0, q2_0, q0_1, q1_1, q2_1));
        Set<String> alphabet = new LinkedHashSet<>(List.of("0", "1"));
        Set<State> acceptStates = new LinkedHashSet<>(List.of(q0_0));

        List<Transition> transitions = new ArrayList<>();

        // From qS (start, no input yet)
        transitions.add(new Transition("qS", "0", "q0_0"));   // mod3 stays 0, last=0
        transitions.add(new Transition("qS", "1", "q1_1"));   // mod3 becomes 1, last=1

        // From q0_0 (mod3=0, last=0)
        transitions.add(new Transition("q0_0", "0", "q0_0")); // mod3 stays 0, last=0
        transitions.add(new Transition("q0_0", "1", "q1_1")); // mod3 becomes 1, last=1

        // From q1_0 (mod3=1, last=0)
        transitions.add(new Transition("q1_0", "0", "q1_0")); // mod3 stays 1, last=0
        transitions.add(new Transition("q1_0", "1", "q2_1")); // mod3 becomes 2, last=1

        // From q2_0 (mod3=2, last=0)
        transitions.add(new Transition("q2_0", "0", "q2_0")); // mod3 stays 2, last=0
        transitions.add(new Transition("q2_0", "1", "q0_1")); // mod3 becomes 0, last=1

        // From q0_1 (mod3=0, last=1)
        transitions.add(new Transition("q0_1", "0", "q0_0")); // mod3 stays 0, last=0
        transitions.add(new Transition("q0_1", "1", "q1_1")); // mod3 becomes 1, last=1

        // From q1_1 (mod3=1, last=1)
        transitions.add(new Transition("q1_1", "0", "q1_0")); // mod3 stays 1, last=0
        transitions.add(new Transition("q1_1", "1", "q2_1")); // mod3 becomes 2, last=1

        // From q2_1 (mod3=2, last=1)
        transitions.add(new Transition("q2_1", "0", "q2_0")); // mod3 stays 2, last=0
        transitions.add(new Transition("q2_1", "1", "q0_1")); // mod3 becomes 0, last=1

        return new DFA(states, alphabet, transitions, qS, acceptStates);
    }

    /**
     * Simulate the DFA on a given input string, returning step-by-step trace.
     */
    public List<SimulationStep> simulate(DFA dfa, String input) {
        List<SimulationStep> steps = new ArrayList<>();
        String currentState = dfa.getStartState().getName();

        steps.add(new SimulationStep(0, currentState, input, null,
                "Start", false));

        for (int i = 0; i < input.length(); i++) {
            String symbol = String.valueOf(input.charAt(i));
            String nextState = dfa.getNextState(currentState, symbol);

            if (nextState == null) {
                steps.add(new SimulationStep(i + 1, "DEAD", input.substring(i + 1),
                        null, String.format("δ(%s, %s) → DEAD (no transition)", currentState, symbol),
                        false));
                return steps;
            }

            String transDesc = String.format("δ(%s, %s) → %s", currentState, symbol, nextState);
            currentState = nextState;
            String remaining = (i + 1 < input.length()) ? input.substring(i + 1) : "";

            State stateObj = dfa.getState(currentState);
            boolean accepted = remaining.isEmpty() && stateObj != null && stateObj.isAccepting();

            steps.add(new SimulationStep(i + 1, currentState, remaining,
                    null, transDesc, accepted));
        }

        return steps;
    }

    /**
     * Quick check: does the DFA accept this input?
     */
    public boolean accepts(DFA dfa, String input) {
        List<SimulationStep> steps = simulate(dfa, input);
        if (steps.isEmpty()) return false;
        return steps.get(steps.size() - 1).isAccepted();
    }

    /**
     * Get a human-readable description of the DFA.
     */
    public String getDescription() {
        return "DFA over {0,1} that accepts strings where:\n" +
               "  • The number of 1s is divisible by 3\n" +
               "  • The string ends with 0\n\n" +
               "States:\n" +
               "  qS    — Start state (no input read)\n" +
               "  q0_0  — #1s ≡ 0 (mod 3), last symbol = 0  [ACCEPT]\n" +
               "  q1_0  — #1s ≡ 1 (mod 3), last symbol = 0\n" +
               "  q2_0  — #1s ≡ 2 (mod 3), last symbol = 0\n" +
               "  q0_1  — #1s ≡ 0 (mod 3), last symbol = 1\n" +
               "  q1_1  — #1s ≡ 1 (mod 3), last symbol = 1\n" +
               "  q2_1  — #1s ≡ 2 (mod 3), last symbol = 1\n";
    }
}
