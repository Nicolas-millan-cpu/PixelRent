package org.example.pixelrent;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class PixelRentApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(PixelRentApplication.class.getResource(
                "/org/example/pixelrent/view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("PixelRent | Administración de arriendos");
        stage.setScene(scene);
        stage.show();
    }
}
