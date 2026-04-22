module com.automata {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens com.automata to javafx.fxml;
    opens com.automata.controller to javafx.fxml;
    opens com.automata.model to javafx.base;

    exports com.automata;
    exports com.automata.model;
    exports com.automata.service;
    exports com.automata.controller;
    exports com.automata.view.diagram;
}
