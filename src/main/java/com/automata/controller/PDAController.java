package com.automata.controller;

import com.automata.model.PDA;
import com.automata.model.SimulationStep;
import com.automata.service.PDAService;
import com.automata.view.diagram.AutomatonRenderer;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.Duration;

import java.util.List;

public class PDAController {

    @FXML private TextArea pdaDescription;
    @FXML private TextField inputField;
    @FXML private TextArea traceOutput;
    @FXML private Canvas diagramCanvas;
    @FXML private Label errorLabel;
    @FXML private Label resultLabel;
    @FXML private Button simulateBtn;

    private final PDAService pdaService = new PDAService();
    private PDA pda;
    private Timeline animationTimeline;

    @FXML
    public void initialize() {
        pda = pdaService.buildPDA();
        pdaDescription.setText(pdaService.getDescription());
        AutomatonRenderer.drawPDA(diagramCanvas, pda, null);
    }

    @FXML
    private void handleSimulate() {
        stopAnimation();
        clearError();
        clearResult();
        String input = inputField.getText().trim();

        // Handle ε / empty input
        if (input.equals("ε") || input.equals("epsilon")) {
            input = "";
        }

        // Validate: only a and b allowed
        if (!input.matches("[ab]*")) {
            showError("Invalid input: only 'a' and 'b' are allowed (or 'ε' for empty).");
            return;
        }

        List<SimulationStep> steps = pdaService.simulate(pda, input);
        boolean accepted = steps.get(steps.size() - 1).isAccepted();

        // Build full trace
        StringBuilder fullTrace = new StringBuilder();
        String displayInput = input.isEmpty() ? "ε (empty)" : "\"" + input + "\"";
        fullTrace.append(String.format("Input: %s (length=%d)\n", displayInput, input.length()));
        fullTrace.append("─".repeat(50)).append("\n");
        for (SimulationStep step : steps) {
            fullTrace.append(step).append("\n");
        }
        fullTrace.append("─".repeat(50)).append("\n");

        long aCount = input.chars().filter(c -> c == 'a').count();
        long bCount = input.chars().filter(c -> c == 'b').count();
        fullTrace.append(String.format("Count of a's: %d, Count of b's: %d\n", aCount, bCount));
        fullTrace.append(String.format("aⁿbⁿ form: %s\n", aCount == bCount && isAnBn(input) ? "Yes" : "No"));
        fullTrace.append(String.format("Result: %s\n", accepted ? "ACCEPTED ✓" : "REJECTED ✗"));

        // Animate step by step
        animateSimulation(steps, fullTrace.toString(), accepted, aCount, displayInput, input);
    }

    private void animateSimulation(List<SimulationStep> steps, String fullTrace,
                                    boolean accepted, long aCount,
                                    String displayInput, String input) {
        if (simulateBtn != null) simulateBtn.setDisable(true);
        animationTimeline = new Timeline();
        int stepDelayMs = 400;

        // Step 0: show start state
        animationTimeline.getKeyFrames().add(new KeyFrame(Duration.ZERO, e -> {
            traceOutput.setText(buildPartialTrace(steps, 0, displayInput, input));
            AutomatonRenderer.drawPDA(diagramCanvas, pda, steps.get(0).getCurrentState());
        }));

        // Steps 1..n: highlight transition arrow, then destination state
        for (int i = 1; i < steps.size(); i++) {
            final int idx = i;
            String prevState = steps.get(i - 1).getCurrentState();
            String curState = steps.get(i).getCurrentState();

            // Phase 1: highlight the transition arrow
            animationTimeline.getKeyFrames().add(new KeyFrame(
                    Duration.millis((idx * 2 - 1) * stepDelayMs), e -> {
                traceOutput.setText(buildPartialTrace(steps, idx, displayInput, input));
                AutomatonRenderer.drawPDA(diagramCanvas, pda, prevState, prevState, curState);
            }));

            // Phase 2: highlight the destination state
            animationTimeline.getKeyFrames().add(new KeyFrame(
                    Duration.millis(idx * 2 * stepDelayMs), e -> {
                AutomatonRenderer.drawPDA(diagramCanvas, pda, curState);
            }));
        }

        // Final: show full trace + result + highlight final state
        int totalMs = steps.size() * 2 * stepDelayMs;
        animationTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(totalMs), e -> {
            traceOutput.setText(fullTrace);
            String lastState = steps.get(steps.size() - 1).getCurrentState();
            AutomatonRenderer.drawPDA(diagramCanvas, pda, lastState);
            showResult(accepted, accepted ?
                    String.format("ACCEPTED — Valid aⁿbⁿ string (n=%d)", aCount) :
                    "REJECTED — Not in L = { aⁿbⁿ | n ≥ 0 }");
            if (simulateBtn != null) simulateBtn.setDisable(false);
        }));

        animationTimeline.setCycleCount(1);
        animationTimeline.play();
    }

    private String buildPartialTrace(List<SimulationStep> steps, int upToIndex,
                                      String displayInput, String input) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Input: %s (length=%d)\n", displayInput, input.length()));
        sb.append("─".repeat(50)).append("\n");
        for (int i = 0; i <= upToIndex && i < steps.size(); i++) {
            sb.append(steps.get(i)).append("\n");
        }
        return sb.toString();
    }

    private void stopAnimation() {
        if (animationTimeline != null) {
            animationTimeline.stop();
            animationTimeline = null;
        }
        if (simulateBtn != null) simulateBtn.setDisable(false);
    }

    @FXML
    private void handleClear() {
        stopAnimation();
        inputField.clear();
        traceOutput.clear();
        clearError();
        clearResult();
        AutomatonRenderer.drawPDA(diagramCanvas, pda, null);
    }

    private boolean isAnBn(String s) {
        if (s.isEmpty()) return true;
        int i = 0;
        while (i < s.length() && s.charAt(i) == 'a') i++;
        while (i < s.length() && s.charAt(i) == 'b') i++;
        return i == s.length();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void clearError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void showResult(boolean accepted, String message) {
        resultLabel.setText(message);
        resultLabel.getStyleClass().removeAll("result-accepted", "result-rejected");
        resultLabel.getStyleClass().add(accepted ? "result-accepted" : "result-rejected");
        resultLabel.setVisible(true);
        resultLabel.setManaged(true);
    }

    private void clearResult() {
        resultLabel.setVisible(false);
        resultLabel.setManaged(false);
    }
}
