package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedList;
import model.Order;

public class OrderDAO {

    public int insertOrder(Connection conn, Order order) throws SQLException {
        String sql = "INSERT INTO orders "
                + "(user_id, stock_id, order_type, price, quantity, filled_quantity, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, order.getUserId());
            stmt.setInt(2, order.getStockId());
            stmt.setString(3, order.getOrderType());
            stmt.setDouble(4, order.getPrice());
            stmt.setInt(5, order.getQuantity());
            stmt.setInt(6, order.getFilledQuantity());
            stmt.setString(7, order.getStatus());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Missing order ID after insert.");
            }
        }
    }

    public void recordFill(Connection conn, Order order, int tradeQuantity) throws SQLException {
        int filledQuantity = order.getFilledQuantity() + tradeQuantity;
        String status = order.getStatusAfterFill(tradeQuantity);
        String sql = "UPDATE orders SET filled_quantity = ?, status = ? "
                + "WHERE order_id = ? AND filled_quantity = ? AND status IN ('OPEN', 'PARTIAL')";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, filledQuantity);
            stmt.setString(2, status);
            stmt.setInt(3, order.getOrderId());
            stmt.setInt(4, order.getFilledQuantity());
            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Order #" + order.getOrderId() + " changed before settlement.");
            }
        }
    }

    public LinkedList<Order> findOpenOrdersByStock(int stockId) {
        String sql = "SELECT o.*, s.symbol FROM orders o "
                + "JOIN stocks s ON o.stock_id = s.stock_id "
                + "WHERE o.stock_id = ? AND o.status IN ('OPEN', 'PARTIAL') "
                + "ORDER BY o.created_at ASC, o.order_id ASC";

        LinkedList<Order> orders = new LinkedList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, stockId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[OrderDAO] Query error: " + e.getMessage());
        }

        return orders;
    }

    public ArrayList<Order> findAllOpenOrders() {
        String sql = "SELECT o.*, s.symbol FROM orders o "
                + "JOIN stocks s ON o.stock_id = s.stock_id "
                + "WHERE o.status IN ('OPEN', 'PARTIAL') "
                + "ORDER BY o.created_at ASC, o.order_id ASC";

        return findOrders(sql);
    }

    public ArrayList<Order> findOrdersByUser(int userId) {
        String sql = "SELECT o.*, s.symbol FROM orders o "
                + "JOIN stocks s ON o.stock_id = s.stock_id "
                + "WHERE o.user_id = ? ORDER BY o.created_at DESC, o.order_id DESC";

        return findOrders(sql, userId);
    }

    private ArrayList<Order> findOrders(String sql, int... parameters) {
        ArrayList<Order> orders = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                stmt.setInt(i + 1, parameters[i]);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[OrderDAO] Query error: " + e.getMessage());
        }

        return orders;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order(
                rs.getInt("order_id"),
                rs.getInt("user_id"),
                rs.getInt("stock_id"),
                rs.getString("order_type"),
                rs.getDouble("price"),
                rs.getInt("quantity"),
                rs.getInt("filled_quantity"),
                rs.getString("status"),
                rs.getString("created_at"));

        order.setStockSymbol(rs.getString("symbol"));
        return order;
    }
}
