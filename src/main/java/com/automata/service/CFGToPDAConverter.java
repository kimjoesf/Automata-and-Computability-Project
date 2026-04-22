package com.automata.service;

import com.automata.model.*;

import java.util.*;

/**
 * Converts any Context-Free Grammar (CFG) to an equivalent Pushdown Automaton (PDA)
 * using the standard construction for simulating leftmost derivations.
 *
 * The resulting PDA accepts by final state and has three states:
 *   qStart → push $ and S onto stack → qLoop → pop $ → qAccept
 *
 * In qLoop:
 *   - For each variable A with production A → w:
 *       δ(qLoop, ε, A) → (qLoop, w^R)   (replace A with the reverse of w on stack)
 *   - For each terminal a:
 *       δ(qLoop, a, a) → (qLoop, ε)      (match terminal, pop from stack)
 *   - δ(qLoop, ε, $) → (qAccept, ε)     (stack empty, accept)
 */
public class CFGToPDAConverter {

    /**
     * Parse a multi-line grammar input into a CFG.
     * Expected format per line: "S -> aSb | ab | ε"
     * Variables are single uppercase letters. Everything else is a terminal.
     */
    public CFG parseGrammar(String input) {
        Set<String> variables = new LinkedHashSet<>();
        Set<String> terminals = new LinkedHashSet<>();
        List<CFGRule> rules = new ArrayList<>();
        String startVariable = null;

        String[] lines = input.strip().split("\\n");
        for (String line : lines) {
            line = line.strip();
            if (line.isEmpty()) continue;

            // Split on -> or →
            String[] parts = line.split("\\s*(?:->|→)\\s*", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid rule format: '" + line +
                        "'. Expected format: A -> aSb | ε");
            }

            String variable = parts[0].strip();
            if (variable.isEmpty()) {
                throw new IllegalArgumentException("Empty variable in rule: '" + line + "'");
            }
            variables.add(variable);
            if (startVariable == null) {
                startVariable = variable;
            }

            // Split alternatives on |
            String[] alternatives = parts[1].split("\\|");
            for (String alt : alternatives) {
                alt = alt.strip();
                List<String> symbols = new ArrayList<>();

                if (alt.equals("ε") || alt.equals("epsilon") || alt.isEmpty()) {
                    symbols.add("ε");
                } else {
                    // Parse symbols: uppercase letters are variables, rest are terminals
                    int i = 0;
                    while (i < alt.length()) {
                        // Check for multi-char variables (e.g., S', A1)
                        if (Character.isUpperCase(alt.charAt(i))) {
                            StringBuilder varName = new StringBuilder();
                            varName.append(alt.charAt(i));
                            i++;
                            // Check for primes or digits following
                            while (i < alt.length() && (alt.charAt(i) == '\'' ||
                                    Character.isDigit(alt.charAt(i)))) {
                                varName.append(alt.charAt(i));
                                i++;
                            }
                            String v = varName.toString();
                            variables.add(v);
                            symbols.add(v);
                        } else if (alt.charAt(i) != ' ') {
                            String t = String.valueOf(alt.charAt(i));
                            terminals.add(t);
                            symbols.add(t);
                            i++;
                        } else {
                            i++;
                        }
                    }
                }

                rules.add(new CFGRule(variable, symbols));
            }
        }

        if (startVariable == null) {
            throw new IllegalArgumentException("No valid grammar rules found.");
        }

        return new CFG(variables, terminals, rules, startVariable);
    }

    /**
     * Convert a CFG to an equivalent PDA using the standard construction.
     */
    public PDA convert(CFG cfg) {
        State qStart = new State("qStart", false);
        State qLoop = new State("qLoop", false);
        State qAccept = new State("qAccept", true);

        Set<State> states = new LinkedHashSet<>(List.of(qStart, qLoop, qAccept));
        Set<String> inputAlphabet = new LinkedHashSet<>(cfg.getTerminals());
        Set<String> stackAlphabet = new LinkedHashSet<>();
        stackAlphabet.add("$"); // bottom-of-stack marker
        stackAlphabet.addAll(cfg.getVariables());
        stackAlphabet.addAll(cfg.getTerminals());

        List<Transition> transitions = new ArrayList<>();

        // 1. qStart → qLoop: push $ then S onto stack
        //    δ(qStart, ε, ε) → (qLoop, S$)
        transitions.add(new Transition("qStart", "ε", "qLoop", "ε",
                cfg.getStartVariable() + "$"));

        // 2. For each production A → w, add: δ(qLoop, ε, A) → (qLoop, w^R)
        for (CFGRule rule : cfg.getRules()) {
            String stackPush;
            if (rule.isEpsilon()) {
                stackPush = "ε";
            } else {
                // Reverse the production for stack push
                List<String> prod = rule.getProduction();
                StringBuilder sb = new StringBuilder();
                for (int i = prod.size() - 1; i >= 0; i--) {
                    sb.append(prod.get(i));
                }
                stackPush = sb.toString();
            }

            transitions.add(new Transition("qLoop", "ε", "qLoop",
                    rule.getVariable(), stackPush));
        }

        // 3. For each terminal a, add: δ(qLoop, a, a) → (qLoop, ε)
        for (String terminal : cfg.getTerminals()) {
            transitions.add(new Transition("qLoop", terminal, "qLoop",
                    terminal, "ε"));
        }

        // 4. δ(qLoop, ε, $) → (qAccept, ε)
        transitions.add(new Transition("qLoop", "ε", "qAccept", "$", "ε"));

        Set<State> acceptStates = new LinkedHashSet<>(List.of(qAccept));

        return new PDA(states, inputAlphabet, stackAlphabet, transitions,
                qStart, "$", acceptStates);
    }

    /**
     * Generate a formatted string showing the conversion result.
     */
    public String formatConversionResult(CFG cfg, PDA pda) {
        StringBuilder sb = new StringBuilder();

        sb.append("═══════════════════════════════════════\n");
        sb.append("        INPUT GRAMMAR (CFG)\n");
        sb.append("═══════════════════════════════════════\n");
        sb.append("Variables: ").append(cfg.getVariables()).append("\n");
        sb.append("Terminals: ").append(cfg.getTerminals()).append("\n");
        sb.append("Start Variable: ").append(cfg.getStartVariable()).append("\n");
        sb.append("Productions:\n");
        for (CFGRule rule : cfg.getRules()) {
            sb.append("  ").append(rule).append("\n");
        }

        sb.append("\n═══════════════════════════════════════\n");
        sb.append("     EQUIVALENT PDA (Result)\n");
        sb.append("═══════════════════════════════════════\n");
        sb.append("States: ").append(formatStates(pda.getStates())).append("\n");
        sb.append("Input Alphabet: ").append(pda.getInputAlphabet()).append("\n");
        sb.append("Stack Alphabet: ").append(pda.getStackAlphabet()).append("\n");
        sb.append("Start State: ").append(pda.getStartState()).append("\n");
        sb.append("Initial Stack Symbol: ").append(pda.getInitialStackSymbol()).append("\n");
        sb.append("Accept States: ").append(formatStates(pda.getAcceptStates())).append("\n");
        sb.append("\nTransitions:\n");

        int idx = 1;
        for (Transition t : pda.getTransitions()) {
            sb.append(String.format("  %2d. %s\n", idx++, t));
        }

        sb.append("\n═══════════════════════════════════════\n");
        sb.append("         CONVERSION NOTES\n");
        sb.append("═══════════════════════════════════════\n");
        sb.append("• Uses standard 3-state construction\n");
        sb.append("• qStart: initial state, pushes $ and start variable\n");
        sb.append("• qLoop: processes stack — replaces variables using\n");
        sb.append("  productions, matches terminals with input\n");
        sb.append("• qAccept: reached when stack has only $\n");
        sb.append("• PDA accepts by final state\n");

        return sb.toString();
    }

    private String formatStates(Set<State> states) {
        StringJoiner sj = new StringJoiner(", ", "{", "}");
        for (State s : states) {
            sj.add(s.toString());
        }
        return sj.toString();
    }
}
