package com.example.module07.controller;

import com.example.module07.model.Book;
import com.example.module07.service.BookService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class BookController {
    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextField priceField;
    @FXML private TextField stockField;
    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorColumn;
    @FXML private TableColumn<Book, Double> priceColumn;
    @FXML private TableColumn<Book, Integer> stockColumn;

    private final BookService bookService = new BookService();

    @FXML
    public void initialize() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));

        loadBooks();

        bookTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, selectedBook) -> {
                    if (selectedBook != null) {
                        titleField.setText(selectedBook.getTitle());
                        authorField.setText(selectedBook.getAuthor());
                        priceField.setText(String.valueOf(selectedBook.getPrice()));
                        stockField.setText(String.valueOf(selectedBook.getStock()));
                    }
                }
        );
    }

    private void loadBooks() {
        bookTable.setItems(bookService.findAllBooks());
    }

    private void clearFields() {
        titleField.clear();
        authorField.clear();
        priceField.clear();
        stockField.clear();
        bookTable.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleAddBook() {
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            Book book = new Book(0, titleField.getText(), authorField.getText(), price, stock);
            bookService.addBook(book);
            loadBooks();
            clearFields();
        } catch (NumberFormatException e) {
            showAlert("Input Error", "Price must be a valid number and stock must be a valid integer.");
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleEditBook() {
        Book selected = bookTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a book from the table to edit.");
            return;
        }
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            selected.setTitle(titleField.getText());
            selected.setAuthor(authorField.getText());
            selected.setPrice(price);
            selected.setStock(stock);
            bookService.updateBook(selected);
            loadBooks();
            clearFields();
        } catch (NumberFormatException e) {
            showAlert("Input Error", "Price must be a valid number and stock must be a valid integer.");
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteBook() {
        Book selected = bookTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a book from the table to delete.");
            return;
        }
        bookService.deleteBook(selected.getBookId());
        loadBooks();
        clearFields();
    }
}