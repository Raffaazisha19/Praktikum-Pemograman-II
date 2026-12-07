package com.example.module07.service;

import com.example.module07.dao.SaleDao;
import com.example.module07.dao.impl.SaleDaoImpl;
import com.example.module07.model.Sale;
import javafx.collections.ObservableList;

public class SaleService {
    private final SaleDao saleDao = new SaleDaoImpl();

    public void addSale(Sale sale) {
        validateSale(sale);
        saleDao.addSale(sale);
    }

    public ObservableList<Sale> findAllSales() {
        return saleDao.findAllSales();
    }

    public void updateSale(Sale sale) {
        validateSale(sale);
        saleDao.updateSale(sale);
    }

    public void deleteSale(int saleId) {
        saleDao.deleteSale(saleId);
    }

    private void validateSale(Sale sale) {
        if (sale.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        if (sale.getTotalPrice() < 0) {
            throw new IllegalArgumentException("Total price cannot be negative.");
        }
        if (sale.getSaleDate() == null) {
            throw new IllegalArgumentException("Sale date must be selected.");
        }
        if (sale.getCustomerId() <= 0 || sale.getBookId() <= 0) {
            throw new IllegalArgumentException("Customer and book must be selected.");
        }
    }
}