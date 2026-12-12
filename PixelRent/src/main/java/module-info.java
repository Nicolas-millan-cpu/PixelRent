module org.example.pixelrent {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    opens org.example.pixelrent to javafx.fxml;
    opens org.example.pixelrent.controller to javafx.fxml;
    opens org.example.pixelrent.model to javafx.base;
    exports org.example.pixelrent;
}
