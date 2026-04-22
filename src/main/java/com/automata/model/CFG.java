package com.automata.model;

import java.util.*;

public class CFG {
    private final Set<String> variables;
    private final Set<String> terminals;
    private final List<CFGRule> rules;
    private final String startVariable;

    public CFG(Set<String> variables, Set<String> terminals,
               List<CFGRule> rules, String startVariable) {
        this.variables = variables;
        this.terminals = terminals;
        this.rules = rules;
        this.startVariable = startVariable;
    }

    public Set<String> getVariables() {
        return variables;
    }

    public Set<String> getTerminals() {
        return terminals;
    }

    public List<CFGRule> getRules() {
        return rules;
    }

    public String getStartVariable() {
        return startVariable;
    }

    public List<CFGRule> getRulesForVariable(String variable) {
        return rules.stream()
                .filter(r -> r.getVariable().equals(variable))
                .toList();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("CFG:\n");
        sb.append("  Variables: ").append(variables).append("\n");
        sb.append("  Terminals: ").append(terminals).append("\n");
        sb.append("  Start Variable: ").append(startVariable).append("\n");
        sb.append("  Rules:\n");
        for (CFGRule rule : rules) {
            sb.append("    ").append(rule).append("\n");
        }
        return sb.toString();
    }
}
