package cl.cleanexpress;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Application extends javafx.application.Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Application.class.getResource("CleanExpress-View.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1120, 800);
        stage.setTitle("CleanExpress");
        stage.setScene(scene);
        stage.show();
    }
}
