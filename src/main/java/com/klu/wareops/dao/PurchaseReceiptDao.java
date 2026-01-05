package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.PurchaseReceipt;
import com.klu.wareops.entity.PurchaseItem;
import com.klu.wareops.entity.StockLedger;
import com.klu.wareops.util.HibernateUtil;

import java.time.LocalDate;
import java.util.List;

public class PurchaseReceiptDao {

    // UC-CRUD-05: Create Purchase Receipt (Inbound Stock)
    public void createPurchaseReceipt(PurchaseReceipt receipt,
                                      List<PurchaseItem> items) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            // 1. Save receipt header
            session.save(receipt);

            // 2. Save purchase items + stock ledger IN
            for (PurchaseItem item : items) {

                item.setReceiptId(receipt.getReceiptId());
                session.save(item);

                StockLedger ledger = new StockLedger();
                ledger.setWarehouseId(receipt.getWarehouseId());
                ledger.setProductId(item.getProductId());
                ledger.setMovementDate(LocalDate.now());
                ledger.setMovementType("IN");
                ledger.setQty(item.getQty());
                ledger.setRefType("RECEIPT");
                ledger.setRefId(receipt.getReceiptId());

                session.save(ledger);
            }

            tx.commit();
            System.out.println("Purchase receipt created successfully.");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Failed to create purchase receipt.");
            e.printStackTrace();
        }
    }
}
