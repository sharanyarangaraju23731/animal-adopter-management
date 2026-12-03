
package adoption.ui;

import adoption.dao.AdopterDAO;
import adoption.dao.AnimalDAO;
import adoption.exception.DatabaseException;
import adoption.model.Adopter;
import adoption.model.Animal;
import adoption.service.MatchingService;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MatchingView extends BorderPane {

    private final AdopterDAO adopterDAO = new AdopterDAO();
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final MatchingService matchingService =
            new MatchingService();

    private final ComboBox<Adopter> adopterBox =
            new ComboBox<>();

    private final TableView<MatchRow> table =
            new TableView<>();

    public MatchingView(Consumer<String> navigationHandler) {
        setPadding(new Insets(15));

        Label heading = new Label("Animal Compatibility Matching");
        heading.setStyle("-fx-font-size: 23px; -fx-font-weight: bold;");

        adopterBox.setPrefWidth(280);
        adopterBox.setPromptText("Select an adopter");

        adopterBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Adopter adopter) {
                if (adopter == null) {
                    return "";
                }

                return readValue(adopter, "getName")
                        + " (ID: "
                        + readValue(adopter,
                                "getAdopterId", "getId")
                        + ")";
            }

            @Override
            public Adopter fromString(String value) {
                return null;
            }
        });

        Button findButton = new Button("Find Matches");
        findButton.setOnAction(e -> findMatches());

        Button backButton = new Button("Back to Home");
        backButton.setOnAction(e -> {
            if (navigationHandler != null) {
                navigationHandler.accept("home");
            }
        });

        HBox controls = new HBox(
                12, adopterBox, findButton, backButton
        );
        controls.setPadding(new Insets(15, 0, 15, 0));

        setTop(new VBox(8, heading, controls));

        addColumn("Animal ID", 90,
                "getAnimalId", "getId");
        addColumn("Name", 150, "getName");
        addColumn("Type", 100, "getType");
        addColumn("Breed", 120, "getBreed");
        addColumn("Size", 100, "getSize");
        addColumn("Activity", 110, "getActivityLevel");
        addColumn("Compatibility Score", 170);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        setCenter(table);
        loadAdopters();
    }

    private void addColumn(
            String title, double width, String... getterNames) {

        TableColumn<MatchRow, String> column =
                new TableColumn<>(title);

        column.setPrefWidth(width);

        column.setCellValueFactory(cell -> {
            MatchRow row = cell.getValue();

            if (title.equals("Compatibility Score")) {
                return new javafx.beans.property.SimpleStringProperty(
                        row.score + "%"
                );
            }

            return new javafx.beans.property.SimpleStringProperty(
                    readValue(row.animal, getterNames)
            );
        });

        table.getColumns().add(column);
    }

    private void loadAdopters() {
        try {
            List<Adopter> adopters = adopterDAO.findAll();

            adopterBox.setItems(
                    FXCollections.observableArrayList(adopters)
            );
        } catch (DatabaseException e) {
            showError("Unable to load adopters", e.getMessage());
        }
    }

    private void findMatches() {
        Adopter selected = adopterBox.getValue();

        if (selected == null) {
            showError(
                    "Select an adopter",
                    "Please select an adopter before finding matches."
            );
            return;
        }

        try {
            List<Animal> available = animalDAO.findAvailable();

            List<Animal> matches =
                    matchingService.findBestMatches(
                            selected, available, 20
                    );

            List<MatchRow> rows = new ArrayList<>();

            for (Animal animal : matches) {
                int score = matchingService.calculateScore(
                        animal, selected
                );

                rows.add(new MatchRow(animal, score));
            }

            table.setItems(
                    FXCollections.observableArrayList(rows)
            );

            if (rows.isEmpty()) {
                showInfo(
                        "No matches",
                        "There are no available animals to recommend."
                );
            }

        } catch (DatabaseException e) {
            showError("Unable to find matches", e.getMessage());
        }
    }

    private static String readValue(
            Object object, String... getterNames) {

        if (object == null) {
            return "";
        }

        for (String getter : getterNames) {
            try {
                Object value = object.getClass()
                        .getMethod(getter)
                        .invoke(object);

                return value == null ? "" : value.toString();
            } catch (ReflectiveOperationException ignored) {
                // Try the next possible getter name.
            }
        }

        return "";
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static class MatchRow {
        private final Animal animal;
        private final int score;

        private MatchRow(Animal animal, int score) {
            this.animal = animal;
            this.score = score;
        }
    }
}
