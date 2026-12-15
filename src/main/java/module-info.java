module cl.cleanexpress.cleanexpress {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.cleanexpress to javafx.fxml;
    exports cl.cleanexpress;
    exports cl.cleanexpress.controller;
    opens cl.cleanexpress.controller to javafx.fxml;
    opens cl.cleanexpress.model to javafx.base;
}