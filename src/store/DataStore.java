package store;

import dao.OrderDAO;
import dao.ProductDAO;
import dao.UserDAO;
import db.DBConnection;
import db.DBInitializer;
import model.Admin;
import model.Order;
import model.Product;
import model.User;
import utility.AppLog;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Shared shop data backed by MySQL via JDBC DAOs, with in-memory collections
 * for fast lookup and safe fallback if the database is unavailable.
 */
public class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    private int nextUserId = 1;
    private boolean jdbcEnabled = false;

    private final UserDAO userDAO = new UserDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    private final Map<String, User> usersByUsername = new HashMap<String, User>();
    private final Map<String, Product> productsById = new LinkedHashMap<String, Product>();
    private final List<Order> orders = new ArrayList<Order>();
    private final Map<Integer, LinkedList<Order>> ordersByUser = new HashMap<Integer, LinkedList<Order>>();
    private final Object inventoryLock = new Object();

    private DataStore() {
        initStore();
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    private void initStore() {
        if (DBConnection.isDriverLoaded()) {
            try {
                DBInitializer.initializeSchemaAndSeed();
                loadFromDatabase();
                jdbcEnabled = true;
                AppLog.info("JDBC connected to MySQL database.");
                System.out.println("[JDBC] Connected to MySQL (" + DBConnection.getUrl() + ")");
                return;
            } catch (SQLException e) {
                System.err.println("[JDBC] Could not connect to MySQL (" + e.getMessage() + ").");
                System.err.println("[JDBC] Check MySQL service and db.properties. Falling back to in-memory mode.");
                AppLog.info("JDBC fallback to in-memory: " + e.getMessage());
            }
        }
        seed();
    }

    private void loadFromDatabase() throws SQLException {
        usersByUsername.clear();
        productsById.clear();
        orders.clear();
        ordersByUser.clear();

        int maxId = 0;
        for (User u : userDAO.findAll()) {
            usersByUsername.put(u.getUsername(), u);
            if (u.getUserId() > maxId) {
                maxId = u.getUserId();
            }
        }
        nextUserId = maxId + 1;

        for (Product p : productDAO.findAll()) {
            addProductInMemory(p);
        }

        List<Order> dbOrders = orderDAO.findAll();
        for (Order o : dbOrders) {
            orders.add(o);
            LinkedList<Order> history = ordersByUser.get(Integer.valueOf(o.getUserId()));
            if (history == null) {
                history = new LinkedList<Order>();
                ordersByUser.put(Integer.valueOf(o.getUserId()), history);
            }
            history.add(o); // already ordered DESC by order_date
        }
    }

    public boolean isJdbcEnabled() {
        return jdbcEnabled;
    }

    public Object getInventoryLock() {
        return inventoryLock;
    }

    public synchronized User findUser(String username) {
        return usersByUsername.get(username);
    }

    public synchronized boolean usernameExists(String username) {
        return usersByUsername.containsKey(username);
    }

    public synchronized int nextUserId() {
        return nextUserId++;
    }

    public synchronized void saveUser(User user) {
        if (jdbcEnabled) {
            try {
                userDAO.insert(user);
            } catch (SQLException e) {
                AppLog.info("JDBC saveUser failed: " + e.getMessage());
            }
        }
        usersByUsername.put(user.getUsername(), user);
    }

    public Map<String, Product> getProductsById() {
        return productsById;
    }

    public synchronized void saveProduct(Product product) {
        if (jdbcEnabled) {
            try {
                productDAO.insert(product);
            } catch (SQLException e) {
                AppLog.info("JDBC saveProduct failed: " + e.getMessage());
            }
        }
        addProductInMemory(product);
    }

    public synchronized void updateProduct(Product product) {
        if (jdbcEnabled) {
            try {
                productDAO.update(product);
            } catch (SQLException e) {
                AppLog.info("JDBC updateProduct failed: " + e.getMessage());
            }
        }
        addProductInMemory(product);
    }

    public synchronized void updateProductStock(String productId, int newStock) {
        if (jdbcEnabled) {
            try {
                productDAO.updateStock(productId, newStock);
            } catch (SQLException e) {
                AppLog.info("JDBC updateProductStock failed: " + e.getMessage());
            }
        }
    }

    public synchronized void deleteProduct(String productId) {
        if (jdbcEnabled) {
            try {
                productDAO.deleteById(productId);
            } catch (SQLException e) {
                AppLog.info("JDBC deleteProduct failed: " + e.getMessage());
            }
        }
        productsById.remove(productId);
    }

    public synchronized void saveOrder(Order order) {
        if (jdbcEnabled) {
            try {
                orderDAO.insertOrder(order);
            } catch (SQLException e) {
                AppLog.info("JDBC saveOrder failed: " + e.getMessage());
            }
        }
        orders.add(order);
        LinkedList<Order> history = ordersByUser.get(Integer.valueOf(order.getUserId()));
        if (history == null) {
            history = new LinkedList<Order>();
            ordersByUser.put(Integer.valueOf(order.getUserId()), history);
        }
        history.addFirst(order); // newest first
    }

    public synchronized List<Order> getAllOrders() {
        return new ArrayList<Order>(orders);
    }

    public synchronized LinkedList<Order> getHistory(int userId) {
        LinkedList<Order> history = ordersByUser.get(Integer.valueOf(userId));
        if (history == null) {
            return new LinkedList<Order>();
        }
        return new LinkedList<Order>(history);
    }

    private void seed() {
        Admin admin = new Admin(nextUserId(), "admin", "admin123",
                "Store Administrator", "admin@scanqwik.local", "9999999999");
        usersByUsername.put(admin.getUsername(), admin);

        addProductInMemory(new Product("8901001", "Amul Milk 500ml", "Dairy", 28.00, 40, "Toned milk"));
        addProductInMemory(new Product("8901002", "Brown Bread", "Bakery", 45.00, 25, "Whole wheat loaf"));
        addProductInMemory(new Product("8901003", "Tata Salt 1kg", "Grocery", 28.00, 50, "Iodised salt"));
        addProductInMemory(new Product("8901004", "Surf Excel 1kg", "Household", 210.00, 20, "Detergent powder"));
        addProductInMemory(new Product("8901005", "Colgate 200g", "Personal Care", 95.00, 30, "Toothpaste"));
        addProductInMemory(new Product("8901006", "Good Day Biscuits", "Snacks", 40.00, 60, "Butter cookies"));
        addProductInMemory(new Product("8901007", "Fortune Oil 1L", "Grocery", 145.00, 18, "Sunflower oil"));
        addProductInMemory(new Product("8901008", "Maggi Noodles", "Snacks", 14.00, 80, "Masala pack"));
        addProductInMemory(new Product("8901009", "Rice 5kg", "Grocery", 320.00, 15, "Sonamasuri"));
        addProductInMemory(new Product("8901010", "Mineral Water 1L", "Beverages", 20.00, 100, "Packaged drinking water"));
    }

    private void addProductInMemory(Product product) {
        productsById.put(product.getProductId().intern(), product);
    }

    public List<User> getAllUsers() {
        return Collections.unmodifiableList(new ArrayList<User>(usersByUsername.values()));
    }
}
