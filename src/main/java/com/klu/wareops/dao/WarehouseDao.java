package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.Warehouse;
import com.klu.wareops.util.HibernateUtil;

import java.util.List;

public class WarehouseDao {

    // UC-CRUD-01: Register Warehouse
    public void saveWarehouse(Warehouse warehouse) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(warehouse);
            tx.commit();
            System.out.println("Warehouse registered successfully.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Error while saving warehouse.");
            e.printStackTrace();
        }
    }

    // List all warehouses (helper)
    public List<Warehouse> getAllWarehouses() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Warehouse", Warehouse.class).list();
        }
    }
}
