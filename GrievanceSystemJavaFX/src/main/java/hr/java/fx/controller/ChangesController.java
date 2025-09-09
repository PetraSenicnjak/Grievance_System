package hr.java.fx.controller;

import hr.java.fx.GrievanceSystemApplication;
import hr.java.fx.company.model.CompanyChange;
import hr.java.fx.company.model.GrievanceChange;
import hr.java.fx.utils.DeserializationUtils;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static hr.java.fx.utils.DeserializationUtils.deserializeGrievanceChanges;

/**
 * Controller for managing and displaying changes in grievances and companies.
 * Provides functionalities to view change history and navigate between application scenes.
 */
public class ChangesController {

    private static final Logger logger = LoggerFactory.getLogger(ChangesController.class);

    @FXML
    private MenuBar menuBar;
    @FXML
    private MenuItem login;
    @FXML
    private MenuItem changesInfo;
    @FXML
    private TableView<GrievanceChange> grievanceTable;
    @FXML
    private TableColumn<GrievanceChange, String> grievanceOldValueColumn;
    @FXML
    private TableColumn<GrievanceChange, String> grievanceNewValueColumn;
    @FXML
    private TableColumn<GrievanceChange, String> grievanceRoleColumn;
    @FXML
    private TableColumn<GrievanceChange, String> grievanceTimeColumn;
    @FXML
    private TableView<CompanyChange> companyChangeTable;
    @FXML
    private TableColumn<CompanyChange, String> companyChangeOldValueColumn;
    @FXML
    private TableColumn<CompanyChange, String> companyChangeNewValueColumn;
    @FXML
    private TableColumn<CompanyChange, String> companyChangeRoleColumn;
    @FXML
    private TableColumn<CompanyChange, String> companyChangeTimeColumn;

    /**
     * Initializes the controller by setting up actions for menu items, configuring table columns,
     * and populating data for grievance and company changes.
     */
    public void initialize() {
        login.setOnAction(_ -> openScene("login.fxml"));
        changesInfo.setOnAction(_ -> openScene("developerChanges.fxml"));

        grievanceOldValueColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().oldGrievanceToString()));
        grievanceNewValueColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().newGrievanceToString()));
        grievanceRoleColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getRole()));
        grievanceTimeColumn.setCellValueFactory(celldata -> {
            LocalDateTime dateTime = celldata.getValue().getDateTime();
            if(dateTime != null) {
                String formattedTimestamp = dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm:ss"));
                return new ReadOnlyObjectWrapper<>(formattedTimestamp);
            } else {
                return new ReadOnlyObjectWrapper<>();
            }
        });

        companyChangeOldValueColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().oldValueToString()));
        companyChangeNewValueColumn.setCellValueFactory(celldata ->
            new SimpleStringProperty(celldata.getValue().newValueToString()));
        companyChangeRoleColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getRole()));
        companyChangeTimeColumn.setCellValueFactory(celldata -> {
            LocalDateTime dateTime = celldata.getValue().getDateTime();
            if(dateTime != null) {
                String formattedTimestamp = dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm:ss"));
                return new ReadOnlyObjectWrapper<>(formattedTimestamp);
            } else {
                return new ReadOnlyObjectWrapper<>();
            }
        });

        List<GrievanceChange> grievanceChangeList = deserializeGrievanceChanges();
        if (grievanceChangeList == null || grievanceChangeList.isEmpty()) {
            grievanceChangeList = new ArrayList<>();
        }
        ObservableList<GrievanceChange> changesList = FXCollections.observableArrayList(grievanceChangeList);
        grievanceTable.setItems(changesList);

        List<CompanyChange> companyChangeList = DeserializationUtils.deserializeCompanyChanges();
        if (companyChangeList == null || companyChangeList.isEmpty()) {
            companyChangeList = new ArrayList<>();
        }
        ObservableList<CompanyChange> companyChangesObservableList = FXCollections.observableArrayList(companyChangeList);
        companyChangeTable.setItems(companyChangesObservableList);
    }

    /**
     * Opens a different scene based on the provided FXML file name.
     * Logs an error if the scene cannot be loaded due to uninitialized `menuBar` or scene.
     *
     * @param fileName the name of the FXML file to load.
     */
    private void openScene(String fileName) {
        if (menuBar == null || menuBar.getScene() == null) {
            logger.error("MenuBar or scene are not initialized.");
            return;
        }
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(GrievanceSystemApplication.class.getResource(fileName));
            Parent root = fxmlLoader.load();

            Stage stage = (Stage) menuBar.getScene().getWindow();

            Scene scene = new Scene(root, 900, 600);
            stage.setScene(scene);

        } catch (IOException e) {
            logger.error("Error while uploading scene");
        }
    }
}
