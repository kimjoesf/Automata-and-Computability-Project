# Automata & Computability Toolkit — Project Manual

## Comprehensive Documentation for the Java/JavaFX Implementation

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [System Requirements & Dependencies](#2-system-requirements--dependencies)
3. [Project Architecture](#3-project-architecture)
4. [Directory Structure & File Map](#4-directory-structure--file-map)
5. [How to Build and Launch](#5-how-to-build-and-launch)
6. [Feature 1: CFG to PDA Converter (General-Purpose)](#6-feature-1-cfg-to-pda-converter)
7. [Feature 2: DFA Simulator — #1s Divisible by 3 & Ends with 0](#7-feature-2-dfa-simulator)
8. [Feature 3: PDA Simulator — L = { aⁿbⁿ | n ≥ 0 }](#8-feature-3-pda-simulator)
9. [Model Layer — Data Classes](#9-model-layer--data-classes)
10. [View Layer — FXML & CSS](#10-view-layer--fxml--css)
11. [Controller Layer — UI Event Handling](#11-controller-layer--ui-event-handling)
12. [Visualization Engine — AutomatonRenderer](#12-visualization-engine--automatonrenderer)
13. [Module System & JavaFX Configuration](#13-module-system--javafx-configuration)
14. [Example Walkthroughs](#14-example-walkthroughs)
15. [Troubleshooting](#15-troubleshooting)

---

## 1. Project Overview

This project is a **Java desktop application** built with **JavaFX** that implements three independent automata/computability tools:

| # | Feature | Type | Description |
|---|---------|------|-------------|
| 1 | **CFG → PDA Converter** | General-purpose | Converts any user-entered Context-Free Grammar into an equivalent Pushdown Automaton |
| 2 | **DFA Simulator** | Specific automaton | A DFA over {0,1} that accepts strings where the number of 1s is divisible by 3 AND the string ends with 0 |
| 3 | **PDA Simulator** | Specific automaton | A PDA for the language L = { aⁿbⁿ | n ≥ 0 } |

**The three features are completely independent.** They share reusable data structures and rendering components, but their core logic is entirely separate.

Each feature provides:
- Interactive input (grammar rules or test strings)
- Detailed textual output (formal definition, step-by-step simulation trace)
- Graphical state-transition diagrams drawn on a Canvas

---

## 2. System Requirements & Dependencies

### 2.1 System Requirements

| Requirement | Minimum | Recommended |
|---|---|---|
| **Java Development Kit (JDK)** | JDK 21+ | JDK 21 or JDK 24 |
| **Operating System** | Windows 10, macOS 12, Linux (any modern) | Windows 11 |
| **Build Tool** | Apache Maven 3.9+ | Bundled via Maven Wrapper |
| **RAM** | 512 MB free | 1 GB free |
| **Display** | 1024×768 | 1280×800+ |

### 2.2 Dependencies (managed by Maven)

All dependencies are declared in `pom.xml` and downloaded automatically by Maven:

| Dependency | Version | Purpose |
|---|---|---|
| `org.openjfx:javafx-controls` | 21.0.6 | JavaFX UI controls (Button, TextField, TabPane, etc.) |
| `org.openjfx:javafx-fxml` | 21.0.6 | FXML loader for declarative UI definitions |
| `org.openjfx:javafx-graphics` | 21.0.6 | Canvas, GraphicsContext for diagram rendering |
| `maven-compiler-plugin` | 3.11.0 | Compiles Java source with target 21 |
| `javafx-maven-plugin` | 0.0.8 | Runs JavaFX applications via `mvn javafx:run` |

**No additional system-level installations are needed** beyond JDK and Maven. JavaFX is fetched automatically from Maven Central.

### 2.3 Installing Prerequisites

#### Install JDK 21+
1. Download from [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [Adoptium](https://adoptium.net/).
2. Install and ensure `java --version` works from terminal.
3. Set `JAVA_HOME` environment variable to the JDK installation directory.

#### Install Maven (if not using the bundled wrapper)
1. Download from [Apache Maven](https://maven.apache.org/download.cgi).
2. Extract and add `bin/` to your system `PATH`.
3. Verify with `mvn --version`.

---

## 3. Project Architecture

### 3.1 Design Pattern: MVC (Model-View-Controller)

The project follows strict **MVC separation of concerns**:

```
┌─────────────────────────────────────────────────────────┐
│                     VIEW LAYER                          │
│   FXML files  +  styles.css  +  AutomatonRenderer       │
│   (Declarative UI layout, styling, diagram drawing)      │
└────────────────────────┬────────────────────────────────┘
                         │ FXML binding
┌────────────────────────▼────────────────────────────────┐
│                  CONTROLLER LAYER                        │
│   MainController, CFGToPDAController,                    │
│   DFAController, PDAController                           │
│   (Thin: reads UI input → calls service → displays)     │
└────────────────────────┬────────────────────────────────┘
                         │ method calls
┌────────────────────────▼────────────────────────────────┐
│                  SERVICE LAYER (Pure Java)               │
│   CFGToPDAConverter, DFAService, PDAService              │
│   CFGParserService                                       │
│   (All algorithms, simulation logic — NO JavaFX)         │
└────────────────────────┬────────────────────────────────┘
                         │ creates / uses
┌────────────────────────▼────────────────────────────────┐
│                   MODEL LAYER (Pure Java)                │
│   State, Transition, DFA, PDA, CFG, CFGRule,             │
│   SimulationStep                                         │
│   (Data classes — NO JavaFX)                             │
└─────────────────────────────────────────────────────────┘
```

### 3.2 Key Design Principles

1. **Zero JavaFX in Model/Service**: The `model` and `service` packages have absolutely no JavaFX imports. They are pure Java and can be tested, reused, or run independently.

2. **Thin Controllers**: Controllers contain no automata logic. They only:
   - Read input from FXML-bound UI elements
   - Call the appropriate service method
   - Display the result back in the UI

3. **Independence of Features**: The three features (CFG→PDA, DFA, PDA for aⁿbⁿ) share model classes and the renderer, but their service logic is in completely separate classes with no cross-calls.

4. **FXML for Layout**: All UI structure is defined in `.fxml` files, not in Java code. This separates presentation from behavior.

---

## 4. Directory Structure & File Map

```
automata-project/
│
├── pom.xml                          Maven build configuration
├── mvnw.cmd                         Maven Wrapper (Windows batch script)
├── PROJECT_MANUAL.md                This documentation file
│
├── .mvn/wrapper/
│   └── maven-wrapper.properties     Maven Wrapper configuration
│
└── src/main/
    ├── java/
    │   ├── module-info.java         Java module descriptor for JavaFX
    │   │
    │   └── com/automata/
    │       │
    │       ├── App.java             APPLICATION ENTRY POINT
    │       │                         Loads main-view.fxml, applies CSS, launches window
    │       │
    │       ├── model/               PURE JAVA DATA CLASSES
    │       │   ├── State.java        Represents a state (name, accepting flag)
    │       │   ├── Transition.java   Represents a transition (DFA or PDA)
    │       │   ├── DFA.java          DFA model (states, alphabet, transitions, start, accept)
    │       │   ├── PDA.java          PDA model (states, input/stack alphabet, transitions)
    │       │   ├── CFG.java          Context-Free Grammar (variables, terminals, rules)
    │       │   ├── CFGRule.java      A single production rule (A → aSb)
    │       │   └── SimulationStep.java  One step in a simulation trace
    │       │
    │       ├── service/             PURE JAVA ALGORITHM LOGIC
    │       │   ├── CFGToPDAConverter.java   Parses grammar text, converts CFG → PDA
    │       │   ├── CFGParserService.java    Validates input, provides example grammars
    │       │   ├── DFAService.java          Builds and simulates the specific DFA
    │       │   └── PDAService.java          Builds and simulates the specific PDA for aⁿbⁿ
    │       │
    │       ├── controller/          THIN UI CONTROLLERS (JavaFX)
    │       │   ├── MainController.java       Controls the TabPane container
    │       │   ├── CFGToPDAController.java   Wires grammar input → converter → output
    │       │   ├── DFAController.java        Wires string input → DFA simulator → trace
    │       │   └── PDAController.java        Wires string input → PDA simulator → trace
    │       │
    │       └── view/diagram/        VISUALIZATION (JavaFX Canvas)
    │           └── AutomatonRenderer.java    Draws state diagrams for DFA and PDA
    │
    └── resources/com/automata/
        ├── main-view.fxml           Root layout: TabPane with 3 tabs
        ├── cfg-to-pda-view.fxml     Tab 1: grammar input + conversion output
        ├── dfa-view.fxml            Tab 2: binary string input + DFA trace + diagram
        ├── pda-view.fxml            Tab 3: a/b string input + PDA trace + diagram
        └── styles.css               Dark mode Catppuccin Mocha theme
```

### What Each File Does

| File | Responsibility |
|---|---|
| `App.java` | JavaFX `Application` subclass. Loads `main-view.fxml`, applies `styles.css`, sets window title/size, launches the GUI. |
| `module-info.java` | Declares the Java module `com.automata`, requires JavaFX modules, opens packages for FXML reflection. |
| `State.java` | Immutable data class: a state has a `name` (String) and an `accepting` flag (boolean). Implements `equals`/`hashCode` on name. |
| `Transition.java` | Immutable data class for transitions. For DFA: (from, input, to). For PDA: (from, input, to, stackPop, stackPush). Has a `toString()` that formats as `δ(...)`. |
| `DFA.java` | Container: holds a set of `State`s, alphabet, transitions, start state, accept states. Provides `getNextState(current, input)` for simulation. |
| `PDA.java` | Container: like DFA but adds stack alphabet, initial stack symbol. |
| `CFG.java` | Container: holds variables, terminals, list of `CFGRule`s, start variable. |
| `CFGRule.java` | One production rule: a variable (LHS) and a list of symbols (RHS). `isEpsilon()` checks for ε-productions. |
| `SimulationStep.java` | One snapshot during simulation: step number, current state, remaining input, stack contents (for PDA), the transition used, and whether this step is an accept. |
| `CFGToPDAConverter.java` | **Core algorithm**: parses grammar text into a `CFG`, then converts it to an equivalent `PDA` using the standard 3-state construction. |
| `CFGParserService.java` | Input validation + example grammars dropdown. |
| `DFAService.java` | Builds the specific 7-state DFA and runs step-by-step simulation. |
| `PDAService.java` | Builds the specific 4-state PDA for aⁿbⁿ and runs nondeterministic simulation with backtracking. |
| `AutomatonRenderer.java` | Static methods to draw DFA and PDA diagrams on a JavaFX `Canvas` using the Catppuccin Mocha color palette. |

---

## 5. How to Build and Launch

### 5.1 Using the Maven Wrapper (Recommended)

Open a terminal in the `automata-project/` directory:

```powershell
# Set Java flag for compatibility with JDK 24 (harmless on JDK 21)
$env:MAVEN_OPTS="--enable-native-access=ALL-UNNAMED"

# Compile the project
.\mvnw.cmd compile "-Dmaven.multiModuleProjectDirectory=."

# Run the application
.\mvnw.cmd javafx:run "-Dmaven.multiModuleProjectDirectory=."
```

### 5.2 Using a Global Maven Installation

If Maven is installed and on your PATH:

```powershell
mvn compile
mvn javafx:run
```

### 5.3 What Happens on Launch

1. Maven compiles all Java source files in `src/main/java/`.
2. Maven copies FXML and CSS from `src/main/resources/` to `target/classes/`.
3. The `javafx-maven-plugin` launches `com.automata.App`.
4. `App.start()` loads `main-view.fxml` which includes the 3 tab FXMLs.
5. Each tab's controller `initialize()` method runs (builds DFA/PDA, draws initial diagrams).
6. The window appears at 1100×750 pixels with dark mode styling.

---

## 6. Feature 1: CFG to PDA Converter

### 6.1 Purpose

Converts **any** user-provided Context-Free Grammar (CFG) into an equivalent Pushdown Automaton (PDA). This is a general-purpose tool — it works for any valid CFG.

### 6.2 Theoretical Background

A **Context-Free Grammar** G = (V, Σ, R, S) consists of:
- **V**: set of variables (non-terminals), e.g., {S, A, B}
- **Σ**: set of terminals, e.g., {a, b, (, )}
- **R**: set of production rules, e.g., S → aSb | ε
- **S**: start variable

A **Pushdown Automaton** P = (Q, Σ, Γ, δ, q₀, Z₀, F) consists of:
- **Q**: set of states
- **Σ**: input alphabet
- **Γ**: stack alphabet
- **δ**: transition function δ(state, input_or_ε, stack_top) → (new_state, stack_push)
- **q₀**: start state
- **Z₀**: initial stack symbol
- **F**: set of accept states

**Theorem (Sipser, Chapter 2):** For every CFG G, there exists a PDA P such that L(P) = L(G).

### 6.3 Algorithm: Standard 3-State Construction

The algorithm converts a CFG into a PDA that **simulates leftmost derivations** using the stack.

#### Pseudocode

```
ALGORITHM: CFG-to-PDA Conversion
INPUT:  CFG G = (V, Σ, R, S)
OUTPUT: PDA P = ({qStart, qLoop, qAccept}, Σ, Γ, δ, qStart, $, {qAccept})

1. Create three states: qStart, qLoop, qAccept

2. Set Γ = V ∪ Σ ∪ {$}           // stack alphabet = variables + terminals + marker

3. Add initialization transition:
      δ(qStart, ε, ε) → (qLoop, S$)    // push start variable and $ onto stack

4. For EACH production rule A → w in R:
      δ(qLoop, ε, A) → (qLoop, wᴿ)    // pop A, push reverse of w
      // wᴿ means: if w = "aSb", push "bSa" so that 'a' is on top
      // If w = ε (epsilon production), just pop A and push nothing

5. For EACH terminal symbol a in Σ:
      δ(qLoop, a, a) → (qLoop, ε)      // match terminal: read 'a', pop 'a'

6. Add acceptance transition:
      δ(qLoop, ε, $) → (qAccept, ε)    // stack empty (only $ left), accept
```

#### How It Works — Intuition

The PDA simulates a leftmost derivation of the input string:

1. **Start**: Push the start variable S onto the stack.
2. **Loop**: At each step in qLoop:
   - If the stack top is a **variable** A: nondeterministically choose a production A → w and replace A with w (reversed, because stacks are LIFO).
   - If the stack top is a **terminal** a: read the next input symbol. If it matches, pop it. If not, this path fails.
3. **Accept**: When the stack contains only $ and all input has been read, move to qAccept.

#### Example: S → aSb | ε

Input grammar:
```
S → aSb | ε
```

Generated PDA transitions:
```
1. δ(qStart, ε, ε) → (qLoop, S$)     // initialization
2. δ(qLoop, ε, S) → (qLoop, bSa)    // production S → aSb (reversed: bSa)
3. δ(qLoop, ε, S) → (qLoop, ε)      // production S → ε (pop S)
4. δ(qLoop, a, a) → (qLoop, ε)      // match terminal 'a'
5. δ(qLoop, b, b) → (qLoop, ε)      // match terminal 'b'
6. δ(qLoop, ε, $) → (qAccept, ε)    // accept
```

### 6.4 Implementation in Code

| Class | Role |
|---|---|
| `CFGToPDAConverter.parseGrammar(String)` | Parses the user's text into a `CFG` object. Splits lines on `->` or `→`, splits alternatives on `|`, identifies variables (uppercase) and terminals (everything else). |
| `CFGToPDAConverter.convert(CFG)` | Implements the 3-state construction algorithm. Creates transitions as described in the pseudocode above. |
| `CFGToPDAConverter.formatConversionResult(CFG, PDA)` | Formats the input grammar and resulting PDA as a readable text string. |
| `CFGParserService.validate(String)` | Checks for empty input, missing `->` arrows, and other syntax errors before parsing. |
| `CFGParserService.getExampleGrammars()` | Returns a map of example grammars (aⁿbⁿ, balanced parentheses, palindromes, etc.) for the dropdown menu. |

#### Grammar Input Format

```
S -> aSb | ε
```

Rules:
- One rule per line
- Left side: variable name (uppercase letter, optionally followed by `'` or digits, e.g., `S`, `A`, `E'`, `T1`)
- Arrow: `->` or `→`
- Right side: one or more alternatives separated by `|`
- Terminals: any non-uppercase character (a, b, (, ), +, *, etc.)
- Epsilon: `ε` or `epsilon` or empty alternative
- The first variable on the first line is the start variable

### 6.5 GUI Elements (Tab 1)

- **Grammar Input TextArea**: User types grammar rules
- **Example Dropdown**: Pre-loaded grammars (aⁿbⁿ, balanced parentheses, palindromes, arithmetic expressions)
- **Convert to PDA Button**: Triggers conversion
- **Result Output TextArea**: Shows formal PDA definition, all transitions numbered
- **PDA State Diagram Canvas**: Draws the 3-state PDA graphically

---

## 7. Feature 2: DFA Simulator

### 7.1 Purpose

A **specific, fixed DFA** over the alphabet {0, 1} that accepts binary strings where:
1. The **number of 1s is divisible by 3**, AND
2. The string **ends with 0**

### 7.2 Theoretical Background

A **Deterministic Finite Automaton** (DFA) M = (Q, Σ, δ, q₀, F):
- **Q**: finite set of states
- **Σ**: input alphabet
- **δ**: transition function δ: Q × Σ → Q (total, deterministic)
- **q₀**: start state
- **F**: set of accept states

A DFA reads input left-to-right, one symbol at a time, transitioning deterministically. It accepts if it ends in an accept state after consuming all input.

### 7.3 Algorithm: State Design

The DFA must track two pieces of information simultaneously:
1. **Count of 1s modulo 3** — values: 0, 1, 2
2. **Last symbol read** — values: 0 or 1 (to check "ends with 0")

This requires **3 × 2 = 6 states** plus a **start state** (before any input is read) = **7 states total**.

#### State Encoding

| State | #1s mod 3 | Last Symbol | Accepting? |
|-------|-----------|-------------|------------|
| `qS`   | 0 | (none — start) | No (empty string doesn't end with 0) |
| `q0_0` | 0 | 0 | **Yes** ✓ |
| `q1_0` | 1 | 0 | No |
| `q2_0` | 2 | 0 | No |
| `q0_1` | 0 | 1 | No |
| `q1_1` | 1 | 1 | No |
| `q2_1` | 2 | 1 | No |

Only `q0_0` is accepting: #1s ≡ 0 (mod 3) AND last symbol = 0.

#### Pseudocode

```
ALGORITHM: Build DFA for (#1s divisible by 3) AND (ends with 0)
INPUT:  (none — fixed DFA)
OUTPUT: DFA M = (Q, {0,1}, δ, qS, {q0_0})

States: qS, q0_0, q1_0, q2_0, q0_1, q1_1, q2_1

Transitions:
  For each state qi_j (where i = #1s mod 3, j = last symbol):
    On input '0':  → qi_0   (mod count unchanged, last symbol becomes 0)
    On input '1':  → q((i+1) mod 3)_1  (mod count increments, last symbol becomes 1)

  Special case for qS (start):
    On '0': → q0_0    (0 ones, last=0)
    On '1': → q1_1    (1 one, last=1)
```

#### Full Transition Table

| Current State | Input 0 | Input 1 |
|---------------|---------|---------|
| qS | q0_0 | q1_1 |
| q0_0 | q0_0 | q1_1 |
| q1_0 | q1_0 | q2_1 |
| q2_0 | q2_0 | q0_1 |
| q0_1 | q0_0 | q1_1 |
| q1_1 | q1_0 | q2_1 |
| q2_1 | q2_0 | q0_1 |

#### DFA Simulation

```
ALGORITHM: Simulate DFA
INPUT:  DFA M, string w = w₁w₂...wₙ
OUTPUT: ACCEPT or REJECT, plus step-by-step trace

1. current_state ← q₀ (start state)
2. For i = 1 to n:
   a. symbol ← wᵢ
   b. next_state ← δ(current_state, symbol)
   c. Record: step i, current_state, symbol, next_state, remaining input
   d. current_state ← next_state
3. If current_state ∈ F: ACCEPT
   Else: REJECT
```

### 7.4 Implementation in Code

| Method | Role |
|---|---|
| `DFAService.buildDFA()` | Constructs the 7 `State` objects, 14 `Transition` objects, assembles the `DFA`. |
| `DFAService.simulate(DFA, String)` | Runs the simulation algorithm. Returns a `List<SimulationStep>` — one per input symbol plus the initial step. |
| `DFAService.accepts(DFA, String)` | Convenience: returns `true`/`false`. |
| `DFAService.getDescription()` | Returns a human-readable description of the DFA and its states. |

### 7.5 Test Cases

| Input | #1s | #1s mod 3 | Ends with 0? | Result |
|-------|-----|-----------|--------------|--------|
| `""` (empty) | 0 | 0 | No | **REJECT** |
| `"0"` | 0 | 0 | Yes | **ACCEPT** |
| `"1110"` | 3 | 0 | Yes | **ACCEPT** |
| `"111"` | 3 | 0 | No | **REJECT** |
| `"10"` | 1 | 1 | Yes | **REJECT** |
| `"1010100"` | 3 | 0 | Yes | **ACCEPT** |
| `"000"` | 0 | 0 | Yes | **ACCEPT** |
| `"1111110"` | 6 | 0 | Yes | **ACCEPT** |

### 7.6 GUI Elements (Tab 2)

- **DFA Description TextArea**: Displays the automaton's formal definition on load
- **Test String TextField**: User enters a binary string
- **Simulate Button**: Runs the DFA on the input
- **Result Label**: Shows ACCEPTED (green) or REJECTED (red) with details
- **Simulation Trace TextArea**: Step-by-step trace showing each transition
- **State Diagram Canvas**: Draws all 7 states with transitions; highlights the final state in yellow after simulation

---

## 8. Feature 3: PDA Simulator — L = { aⁿbⁿ | n ≥ 0 }

### 8.1 Purpose

A **specific, fixed PDA** that accepts the language L = { aⁿbⁿ | n ≥ 0 }, i.e., strings with n copies of 'a' followed by exactly n copies of 'b' (including the empty string).

### 8.2 Theoretical Background

L = { aⁿbⁿ | n ≥ 0 } is the classic example of a **context-free language that is not regular**. It cannot be recognized by any DFA (provable via the Pumping Lemma for regular languages) but can be recognized by a PDA using its stack to count the 'a's and match them against 'b's.

### 8.3 Algorithm: PDA Design

#### Formal Definition

```
PDA P = (Q, Σ, Γ, δ, q0, Z, F)

Q = {q0, q1, q2, qf}         — states
Σ = {a, b}                    — input alphabet
Γ = {Z, A}                    — stack alphabet (Z = bottom marker, A = counter)
q0 = q0                       — start state
Z = Z                         — initial stack symbol
F = {qf}                      — accept states
```

#### State Meanings

| State | Meaning |
|-------|---------|
| q0 | Start state — haven't read anything yet |
| q1 | Reading 'a's — pushing A's onto the stack |
| q2 | Reading 'b's — popping A's from the stack |
| qf | Accept state — all input consumed, stack matched |

#### Transitions

| # | Transition | Meaning |
|---|-----------|---------|
| 1 | δ(q0, ε, Z) → (qf, Z) | Accept empty string (n=0) |
| 2 | δ(q0, a, Z) → (q1, AZ) | First 'a': push A on top of Z, move to q1 |
| 3 | δ(q1, a, A) → (q1, AA) | More 'a's: push another A |
| 4 | δ(q1, b, A) → (q2, ε) | First 'b': pop one A, move to q2 |
| 5 | δ(q2, b, A) → (q2, ε) | More 'b's: pop one A |
| 6 | δ(q2, ε, Z) → (qf, Z) | All b's matched all a's: accept |

#### Pseudocode

```
ALGORITHM: PDA Simulation for aⁿbⁿ (Nondeterministic with Backtracking)
INPUT:  PDA P, string w
OUTPUT: ACCEPT or REJECT, plus step-by-step trace

1. Initialize stack with Z (bottom marker)
2. Set current_state ← q0, position ← 0

3. FUNCTION simulate(state, position, stack):
   a. If position == |w| AND state ∈ F:
        RETURN ACCEPT
   b. If recursion depth too large:
        RETURN REJECT (loop prevention)
   
   c. Try ε-transitions first:
      For each transition δ(state, ε, stack_top) → (next, push):
        - Save stack state
        - Pop stack_top (if specified)
        - Push symbols (in reverse order for correct ordering)
        - Record simulation step
        - Recursively simulate(next, position, stack)
        - If accepted: RETURN ACCEPT
        - Else: backtrack (restore stack)
   
   d. Try input-consuming transitions:
      symbol ← w[position]
      For each transition δ(state, symbol, stack_top) → (next, push):
        - Save stack state
        - Pop stack_top, push new symbols
        - Record simulation step
        - Recursively simulate(next, position+1, stack)
        - If accepted: RETURN ACCEPT
        - Else: backtrack
   
   e. RETURN REJECT (no transition worked)
```

### 8.4 Why Backtracking?

PDAs are inherently **nondeterministic**. At state q0, the PDA has two possible transitions:
- δ(q0, ε, Z) → (qf, Z) — jump to accept (for empty string)
- δ(q0, a, Z) → (q1, AZ) — start reading a's

If the input is non-empty, taking the first transition will fail. The simulator uses **recursive backtracking** to try all paths and find an accepting one if it exists.

### 8.5 Implementation in Code

| Method | Role |
|---|---|
| `PDAService.buildPDA()` | Constructs the 4 states, 6 transitions, assembles the `PDA`. |
| `PDAService.simulate(PDA, String)` | Entry point for simulation. Initializes stack with Z, calls the recursive method. |
| `PDAService.simulateRecursive(...)` | The core backtracking algorithm. Tries ε-transitions first, then input-consuming transitions. Saves/restores stack on backtrack. |
| `PDAService.accepts(PDA, String)` | Convenience: returns `true`/`false`. |
| `PDAService.getDescription()` | Returns a human-readable description of the PDA. |

### 8.6 Test Cases

| Input | n (a's) | n (b's) | In L? | Result |
|-------|---------|---------|-------|--------|
| `""` (ε) | 0 | 0 | Yes | **ACCEPT** |
| `"ab"` | 1 | 1 | Yes | **ACCEPT** |
| `"aabb"` | 2 | 2 | Yes | **ACCEPT** |
| `"aaabbb"` | 3 | 3 | Yes | **ACCEPT** |
| `"aab"` | 2 | 1 | No | **REJECT** |
| `"abb"` | 1 | 2 | No | **REJECT** |
| `"ba"` | — | — | No | **REJECT** |
| `"aababb"` | — | — | No | **REJECT** |

### 8.7 GUI Elements (Tab 3)

- **PDA Description TextArea**: Displays the PDA definition on load
- **Test String TextField**: User enters an a/b string (or `ε` for empty)
- **Simulate Button**: Runs the PDA on the input
- **Result Label**: Shows ACCEPTED (green) or REJECTED (red)
- **Simulation Trace TextArea**: Step-by-step trace showing state, remaining input, and stack contents at each step
- **State Diagram Canvas**: Draws the 4 PDA states with labeled transitions

---

## 9. Model Layer — Data Classes

All model classes are in `com.automata.model`. They have **no JavaFX imports** and serve as pure data containers.

### 9.1 State

```java
public class State {
    private final String name;       // e.g., "q0", "qStart", "q0_0"
    private final boolean accepting; // true if this is a final/accept state
}
```

- Immutable (all fields are `final`)
- `equals`/`hashCode` based on `name` only
- `toString()` wraps accepting states in parentheses: `(qf)`

### 9.2 Transition

```java
public class Transition {
    private final String fromState;    // source state name
    private final String inputSymbol;  // input symbol read (or "ε")
    private final String toState;      // target state name
    private final String stackPop;     // PDA: symbol to pop (or "ε" / null)
    private final String stackPush;    // PDA: symbol(s) to push (or "ε" / null)
}
```

- Two constructors: 3-arg for DFA, 5-arg for PDA
- `isPDATransition()` returns true if stack fields are set
- `toString()` formats as `δ(from, input, pop) → (to, push)` for PDA or `δ(from, input) → to` for DFA

### 9.3 DFA

Holds: states, alphabet, transitions, start state, accept states.
Key method: `getNextState(String currentState, String input)` — looks up the unique transition.

### 9.4 PDA

Like DFA but adds: stack alphabet, initial stack symbol. No `getNextState` — transitions are nondeterministic.

### 9.5 CFG and CFGRule

`CFG`: variables, terminals, rules, start variable. `getRulesForVariable(String)` filters rules by LHS.
`CFGRule`: a variable (LHS) and a list of symbols (RHS). `isEpsilon()` detects ε-productions.

### 9.6 SimulationStep

Captures one moment during simulation:
```java
public class SimulationStep {
    private final int stepNumber;
    private final String currentState;
    private final String remainingInput;
    private final List<String> stack;      // null for DFA
    private final String transitionUsed;   // description of the transition taken
    private final boolean accepted;        // true if this step is an accept
}
```

---

## 10. View Layer — FXML & CSS

### 10.1 FXML Structure

| File | Contents |
|---|---|
| `main-view.fxml` | `BorderPane` with header bar (title + subtitle), a `TabPane` (3 tabs), and a status bar. Each tab uses `fx:include` to load its own FXML. |
| `cfg-to-pda-view.fxml` | Left panel: `TextArea` for grammar input, `ComboBox` for examples, Convert/Clear buttons. Right panel: `TextArea` for result, `Canvas` for PDA diagram. |
| `dfa-view.fxml` | Left panel: DFA description `TextArea`, `TextField` for input, Simulate/Clear buttons, result label, trace `TextArea`. Right panel: `Canvas` for DFA diagram. |
| `pda-view.fxml` | Same layout as DFA view, adapted for PDA simulation. |

### 10.2 CSS Theme: Dark Mode (Catppuccin Mocha)

The stylesheet `styles.css` uses the **Catppuccin Mocha** color palette — a popular dark mode palette:

| Color | Hex | Usage |
|-------|-----|-------|
| Base | `#1e1e2e` | Main background |
| Mantle | `#181825` | Header/status bar, secondary backgrounds |
| Crust | `#11111b` | Input fields, canvas backgrounds |
| Surface 0 | `#313244` | Borders, subtle separators |
| Surface 1 | `#45475a` | Hover states, secondary borders |
| Text | `#cdd6f4` | Primary text color |
| Subtext | `#a6adc8` | Labels, secondary text |
| Overlay | `#6c7086` | Muted text, status bar |
| Blue | `#89b4fa` | Primary buttons, accent color, tab highlights |
| Lavender | `#b4befe` | Section titles, transition labels |
| Green | `#a6e3a1` | Accept states, accepted results |
| Red | `#f38ba8` | Error messages, rejected results, start arrows |
| Yellow | `#f9e2af` | Highlighted/current states |

Key CSS features:
- All buttons have rounded corners (`-fx-background-radius: 6`)
- Monospace font (`Cascadia Code` / `Consolas`) for code areas
- Smooth hover effects on buttons
- Custom scrollbar styling (thin, dark)
- Consistent spacing and padding throughout

---

## 11. Controller Layer — UI Event Handling

All controllers are in `com.automata.controller`. They are intentionally **thin** — their only job is to bridge UI events and service calls.

### 11.1 MainController

- Holds a reference to the `TabPane`
- `initialize()`: currently no-op; can be extended for tab-level features

### 11.2 CFGToPDAController

```
User clicks "Convert to PDA"
  → handleConvert()
    → Reads grammarInput.getText()
    → Calls parserService.validate(input) — shows error if invalid
    → Calls converter.parseGrammar(input) — creates CFG
    → Calls converter.convert(cfg) — creates PDA
    → Calls converter.formatConversionResult(cfg, pda) — formats text
    → Sets resultOutput.setText(result)
    → Calls AutomatonRenderer.drawPDA(canvas, pda)
```

### 11.3 DFAController

```
On initialize():
  → Builds DFA via dfaService.buildDFA()
  → Shows description in dfaDescription TextArea
  → Draws initial state diagram (no highlight)

User clicks "Simulate"
  → handleSimulate()
    → Reads inputField.getText()
    → Validates: must match [01]*
    → Calls dfaService.simulate(dfa, input)
    → Builds formatted trace string
    → Shows ACCEPTED/REJECTED with styling
    → Redraws diagram with final state highlighted in yellow
```

### 11.4 PDAController

```
On initialize():
  → Builds PDA via pdaService.buildPDA()
  → Shows description in pdaDescription TextArea
  → Draws initial state diagram

User clicks "Simulate"
  → handleSimulate()
    → Reads inputField.getText()
    → Handles "ε" / "epsilon" as empty string
    → Validates: must match [ab]*
    → Calls pdaService.simulate(pda, input)
    → Builds formatted trace string (with stack contents at each step)
    → Shows ACCEPTED/REJECTED
    → Redraws PDA diagram
```

---

## 12. Visualization Engine — AutomatonRenderer

`AutomatonRenderer` is a static utility class in `com.automata.view.diagram` that draws automata on a JavaFX `Canvas`.

### 12.1 Public Methods

| Method | Description |
|---|---|
| `clearCanvas(Canvas)` | Fills the canvas with the dark background color |
| `drawDFA(Canvas, DFA, String highlightState)` | Draws the complete DFA diagram. If `highlightState` is non-null, that state is highlighted in yellow. |
| `drawPDA(Canvas, PDA)` | Draws the complete PDA diagram. |

### 12.2 Layout Strategies

**DFA Layout**: Uses a **fixed grid layout** optimized for the specific 7-state DFA:
- Top row: qS, q0_0, q0_1
- Middle row: q1_0, q1_1
- Bottom row: q2_0, q2_1

**PDA Layout**:
- ≤5 states: **horizontal line** (left to right)
- >5 states: **circular arrangement**

### 12.3 Drawing Primitives

| Primitive | Description |
|---|---|
| `drawState(x, y, name, accepting, highlighted, isStart)` | Draws a circle with the state name. Double circle for accepting. Yellow fill for highlighted. Red incoming arrow for start state. |
| `drawArrow(x1, y1, x2, y2, label, curveOffset)` | Draws a transition arrow between two states. If `curveOffset ≠ 0`, draws a quadratic Bézier curve (used when there are bidirectional transitions). |
| `drawSelfLoop(x, y, label)` | Draws a circular self-loop above the state. |

### 12.4 Color Coding

| Element | Color | Meaning |
|---|---|---|
| Normal state circle | Blue (#89b4fa) | Regular non-accepting state |
| Accept state circle | Green (#a6e3a1) | Double circle, accepting state |
| Highlighted state | Yellow (#f9e2af) | Current state after simulation |
| Start arrow | Red (#f38ba8) | Points to the initial state |
| Transition arrows | Gray (#6c7086) | Connecting arrows |
| Transition labels | Lavender (#b4befe) | Text on arrows |
| State names | White (#cdd6f4) | Inside circles |

---

## 13. Module System & JavaFX Configuration

### 13.1 module-info.java

```java
module com.automata {
    requires javafx.controls;    // Button, TextField, TabPane, etc.
    requires javafx.fxml;        // FXMLLoader
    requires javafx.graphics;    // Canvas, GraphicsContext, Color

    opens com.automata to javafx.fxml;              // App class reflective access
    opens com.automata.controller to javafx.fxml;   // Controllers for @FXML injection
    opens com.automata.model to javafx.base;        // Model classes for property binding

    exports com.automata;
    exports com.automata.model;
    exports com.automata.service;
    exports com.automata.controller;
    exports com.automata.view.diagram;
}
```

**Why `opens`?** JavaFX's FXML loader uses reflection to inject `@FXML` annotated fields and call `@FXML` annotated methods. Java's module system blocks reflection by default, so `opens ... to javafx.fxml` grants that access.

### 13.2 Maven Configuration

The `pom.xml` uses:
- `maven-compiler-plugin` to compile Java source with target 21
- `javafx-maven-plugin` to run the application (handles classpath/module-path automatically)
- Three JavaFX dependencies: `javafx-controls`, `javafx-fxml`, `javafx-graphics`

---

## 14. Example Walkthroughs

### 14.1 Walkthrough: CFG → PDA (Tab 1)

1. Open the app → Tab 1 is selected by default.
2. From the "Examples" dropdown, select **"Balanced Parentheses"**.
3. The grammar input populates with: `S -> (S)S | ε`
4. Click **"Convert to PDA"**.
5. The result panel shows:
   - Parsed CFG: Variables = {S}, Terminals = {(, )}, Start = S
   - Generated PDA: 3 states, transitions including:
     - δ(qStart, ε, ε) → (qLoop, S$)
     - δ(qLoop, ε, S) → (qLoop, S)S( ) — reversed production
     - δ(qLoop, ε, S) → (qLoop, ε) — ε-production
     - δ(qLoop, (, () → (qLoop, ε)
     - δ(qLoop, ), )) → (qLoop, ε)
     - δ(qLoop, ε, $) → (qAccept, ε)
6. The diagram shows qStart → qLoop → qAccept with self-loops on qLoop.

### 14.2 Walkthrough: DFA Simulation (Tab 2)

1. Click the **"DFA Simulator"** tab.
2. The DFA description and diagram are already displayed.
3. Enter `1110` in the text field.
4. Click **"Simulate"**.
5. Trace shows:
   ```
   Step 0: State=qS, Input='1110' [Start]
   Step 1: State=q1_1, Input='110' [δ(qS, 1) → q1_1]
   Step 2: State=q2_1, Input='10'  [δ(q1_1, 1) → q2_1]
   Step 3: State=q0_1, Input='0'   [δ(q2_1, 1) → q0_1]
   Step 4: State=q0_0, Input=''    [δ(q0_1, 0) → q0_0]
   ```
6. Result: **ACCEPTED** — #1s=3 (÷3), ends with 0
7. State `q0_0` is highlighted yellow in the diagram.

### 14.3 Walkthrough: PDA for aⁿbⁿ (Tab 3)

1. Click the **"PDA for aⁿbⁿ"** tab.
2. Enter `aabb` in the text field.
3. Click **"Simulate"**.
4. Trace shows:
   ```
   Step 0: State=q0, Input='aabb', Stack=[Z]           [Start]
   Step 1: State=q1, Input='abb',  Stack=[A, Z]        [δ(q0, a, Z) → (q1, AZ)]
   Step 2: State=q1, Input='bb',   Stack=[A, A, Z]     [δ(q1, a, A) → (q1, AA)]
   Step 3: State=q2, Input='b',    Stack=[A, Z]        [δ(q1, b, A) → (q2, ε)]
   Step 4: State=q2, Input='',     Stack=[Z]           [δ(q2, b, A) → (q2, ε)]
   Step 5: State=qf, Input='',     Stack=[Z]           [δ(q2, ε, Z) → (qf, Z)]
   ```
5. Result: **ACCEPTED** — Valid aⁿbⁿ string (n=2)

---

## 15. Troubleshooting

### "mvn is not recognized"

Maven is not installed or not on your PATH. Either:
- Install Maven and add its `bin/` to PATH, OR
- Use the bundled Maven wrapper: `.\mvnw.cmd`

### Java version warnings (sun.misc.Unsafe)

```
WARNING: A terminally deprecated method in sun.misc.Unsafe has been called
```

This is a harmless compatibility warning when running Maven 3.9.x on JDK 24. Does not affect functionality. Add `--enable-native-access=ALL-UNNAMED` to suppress:

```powershell
$env:MAVEN_OPTS="--enable-native-access=ALL-UNNAMED"
```

### "JavaFX runtime components are missing"

This means JavaFX is not on the module path. Always launch via Maven:
```powershell
mvn javafx:run
```
Do NOT run `java -jar` directly — JavaFX requires module path configuration.

### Empty canvas / no diagrams

Ensure the window is at least 1024×600. The Canvas has fixed dimensions and may be clipped in very small windows.

### Grammar parsing errors

- Ensure each rule has `->` or `→` separating variable from productions
- Use `|` to separate alternatives on the same line
- Variables must start with an uppercase letter
- Use `ε` (or the word `epsilon`) for empty productions

---

*End of Manual*
