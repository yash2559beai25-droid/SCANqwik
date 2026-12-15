package dao;

import db.DBConnection;
import model.CartItem;
import model.Order;
import model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * JDBC Data Access Object for Order and OrderItem persistence using transactions.
 * Syllabus: Lect. 19-20 (PreparedStatement, transactions, ResultSet cursor & object mapping).
 */
public class OrderDAO {

    public void insertOrder(Order order) throws SQLException {
        String orderSql = "INSERT INTO orders (order_id, user_id, total_amount, order_date, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psOrder = conn.prepareStatement(orderSql)) {
                    psOrder.setString(1, order.getOrderId());
                    psOrder.setInt(2, order.getUserId());
                    psOrder.setDouble(3, order.getTotalAmount());
                    Date date = order.getOrderDate() != null ? order.getOrderDate() : new Date();
                    psOrder.setTimestamp(4, new Timestamp(date.getTime()));
                    psOrder.setString(5, order.getStatus());
                    psOrder.executeUpdate();
                }

                try (PreparedStatement psItem = conn.prepareStatement(itemSql)) {
                    for (CartItem item : order.getItems()) {
                        psItem.setString(1, order.getOrderId());
                        psItem.setString(2, item.getProduct().getProductId());
                        psItem.setInt(3, item.getQuantity());
                        psItem.setDouble(4, item.getProduct().getPrice());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        }
    }

    public List<Order> findByUserId(int userId) throws SQLException {
        String sql = "SELECT order_id, user_id, total_amount, order_date, status "
                + "FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        List<Order> orders = new ArrayList<Order>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = mapOrderRow(rs);
                    order.setItems(findItemsByOrderId(conn, order.getOrderId()));
                    orders.add(order);
                }
            }
        }
        return orders;
    }

    public List<Order> findAll() throws SQLException {
        String sql = "SELECT order_id, user_id, total_amount, order_date, status "
                + "FROM orders ORDER BY order_date DESC";
        List<Order> orders = new ArrayList<Order>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order order = mapOrderRow(rs);
                order.setItems(findItemsByOrderId(conn, order.getOrderId()));
                orders.add(order);
            }
        }
        return orders;
    }

    private List<CartItem> findItemsByOrderId(Connection conn, String orderId) throws SQLException {
        String sql = "SELECT oi.product_id, oi.quantity, oi.unit_price, p.name, p.category, p.stock, p.description "
                + "FROM order_items oi "
                + "LEFT JOIN products p ON oi.product_id = p.product_id "
                + "WHERE oi.order_id = ?";
        List<CartItem> items = new ArrayList<CartItem>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String productId = rs.getString("product_id");
                    String name = rs.getString("name");
                    if (name == null) {
                        name = productId;
                    }
                    String category = rs.getString("category") != null ? rs.getString("category") : "General";
                    double unitPrice = rs.getDouble("unit_price");
                    int stock = rs.getInt("stock");
                    String desc = rs.getString("description") != null ? rs.getString("description") : "";
                    int qty = rs.getInt("quantity");

                    Product product = new Product(productId, name, category, unitPrice, stock, desc);
                    items.add(new CartItem(product, qty));
                }
            }
        }
        return items;
    }

    private Order mapOrderRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("order_date");
        Date orderDate = ts != null ? new Date(ts.getTime()) : new Date();
        return new Order(
                rs.getString("order_id"),
                rs.getInt("user_id"),
                rs.getDouble("total_amount"),
                orderDate,
                rs.getString("status")
        );
    }
}
