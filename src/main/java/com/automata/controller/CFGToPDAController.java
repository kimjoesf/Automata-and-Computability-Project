package com.automata.controller;

import com.automata.model.CFG;
import com.automata.model.PDA;
import com.automata.service.CFGParserService;
import com.automata.service.CFGToPDAConverter;
import com.automata.view.diagram.AutomatonRenderer;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

import java.util.Map;

public class CFGToPDAController {

    @FXML private TextArea grammarInput;
    @FXML private TextArea resultOutput;
    @FXML private Canvas diagramCanvas;
    @FXML private ComboBox<String> exampleCombo;
    @FXML private Label errorLabel;

    private final CFGToPDAConverter converter = new CFGToPDAConverter();
    private final CFGParserService parserService = new CFGParserService();
    private Map<String, String> examples;

    @FXML
    public void initialize() {
        examples = parserService.getExampleGrammars();
        exampleCombo.setItems(FXCollections.observableArrayList(examples.keySet()));
    }

    @FXML
    private void handleConvert() {
        clearError();
        String input = grammarInput.getText();

        String validationError = parserService.validate(input);
        if (validationError != null) {
            showError(validationError);
            return;
        }

        try {
            CFG cfg = converter.parseGrammar(input);
            PDA pda = converter.convert(cfg);
            String result = converter.formatConversionResult(cfg, pda);
            resultOutput.setText(result);

            AutomatonRenderer.drawPDA(diagramCanvas, pda, null);
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        grammarInput.clear();
        resultOutput.clear();
        clearError();
        AutomatonRenderer.clearCanvas(diagramCanvas);
    }

    @FXML
    private void handleLoadExample() {
        String selected = exampleCombo.getValue();
        if (selected != null && examples.containsKey(selected)) {
            grammarInput.setText(examples.get(selected));
        }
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
}
