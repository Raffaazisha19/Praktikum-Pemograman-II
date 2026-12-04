package com.example.module07.dao.impl;

import com.example.module07.config.DatabaseConnection;
import com.example.module07.dao.SaleDao;
import com.example.module07.model.Sale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class SaleDaoImpl implements SaleDao {
    @Override
    public void addSale(Sale sale) {
        String query = "INSERT INTO sales (quantity, total_price, date, customer_id, book_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            setSaleParameters(statement, sale);
            statement.executeUpdate();
        } catch (Exception exception) { exception.printStackTrace(); }
    }

    @Override
    public ObservableList<Sale> findAllSales() {
        ObservableList<Sale> sales = FXCollections.observableArrayList();
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM sales")) {
            while (resultSet.next()) {
                sales.add(new Sale(resultSet.getInt("sale_id"), resultSet.getInt("quantity"),
                        resultSet.getDouble("total_price"), resultSet.getDate("date").toLocalDate(),
                        resultSet.getInt("customer_id"), resultSet.getInt("book_id")));
            }
        } catch (Exception exception) { exception.printStackTrace(); }
        return sales;
    }

    @Override
    public void updateSale(Sale sale) {
        String query = "UPDATE sales SET quantity = ?, total_price = ?, date = ?, customer_id = ?, book_id = ? WHERE sale_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            setSaleParameters(statement, sale);
            statement.setInt(6, sale.getSaleId());
            statement.executeUpdate();
        } catch (Exception exception) { exception.printStackTrace(); }
    }

    @Override
    public void deleteSale(int saleId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM sales WHERE sale_id = ?")) {
            statement.setInt(1, saleId);
            statement.executeUpdate();
        } catch (Exception exception) { exception.printStackTrace(); }
    }

    private void setSaleParameters(PreparedStatement statement, Sale sale) throws Exception {
        statement.setInt(1, sale.getQuantity());
        statement.setDouble(2, sale.getTotalPrice());
        statement.setObject(3, sale.getDate());
        statement.setInt(4, sale.getCustomerId());
        statement.setInt(5, sale.getBookId());
    }
}
