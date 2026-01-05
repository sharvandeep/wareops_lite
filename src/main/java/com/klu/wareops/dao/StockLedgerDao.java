package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.StockLedger;
import com.klu.wareops.util.HibernateUtil;

import java.util.List;

public class StockLedgerDao {

    // Save stock ledger entry
    public void saveLedger(StockLedger ledger) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(ledger);
            tx.commit();
            System.out.println("Stock ledger updated.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // List all ledger entries
    public List<StockLedger> getAllLedgerEntries() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from StockLedger", StockLedger.class).list();
        }
    }
}
