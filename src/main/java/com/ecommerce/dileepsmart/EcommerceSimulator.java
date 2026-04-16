package com.ecommerce.dileepsmart;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import com.ecommerce.dileepsmart.analytics.InventoryAnalytics;
import com.ecommerce.dileepsmart.analytics.OrderAnalytics;
import com.ecommerce.dileepsmart.analytics.ProductAnalytics;
import com.ecommerce.dileepsmart.analytics.SalesReport;
import com.ecommerce.dileepsmart.analytics.SalesReportCollector;
import com.ecommerce.dileepsmart.concurrency.FlashSaleManager;
import com.ecommerce.dileepsmart.concurrency.InventoryManager;
import com.ecommerce.dileepsmart.concurrency.OrderCounter;
import com.ecommerce.dileepsmart.concurrency.OrderProcessingService;
import com.ecommerce.dileepsmart.concurrency.ScheduledTaskManager;
import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.enums.OrderStatus;
import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;
import com.ecommerce.dileepsmart.models.User;
import com.ecommerce.dileepsmart.repositories.OrderRepository;
import com.ecommerce.dileepsmart.repositories.ProductRepository;
import com.ecommerce.dileepsmart.repositories.UserRepository;
import com.ecommerce.dileepsmart.util.DataPersistence;

public class EcommerceSimulator {

    private static ProductRepository productRepo = new ProductRepository();
    private static UserRepository userRepo = new UserRepository();
    private static OrderRepository orderRepo = new OrderRepository();
    private static OrderCounter orderCounter = new OrderCounter();

    public static void main(String[] args) throws Exception {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║     E-COMMERCE SIMULATOR — CHECKPOINT       ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        // Step 1: Seed data
        seedData();

        // Step 2: Start scheduled tasks
        InventoryManager inventoryManager = new InventoryManager(productRepo);
        ScheduledTaskManager scheduler = new ScheduledTaskManager(inventoryManager, orderCounter, productRepo);
        scheduler.startAll();
        Thread.sleep(2000); // Let scheduled tasks run briefly

        // Step 3: Flash sale simulation
        simulateFlashSale();

        // Step 4: Async order processing
        processOrdersAsync(inventoryManager);

        // Step 5: Analytics report
        printAnalyticsReport();

        // Step 6: Serialization
        testSerialization();

        // Step 7: Final summary
        printFinalSummary();

        // Cleanup
        scheduler.shutdown();
        System.out.println("\n[Simulator] Complete!");
    }

    // ═══════════════════════════════════════════
    // Step 1: Seed 50 products and 20 users
    // ═══════════════════════════════════════════
    private static void seedData() {
        System.out.println("=== Step 1: Seeding Data ===");

        String[][] productData = {
            {"Laptop", "Gaming laptop", "999.99", "50", "ELECTRONICS"},
            {"Phone", "Smartphone", "599.99", "100", "ELECTRONICS"},
            {"Tablet", "10 inch", "399.99", "75", "ELECTRONICS"},
            {"Headphones", "Wireless", "149.99", "200", "ELECTRONICS"},
            {"Monitor", "4K Display", "449.99", "30", "ELECTRONICS"},
            {"Keyboard", "Mechanical", "89.99", "150", "ELECTRONICS"},
            {"Mouse", "Gaming mouse", "49.99", "300", "ELECTRONICS"},
            {"Webcam", "HD Camera", "79.99", "80", "ELECTRONICS"},
            {"Speaker", "Bluetooth", "129.99", "60", "ELECTRONICS"},
            {"Charger", "Fast charge", "29.99", "500", "ELECTRONICS"},
            {"Java Book", "Learn Java", "49.99", "100", "BOOKS"},
            {"Spring Book", "Spring Boot", "54.99", "80", "BOOKS"},
            {"Python Book", "Learn Python", "44.99", "90", "BOOKS"},
            {"SQL Book", "Database design", "39.99", "70", "BOOKS"},
            {"AWS Book", "Cloud computing", "59.99", "60", "BOOKS"},
            {"Docker Book", "Containers", "42.99", "55", "BOOKS"},
            {"K8s Book", "Kubernetes", "47.99", "45", "BOOKS"},
            {"Design Patterns", "GoF patterns", "52.99", "40", "BOOKS"},
            {"Clean Code", "Robert Martin", "46.99", "85", "BOOKS"},
            {"Algorithms", "CLRS", "64.99", "35", "BOOKS"},
            {"T-Shirt", "Cotton tee", "19.99", "500", "CLOTHING"},
            {"Jeans", "Slim fit", "49.99", "200", "CLOTHING"},
            {"Jacket", "Winter jacket", "89.99", "100", "CLOTHING"},
            {"Sneakers", "Running shoes", "79.99", "150", "CLOTHING"},
            {"Cap", "Baseball cap", "14.99", "300", "CLOTHING"},
            {"Socks", "Pack of 6", "12.99", "400", "CLOTHING"},
            {"Hoodie", "Pullover", "39.99", "120", "CLOTHING"},
            {"Shorts", "Casual", "24.99", "250", "CLOTHING"},
            {"Belt", "Leather belt", "29.99", "180", "CLOTHING"},
            {"Scarf", "Wool scarf", "19.99", "90", "CLOTHING"},
            {"Pizza", "Frozen pizza", "9.99", "200", "FOOD"},
            {"Pasta", "Italian pasta", "4.99", "300", "FOOD"},
            {"Rice", "Basmati rice", "7.99", "250", "FOOD"},
            {"Bread", "Whole wheat", "3.99", "400", "FOOD"},
            {"Milk", "Full cream", "2.99", "500", "FOOD"},
            {"Cheese", "Cheddar", "5.99", "150", "FOOD"},
            {"Butter", "Salted butter", "4.49", "200", "FOOD"},
            {"Eggs", "Pack of 12", "3.49", "350", "FOOD"},
            {"Juice", "Orange juice", "4.99", "180", "FOOD"},
            {"Coffee", "Ground coffee", "8.99", "120", "FOOD"},
            {"Vitamin C", "Supplements", "14.99", "5", "FOOD"},
            {"Protein Bar", "Energy bar", "2.99", "8", "FOOD"},
            {"Green Tea", "Organic", "6.99", "3", "FOOD"},
            {"Honey", "Raw honey", "9.99", "7", "FOOD"},
            {"Olive Oil", "Extra virgin", "11.99", "4", "FOOD"},
            {"Almonds", "Roasted", "8.99", "6", "FOOD"},
            {"Oats", "Rolled oats", "5.99", "9", "FOOD"},
            {"Yogurt", "Greek yogurt", "3.99", "2", "FOOD"},
            {"Granola", "Crunchy", "7.99", "1", "FOOD"},
            {"Cereal", "Whole grain", "4.99", "150", "FOOD"},
        };

        for (String[] data : productData) {
            Category category = Category.valueOf(data[4]);
            Product product = new Product(data[0], data[1], new BigDecimal(data[2]),
                    Integer.parseInt(data[3]), category);
            productRepo.save(product);
        }

        Role[] roles = {Role.CUSTOMER, Role.CUSTOMER, Role.CUSTOMER, Role.SELLER, Role.ADMIN};
        for (int i = 1; i <= 20; i++) {
            Role role = roles[i % roles.length];
            User user = new User("user" + i, "user" + i + "@example.com", "pass" + i, role);
            userRepo.save(user);
        }

        System.out.println("Seeded " + productRepo.count() + " products and " + userRepo.count() + " users\n");
    }

    // ═══════════════════════════════════════════
    // Step 3: Flash sale — 200 threads, 100 items
    // ═══════════════════════════════════════════
    private static void simulateFlashSale() throws InterruptedException {
        System.out.println("=== Step 3: Flash Sale Simulation ===");

        FlashSaleManager flashSale = new FlashSaleManager(100,
                () -> System.out.println("[FlashSale] Batch of 10 processed!"));

        // Simulate 3 services initializing
        new Thread(() -> { sleep(100); flashSale.serviceReady("InventoryService"); }).start();
        new Thread(() -> { sleep(200); flashSale.serviceReady("PricingService"); }).start();
        new Thread(() -> { sleep(150); flashSale.serviceReady("NotificationService"); }).start();

        flashSale.waitForServicesReady();

        // 200 threads trying to buy
        long startTime = System.currentTimeMillis();
        List<Thread> buyers = new ArrayList<>();
        int[] successCount = {0};
        int[] failCount = {0};

        for (int i = 0; i < 200; i++) {
            final int userId = i;
            Thread t = new Thread(() -> {
                boolean success = flashSale.attemptPurchase("buyer-" + userId);
                synchronized (successCount) {
                    if (success) successCount[0]++;
                    else failCount[0]++;
                }
            });
            buyers.add(t);
            t.start();
        }

        for (Thread t : buyers) {
            t.join();
        }

        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("\n[FlashSale] Results:");
        System.out.println("  Successful purchases: " + successCount[0]);
        System.out.println("  Failed (sold out): " + failCount[0]);
        System.out.println("  Remaining stock: " + flashSale.getRemainingStock());
        System.out.println("  Time: " + elapsed + "ms\n");
    }

    // ═══════════════════════════════════════════
    // Step 4: Async order processing pipeline
    // ═══════════════════════════════════════════
    private static void processOrdersAsync(InventoryManager inventoryManager) throws Exception {
        System.out.println("=== Step 4: Async Order Processing ===");

        OrderProcessingService processingService = new OrderProcessingService(inventoryManager, orderCounter);
        List<Product> allProducts = productRepo.findAll();
        List<Order> orders = new ArrayList<>();

        // Create 50 orders with random products
        for (int i = 0; i < 50; i++) {
            Product product = allProducts.get(i % allProducts.size());
            Role role = (i % 5 == 0) ? Role.ADMIN : Role.CUSTOMER;
            Order order = new Order.Builder((long) (i % 20 + 1))
                    .userRole(role)
                    .items(Arrays.asList(new CartItem(product, 1)))
                    .shippingAddress("Address " + i)
                    .build();
            orders.add(order);
            orderRepo.save(order);
        }

        long startTime = System.currentTimeMillis();

        // Process all 50 orders in parallel using allOf
        CompletableFuture<Void> allDone = processingService.processAllOrders(orders);
        allDone.join(); // Wait for all to complete

        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("\n[Pipeline] Results:");
        System.out.println("  Orders submitted: 50");
        System.out.println("  Orders processed: " + orderCounter.getCount());
        System.out.println("  Total time: " + elapsed + "ms");
        System.out.println("  Avg time per order: " + (elapsed / 50) + "ms\n");

        processingService.shutdown();
    }

    // ═══════════════════════════════════════════
    // Step 5: Analytics report using streams
    // ═══════════════════════════════════════════
    private static void printAnalyticsReport() {
        System.out.println("=== Step 5: Analytics Report ===");

        List<Product> products = productRepo.findAll();
        List<Order> orders = orderRepo.findAll();

        // Product Analytics
        ProductAnalytics productAnalytics = new ProductAnalytics();
        System.out.println("\n--- Category Distribution ---");
        Map<Category, Long> catDist = productAnalytics.categoryDistribution(products);
        catDist.forEach((cat, count) -> System.out.println("  " + cat + ": " + count));

        System.out.println("\n--- Price Histogram ---");
        Map<String, Long> priceHist = productAnalytics.priceHistogram(products);
        priceHist.forEach((bucket, count) -> System.out.println("  " + bucket + ": " + count));

        System.out.println("\n--- Top 5 Products by Sales ---");
        Map<Long, Integer> topProducts = productAnalytics.topNProductsBySales(orders, 5);
        topProducts.forEach((id, qty) -> {
            String name = productRepo.findById(id).map(Product::getName).orElse("Unknown");
            System.out.println("  " + name + ": " + qty + " sold");
        });

        // Order Analytics
        OrderAnalytics orderAnalytics = new OrderAnalytics();
        System.out.println("\n--- Revenue per Category ---");
        Map<Category, BigDecimal> revenue = orderAnalytics.revenuePerCategory(orders);
        revenue.forEach((cat, rev) -> System.out.println("  " + cat + ": $" + rev));

        System.out.println("\n--- Order Status Distribution ---");
        Map<Boolean, Map<OrderStatus, Long>> statusDist = orderAnalytics.orderStatusDistribution(orders);
        statusDist.forEach((completed, statuses) -> {
            System.out.println("  " + (completed ? "Completed" : "In Progress") + ":");
            statuses.forEach((status, count) -> System.out.println("    " + status + ": " + count));
        });

        // Inventory Analytics
        InventoryAnalytics inventoryAnalytics = new InventoryAnalytics();
        System.out.println("\n--- Total Inventory Value ---");
        BigDecimal totalValue = inventoryAnalytics.totalInventoryValue(products);
        System.out.println("  $" + totalValue);

        System.out.println("\n--- Low Stock Alerts (< 10) ---");
        List<Product> lowStock = inventoryAnalytics.lowStockAlerts(products, 10);
        lowStock.forEach(p -> System.out.println("  " + p.getName() + ": " + p.getStock() + " remaining"));

        // Custom Collector — Sales Report
        System.out.println("\n--- Sales Report (Custom Collector) ---");
        SalesReport report = orders.stream().collect(new SalesReportCollector());
        System.out.println("  Total Revenue: $" + report.getTotalRevenue());
        System.out.println("  Order Count: " + report.getOrderCount());
        System.out.println("  Avg Order Value: $" + report.getAverageOrderValue());
        System.out.println();
    }

    // ═══════════════════════════════════════════
    // Step 6: Serialization
    // ═══════════════════════════════════════════
    private static void testSerialization() throws Exception {
        System.out.println("=== Step 6: Serialization ===");

        String productFile = "products.ser";
        String userFile = "users.ser";

        // Serialize
        List<Product> products = productRepo.findAll();
        List<User> users = userRepo.findAll();
        DataPersistence.serialize(products, productFile);
        DataPersistence.serialize(users, userFile);
        System.out.println("Serialized " + products.size() + " products and " + users.size() + " users");

        // Deserialize
        List<Product> loadedProducts = DataPersistence.deserialize(productFile);
        List<User> loadedUsers = DataPersistence.deserialize(userFile);
        System.out.println("Deserialized " + loadedProducts.size() + " products and " + loadedUsers.size() + " users");

        // Verify
        System.out.println("Products match: " + (products.size() == loadedProducts.size()));
        System.out.println("Users match: " + (users.size() == loadedUsers.size()));

        // Verify transient password
        boolean passwordNull = loadedUsers.stream().allMatch(u -> u.getPassword() == null);
        System.out.println("Passwords null after deserialization (transient): " + passwordNull);

        // Cleanup
        new java.io.File(productFile).delete();
        new java.io.File(userFile).delete();
        System.out.println();
    }

    // ═══════════════════════════════════════════
    // Step 7: Final summary
    // ═══════════════════════════════════════════
    private static void printFinalSummary() {
        System.out.println("=== Step 7: Final Summary ===");
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║  Products in store:  " + padRight(String.valueOf(productRepo.count()), 24) + "║");
        System.out.println("║  Users registered:   " + padRight(String.valueOf(userRepo.count()), 24) + "║");
        System.out.println("║  Orders placed:      " + padRight(String.valueOf(orderRepo.count()), 24) + "║");
        System.out.println("║  Orders processed:   " + padRight(String.valueOf(orderCounter.getCount()), 24) + "║");
        System.out.println("╚══════════════════════════════════════════════╝");
    }

    private static String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
