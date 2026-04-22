package com.automata.model;

import java.util.List;
import java.util.Objects;

public class CFGRule {
    private final String variable;
    private final List<String> production; // list of symbols (terminals/variables/ε)

    public CFGRule(String variable, List<String> production) {
        this.variable = variable;
        this.production = production;
    }

    public String getVariable() {
        return variable;
    }

    public List<String> getProduction() {
        return production;
    }

    public boolean isEpsilon() {
        return production.isEmpty() ||
               (production.size() == 1 && production.get(0).equals("ε"));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CFGRule rule = (CFGRule) o;
        return Objects.equals(variable, rule.variable) &&
               Objects.equals(production, rule.production);
    }

    @Override
    public int hashCode() {
        return Objects.hash(variable, production);
    }

    @Override
    public String toString() {
        if (isEpsilon()) {
            return variable + " → ε";
        }
        return variable + " → " + String.join("", production);
    }
}
