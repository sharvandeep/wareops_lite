package com.klu.wareops.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.klu.wareops.entity.*;
import com.klu.wareops.util.HibernateUtil;

import java.time.LocalDate;
import java.util.List;

public class ReportDao {

    /* ===================== RPT-01 =====================
       Monthly Sales Revenue by Warehouse
    */
    public List<Object[]> monthlySalesRevenue(int month, int year) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = """
                select o.warehouseId, sum(i.qty * i.sellingPrice)
                from SalesOrder o, OrderItem i
                where o.orderId = i.orderId
                  and month(o.orderDate) = :m
                  and year(o.orderDate) = :y
                  and o.status <> 'CANCELLED'
                group by o.warehouseId
                order by sum(i.qty * i.sellingPrice) desc
            """;
            Query<Object[]> q = session.createQuery(hql, Object[].class);
            q.setParameter("m", month);
            q.setParameter("y", year);
            return q.list();
        }
    }

    /* ===================== RPT-02 =====================
       Top Selling Products by Quantity
    */
    public List<Object[]> topSellingProducts(int month, int year) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = """
                select i.productId, sum(i.qty)
                from SalesOrder o, OrderItem i
                where o.orderId = i.orderId
                  and month(o.orderDate) = :m
                  and year(o.orderDate) = :y
                  and o.status <> 'CANCELLED'
                group by i.productId
                order by sum(i.qty) desc
            """;
            Query<Object[]> q = session.createQuery(hql, Object[].class);
            q.setParameter("m", month);
            q.setParameter("y", year);
            return q.list();
        }
    }

    /* ===================== RPT-03 =====================
       Low Stock Alert
    */
    public List<Object[]> lowStockAlert(int warehouseId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = """
                select p.productId,
                       sum(case when l.movementType='IN' then l.qty else -l.qty end),
                       p.reorderLevel
                from Product p, StockLedger l
                where p.productId = l.productId
                  and l.warehouseId = :wid
                group by p.productId, p.reorderLevel
                having sum(case when l.movementType='IN' then l.qty else -l.qty end) < p.reorderLevel
            """;
            return session.createQuery(hql, Object[].class)
                          .setParameter("wid", warehouseId)
                          .list();
        }
    }

    /* ===================== RPT-04 =====================
       Supplier Spend (Monthly)
    */
    public List<Object[]> supplierSpend(int month, int year) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = """
                select r.supplierId, sum(pi.qty * pi.unitCost)
                from PurchaseReceipt r, PurchaseItem pi
                where r.receiptId = pi.receiptId
                  and month(r.receiptDate) = :m
                  and year(r.receiptDate) = :y
                group by r.supplierId
                order by sum(pi.qty * pi.unitCost) desc
            """;
            return session.createQuery(hql, Object[].class)
                          .setParameter("m", month)
                          .setParameter("y", year)
                          .list();
        }
    }

    /* ===================== RPT-05 =====================
       Inbound vs Outbound Movement
    */
    public List<Object[]> inboundOutbound(int warehouseId, LocalDate from, LocalDate to) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = """
                select l.movementDate,
                       sum(case when l.movementType='IN' then l.qty else 0 end),
                       sum(case when l.movementType='OUT' then l.qty else 0 end)
                from StockLedger l
                where l.warehouseId = :wid
                  and l.movementDate between :from and :to
                group by l.movementDate
                order by l.movementDate
            """;
            return session.createQuery(hql, Object[].class)
                          .setParameter("wid", warehouseId)
                          .setParameter("from", from)
                          .setParameter("to", to)
                          .list();
        }
    }

    /* ===================== RPT-06 =====================
       Late Deliveries
    */
    public List<Object[]> lateDeliveries(int warehouseId, LocalDate from, LocalDate to) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = """
                select d.dispatchId, d.orderId, o.promisedDate, d.deliveredDate, d.courier
                from Dispatch d, SalesOrder o
                where d.orderId = o.orderId
                  and d.warehouseId = :wid
                  and d.deliveredDate is not null
                  and d.deliveredDate > o.promisedDate
                  and d.dispatchDate between :from and :to
            """;
            return session.createQuery(hql, Object[].class)
                          .setParameter("wid", warehouseId)
                          .setParameter("from", from)
                          .setParameter("to", to)
                          .list();
        }
    }

    /* ===================== RPT-07 =====================
       Return Rate by Product
    */
    public List<Object[]> returnRate(int warehouseId, LocalDate from, LocalDate to) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = """
                select r.productId, sum(r.qty)
                from ReturnLog r
                where r.warehouseId = :wid
                  and r.returnDate between :from and :to
                group by r.productId
            """;
            return session.createQuery(hql, Object[].class)
                          .setParameter("wid", warehouseId)
                          .setParameter("from", from)
                          .setParameter("to", to)
                          .list();
        }
    }

    /* ===================== RPT-08 =====================
       Customer Revenue Ranking
    */
    public List<Object[]> customerRevenue(int month, int year) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = """
                select o.customerId, sum(i.qty * i.sellingPrice)
                from SalesOrder o, OrderItem i
                where o.orderId = i.orderId
                  and month(o.orderDate) = :m
                  and year(o.orderDate) = :y
                group by o.customerId
                order by sum(i.qty * i.sellingPrice) desc
            """;
            return session.createQuery(hql, Object[].class)
                          .setParameter("m", month)
                          .setParameter("y", year)
                          .list();
        }
    }

    /* ===================== RPT-09 =====================
       Customer Name + Revenue
    */
    public List<Object[]> readableCustomerRevenue(int month, int year) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = """
                select c.name, sum(i.qty * i.sellingPrice)
                from Customer c, SalesOrder o, OrderItem i
                where c.customerId = o.customerId
                  and o.orderId = i.orderId
                  and month(o.orderDate) = :m
                  and year(o.orderDate) = :y
                group by c.name
            """;
            return session.createQuery(hql, Object[].class)
                          .setParameter("m", month)
                          .setParameter("y", year)
                          .list();
        }
    }

    /* ===================== RPT-10 =====================
       Paged Order Listing
    */
    public List<SalesOrder> pagedOrders(int warehouseId, int pageNo, int pageSize) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<SalesOrder> q = session.createQuery(
                "from SalesOrder o where o.warehouseId = :wid order by o.orderDate desc",
                SalesOrder.class
            );
            q.setParameter("wid", warehouseId);
            q.setFirstResult((pageNo - 1) * pageSize);
            q.setMaxResults(pageSize);
            return q.list();
        }
    }

    /* ===================== RPT-11 =====================
       Bulk Close Old Returns
    */
    public int closeOldReturns(LocalDate cutoff) {
        Transaction tx;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            int count = session.createQuery(
                "update ReturnLog r set r.status='CLOSED' where r.status='OPEN' and r.returnDate < :c"
            ).setParameter("c", cutoff).executeUpdate();
            tx.commit();
            return count;
        }
    }

    /* ===================== RPT-12 =====================
       Delete Old Cancelled Orders
    */
    public int deleteOldCancelledOrders(LocalDate cutoff) {
        Transaction tx;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            int count = session.createQuery(
                "delete from SalesOrder o where o.status='CANCELLED' and o.orderDate < :c"
            ).setParameter("c", cutoff).executeUpdate();
            tx.commit();
            return count;
        }
    }
}
