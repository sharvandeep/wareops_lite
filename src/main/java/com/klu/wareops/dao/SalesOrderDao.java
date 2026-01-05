package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.SalesOrder;
import com.klu.wareops.entity.OrderItem;
import com.klu.wareops.util.HibernateUtil;

import java.util.List;

public class SalesOrderDao {

    // UC-CRUD-06: Create Sales Order
    public void createSalesOrder(SalesOrder order, List<OrderItem> items) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            // 1. Save order header
            session.save(order);

            // 2. Save order items
            for (OrderItem item : items) {
                item.setOrderId(order.getOrderId());
                session.save(item);
            }

            tx.commit();
            System.out.println("Sales order created successfully.");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Failed to create sales order.");
            e.printStackTrace();
        }
    }

    // Helper: list all sales orders
    public List<SalesOrder> getAllSalesOrders() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from SalesOrder", SalesOrder.class).list();
        }
    }
}
