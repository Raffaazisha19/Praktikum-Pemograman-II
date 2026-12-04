package com.example.module07.controller;

import com.example.module07.model.Book;
import com.example.module07.service.BookService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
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

    @FXML public void initialize() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));
        loadBooks();
        bookTable.getSelectionModel().selectedItemProperty().addListener((obs, oldBook, selectedBook) -> {
            if (selectedBook != null) {
                titleField.setText(selectedBook.getTitle()); authorField.setText(selectedBook.getAuthor());
                priceField.setText(String.valueOf(selectedBook.getPrice())); stockField.setText(String.valueOf(selectedBook.getStock()));
            }
        });
    }

    private void loadBooks() {
        bookTable.setItems(bookService.findAllBooks());
    }
    private void clearFields() { titleField.clear(); authorField.clear(); priceField.clear(); stockField.clear(); bookTable.getSelectionModel().clearSelection(); }
    private void showAlert(String title, String message) { Alert alert = new Alert(Alert.AlertType.WARNING); alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(message); alert.showAndWait(); }

    @FXML private void handleAddBook() {
        try { bookService.addBook(readBook(0)); loadBooks(); clearFields(); }
        catch (IllegalArgumentException exception) { showAlert("Validation Error", exception.getMessage()); }
    }
    @FXML private void handleEditBook() {
        Book selectedBook = bookTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) { showAlert("Selection Error", "Please select a book from the table to edit."); return; }
        try { Book book = readBook(selectedBook.getBookId()); bookService.updateBook(book); loadBooks(); clearFields(); }
        catch (IllegalArgumentException exception) { showAlert("Validation Error", exception.getMessage()); }
    }
    @FXML private void handleDeleteBook() {
        Book selectedBook = bookTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) { showAlert("Selection Error", "Please select a book from the table to delete."); return; }
        bookService.deleteBook(selectedBook.getBookId()); loadBooks(); clearFields();
    }
    private Book readBook(int bookId) { return new Book(bookId, titleField.getText(), authorField.getText(), Double.parseDouble(priceField.getText()), Integer.parseInt(stockField.getText())); }
}
