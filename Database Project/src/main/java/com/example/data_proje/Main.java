package com.example.data_proje;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;
public class Main extends Application {
    /**
     * JavaFX start method. Loads the login screen.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlLocation = getClass().getResource("/fxml/Login.fxml");

        FXMLLoader loader = new FXMLLoader(fxmlLocation);
        Scene scene = new Scene(loader.load());
        primaryStage.setTitle("Gym Management Login");
        primaryStage.setScene(scene);
        primaryStage.show();
        System.out.println("By getClass: " +
                getClass().getResource("/fxml/Login.fxml"));
        System.out.println("By ClassLoader: " +
                getClass().getClassLoader().getResource("fxml/Login.fxml"));

    }



    public static void main(String[] args) {
        launch(args);
    }
}