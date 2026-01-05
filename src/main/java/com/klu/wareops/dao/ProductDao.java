package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.Product;
import com.klu.wareops.util.HibernateUtil;

import java.util.List;

public class ProductDao {

    // UC-CRUD-02: Register Product Master
    public void saveProduct(Product product) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(product);
            tx.commit();
            System.out.println("Product registered successfully.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Error while saving product.");
            e.printStackTrace();
        }
    }

    // UC-CRUD-10: Deactivate Product
    public void deactivateProduct(int productId) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Product product = session.get(Product.class, productId);

            if (product != null) {
                product.setStatus("INACTIVE");
                session.update(product);
                System.out.println("Product deactivated successfully.");
            } else {
                System.out.println("Product not found.");
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // Helper: List products
    public List<Product> getAllProducts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Product", Product.class).list();
        }
    }
}
