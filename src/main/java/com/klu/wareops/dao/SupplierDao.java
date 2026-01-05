package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.Supplier;
import com.klu.wareops.util.HibernateUtil;

import java.util.List;

public class SupplierDao {

    // UC-CRUD-03: Register Supplier
    public void saveSupplier(Supplier supplier) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(supplier);
            tx.commit();
            System.out.println("Supplier registered successfully.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Error while saving supplier.");
            e.printStackTrace();
        }
    }

    // Helper: List all suppliers
    public List<Supplier> getAllSuppliers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Supplier", Supplier.class).list();
        }
    }
}
