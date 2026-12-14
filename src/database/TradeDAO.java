package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import model.Trade;

public class TradeDAO {

    public int insertTrade(Connection conn, Trade trade) throws SQLException {
        String sql = "INSERT INTO trades "
                + "(buy_order_id, sell_order_id, stock_id, buyer_id, seller_id, price, quantity) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, trade.getBuyOrderId());
            stmt.setInt(2, trade.getSellOrderId());
            stmt.setInt(3, trade.getStockId());
            stmt.setInt(4, trade.getBuyerId());
            stmt.setInt(5, trade.getSellerId());
            stmt.setDouble(6, trade.getPrice());
            stmt.setInt(7, trade.getQuantity());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Missing trade ID after insert.");
            }
        }
    }

    public ArrayList<Trade> findTradesByUser(int userId) {
        String sql = "SELECT t.*, s.symbol, b.username AS buyer_name, "
                + "sl.username AS seller_name "
                + "FROM trades t "
                + "JOIN stocks s ON t.stock_id = s.stock_id "
                + "JOIN users b ON t.buyer_id = b.user_id "
                + "JOIN users sl ON t.seller_id = sl.user_id "
                + "WHERE t.buyer_id = ? OR t.seller_id = ? "
                + "ORDER BY t.executed_at DESC, t.trade_id DESC";

        ArrayList<Trade> trades = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Trade trade = new Trade(
                            rs.getInt("trade_id"),
                            rs.getInt("buy_order_id"),
                            rs.getInt("sell_order_id"),
                            rs.getInt("stock_id"),
                            rs.getInt("buyer_id"),
                            rs.getInt("seller_id"),
                            rs.getDouble("price"),
                            rs.getInt("quantity"),
                            rs.getString("executed_at"));

                    trade.setStockSymbol(rs.getString("symbol"));
                    trade.setBuyerName(rs.getString("buyer_name"));
                    trade.setSellerName(rs.getString("seller_name"));
                    trades.add(trade);
                }
            }
        } catch (SQLException e) {
            System.err.println("[TradeDAO] Query trades error: " + e.getMessage());
        }

        return trades;
    }
}