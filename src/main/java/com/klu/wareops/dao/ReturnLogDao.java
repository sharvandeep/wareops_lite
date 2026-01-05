package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.ReturnLog;
import com.klu.wareops.entity.StockLedger;
import com.klu.wareops.util.HibernateUtil;

import java.time.LocalDate;

public class ReturnLogDao {

    // UC-CRUD-09: Process Return
    public void processReturn(ReturnLog returnLog) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            // 1. Save return log
            session.save(returnLog);

            // 2. Add stock back (IN)
            StockLedger ledger = new StockLedger();
            ledger.setWarehouseId(returnLog.getWarehouseId());
            ledger.setProductId(returnLog.getProductId());
            ledger.setMovementDate(LocalDate.now());
            ledger.setMovementType("IN");
            ledger.setQty(returnLog.getQty());
            ledger.setRefType("RETURN");
            ledger.setRefId(returnLog.getReturnId());

            session.save(ledger);

            tx.commit();
            System.out.println("Return processed successfully.");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Failed to process return.");
            e.printStackTrace();
        }
    }
}
