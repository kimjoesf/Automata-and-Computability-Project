package com.automata.service;

import com.automata.model.CFG;
import com.automata.model.CFGRule;

import java.util.*;

/**
 * Parses user-input grammar text into a CFG object.
 * Separated from the converter for clean responsibility.
 */
public class CFGParserService {

    /**
     * Validate grammar input before parsing.
     * Returns null if valid, error message if invalid.
     */
    public String validate(String input) {
        if (input == null || input.strip().isEmpty()) {
            return "Grammar input is empty.";
        }

        String[] lines = input.strip().split("\\n");
        for (String line : lines) {
            line = line.strip();
            if (line.isEmpty()) continue;
            if (!line.contains("->") && !line.contains("→")) {
                return "Invalid rule (missing '->' or '→'): " + line;
            }
            String[] parts = line.split("\\s*(?:->|→)\\s*", 2);
            if (parts.length != 2 || parts[0].strip().isEmpty()) {
                return "Invalid rule format: " + line;
            }
        }
        return null;
    }

    /**
     * Get example grammars for user reference.
     */
    public Map<String, String> getExampleGrammars() {
        Map<String, String> examples = new LinkedHashMap<>();
        examples.put("aⁿbⁿ", "S -> aSb | ε");
        examples.put("Balanced Parentheses", "S -> (S)S | ε");
        examples.put("Palindromes over {a,b}", "S -> aSa | bSb | a | b | ε");
        examples.put("Equal a's and b's", "S -> aSbS | bSaS | ε");
        examples.put("Simple Arithmetic", "E -> E+T | T\nT -> T*F | F\nF -> (E) | a");
        return examples;
    }
}
