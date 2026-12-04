package com.example.module07.dao.impl;

import com.example.module07.config.DatabaseConnection;
import com.example.module07.dao.BookDao;
import com.example.module07.model.Book;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class BookDaoImpl implements BookDao {
    @Override
    public void addBook(Book book) {
        String query = "INSERT INTO books (title, author, price, stock) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setDouble(3, book.getPrice());
            statement.setInt(4, book.getStock());
            statement.executeUpdate();
        } catch (Exception exception) { exception.printStackTrace(); }
    }

    @Override
    public ObservableList<Book> findAllBooks() {
        ObservableList<Book> books = FXCollections.observableArrayList();
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM books")) {
            while (resultSet.next()) {
                books.add(new Book(resultSet.getInt("book_id"), resultSet.getString("title"),
                        resultSet.getString("author"), resultSet.getDouble("price"), resultSet.getInt("stock")));
            }
        } catch (Exception exception) { exception.printStackTrace(); }
        return books;
    }

    @Override
    public void updateBook(Book book) {
        String query = "UPDATE books SET title = ?, author = ?, price = ?, stock = ? WHERE book_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setDouble(3, book.getPrice());
            statement.setInt(4, book.getStock());
            statement.setInt(5, book.getBookId());
            statement.executeUpdate();
        } catch (Exception exception) { exception.printStackTrace(); }
    }

    @Override
    public void deleteBook(int bookId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM books WHERE book_id = ?")) {
            statement.setInt(1, bookId);
            statement.executeUpdate();
        } catch (Exception exception) { exception.printStackTrace(); }
    }
}
