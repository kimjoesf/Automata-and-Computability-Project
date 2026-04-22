package com.automata.view.diagram;

import com.automata.model.*;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.*;

public class AutomatonRenderer {

    // Catppuccin Mocha palette for dark mode
    private static final Color BG_COLOR = Color.web("#11111b");
    private static final Color STATE_COLOR = Color.web("#89b4fa");
    private static final Color STATE_FILL = Color.web("#89b4fa", 0.12);
    private static final Color ACCEPT_COLOR = Color.web("#a6e3a1");
    private static final Color ACCEPT_FILL = Color.web("#a6e3a1", 0.12);
    private static final Color HIGHLIGHT_COLOR = Color.web("#f9e2af");
    private static final Color HIGHLIGHT_FILL = Color.web("#f9e2af", 0.18);
    private static final Color ACTIVE_ARROW_COLOR = Color.web("#f9e2af");
    private static final Color ARROW_COLOR = Color.web("#585b70");
    private static final Color TEXT_COLOR = Color.web("#cdd6f4");
    private static final Color LABEL_COLOR = Color.web("#b4befe");
    private static final Color ACTIVE_LABEL_COLOR = Color.web("#f9e2af");
    private static final Color START_ARROW_COLOR = Color.web("#f38ba8");

    private static final double STATE_RADIUS = 30;
    private static final double ACCEPT_INNER_RADIUS = 24;

    public static void clearCanvas(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(BG_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    // ─── DFA Drawing ────────────────────────────────────

    public static void drawDFA(Canvas canvas, DFA dfa, String highlightState) {
        drawDFA(canvas, dfa, highlightState, null, null);
    }

    public static void drawDFA(Canvas canvas, DFA dfa, String highlightState,
                                String activeFrom, String activeTo) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = canvas.getWidth();
        double h = canvas.getHeight();

        clearCanvas(canvas);

        Map<String, double[]> positions = layoutDFAStates(dfa, w, h);

        // Draw transitions first (behind states)
        drawDFATransitions(gc, dfa, positions, activeFrom, activeTo);

        // Draw states
        for (State state : dfa.getStates()) {
            double[] pos = positions.get(state.getName());
            if (pos == null) continue;

            boolean isHighlight = state.getName().equals(highlightState);
            boolean isAccept = state.isAccepting();
            boolean isStart = state.equals(dfa.getStartState());

            drawState(gc, pos[0], pos[1], state.getName(), isAccept, isHighlight, isStart);
        }
    }

    private static Map<String, double[]> layoutDFAStates(DFA dfa, double w, double h) {
        Map<String, double[]> positions = new LinkedHashMap<>();
        List<State> stateList = new ArrayList<>(dfa.getStates());

        // Triangle-of-pairs layout:
        //                 q0_0 ── q0_1          (top center, mod 0)
        //                /                \
        //   q1_0 ── q1_1          q2_0 ── q2_1  (bottom-left mod1, bottom-right mod2)
        //
        // qS sits to the left of the top pair.
        // '1' transitions flow clockwise: mod0→mod1→mod2→mod0
        // '0' transitions are short horizontal within each pair.
        double topY = h * 0.17;
        double botY = h * 0.82;
        double pairHalf = w * 0.09;

        // Top center pair (mod 0)
        double topMidX = w * 0.52;
        // Bottom-left pair (mod 1)
        double blMidX = w * 0.22;
        // Bottom-right pair (mod 2)
        double brMidX = w * 0.78;

        Map<String, double[]> fixedPositions = new LinkedHashMap<>();
        fixedPositions.put("qS",   new double[]{w * 0.13, topY});
        fixedPositions.put("q0_0", new double[]{topMidX - pairHalf, topY});
        fixedPositions.put("q0_1", new double[]{topMidX + pairHalf, topY});
        fixedPositions.put("q1_0", new double[]{blMidX - pairHalf, botY});
        fixedPositions.put("q1_1", new double[]{blMidX + pairHalf, botY});
        fixedPositions.put("q2_0", new double[]{brMidX - pairHalf, botY});
        fixedPositions.put("q2_1", new double[]{brMidX + pairHalf, botY});

        for (State s : stateList) {
            if (fixedPositions.containsKey(s.getName())) {
                positions.put(s.getName(), fixedPositions.get(s.getName()));
            }
        }

        // Fallback for any states not in the fixed layout
        int idx = 0;
        for (State s : stateList) {
            if (!positions.containsKey(s.getName())) {
                double angle = 2 * Math.PI * idx / stateList.size();
                double cx = w / 2 + (w / 3) * Math.cos(angle);
                double cy = h / 2 + (h / 3) * Math.sin(angle);
                positions.put(s.getName(), new double[]{cx, cy});
                idx++;
            }
        }

        return positions;
    }

    private static void drawDFATransitions(GraphicsContext gc, DFA dfa,
                                            Map<String, double[]> positions,
                                            String activeFrom, String activeTo) {
        // Group transitions by (from, to) to merge labels
        Map<String, List<String>> transitionLabels = new LinkedHashMap<>();
        for (Transition t : dfa.getTransitions()) {
            String key = t.getFromState() + "|" + t.getToState();
            transitionLabels.computeIfAbsent(key, k -> new ArrayList<>()).add(t.getInputSymbol());
        }

        Set<String> drawnPairs = new HashSet<>();

        for (Map.Entry<String, List<String>> entry : transitionLabels.entrySet()) {
            String[] parts = entry.getKey().split("\\|");
            String from = parts[0];
            String to = parts[1];
            String label = String.join(",", entry.getValue());

            double[] fromPos = positions.get(from);
            double[] toPos = positions.get(to);
            if (fromPos == null || toPos == null) continue;

            boolean isActive = from.equals(activeFrom) && to.equals(activeTo);

            if (from.equals(to)) {
                drawSelfLoop(gc, fromPos[0], fromPos[1], label, isActive);
            } else {
                String reverseKey = to + "|" + from;
                boolean hasBidirectional = transitionLabels.containsKey(reverseKey);
                boolean isReverse = drawnPairs.contains(reverseKey);

                double curve = (hasBidirectional && !isReverse) ? 25 : (isReverse ? -25 : 0);
                drawArrow(gc, fromPos[0], fromPos[1], toPos[0], toPos[1], label, curve, isActive);
                drawnPairs.add(entry.getKey());
            }
        }
    }

    // ─── PDA Drawing ────────────────────────────────────

    public static void drawPDA(Canvas canvas, PDA pda, String highlightState) {
        drawPDA(canvas, pda, highlightState, null, null);
    }

    public static void drawPDA(Canvas canvas, PDA pda, String highlightState,
                                String activeFrom, String activeTo) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = canvas.getWidth();
        double h = canvas.getHeight();

        clearCanvas(canvas);

        Map<String, double[]> positions = layoutPDAStates(pda, w, h);

        // Draw transitions
        drawPDATransitions(gc, pda, positions, activeFrom, activeTo);

        // Draw states
        for (State state : pda.getStates()) {
            double[] pos = positions.get(state.getName());
            if (pos == null) continue;

            boolean isHighlight = state.getName().equals(highlightState);
            boolean isAccept = state.isAccepting();
            boolean isStart = state.equals(pda.getStartState());

            drawState(gc, pos[0], pos[1], state.getName(), isAccept, isHighlight, isStart);
        }
    }

    private static Map<String, double[]> layoutPDAStates(PDA pda, double w, double h) {
        Map<String, double[]> positions = new LinkedHashMap<>();
        List<State> stateList = new ArrayList<>(pda.getStates());
        int n = stateList.size();

        if (n <= 5) {
            // Horizontal layout for small PDAs
            double spacing = (w - 140) / Math.max(n - 1, 1);
            double y = h / 2;
            for (int i = 0; i < n; i++) {
                positions.put(stateList.get(i).getName(), new double[]{70 + i * spacing, y});
            }
        } else {
            // Circle layout for larger PDAs
            double cx = w / 2;
            double cy = h / 2;
            double rx = w / 2 - 60;
            double ry = h / 2 - 50;
            for (int i = 0; i < n; i++) {
                double angle = -Math.PI / 2 + (2 * Math.PI * i / n);
                positions.put(stateList.get(i).getName(),
                        new double[]{cx + rx * Math.cos(angle), cy + ry * Math.sin(angle)});
            }
        }

        return positions;
    }

    private static void drawPDATransitions(GraphicsContext gc, PDA pda,
                                            Map<String, double[]> positions,
                                            String activeFrom, String activeTo) {
        Map<String, List<String>> transitionLabels = new LinkedHashMap<>();
        for (Transition t : pda.getTransitions()) {
            String key = t.getFromState() + "|" + t.getToState();
            String inputSym = (t.getInputSymbol() == null || t.getInputSymbol().isEmpty()) ? "ε" : t.getInputSymbol();
            String popSym = (t.getStackPop() == null || t.getStackPop().isEmpty()) ? "ε" : t.getStackPop();
            String pushSym = (t.getStackPush() == null || t.getStackPush().isEmpty()) ? "ε" : t.getStackPush();
            String label = inputSym + "," + popSym + "→" + pushSym;
            transitionLabels.computeIfAbsent(key, k -> new ArrayList<>()).add(label);
        }

        Set<String> drawnPairs = new HashSet<>();

        for (Map.Entry<String, List<String>> entry : transitionLabels.entrySet()) {
            String[] parts = entry.getKey().split("\\|");
            String from = parts[0];
            String to = parts[1];
            String label = String.join("\n", entry.getValue());

            double[] fromPos = positions.get(from);
            double[] toPos = positions.get(to);
            if (fromPos == null || toPos == null) continue;

            boolean isActive = from.equals(activeFrom) && to.equals(activeTo);

            if (from.equals(to)) {
                drawSelfLoop(gc, fromPos[0], fromPos[1], label, isActive);
            } else {
                String reverseKey = to + "|" + from;
                boolean hasBidirectional = transitionLabels.containsKey(reverseKey);
                boolean isReverse = drawnPairs.contains(reverseKey);
                double curve = (hasBidirectional && !isReverse) ? 20 : (isReverse ? -20 : 0);
                drawArrow(gc, fromPos[0], fromPos[1], toPos[0], toPos[1], label, curve, isActive);
                drawnPairs.add(entry.getKey());
            }
        }
    }

    // ─── Drawing Primitives ─────────────────────────────

    private static void drawState(GraphicsContext gc, double x, double y,
                                   String name, boolean accepting,
                                   boolean highlighted, boolean isStart) {
        Color strokeColor;
        Color fillColor;

        if (highlighted) {
            strokeColor = HIGHLIGHT_COLOR;
            fillColor = HIGHLIGHT_FILL;
        } else if (accepting) {
            strokeColor = ACCEPT_COLOR;
            fillColor = ACCEPT_FILL;
        } else {
            strokeColor = STATE_COLOR;
            fillColor = STATE_FILL;
        }

        // Fill
        gc.setFill(fillColor);
        gc.fillOval(x - STATE_RADIUS, y - STATE_RADIUS, STATE_RADIUS * 2, STATE_RADIUS * 2);

        // Outer circle
        gc.setStroke(strokeColor);
        gc.setLineWidth(2.5);
        gc.strokeOval(x - STATE_RADIUS, y - STATE_RADIUS, STATE_RADIUS * 2, STATE_RADIUS * 2);

        // Inner circle for accepting
        if (accepting) {
            gc.setLineWidth(1.8);
            gc.strokeOval(x - ACCEPT_INNER_RADIUS, y - ACCEPT_INNER_RADIUS,
                    ACCEPT_INNER_RADIUS * 2, ACCEPT_INNER_RADIUS * 2);
        }

        // Start arrow
        if (isStart) {
            gc.setStroke(START_ARROW_COLOR);
            gc.setLineWidth(2);
            double arrowStartX = x - STATE_RADIUS - 32;
            double arrowEndX = x - STATE_RADIUS - 2;
            gc.strokeLine(arrowStartX, y, arrowEndX, y);
            // Arrowhead
            gc.setFill(START_ARROW_COLOR);
            double[] xPoints = {arrowEndX, arrowEndX - 9, arrowEndX - 9};
            double[] yPoints = {y, y - 5, y + 5};
            gc.fillPolygon(xPoints, yPoints, 3);
        }

        // State name
        gc.setFill(TEXT_COLOR);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(name, x, y + 5);
    }

    private static void drawArrow(GraphicsContext gc, double x1, double y1,
                                    double x2, double y2, String label,
                                    double curveOffset, boolean active) {
        Color arrowCol = active ? ACTIVE_ARROW_COLOR : ARROW_COLOR;
        Color labelCol = active ? ACTIVE_LABEL_COLOR : LABEL_COLOR;
        double lineW = active ? 2.5 : 1.5;

        double dx = x2 - x1;
        double dy = y2 - y1;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 1) return;

        // Normal vector for curve
        double nx = -dy / dist;
        double ny = dx / dist;

        // Control point for quadratic curve
        double midX = (x1 + x2) / 2 + nx * curveOffset;
        double midY = (y1 + y2) / 2 + ny * curveOffset;

        // Shorten arrow to not overlap with state circles
        double startFrac = STATE_RADIUS / dist;
        double endFrac = 1 - STATE_RADIUS / dist;

        double sx, sy, ex, ey;
        if (Math.abs(curveOffset) < 1) {
            sx = x1 + dx * startFrac;
            sy = y1 + dy * startFrac;
            ex = x1 + dx * endFrac;
            ey = y1 + dy * endFrac;

            gc.setStroke(arrowCol);
            gc.setLineWidth(lineW);
            gc.strokeLine(sx, sy, ex, ey);
        } else {
            // Quadratic bezier
            sx = x1 + dx * startFrac + nx * curveOffset * startFrac;
            sy = y1 + dy * startFrac + ny * curveOffset * startFrac;
            ex = x1 + dx * endFrac + nx * curveOffset * endFrac;
            ey = y1 + dy * endFrac + ny * curveOffset * endFrac;

            gc.setStroke(arrowCol);
            gc.setLineWidth(lineW);
            gc.beginPath();
            gc.moveTo(sx, sy);
            gc.quadraticCurveTo(midX, midY, ex, ey);
            gc.stroke();
        }

        // Arrowhead at end
        double angle;
        if (Math.abs(curveOffset) < 1) {
            angle = Math.atan2(ey - sy, ex - sx);
        } else {
            angle = Math.atan2(ey - midY, ex - midX);
        }

        double arrowLen = 10;
        double arrowAngle = Math.PI / 6;
        gc.setFill(arrowCol);
        double[] xPoints = {
                ex,
                ex - arrowLen * Math.cos(angle - arrowAngle),
                ex - arrowLen * Math.cos(angle + arrowAngle)
        };
        double[] yPoints = {
                ey,
                ey - arrowLen * Math.sin(angle - arrowAngle),
                ey - arrowLen * Math.sin(angle + arrowAngle)
        };
        gc.fillPolygon(xPoints, yPoints, 3);

        // Label
        double labelX, labelY;
        if (Math.abs(curveOffset) < 1) {
            labelX = (sx + ex) / 2;
            labelY = (sy + ey) / 2 - 8;
        } else {
            labelX = midX;
            labelY = midY - 8;
        }

        gc.setFill(labelCol);
        gc.setFont(Font.font("Consolas", active ? 11 : 10));
        gc.setTextAlign(TextAlignment.CENTER);
        String[] lines = label.split("\n");
        for (int i = 0; i < lines.length; i++) {
            gc.fillText(lines[i], labelX, labelY + i * 14);
        }
    }

    private static void drawSelfLoop(GraphicsContext gc, double x, double y,
                                      String label, boolean active) {
        Color arrowCol = active ? ACTIVE_ARROW_COLOR : ARROW_COLOR;
        Color labelCol = active ? ACTIVE_LABEL_COLOR : LABEL_COLOR;
        double lineW = active ? 2.5 : 1.5;

        String[] lines = label.split("\n");
        int lineCount = lines.length;
        double lineHeight = 13;

        // Scale loop gap so labels never overlap the state
        double loopRadius = 18;
        double gap = 4;
        double loopCenterY = y - STATE_RADIUS - gap - loopRadius;

        gc.setStroke(arrowCol);
        gc.setLineWidth(lineW);
        gc.strokeOval(x - loopRadius, loopCenterY - loopRadius,
                loopRadius * 2, loopRadius * 2);

        // Small arrowhead at bottom of loop
        gc.setFill(arrowCol);
        double[] xPoints = {x + loopRadius - 3, x + loopRadius + 5, x + loopRadius - 5};
        double[] yPoints = {loopCenterY + loopRadius, loopCenterY + loopRadius - 6, loopCenterY + loopRadius - 6};
        gc.fillPolygon(xPoints, yPoints, 3);

        // Labels rendered UPWARD from just above the loop top
        gc.setFill(labelCol);
        gc.setFont(Font.font("Consolas", active ? 10 : 9));
        gc.setTextAlign(TextAlignment.CENTER);
        double labelBaseY = loopCenterY - loopRadius - 4;
        for (int i = 0; i < lineCount; i++) {
            // Last line is closest to the loop, first line is highest
            gc.fillText(lines[lineCount - 1 - i], x, labelBaseY - i * lineHeight);
        }
    }
}
