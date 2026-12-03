package adoption.ui;

import adoption.dao.AdopterDAO;
import adoption.exception.DatabaseException;
import adoption.model.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.util.function.Consumer;

public class AdopterView extends BorderPane {
    private final AdopterDAO adopterDAO = new AdopterDAO();
    private final TableView<Adopter> table = new TableView<>();
    public AdopterView(Consumer<String> navigationHandler) {
        setPadding(new Insets(15)); Label heading=new Label("Adopter Management"); heading.setStyle("-fx-font-size:23px;-fx-font-weight:bold;");
        Button add=new Button("Add Adopter"), edit=new Button("Edit Selected"), del=new Button("Delete Selected"), refresh=new Button("Refresh"), back=new Button("Back to Home");
        add.setOnAction(e->showForm(null)); edit.setOnAction(e->editSelected()); del.setOnAction(e->deleteSelected()); refresh.setOnAction(e->loadAdopters()); back.setOnAction(e->{if(navigationHandler!=null)navigationHandler.accept("home");});
        HBox controls=new HBox(10,back,add,edit,del,refresh); controls.setPadding(new Insets(12,0,12,0)); setTop(new VBox(8,heading,controls));
        col("ID",65,"getId"); col("Name",150,"getName"); col("Phone",120,"getPhone"); col("Email",190,"getEmail"); col("Preferred Type",120,"getPreferredType"); col("Preferred Size",110,"getPreferredSize"); col("Activity",110,"getPreferredActivity"); col("Environment",140,"getLivingEnvironment"); col("Hours",90,"getAvailableHoursPerDay"); table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); table.setPlaceholder(new Label("No adopters found.")); setCenter(table); loadAdopters();
    }
    private void col(String title,double width,String getter){TableColumn<Adopter,String> c=new TableColumn<>(title);c.setPrefWidth(width);c.setCellValueFactory(x->new javafx.beans.property.SimpleStringProperty(value(x.getValue(),getter)));table.getColumns().add(c);}
    private void loadAdopters(){try{table.setItems(FXCollections.observableArrayList(adopterDAO.findAll()));}catch(Exception e){error("Unable to load adopters",msg(e));}}
    private void editSelected(){Adopter a=table.getSelectionModel().getSelectedItem();if(a==null){error("No adopter selected","Select an adopter first.");return;}showForm(a);}
    private void deleteSelected(){Adopter a=table.getSelectionModel().getSelectedItem();if(a==null){error("No adopter selected","Select an adopter first.");return;}Alert c=new Alert(Alert.AlertType.CONFIRMATION,"Delete "+a.getName()+"?",ButtonType.OK,ButtonType.CANCEL);if(c.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return;try{adopterDAO.delete(a.getId());loadAdopters();}catch(DatabaseException e){error("Could not delete adopter",msg(e));}}
    private void showForm(Adopter existing){
        Dialog<ButtonType> d=new Dialog<>();d.setTitle(existing==null?"Add Adopter":"Edit Adopter");d.setHeaderText("Enter adopter details");ButtonType save=new ButtonType("Save",ButtonBar.ButtonData.OK_DONE);d.getDialogPane().getButtonTypes().addAll(save,ButtonType.CANCEL);
        GridPane g=new GridPane();g.setHgap(10);g.setVgap(9);g.setPadding(new Insets(10));TextField name=f(existing==null?"":existing.getName()),phone=f(existing==null?"":existing.getPhone()),email=f(existing==null?"":existing.getEmail()),hours=f(existing==null?"":String.valueOf(existing.getAvailableHoursPerDay()));
        ComboBox<String> type=new ComboBox<>(FXCollections.observableArrayList("ANY","DOG","CAT","RABBIT","BIRD")), size=new ComboBox<>(FXCollections.observableArrayList("ANY","SMALL","MEDIUM","LARGE")); ComboBox<ActivityLevel> activity=new ComboBox<>(FXCollections.observableArrayList(ActivityLevel.values()));
        ComboBox<LivingEnvironment> env=new ComboBox<>(FXCollections.observableArrayList(LivingEnvironment.values()));
        CheckBox experience=new CheckBox("Has adoption experience"), children=new CheckBox("Has children");
        if(existing==null){type.setValue("ANY");size.setValue("ANY");activity.setValue(ActivityLevel.MEDIUM);env.setValue(LivingEnvironment.APARTMENT);}else{type.setValue(existing.getPreferredType()==null?"ANY":existing.getPreferredType().name());size.setValue(existing.getPreferredSize()==null?"ANY":existing.getPreferredSize().name());activity.setValue(existing.getPreferredActivity());env.setValue(existing.getLivingEnvironment());experience.setSelected(existing.hasExperience());children.setSelected(existing.hasChildren());}
        int r=0;row(g,r++,"Name *",name);row(g,r++,"Phone *",phone);row(g,r++,"Email *",email);row(g,r++,"Preferred type",type);row(g,r++,"Preferred size",size);row(g,r++,"Activity level *",activity);row(g,r++,"Living environment *",env);row(g,r++,"Available hours/day *",hours);g.add(experience,1,r++);g.add(children,1,r++);d.getDialogPane().setContent(g);
        d.setResultConverter(b->{if(b!=save)return null;try{if(name.getText().isBlank()||phone.getText().isBlank()||email.getText().isBlank()||activity.getValue()==null||env.getValue()==null)throw new IllegalArgumentException("Complete all required fields.");int h=number(hours.getText());if(h>24)throw new IllegalArgumentException("Available hours must be between 0 and 24.");Adopter a=existing==null?new Adopter(name.getText().trim(),phone.getText().trim(),email.getText().trim(),enumType(type.getValue()),enumSize(size.getValue()),activity.getValue(),env.getValue(),h,experience.isSelected(),children.isSelected(),LocalDate.now()):existing;a.setName(name.getText().trim());a.setPhone(phone.getText().trim());a.setEmail(email.getText().trim());a.setPreferredType(enumType(type.getValue()));a.setPreferredSize(enumSize(size.getValue()));a.setPreferredActivity(activity.getValue());a.setLivingEnvironment(env.getValue());a.setAvailableHoursPerDay(h);a.setHasExperience(experience.isSelected());a.setHasChildren(children.isSelected());if(existing==null)adopterDAO.add(a);else adopterDAO.update(a);return b;}catch(Exception ex){error("Could not save adopter",msg(ex));return null;}});if(d.showAndWait().isPresent())loadAdopters();
    }
    private static AnimalType enumType(String s){return "ANY".equals(s)?null:AnimalType.valueOf(s);} private static Size enumSize(String s){return "ANY".equals(s)?null:Size.valueOf(s);} private static int number(String s){try{int n=Integer.parseInt(s.trim());if(n<0)throw new NumberFormatException();return n;}catch(NumberFormatException e){throw new IllegalArgumentException("Available hours must be a non-negative whole number.");}}
    private static TextField f(String s){TextField x=new TextField(s);x.setPrefWidth(260);return x;} private static void row(GridPane g,int r,String l,javafx.scene.Node n){g.add(new Label(l),0,r);g.add(n,1,r);} private static String value(Object o,String m){try{Object v=o.getClass().getMethod(m).invoke(o);return v==null?"ANY":v.toString();}catch(ReflectiveOperationException e){return "";}} private static String msg(Exception e){return e.getMessage()==null||e.getMessage().isBlank()?e.toString():e.getMessage();} private void error(String t,String m){Alert a=new Alert(Alert.AlertType.ERROR);a.setTitle(t);a.setHeaderText(t);a.setContentText(m);a.getDialogPane().setMinWidth(420);a.showAndWait();}
}
