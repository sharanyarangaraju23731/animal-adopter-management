package adoption.ui;

import adoption.dao.AnimalDAO;
import adoption.exception.DatabaseException;
import adoption.model.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.util.function.Consumer;

public class AnimalView extends BorderPane {
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final TableView<Animal> table = new TableView<>();

    public AnimalView(Consumer<String> navigationHandler) {
        setPadding(new Insets(15));
        Label heading = new Label("Animal Management");
        heading.setStyle("-fx-font-size: 23px; -fx-font-weight: bold;");
        Button add = new Button("Add Animal"), edit = new Button("Edit Selected"), delete = new Button("Delete Selected"), refresh = new Button("Refresh");
        add.setOnAction(e -> showAnimalForm(null)); edit.setOnAction(e -> editSelected()); delete.setOnAction(e -> deleteSelected()); refresh.setOnAction(e -> loadAnimals());
        Button back = new Button("Back to Home"); back.setOnAction(e -> { if (navigationHandler != null) navigationHandler.accept("home"); });
        HBox controls = new HBox(10, back, add, edit, delete, refresh); controls.setPadding(new Insets(12, 0, 12, 0)); setTop(new VBox(8, heading, controls));
        addColumn("ID", "getId"); addColumn("Name", "getName"); addColumn("Type", "getType"); addColumn("Breed", "getBreed"); addColumn("Age", "getAge"); addColumn("Size", "getSize"); addColumn("Temperament", "getTemperament"); addColumn("Activity", "getActivityLevel"); addColumn("Status", "getStatus");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); table.setPlaceholder(new Label("No animals found.")); setCenter(table); loadAnimals();
    }
    private void addColumn(String title, String getter) { TableColumn<Animal, String> c = new TableColumn<>(title); c.setCellValueFactory(x -> new javafx.beans.property.SimpleStringProperty(readValue(x.getValue(), getter))); table.getColumns().add(c); }
    private void loadAnimals() { try { table.setItems(FXCollections.observableArrayList(animalDAO.findAll())); } catch (Exception e) { showError("Unable to load animals", message(e)); } }
    private void editSelected() { Animal a = table.getSelectionModel().getSelectedItem(); if (a == null) { showError("No animal selected", "Select an animal first."); return; } showAnimalForm(a); }
    private void deleteSelected() { Animal a = table.getSelectionModel().getSelectedItem(); if (a == null) { showError("No animal selected", "Select an animal first."); return; } Alert c = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + a.getName() + "?", ButtonType.OK, ButtonType.CANCEL); c.setHeaderText("Confirm deletion"); if (c.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return; try { animalDAO.delete(a.getId()); loadAnimals(); } catch (DatabaseException e) { showError("Could not delete animal", message(e)); } }

    private void showAnimalForm(Animal existing) {
        Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle(existing == null ? "Add Animal" : "Edit Animal"); dialog.setHeaderText("Enter animal details");
        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE); dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        GridPane g = new GridPane(); g.setHgap(10); g.setVgap(9); g.setPadding(new Insets(10));
        TextField name = field(existing == null ? "" : existing.getName()), breed = field(existing == null ? "" : existing.getBreed()), age = field(existing == null ? "" : String.valueOf(existing.getAge())), care = field(existing == null ? "" : String.valueOf(existing.getDailyCareHours()));
        ComboBox<AnimalType> type = new ComboBox<>(FXCollections.observableArrayList(AnimalType.values())); ComboBox<Size> size = new ComboBox<>(FXCollections.observableArrayList(Size.values())); ComboBox<Temperament> temperament = new ComboBox<>(FXCollections.observableArrayList(Temperament.values())); ComboBox<ActivityLevel> activity = new ComboBox<>(FXCollections.observableArrayList(ActivityLevel.values())); ComboBox<AnimalStatus> status = new ComboBox<>(FXCollections.observableArrayList(AnimalStatus.values()));
        DatePicker rescued = new DatePicker(existing == null ? LocalDate.now() : existing.getDateRescued()); CheckBox kids = new CheckBox("Good with children"), trained = new CheckBox("House trained"), indoor = new CheckBox("Indoor only");
        if (existing == null) { type.setValue(AnimalType.DOG); size.setValue(Size.MEDIUM); temperament.setValue(Temperament.FRIENDLY); activity.setValue(ActivityLevel.MEDIUM); status.setValue(AnimalStatus.AVAILABLE); kids.setSelected(true); } else { type.setValue(existing.getType()); size.setValue(existing.getSize()); temperament.setValue(existing.getTemperament()); activity.setValue(existing.getActivityLevel()); status.setValue(existing.getStatus()); kids.setSelected(existing.isGoodWithKids()); trained.setSelected(existing.isHouseTrained()); indoor.setSelected(existing.isIndoorOnly()); }
        int r=0; addRow(g,r++,"Name *",name); addRow(g,r++,"Type *",type); addRow(g,r++,"Breed",breed); addRow(g,r++,"Age *",age); addRow(g,r++,"Size *",size); addRow(g,r++,"Temperament *",temperament); addRow(g,r++,"Activity level *",activity); addRow(g,r++,"Daily care hours *",care); addRow(g,r++,"Rescued on",rescued); addRow(g,r++,"Status *",status); g.add(kids,1,r++); g.add(trained,1,r++); g.add(indoor,1,r++); dialog.getDialogPane().setContent(g);
        dialog.setResultConverter(button -> { if (button != save) return null; try { if (name.getText().isBlank() || type.getValue()==null || size.getValue()==null || temperament.getValue()==null || activity.getValue()==null || status.getValue()==null) throw new IllegalArgumentException("Complete all required fields."); int a=nonNegative(age.getText(),"Age"), h=nonNegative(care.getText(),"Daily care hours"); if(a>999||h>99) throw new IllegalArgumentException("Age must be 0-999 and care hours 0-99."); if(existing==null) animalDAO.add(createAnimal(name.getText().trim(),type.getValue(),blank(breed.getText()),a,size.getValue(),temperament.getValue(),activity.getValue(),h,kids.isSelected(),trained.isSelected(),indoor.isSelected(),status.getValue(),rescued.getValue())); else { existing.setName(name.getText().trim()); existing.setType(type.getValue()); existing.setBreed(blank(breed.getText())); existing.setAge(a); existing.setSize(size.getValue()); existing.setTemperament(temperament.getValue()); existing.setActivityLevel(activity.getValue()); existing.setDailyCareHours(h); existing.setGoodWithKids(kids.isSelected()); existing.setHouseTrained(trained.isSelected()); existing.setIndoorOnly(indoor.isSelected()); existing.setStatus(status.getValue()); existing.setDateRescued(rescued.getValue()); animalDAO.update(existing); } return button; } catch(Exception ex) { showError("Could not save animal",message(ex)); return null; } });
        if (dialog.showAndWait().isPresent()) loadAnimals();
    }
    private Animal createAnimal(String n, AnimalType t, String b, int a, Size s, Temperament temp, ActivityLevel act, int h, boolean kids, boolean trained, boolean indoor, AnimalStatus st, LocalDate d) { switch(t) { case DOG:return new Dog(n,b,a,s,temp,act,h,kids,trained,st,d); case CAT:return new Cat(n,b,a,s,temp,act,h,kids,indoor,st,d); case RABBIT:return new Rabbit(n,b,a,s,temp,act,h,kids,indoor,st,d); default:return new Bird(n,b,a,s,temp,act,h,kids,indoor,st,d); } }
    private static TextField field(String v){ TextField f=new TextField(v); f.setPrefWidth(260); return f; }
    private static void addRow(GridPane g,int r,String label,javafx.scene.Node n){g.add(new Label(label),0,r);g.add(n,1,r);}
    private static int nonNegative(String s,String label){try{int n=Integer.parseInt(s.trim());if(n<0)throw new NumberFormatException();return n;}catch(NumberFormatException e){throw new IllegalArgumentException(label+" must be a non-negative whole number.");}}
    private static String blank(String s){return s==null||s.isBlank()?null:s.trim();}
    private static String readValue(Object o,String getter){try{Object v=o.getClass().getMethod(getter).invoke(o);return v==null?"":v.toString();}catch(ReflectiveOperationException e){return "";}}
    private static String message(Exception e){return e.getMessage()==null||e.getMessage().isBlank()?e.toString():e.getMessage();}
    private void showError(String title,String msg){Alert a=new Alert(Alert.AlertType.ERROR);a.setTitle(title);a.setHeaderText(title);a.setContentText(msg);a.getDialogPane().setMinWidth(420);a.showAndWait();}
}
