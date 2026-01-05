package com.klu.wareops.app;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.klu.wareops.dao.*;
import com.klu.wareops.entity.*;
import com.klu.wareops.util.HibernateUtil;

import com.klu.wareops.dao.ReportDao;

public class App {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        WarehouseDao warehouseDao = new WarehouseDao();
        ProductDao productDao = new ProductDao();
        SupplierDao supplierDao = new SupplierDao();
        BinDao binDao = new BinDao();
        PurchaseReceiptDao purchaseReceiptDao = new PurchaseReceiptDao();
        SalesOrderDao salesOrderDao = new SalesOrderDao();
        DispatchDao dispatchDao = new DispatchDao();
        ReturnLogDao returnLogDao = new ReturnLogDao();
        
        ReportDao reportDao = new ReportDao();


        while (true) {
        	System.out.println("\n===== WAREOPS LITE MENU =====");
        	System.out.println("1. Register Warehouse");
        	System.out.println("2. Register Product");
        	System.out.println("3. Register Supplier");
        	System.out.println("4. Create Bin");
        	System.out.println("5. Create Purchase Receipt");
        	System.out.println("6. Create Sales Order");
        	System.out.println("7. Dispatch Order");
        	System.out.println("8. Confirm Delivery");
        	System.out.println("9. Process Return");
        	System.out.println("10. Deactivate Product");

        	System.out.println("\n--- REPORTS ---");
        	System.out.println("11. Monthly Sales Revenue by Warehouse");
        	System.out.println("12. Top Selling Products (Month)");
        	System.out.println("13. Low Stock Alert");
        	System.out.println("14. Supplier Spend (Month)");
        	System.out.println("15. Inbound vs Outbound Movement");
        	System.out.println("16. Late Deliveries");
        	System.out.println("17. Return Rate by Product");
        	System.out.println("18. Customer Revenue Ranking");
        	System.out.println("19. Readable Customer Revenue");
        	System.out.println("20. Paged Order Listing");
        	System.out.println("21. Close Old Returns");
        	System.out.println("22. Delete Old Cancelled Orders");

        	System.out.println("0. Exit");
        	System.out.print("Enter choice: ");


            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1: { // Warehouse
                    Warehouse w = new Warehouse();
                    System.out.print("Name: ");
                    w.setName(sc.nextLine());
                    System.out.print("City: ");
                    w.setCity(sc.nextLine());
                    System.out.print("Status: ");
                    w.setStatus(sc.nextLine());
                    warehouseDao.saveWarehouse(w);
                    break;
                }

                case 2: { // Product
                    Product p = new Product();
                    System.out.print("SKU: ");
                    p.setSku(sc.nextLine());
                    System.out.print("Name: ");
                    p.setName(sc.nextLine());
                    System.out.print("Category: ");
                    p.setCategory(sc.nextLine());
                    System.out.print("Unit Price: ");
                    p.setUnitPrice(sc.nextDouble());
                    System.out.print("Reorder Level: ");
                    p.setReorderLevel(sc.nextInt());
                    sc.nextLine();
                    System.out.print("Status: ");
                    p.setStatus(sc.nextLine());
                    productDao.saveProduct(p);
                    break;
                }

                case 3: { // Supplier
                    Supplier s = new Supplier();
                    System.out.print("Name: ");
                    s.setName(sc.nextLine());
                    System.out.print("GST Number: ");
                    s.setGstNumber(sc.nextLine());
                    System.out.print("Phone: ");
                    s.setPhone(sc.nextLine());
                    System.out.print("City: ");
                    s.setCity(sc.nextLine());
                    System.out.print("Status: ");
                    s.setStatus(sc.nextLine());
                    supplierDao.saveSupplier(s);
                    break;
                }

                case 4: { // Bin
                    Bin b = new Bin();
                    System.out.print("Warehouse ID: ");
                    b.setWarehouseId(sc.nextInt());
                    sc.nextLine();
                    System.out.print("Code: ");
                    b.setCode(sc.nextLine());
                    System.out.print("Zone: ");
                    b.setZone(sc.nextLine());
                    System.out.print("Capacity: ");
                    b.setCapacity(sc.nextInt());
                    sc.nextLine();
                    System.out.print("Status: ");
                    b.setStatus(sc.nextLine());
                    binDao.saveBin(b);
                    break;
                }

                case 5: { // Purchase Receipt
                    PurchaseReceipt r = new PurchaseReceipt();
                    System.out.print("Warehouse ID: ");
                    r.setWarehouseId(sc.nextInt());
                    System.out.print("Supplier ID: ");
                    r.setSupplierId(sc.nextInt());
                    sc.nextLine();
                    r.setReceiptDate(LocalDate.now());
                    System.out.print("Invoice No: ");
                    r.setInvoiceNo(sc.nextLine());
                    System.out.print("Total Amount: ");
                    r.setTotalAmount(sc.nextDouble());

                    List<PurchaseItem> items = new ArrayList<>();
                    System.out.print("Number of items: ");
                    int n = sc.nextInt();

                    for (int i = 0; i < n; i++) {
                        PurchaseItem pi = new PurchaseItem();
                        System.out.print("Product ID: ");
                        pi.setProductId(sc.nextInt());
                        System.out.print("Quantity: ");
                        pi.setQty(sc.nextInt());
                        System.out.print("Unit Cost: ");
                        pi.setUnitCost(sc.nextDouble());
                        items.add(pi);
                    }

                    purchaseReceiptDao.createPurchaseReceipt(r, items);
                    break;
                }

                case 6: { // Sales Order
                    SalesOrder o = new SalesOrder();
                    System.out.print("Warehouse ID: ");
                    o.setWarehouseId(sc.nextInt());
                    System.out.print("Customer ID: ");
                    o.setCustomerId(sc.nextInt());
                    sc.nextLine();
                    o.setOrderDate(LocalDate.now());
                    o.setPromisedDate(LocalDate.now().plusDays(5));
                    o.setStatus("NEW");

                    List<OrderItem> items = new ArrayList<>();
                    System.out.print("Number of items: ");
                    int n = sc.nextInt();

                    for (int i = 0; i < n; i++) {
                        OrderItem oi = new OrderItem();
                        System.out.print("Product ID: ");
                        oi.setProductId(sc.nextInt());
                        System.out.print("Quantity: ");
                        oi.setQty(sc.nextInt());
                        System.out.print("Selling Price: ");
                        oi.setSellingPrice(sc.nextDouble());
                        items.add(oi);
                    }

                    salesOrderDao.createSalesOrder(o, items);
                    break;
                }

                case 7: { // Dispatch
                    Dispatch d = new Dispatch();
                    System.out.print("Warehouse ID: ");
                    d.setWarehouseId(sc.nextInt());
                    System.out.print("Order ID: ");
                    d.setOrderId(sc.nextInt());
                    sc.nextLine();
                    d.setDispatchDate(LocalDate.now());
                    System.out.print("Courier: ");
                    d.setCourier(sc.nextLine());
                    System.out.print("Tracking No: ");
                    d.setTrackingNo(sc.nextLine());
                    d.setStatus("IN_TRANSIT");

                    // NOTE: order items should be fetched in real app
                    dispatchDao.dispatchOrder(d, new ArrayList<>());
                    break;
                }

                case 8: { // Confirm delivery
                    System.out.print("Dispatch ID: ");
                    int did = sc.nextInt();
                    dispatchDao.confirmDelivery(did);
                    break;
                }

                case 9: { // Return
                    ReturnLog rl = new ReturnLog();
                    System.out.print("Warehouse ID: ");
                    rl.setWarehouseId(sc.nextInt());
                    System.out.print("Order ID: ");
                    rl.setOrderId(sc.nextInt());
                    System.out.print("Product ID: ");
                    rl.setProductId(sc.nextInt());
                    rl.setReturnDate(LocalDate.now());
                    System.out.print("Quantity: ");
                    rl.setQty(sc.nextInt());
                    sc.nextLine();
                    System.out.print("Reason: ");
                    rl.setReason(sc.nextLine());
                    System.out.print("Refund Amount: ");
                    rl.setRefundAmount(sc.nextDouble());
                    rl.setStatus("OPEN");

                    returnLogDao.processReturn(rl);
                    break;
                }

                case 10: { // Deactivate Product
                    System.out.print("Product ID: ");
                    int pid = sc.nextInt();
                    productDao.deactivateProduct(pid);
                    break;
                }
                case 11: {
                    System.out.print("Month (1-12): ");
                    int m = sc.nextInt();
                    System.out.print("Year: ");
                    int y = sc.nextInt();

                    reportDao.monthlySalesRevenue(m, y)
                        .forEach(r -> System.out.println(
                            "Warehouse " + r[0] + " | Revenue = " + r[1]
                        ));
                    break;
                }
                case 12: {
                    System.out.print("Month: ");
                    int m = sc.nextInt();
                    System.out.print("Year: ");
                    int y = sc.nextInt();

                    reportDao.topSellingProducts(m, y)
                        .forEach(r -> System.out.println(
                            "Product " + r[0] + " | Qty = " + r[1]
                        ));
                    break;
                }
                case 13: {
                    System.out.print("Warehouse ID: ");
                    int wid = sc.nextInt();

                    reportDao.lowStockAlert(wid)
                        .forEach(r -> System.out.println(
                            "Product " + r[0] +
                            " | Stock = " + r[1] +
                            " | Reorder Level = " + r[2]
                        ));
                    break;
                }
                case 14: {
                    System.out.print("Month: ");
                    int m = sc.nextInt();
                    System.out.print("Year: ");
                    int y = sc.nextInt();

                    reportDao.supplierSpend(m, y)
                        .forEach(r -> System.out.println(
                            "Supplier " + r[0] + " | Spend = " + r[1]
                        ));
                    break;
                }
                case 15: {
                    System.out.print("Warehouse ID: ");
                    int wid = sc.nextInt();
                    sc.nextLine();
                    System.out.print("From date (yyyy-mm-dd): ");
                    LocalDate from = LocalDate.parse(sc.nextLine());
                    System.out.print("To date (yyyy-mm-dd): ");
                    LocalDate to = LocalDate.parse(sc.nextLine());

                    reportDao.inboundOutbound(wid, from, to)
                        .forEach(r -> System.out.println(
                            r[0] + " | IN=" + r[1] + " | OUT=" + r[2]
                        ));
                    break;
                }
                case 16: {
                    System.out.print("Warehouse ID: ");
                    int wid = sc.nextInt();
                    sc.nextLine();
                    System.out.print("From date (yyyy-mm-dd): ");
                    LocalDate from = LocalDate.parse(sc.nextLine());
                    System.out.print("To date (yyyy-mm-dd): ");
                    LocalDate to = LocalDate.parse(sc.nextLine());

                    reportDao.lateDeliveries(wid, from, to)
                        .forEach(r -> System.out.println(
                            "Dispatch " + r[0] +
                            " | Order " + r[1] +
                            " | Promised " + r[2] +
                            " | Delivered " + r[3]
                        ));
                    break;
                }
                case 17: {
                    System.out.print("Warehouse ID: ");
                    int wid = sc.nextInt();
                    sc.nextLine();
                    System.out.print("From date: ");
                    LocalDate from = LocalDate.parse(sc.nextLine());
                    System.out.print("To date: ");
                    LocalDate to = LocalDate.parse(sc.nextLine());

                    reportDao.returnRate(wid, from, to)
                        .forEach(r -> System.out.println(
                            "Product " + r[0] + " | Returned Qty = " + r[1]
                        ));
                    break;
                }
                case 18: {
                    System.out.print("Month: ");
                    int m = sc.nextInt();
                    System.out.print("Year: ");
                    int y = sc.nextInt();

                    reportDao.customerRevenue(m, y)
                        .forEach(r -> System.out.println(
                            "Customer " + r[0] + " | Revenue = " + r[1]
                        ));
                    break;
                }
                case 19: {
                    System.out.print("Month: ");
                    int m = sc.nextInt();
                    System.out.print("Year: ");
                    int y = sc.nextInt();

                    reportDao.readableCustomerRevenue(m, y)
                        .forEach(r -> System.out.println(
                            "Customer " + r[0] + " | Revenue = " + r[1]
                        ));
                    break;
                }
                case 20: {
                    System.out.print("Warehouse ID: ");
                    int wid = sc.nextInt();
                    System.out.print("Page No: ");
                    int p = sc.nextInt();
                    System.out.print("Page Size: ");
                    int s = sc.nextInt();

                    reportDao.pagedOrders(wid, p, s)
                        .forEach(o -> System.out.println(
                            "Order " + o.getOrderId() + " | Date " + o.getOrderDate()
                        ));
                    break;
                }
                case 21: {
                    sc.nextLine();
                    System.out.print("Cutoff date (yyyy-mm-dd): ");
                    LocalDate d = LocalDate.parse(sc.nextLine());
                    int count = reportDao.closeOldReturns(d);
                    System.out.println("Closed returns: " + count);
                    break;
                }
                case 22: {
                    sc.nextLine();
                    System.out.print("Cutoff date (yyyy-mm-dd): ");
                    LocalDate d = LocalDate.parse(sc.nextLine());
                    int count = reportDao.deleteOldCancelledOrders(d);
                    System.out.println("Deleted orders: " + count);
                    break;
                }












                case 0:
                    HibernateUtil.shutdown();
                    System.out.println("Exiting WareOps Lite.");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
