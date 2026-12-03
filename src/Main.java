
import adoption.ui.MainView;
import adoption.ui.AnimalView;
import adoption.ui.AdopterView;
import adoption.ui.ApplicationView;
import adoption.ui.MatchingView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        primaryStage.setTitle(
                "Animal Adoption Management System"
        );

        showDestination("home");
        primaryStage.show();
    }

    private void showDestination(String destination) {
        Object view;

        switch (destination) {
            case "animals":
                view = new AnimalView(this::showDestination);
                break;

            case "adopters":
                view = new AdopterView(this::showDestination);
                break;

            case "applications":
                view = new ApplicationView(this::showDestination);
                break;

            case "matching":
                view = new MatchingView(this::showDestination);
                break;

            case "home":
            default:
                view = new MainView(this::showDestination);
                break;
        }

        javafx.scene.Parent root =
                (javafx.scene.Parent) view;

        Scene scene = new Scene(root, 1050, 700);

        primaryStage.setScene(scene);
        primaryStage.setMinWidth(850);
        primaryStage.setMinHeight(600);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
