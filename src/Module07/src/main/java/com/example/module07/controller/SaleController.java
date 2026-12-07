package com.example.module07.controller;

import com.example.module07.model.Book;
import com.example.module07.model.Customer;
import com.example.module07.model.Sale;
import com.example.module07.service.BookService;
import com.example.module07.service.CustomerService;
import com.example.module07.service.SaleService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

public class SaleController {
    @FXML private TextField quantityField;
    @FXML private Label totalPriceLabel;
    @FXML private DatePicker saleDatePicker;
    @FXML private ComboBox<Customer> customerComboBox;
    @FXML private ComboBox<Book> bookComboBox;

    @FXML private TableView<Sale> saleTable;
    @FXML private TableColumn<Sale, Integer> quantityColumn;
    @FXML private TableColumn<Sale, Double> totalPriceColumn;
    @FXML private TableColumn<Sale, LocalDate> saleDateColumn;
    @FXML private TableColumn<Sale, String> customerColumn;
    @FXML private TableColumn<Sale, String> bookColumn;

    private final SaleService saleService = new SaleService();
    private final CustomerService customerService = new CustomerService();
    private final BookService bookService = new BookService();

    @FXML
    public void initialize() {
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        totalPriceColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        saleDateColumn.setCellValueFactory(new PropertyValueFactory<>("saleDate"));
        customerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        bookColumn.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));

        saleDatePicker.setValue(LocalDate.now());
        refreshData();

        quantityField.textProperty().addListener((obs, oldVal, newVal) -> recalculateTotalPrice());
        bookComboBox.valueProperty().addListener((obs, oldVal, newVal) -> recalculateTotalPrice());

        saleTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, selectedSale) -> {
                    if (selectedSale != null) {
                        quantityField.setText(String.valueOf(selectedSale.getQuantity()));
                        totalPriceLabel.setText(String.valueOf(selectedSale.getTotalPrice()));
                        saleDatePicker.setValue(selectedSale.getSaleDate());

                        customerComboBox.getItems().stream()
                                .filter(c -> c.getCustomerId() == selectedSale.getCustomerId())
                                .findFirst()
                                .ifPresent(customerComboBox::setValue);

                        bookComboBox.getItems().stream()
                                .filter(b -> b.getBookId() == selectedSale.getBookId())
                                .findFirst()
                                .ifPresent(bookComboBox::setValue);
                    }
                }
        );
    }

    public void refreshData() {
        customerComboBox.setItems(customerService.findAllCustomers());
        bookComboBox.setItems(bookService.findAllBooks());
        loadSales();
    }

    private void recalculateTotalPrice() {
        Book selectedBook = bookComboBox.getValue();
        String qtyText = quantityField.getText();
        if (selectedBook == null || qtyText == null || qtyText.isBlank()) {
            totalPriceLabel.setText("0.0");
            return;
        }
        try {
            int qty = Integer.parseInt(qtyText.trim());
            if (qty < 0) {
                totalPriceLabel.setText("0.0");
                return;
            }
            double total = qty * selectedBook.getPrice();
            totalPriceLabel.setText(String.valueOf(total));
        } catch (NumberFormatException e) {
            totalPriceLabel.setText("0.0");
        }
    }

    private void loadSales() {
        saleTable.setItems(saleService.findAllSales());
    }

    private void clearFields() {
        quantityField.clear();
        totalPriceLabel.setText("0.0");
        saleDatePicker.setValue(LocalDate.now());
        customerComboBox.getSelectionModel().clearSelection();
        bookComboBox.getSelectionModel().clearSelection();
        saleTable.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleAddSale() {
        try {
            Customer selectedCustomer = customerComboBox.getValue();
            Book selectedBook = bookComboBox.getValue();
            if (selectedCustomer == null || selectedBook == null) {
                throw new IllegalArgumentException("Customer and book must be selected.");
            }
            int quantity = Integer.parseInt(quantityField.getText().trim());
            double totalPrice = quantity * selectedBook.getPrice();
            LocalDate saleDate = saleDatePicker.getValue();

            Sale sale = new Sale(0, quantity, totalPrice, saleDate, selectedCustomer.getCustomerId(), selectedBook.getBookId());
            saleService.addSale(sale);
            loadSales();
            clearFields();
        } catch (NumberFormatException e) {
            showAlert("Input Error", "Quantity must be a valid integer.");
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleEditSale() {
        Sale selected = saleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a sale from the table to edit.");
            return;
        }
        try {
            Customer selectedCustomer = customerComboBox.getValue();
            Book selectedBook = bookComboBox.getValue();
            if (selectedCustomer == null || selectedBook == null) {
                throw new IllegalArgumentException("Customer and book must be selected.");
            }
            int quantity = Integer.parseInt(quantityField.getText().trim());
            double totalPrice = quantity * selectedBook.getPrice();
            LocalDate saleDate = saleDatePicker.getValue();

            selected.setQuantity(quantity);
            selected.setTotalPrice(totalPrice);
            selected.setSaleDate(saleDate);
            selected.setCustomerId(selectedCustomer.getCustomerId());
            selected.setBookId(selectedBook.getBookId());

            saleService.updateSale(selected);
            loadSales();
            clearFields();
        } catch (NumberFormatException e) {
            showAlert("Input Error", "Quantity must be a valid integer.");
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteSale() {
        Sale selected = saleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a sale from the table to delete.");
            return;
        }
        saleService.deleteSale(selected.getSaleId());
        loadSales();
        clearFields();
    }
}