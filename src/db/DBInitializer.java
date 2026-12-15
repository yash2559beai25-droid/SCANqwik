package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Initializes the MySQL schema and seeds default records if tables are empty.
 * Syllabus: Lect. 19 (Statement for DDL/static SQL, PreparedStatement for parameterized inserts).
 */
public final class DBInitializer {

    private DBInitializer() {
    }

    public static void initializeSchemaAndSeed() throws SQLException {
        // 1. Create database if not exists using Statement
        try (Connection serverConn = DBConnection.getServerConnection();
             Statement stmt = serverConn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS scanqwik");
        }

        // 2. Create tables in scanqwik database using Statement
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users ("
                    + "user_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "username VARCHAR(50) NOT NULL UNIQUE, "
                    + "password VARCHAR(100) NOT NULL, "
                    + "full_name VARCHAR(100) NOT NULL, "
                    + "email VARCHAR(100) NOT NULL, "
                    + "phone VARCHAR(15) NOT NULL, "
                    + "role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                    + ")");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS products ("
                    + "product_id VARCHAR(30) PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "category VARCHAR(50) NOT NULL, "
                    + "price DECIMAL(10, 2) NOT NULL, "
                    + "stock INT NOT NULL DEFAULT 0, "
                    + "description VARCHAR(255)"
                    + ")");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS orders ("
                    + "order_id VARCHAR(40) PRIMARY KEY, "
                    + "user_id INT NOT NULL, "
                    + "total_amount DECIMAL(10, 2) NOT NULL, "
                    + "order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED', "
                    + "CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(user_id) "
                    + "ON DELETE RESTRICT ON UPDATE CASCADE"
                    + ")");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS order_items ("
                    + "item_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "order_id VARCHAR(40) NOT NULL, "
                    + "product_id VARCHAR(30) NOT NULL, "
                    + "quantity INT NOT NULL, "
                    + "unit_price DECIMAL(10, 2) NOT NULL, "
                    + "CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(order_id) "
                    + "ON DELETE CASCADE ON UPDATE CASCADE, "
                    + "CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products(product_id) "
                    + "ON DELETE RESTRICT ON UPDATE CASCADE"
                    + ")");

            seedAdminIfEmpty(conn, stmt);
            seedProductsIfEmpty(conn, stmt);
        }
    }

    private static void seedAdminIfEmpty(Connection conn, Statement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next() && rs.getInt(1) == 0) {
                String sql = "INSERT INTO users (username, password, full_name, email, phone, role) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, "admin");
                    ps.setString(2, "admin123");
                    ps.setString(3, "Store Administrator");
                    ps.setString(4, "admin@scanqwik.local");
                    ps.setString(5, "9999999999");
                    ps.setString(6, "ADMIN");
                    ps.executeUpdate();
                }
            }
        }
    }

    private static void seedProductsIfEmpty(Connection conn, Statement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM products")) {
            if (rs.next() && rs.getInt(1) == 0) {
                Object[][] defaults = {
                        {"8901001", "Amul Milk 500ml", "Dairy", 28.00, 40, "Toned milk"},
                        {"8901002", "Brown Bread", "Bakery", 45.00, 25, "Whole wheat loaf"},
                        {"8901003", "Tata Salt 1kg", "Grocery", 28.00, 50, "Iodised salt"},
                        {"8901004", "Surf Excel 1kg", "Household", 210.00, 20, "Detergent powder"},
                        {"8901005", "Colgate 200g", "Personal Care", 95.00, 30, "Toothpaste"},
                        {"8901006", "Good Day Biscuits", "Snacks", 40.00, 60, "Butter cookies"},
                        {"8901007", "Fortune Oil 1L", "Grocery", 145.00, 18, "Sunflower oil"},
                        {"8901008", "Maggi Noodles", "Snacks", 14.00, 80, "Masala pack"},
                        {"8901009", "Rice 5kg", "Grocery", 320.00, 15, "Sonamasuri"},
                        {"8901010", "Mineral Water 1L", "Beverages", 20.00, 100, "Packaged drinking water"}
                };
                String sql = "INSERT INTO products (product_id, name, category, price, stock, description) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    for (Object[] row : defaults) {
                        ps.setString(1, (String) row[0]);
                        ps.setString(2, (String) row[1]);
                        ps.setString(3, (String) row[2]);
                        ps.setDouble(4, ((Double) row[3]).doubleValue());
                        ps.setInt(5, ((Integer) row[4]).intValue());
                        ps.setString(6, (String) row[5]);
                        ps.executeUpdate();
                    }
                }
            }
        }
    }
}
