package hr.java.fx.controller.admin;

import hr.java.fx.company.generic.FilterByCriteriaGeneric;
import hr.java.fx.company.model.Category;
import hr.java.fx.repository.CategoryRepository;
import hr.java.fx.thread.RepositoryFindAllThread;
import hr.java.fx.thread.RepositorySaveThread;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;

/**
 * Controller for managing categories in the application.
 * Provides functionality for initializing the view, filtering categories,
 * and adding new categories.
 */
public class CategoryController {

    private static final Logger log = LoggerFactory.getLogger(CategoryController.class);

    @FXML
    private ComboBox<String> categoryNameComboBox;
    @FXML
    private TableView<Category> categoryTableView;
    @FXML
    private TableColumn<Category, String> categoryNameColumn;
    @FXML
    private TableColumn<Category, String> categoryIdColumn;
    @FXML
    private TableColumn<Category, String> categoryDescriptionColumn;
    @FXML
    private TextField categoryNameTextField;
    @FXML
    private TextField categoryDescriptionTextField;

    CategoryRepository<Category> categoryRepository = new CategoryRepository<>(Category.class);
    List<Category> categoryList = new ArrayList<>();

    /**
     * Initializes the data and UI elements for the controller.
     * Loads the list of categories, populates the ComboBox,
     * and binds TableView columns to the category properties.
     */
    public void initialize() {
        RepositoryFindAllThread<Category> categoryThread = new RepositoryFindAllThread<>(categoryRepository,
                categoryList);
        try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> {
                categoryThread.run();

                Platform.runLater(() -> {
                    ObservableList<Category> observableList = FXCollections.observableArrayList(categoryList);
                    categoryTableView.setItems(observableList);

                    categoryNameComboBox.getItems().setAll(
                            categoryList.stream().map(Category::getName).toList()
                    );
                });
            });
            executor.shutdown();
        }

        categoryDescriptionColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getDescription()));

        categoryIdColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(String.valueOf(celldata.getValue().getId())));

        categoryNameColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getName()));
    }

    /**
     * Filters the categories based on the criteria provided in the ComboBox.
     * Updates the TableView with the filtered list of categories.
     */
    public void filterCategory() {
        RepositoryFindAllThread<Category> categoryThread = new RepositoryFindAllThread<>(categoryRepository,
                categoryList);
        try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> {
                categoryThread.run();

                Platform.runLater(() -> {
                    String categoryName = categoryNameComboBox.getValue();
                    List<Category> filteredCategories = new ArrayList<>(categoryList);

                    if (categoryName != null && !categoryName.isEmpty()) {
                        Predicate<Category> predicate = c -> c.getName().toLowerCase()
                                .contains(categoryName.toLowerCase());
                        FilterByCriteriaGeneric<Category> filter = new FilterByCriteriaGeneric<>(categoryList, predicate);
                        filteredCategories = filter.getList();
                    }

                    categoryTableView.setItems(FXCollections.observableArrayList(filteredCategories));
                    categoryNameComboBox.getSelectionModel().clearSelection();
                });
            });
            executor.shutdown();
        }
    }

    /**
     * Adds a new category based on user input from the text fields.
     * Displays notifications of success or validation errors.
     */
    public void addNewCategory() {
        StringBuilder errorMessage = new StringBuilder();

        if(categoryNameTextField.getText().isEmpty()) {
            errorMessage.append("Category name cannot be empty.\n");
        }

        if(categoryDescriptionTextField.getText().isEmpty()) {
            errorMessage.append("Category description cannot be empty.\n");
        }

        if(!errorMessage.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error while saving category");
            alert.setHeaderText("Category is not saved.");
            alert.setContentText(errorMessage.toString());
            alert.showAndWait();
            log.error("Error while saving category: {}", errorMessage);
        } else {
            Category category = new Category(categoryNameTextField.getText(), categoryDescriptionTextField.getText());
            RepositorySaveThread<Category> saveThread = new RepositorySaveThread<>(categoryRepository, category);
            try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
                executor.execute(() -> {
                    saveThread.run();
                    Platform.runLater(() -> {
                        String s = "Category:\nName: " + category.getName()
                                + "\nDescription: " + category.getDescription();

                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Category saved");
                        alert.setHeaderText("Category successfully saved");
                        alert.setContentText(s);
                        alert.showAndWait();
                        log.info("Category saved: {}", s);

                        categoryNameTextField.clear();
                        categoryDescriptionTextField.clear();
                        filterCategory();
                    });
                });
            }
        }
    }
}
