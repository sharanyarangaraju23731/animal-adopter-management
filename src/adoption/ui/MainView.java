
package adoption.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.function.Consumer;

public class MainView extends BorderPane {

    public MainView(Consumer<String> navigationHandler) {

        Label title = new Label(
                "Animal Adoption Management System"
        );
        title.setFont(Font.font("Arial", 26));
        title.setStyle("-fx-font-weight: bold;");

        Label subtitle = new Label(
                "Find the perfect companion for every adopter"
        );
        subtitle.setFont(Font.font("Arial", 14));

        VBox header = new VBox(10, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(30));

        Button animalsButton =
                createButton("Manage Animals");

        Button adoptersButton =
                createButton("Manage Adopters");

        Button applicationsButton =
                createButton("Adoption Applications");

        Button matchingButton =
                createButton("Find Compatible Animals");

        animalsButton.setOnAction(event ->
                navigate(navigationHandler, "animals"));

        adoptersButton.setOnAction(event ->
                navigate(navigationHandler, "adopters"));

        applicationsButton.setOnAction(event ->
                navigate(navigationHandler, "applications"));

        matchingButton.setOnAction(event ->
                navigate(navigationHandler, "matching"));

        VBox menu = new VBox(
                18,
                animalsButton,
                adoptersButton,
                applicationsButton,
                matchingButton
        );

        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(25));

        setTop(header);
        setCenter(menu);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #F4F7F5;");
    }

    private Button createButton(String text) {
        Button button = new Button(text);

        button.setPrefWidth(280);
        button.setPrefHeight(48);
        button.setFont(Font.font("Arial", 15));
        button.setStyle(
                "-fx-background-color: #347A58;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;"
        );

        return button;
    }

    private void navigate(
            Consumer<String> navigationHandler,
            String destination) {

        if (navigationHandler != null) {
            navigationHandler.accept(destination);
        }
    }
}
