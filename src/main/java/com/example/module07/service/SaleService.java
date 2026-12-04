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

    public ObservableList<Sale> findAllSales() { return saleDao.findAllSales(); }

    public void updateSale(Sale sale) {
        validateSale(sale);
        saleDao.updateSale(sale);
    }

    public void deleteSale(int saleId) { saleDao.deleteSale(saleId); }

    private void validateSale(Sale sale) {
        if (sale.getQuantity() <= 0 || sale.getTotalPrice() < 0
                || sale.getDate() == null || sale.getCustomerId() <= 0 || sale.getBookId() <= 0) {
            throw new IllegalArgumentException("Quantity, date, customer ID, and book ID must be valid.");
        }
    }
}
