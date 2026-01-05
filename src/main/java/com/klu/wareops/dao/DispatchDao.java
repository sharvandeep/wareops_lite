package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.klu.wareops.entity.Dispatch;
import com.klu.wareops.entity.OrderItem;
import com.klu.wareops.entity.StockLedger;
import com.klu.wareops.entity.SalesOrder;
import com.klu.wareops.util.HibernateUtil;

import java.time.LocalDate;
import java.util.List;

public class DispatchDao {

    // UC-CRUD-07: Dispatch Shipment
    public void dispatchOrder(Dispatch dispatch, List<OrderItem> orderItems) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            // 1. Save dispatch record
            session.save(dispatch);

            // 2. Update sales order status
            SalesOrder order = session.get(SalesOrder.class, dispatch.getOrderId());
            if (order != null) {
                order.setStatus("DISPATCHED");
                session.update(order);
            }

            // 3. Stock OUT entries
            for (OrderItem item : orderItems) {
                StockLedger ledger = new StockLedger();
                ledger.setWarehouseId(dispatch.getWarehouseId());
                ledger.setProductId(item.getProductId());
                ledger.setMovementDate(LocalDate.now());
                ledger.setMovementType("OUT");
                ledger.setQty(item.getQty());
                ledger.setRefType("ORDER");
                ledger.setRefId(dispatch.getOrderId());

                session.save(ledger);
            }

            tx.commit();
            System.out.println("Order dispatched successfully.");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Dispatch failed.");
            e.printStackTrace();
        }
    }

    // UC-CRUD-08: Confirm Delivery
    public void confirmDelivery(int dispatchId) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Dispatch dispatch = session.get(Dispatch.class, dispatchId);
            if (dispatch != null) {
                dispatch.setDeliveredDate(LocalDate.now());
                dispatch.setStatus("DELIVERED");
                session.update(dispatch);
                System.out.println("Delivery confirmed.");
            } else {
                System.out.println("Dispatch not found.");
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }
}
