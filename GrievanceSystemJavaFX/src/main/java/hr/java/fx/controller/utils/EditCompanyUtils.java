package hr.java.fx.controller.utils;

import hr.java.fx.company.model.Address;
import hr.java.fx.company.model.Company;
import hr.java.fx.company.model.CompanyChange;
import hr.java.fx.company.model.User;
import hr.java.fx.utils.DeserializationUtils;
import hr.java.fx.utils.SerializationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

import static hr.java.fx.controller.utils.MethodsHelper.addressRepository;
import static hr.java.fx.controller.utils.MethodsHelper.companyRepository;

public class EditCompanyUtils {

    /**
     * Opens a dialog to edit the selected company and persists changes.
     *
     * @param companyTableView the table view containing companies
     * @param addresses        the list of available addresses
     * @param log              the logger
     */
    public static void editCompany(TableView<Company> companyTableView, List<Address> addresses, Logger log) {
        Company companyOld = companyTableView.getSelectionModel().getSelectedItem();
        List<CompanyChange> companyChanges = DeserializationUtils.deserializeCompanyChanges();
        CompanyChange companyChange = new CompanyChange();
        Company oldCompanyCopy = copyCompany(companyOld);
        companyChange.setOldCompany(oldCompanyCopy);

        Dialog<Void> dialog = buildEditDialog(companyOld);

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveButtonType) {
                handleSave(companyOld, addresses, companyTableView, companyChanges, companyChange, log, dialog);
            }
            return null;
        });

        dialog.showAndWait();
        log.info("Company edited");
    }

    /**
     * Creates a deep copy of a company.
     *
     * @param original the original company
     * @return a copy of the company
     */
    private static Company copyCompany(Company original) {
        return new Company(
                original.getName(),
                original.getAddress(),
                original.getPhone(),
                new ArrayList<>(original.getEmployees()),
                new ArrayList<>(original.getDepartments())
        );
    }

    /**
     * Builds the dialog UI for editing a company.
     *
     * @param companyOld the company to edit
     * @return the configured dialog
     */
    private static Dialog<Void> buildEditDialog(Company companyOld) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Edit Company");

        TextField companyNameTextField = new TextField(companyOld.getName());
        TextField companyPhoneTextField = new TextField(companyOld.getPhone());

        ObservableList<String> observableListAddress = FXCollections.observableArrayList(
                addressRepository.findAll().stream().map(Address::getStreet).toList()
        );
        ComboBox<String> companyAddressComboBoxEdit = new ComboBox<>(observableListAddress);
        companyAddressComboBoxEdit.setValue(companyOld.getAddress().getStreet());

        VBox dialogContent = new VBox(
                10,
                new Label("Name:"), companyNameTextField,
                new Label("Address:"), companyAddressComboBoxEdit,
                new Label("Phone:"), companyPhoneTextField
        );
        dialog.getDialogPane().setContent(dialogContent);

        return dialog;
    }

    /**
     * Handles the save action when editing a company.
     *
     * @param companyOld       the company being edited
     * @param addresses        list of addresses
     * @param companyTableView the table view
     * @param companyChanges   list of company changes
     * @param companyChange    the current company change
     * @param log              the logger
     * @param dialog           the edit dialog
     */
    private static void handleSave(
            Company companyOld,
            List<Address> addresses,
            TableView<Company> companyTableView,
            List<CompanyChange> companyChanges,
            CompanyChange companyChange,
            Logger log,
            Dialog<Void> dialog
    ) {
        TextField companyNameTextField = (TextField) ((VBox) dialog.getDialogPane().getContent()).getChildren().get(1);
        ComboBox<String> companyAddressComboBoxEdit =
                (ComboBox<String>) ((VBox) dialog.getDialogPane().getContent()).getChildren().get(3);
        TextField companyPhoneTextField = (TextField) ((VBox) dialog.getDialogPane().getContent()).getChildren().get(5);

        StringBuilder errors = new StringBuilder();

        validateAndSetName(companyOld, companyNameTextField, errors);
        String phone = validateAndGetPhone(companyPhoneTextField, errors);

        if (!errors.isEmpty()) {
            showErrorDialog(errors.toString());
            log.error("Error while saving company: {}", errors);
            return;
        }

        if (!validatePhoneFormat(phone, companyPhoneTextField)) {
            return;
        }
        companyOld.setPhone(phone);

        setAddress(companyOld, addresses, companyAddressComboBoxEdit);

        companyTableView.refresh();
        companyRepository.update(companyOld);

        Company newCompany = new Company(
                companyNameTextField.getText(),
                companyOld.getAddress(),
                companyPhoneTextField.getText(),
                companyOld.getEmployees(),
                companyOld.getDepartments()
        );

        companyChange.setNewCompany(newCompany);
        companyChange.setRole(User.INSTANCE.getValue());
        companyChanges.add(companyChange);
        SerializationUtils.serializeCompanyChanges(companyChanges);
    }

    /**
     * Validates the name field and updates the company if valid.
     * @param company the company to update
     * @param nameField the name input field
     * @param errors validation error messages
     */
    private static void validateAndSetName(Company company, TextField nameField, StringBuilder errors) {
        if (nameField.getText().isEmpty()) {
            errors.append("Name cannot be empty.\n");
        } else {
            company.setName(nameField.getText());
        }
    }

    /**
     * Validates the phone field and returns the value if valid.
     * @param phoneField the phone input field
     * @param errors validation error messages
     * @return the phone string (empty if invalid)
     */
    private static String validateAndGetPhone(TextField phoneField, StringBuilder errors) {
        if (phoneField.getText().isEmpty()) {
            errors.append("Phone cannot be empty.\n");
            return "";
        }
        return phoneField.getText();
    }

    /**
     * Validates phone number format.
     * @param phone the phone number string
     * @param phoneField the phone input field
     * @return true if phone format is valid, false otherwise
     */
    private static boolean validatePhoneFormat(String phone, TextField phoneField) {
        String phoneRegex = "^\\+[1-9]\\d{7,14}$";
        if (phone != null && !phone.matches(phoneRegex)) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error while entering phone number");
            alert.setHeaderText("Invalid phone number.");
            alert.setContentText("Please enter a valid international format (e.g. +123456789).");
            alert.showAndWait();
            phoneField.clear();
            return false;
        }
        return true;
    }

    /**
     * Sets the company address if a matching address is found. * * @param company the company to update
     *  @param addresses list of addresses * @param addressComboBox the combo box with address options
     */
    private static void setAddress(Company company, List<Address> addresses, ComboBox<String> addressComboBox) {
        if (addressComboBox.getValue() != null) {
            addresses.stream().filter(a -> a.getStreet().equalsIgnoreCase(addressComboBox.getValue()))
                    .findFirst()
                    .ifPresent(company::setAddress);
        }
    }

    /**
     * Displays an error dialog with the provided content.
     *  @param content The error message content to display.
     */
    private static void showErrorDialog(String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error while saving company");
        alert.setHeaderText("Company is not saved.");
        alert.setContentText(content);
        alert.showAndWait();
    }

    private EditCompanyUtils() {}

}

