package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.OrderItem;
import com.klu.wareops.util.HibernateUtil;

import java.util.List;

public class OrderItemDao {

    // Save single order item (helper)
    public void saveOrderItem(OrderItem item) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(item);
            tx.commit();
            System.out.println("Order item saved.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // List all order items
    public List<OrderItem> getAllOrderItems() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from OrderItem", OrderItem.class).list();
        }
    }
}
