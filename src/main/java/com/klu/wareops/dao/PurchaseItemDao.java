package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.PurchaseItem;
import com.klu.wareops.util.HibernateUtil;

import java.util.List;


public class PurchaseItemDao {

    // Save single purchase item (helper / optional use)
    public void savePurchaseItem(PurchaseItem item) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(item);
            tx.commit();
            System.out.println("Purchase item saved.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // List all purchase items
    public List<PurchaseItem> getAllPurchaseItems() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from PurchaseItem", PurchaseItem.class).list();
        }
    }
}
