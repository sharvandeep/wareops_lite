package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.Bin;
import com.klu.wareops.util.HibernateUtil;

import java.util.List;

public class BinDao {

    // UC-CRUD-04: Create Bin Location
    public void saveBin(Bin bin) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(bin);
            tx.commit();
            System.out.println("Bin created successfully.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Error while creating bin.");
            e.printStackTrace();
        }
    }

    // Helper: List all bins
    public List<Bin> getAllBins() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Bin", Bin.class).list();
        }
    }
}
