package com.automata.controller;

import com.automata.model.DFA;
import com.automata.model.SimulationStep;
import com.automata.service.DFAService;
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

public class DFAController {

    @FXML private TextArea dfaDescription;
    @FXML private TextField inputField;
    @FXML private TextArea traceOutput;
    @FXML private Canvas diagramCanvas;
    @FXML private Label errorLabel;
    @FXML private Label resultLabel;
    @FXML private Button simulateBtn;

    private final DFAService dfaService = new DFAService();
    private DFA dfa;
    private Timeline animationTimeline;

    @FXML
    public void initialize() {
        dfa = dfaService.buildDFA();
        dfaDescription.setText(dfaService.getDescription());
        AutomatonRenderer.drawDFA(diagramCanvas, dfa, null);
    }

    @FXML
    private void handleSimulate() {
        stopAnimation();
        clearError();
        clearResult();
        String input = inputField.getText().trim();

        // Validate: only 0 and 1 allowed
        if (!input.matches("[01]*")) {
            showError("Invalid input: only '0' and '1' are allowed.");
            return;
        }

        if (input.isEmpty()) {
            showResult(false, "Empty string: REJECTED (does not end with 0)");
            traceOutput.setText("No input to process.\nEmpty string does not end with 0.");
            AutomatonRenderer.drawDFA(diagramCanvas, dfa, "qS");
            return;
        }

        List<SimulationStep> steps = dfaService.simulate(dfa, input);
        boolean accepted = steps.get(steps.size() - 1).isAccepted();
        int onesCount = (int) input.chars().filter(c -> c == '1').count();

        // Build full trace text
        StringBuilder fullTrace = new StringBuilder();
        fullTrace.append(String.format("Input: \"%s\" (length=%d)\n", input, input.length()));
        fullTrace.append("─".repeat(50)).append("\n");
        for (SimulationStep step : steps) {
            fullTrace.append(step).append("\n");
        }
        fullTrace.append("─".repeat(50)).append("\n");
        fullTrace.append(String.format("Number of 1s: %d (mod 3 = %d)\n", onesCount, onesCount % 3));
        fullTrace.append(String.format("Ends with 0: %s\n", input.endsWith("0") ? "Yes" : "No"));
        fullTrace.append(String.format("Result: %s\n", accepted ? "ACCEPTED ✓" : "REJECTED ✗"));

        // Animate step by step
        animateSimulation(steps, fullTrace.toString(), accepted, onesCount, input);
    }

    private void animateSimulation(List<SimulationStep> steps, String fullTrace,
                                    boolean accepted, int onesCount, String input) {
        if (simulateBtn != null) simulateBtn.setDisable(true);
        animationTimeline = new Timeline();
        int stepDelayMs = 400;

        // Step 0: show start state
        animationTimeline.getKeyFrames().add(new KeyFrame(Duration.ZERO, e -> {
            traceOutput.setText(buildPartialTrace(steps, 0, input));
            AutomatonRenderer.drawDFA(diagramCanvas, dfa, steps.get(0).getCurrentState());
        }));

        // Steps 1..n: highlight the transition arrow, then the destination state
        for (int i = 1; i < steps.size(); i++) {
            final int idx = i;
            String prevState = steps.get(i - 1).getCurrentState();
            String curState = steps.get(i).getCurrentState();

            // Phase 1: highlight the transition arrow
            animationTimeline.getKeyFrames().add(new KeyFrame(
                    Duration.millis((idx * 2 - 1) * stepDelayMs), e -> {
                traceOutput.setText(buildPartialTrace(steps, idx, input));
                AutomatonRenderer.drawDFA(diagramCanvas, dfa, prevState, prevState, curState);
            }));

            // Phase 2: highlight the destination state
            animationTimeline.getKeyFrames().add(new KeyFrame(
                    Duration.millis(idx * 2 * stepDelayMs), e -> {
                AutomatonRenderer.drawDFA(diagramCanvas, dfa, curState);
            }));
        }

        // Final: show full trace + result
        int totalMs = steps.size() * 2 * stepDelayMs;
        animationTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(totalMs), e -> {
            traceOutput.setText(fullTrace);
            String lastState = steps.get(steps.size() - 1).getCurrentState();
            AutomatonRenderer.drawDFA(diagramCanvas, dfa, lastState);
            showResult(accepted, accepted ?
                    String.format("ACCEPTED — #1s=%d (÷3), ends with 0", onesCount) :
                    String.format("REJECTED — #1s=%d (mod3=%d), ends with %c",
                            onesCount, onesCount % 3, input.charAt(input.length() - 1)));
            if (simulateBtn != null) simulateBtn.setDisable(false);
        }));

        animationTimeline.setCycleCount(1);
        animationTimeline.play();
    }

    private String buildPartialTrace(List<SimulationStep> steps, int upToIndex, String input) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Input: \"%s\" (length=%d)\n", input, input.length()));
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
        AutomatonRenderer.drawDFA(diagramCanvas, dfa, null);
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
