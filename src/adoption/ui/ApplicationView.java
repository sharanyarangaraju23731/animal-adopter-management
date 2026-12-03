package adoption.ui;

import adoption.dao.ApplicationDAO;
import adoption.exception.DatabaseException;
import adoption.model.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.function.Consumer;

public class ApplicationView extends BorderPane {
    private final ApplicationDAO applicationDAO = new ApplicationDAO();
    private final TableView<AdoptionApplication> table = new TableView<>();
    public ApplicationView(Consumer<String> navigationHandler) {
        setPadding(new Insets(15)); Label heading=new Label("Adoption Applications"); heading.setStyle("-fx-font-size:23px;-fx-font-weight:bold;");
        Button review=new Button("Review / Update Selected"), refresh=new Button("Refresh"), back=new Button("Back to Home"); review.setOnAction(e->reviewSelected());refresh.setOnAction(e->loadApplications());back.setOnAction(e->{if(navigationHandler!=null)navigationHandler.accept("home");});
        HBox controls=new HBox(10,back,review,refresh);controls.setPadding(new Insets(12,0,12,0));setTop(new VBox(8,heading,controls));
        col("Application ID",110,"getId");col("Animal",140,"getAnimalName");col("Adopter",140,"getAdopterName");col("Status",120,"getStatus");col("Compatibility Score",150,"getCompatibilityScore");col("Application Date",140,"getApplicationDate");col("Remarks",260,"getRemarks");table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);table.setPlaceholder(new Label("No applications found."));setCenter(table);loadApplications();
        table.setOnMouseClicked(e->{if(e.getClickCount()==2)reviewSelected();});
    }
    private void col(String title,double width,String getter){TableColumn<AdoptionApplication,String> c=new TableColumn<>(title);c.setPrefWidth(width);c.setCellValueFactory(x->new javafx.beans.property.SimpleStringProperty(value(x.getValue(),getter)));table.getColumns().add(c);}
    private void loadApplications(){try{table.setItems(FXCollections.observableArrayList(applicationDAO.findAll()));}catch(Exception e){error("Unable to load applications",msg(e));}}
    private void reviewSelected(){AdoptionApplication app=table.getSelectionModel().getSelectedItem();if(app==null){error("No application selected","Select an application first.");return;}showReview(app);}
    private void showReview(AdoptionApplication app){
        Dialog<ButtonType> d=new Dialog<>();d.setTitle("Review Application #"+app.getId());d.setHeaderText("Update approval decision and review notes");ButtonType save=new ButtonType("Save Review",ButtonBar.ButtonData.OK_DONE);d.getDialogPane().getButtonTypes().addAll(save,ButtonType.CANCEL);
        GridPane g=new GridPane();g.setHgap(10);g.setVgap(10);g.setPadding(new Insets(10));
        Label animal=new Label(app.getAnimalName()==null?String.valueOf(app.getAnimalId()):app.getAnimalName()), adopter=new Label(app.getAdopterName()==null?String.valueOf(app.getAdopterId()):app.getAdopterName()); ComboBox<ApplicationStatus> status=new ComboBox<>(FXCollections.observableArrayList(ApplicationStatus.values()));status.setValue(app.getStatus()); TextField score=new TextField(String.valueOf(app.getCompatibilityScore()));score.setPrefWidth(240);TextArea remarks=new TextArea(app.getRemarks()==null?"":app.getRemarks());remarks.setPrefRowCount(4);remarks.setWrapText(true);remarks.setPrefWidth(280);
        row(g,0,"Animal",animal);row(g,1,"Adopter",adopter);row(g,2,"Decision/status *",status);row(g,3,"Compatibility score (0-100) *",score);row(g,4,"Remarks",remarks);d.getDialogPane().setContent(g);
        d.setResultConverter(b->{if(b!=save)return null;try{int s=integer(score.getText());if(s<0||s>100)throw new IllegalArgumentException("Compatibility score must be between 0 and 100.");if(status.getValue()==null)throw new IllegalArgumentException("Choose an application status.");app.setStatus(status.getValue());app.setCompatibilityScore(s);app.setRemarks(remarks.getText().isBlank()?null:remarks.getText().trim());applicationDAO.update(app);return b;}catch(Exception ex){error("Could not update application",msg(ex));return null;}});if(d.showAndWait().isPresent())loadApplications();
    }
    private static int integer(String s){try{return Integer.parseInt(s.trim());}catch(NumberFormatException e){throw new IllegalArgumentException("Compatibility score must be a whole number.");}}
    private static void row(GridPane g,int r,String label,javafx.scene.Node n){g.add(new Label(label),0,r);g.add(n,1,r);}private static String value(Object o,String m){try{Object v=o.getClass().getMethod(m).invoke(o);return v==null?"":v.toString();}catch(ReflectiveOperationException e){return "";}}private static String msg(Exception e){return e.getMessage()==null||e.getMessage().isBlank()?e.toString():e.getMessage();}private void error(String t,String m){Alert a=new Alert(Alert.AlertType.ERROR);a.setTitle(t);a.setHeaderText(t);a.setContentText(m);a.getDialogPane().setMinWidth(420);a.showAndWait();}
}
