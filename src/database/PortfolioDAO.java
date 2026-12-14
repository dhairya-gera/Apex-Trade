package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import model.Portfolio;

public class PortfolioDAO {

    public ArrayList<Portfolio> findByUser(int userId) {
        String sql = "SELECT p.*, s.symbol, s.company_name, s.current_price "
                + "FROM portfolios p JOIN stocks s ON p.stock_id = s.stock_id "
                + "WHERE p.user_id = ? AND p.quantity > 0 ORDER BY s.symbol";

        ArrayList<Portfolio> holdings = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Portfolio portfolio = new Portfolio(
                            rs.getInt("portfolio_id"),
                            rs.getInt("user_id"),
                            rs.getInt("stock_id"),
                            rs.getInt("quantity"),
                            rs.getDouble("avg_buy_price"));

                    portfolio.setStockSymbol(rs.getString("symbol"));
                    portfolio.setCompanyName(rs.getString("company_name"));
                    portfolio.setCurrentPrice(rs.getDouble("current_price"));
                    holdings.add(portfolio);
                }
            }
        } catch (SQLException e) {
            System.err.println("[PortfolioDAO] Find by user error: " + e.getMessage());
        }

        return holdings;
    }

    public HashMap<Integer, Integer> getHoldingsMap(int userId) {
        String sql = "SELECT stock_id, quantity FROM portfolios WHERE user_id = ?";
        HashMap<Integer, Integer> holdings = new HashMap<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    holdings.put(rs.getInt("stock_id"), rs.getInt("quantity"));
                }
            }
        } catch (SQLException e) {
            System.err.println("[PortfolioDAO] Holdings map error: " + e.getMessage());
        }

        return holdings;
    }

    public int getHoldingQuantity(int userId, int stockId) {
        String sql = "SELECT quantity FROM portfolios WHERE user_id = ? AND stock_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, stockId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("quantity");
                }
            }
        } catch (SQLException e) {
            System.err.println("[PortfolioDAO] Get quantity error: " + e.getMessage());
        }

        return 0;
    }

    public void upsertHolding(Connection conn, int userId, int stockId, int quantityDelta, double tradePrice)
            throws SQLException {
        String selectSql = "SELECT quantity, avg_buy_price FROM portfolios "
                + "WHERE user_id = ? AND stock_id = ? FOR UPDATE";
        String updateSql = "UPDATE portfolios SET quantity = ?, avg_buy_price = ? "
                + "WHERE user_id = ? AND stock_id = ?";
        String insertSql = "INSERT INTO portfolios "
                + "(user_id, stock_id, quantity, avg_buy_price) VALUES (?, ?, ?, ?)";

        try (PreparedStatement select = conn.prepareStatement(selectSql)) {

            select.setInt(1, userId);
            select.setInt(2, stockId);

            try (ResultSet rs = select.executeQuery()) {
                if (rs.next()) {
                    int oldQuantity = rs.getInt("quantity");
                    double oldAverage = rs.getDouble("avg_buy_price");
                    int newQuantity = oldQuantity + quantityDelta;

                    double newAverage = newQuantity <= 0 ? 0 : oldAverage;
                    if (quantityDelta > 0 && newQuantity > 0) {
                        newAverage = (oldQuantity * oldAverage
                                + quantityDelta * tradePrice) / newQuantity;
                    }

                    try (PreparedStatement update = conn.prepareStatement(updateSql)) {
                        update.setInt(1, newQuantity);
                        update.setDouble(2, newAverage);
                        update.setInt(3, userId);
                        update.setInt(4, stockId);
                        update.executeUpdate();
                    }
                } else {
                    try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
                        insert.setInt(1, userId);
                        insert.setInt(2, stockId);
                        insert.setInt(3, quantityDelta);
                        insert.setDouble(4, tradePrice);
                        insert.executeUpdate();
                    }
                }
            }
        }
    }

    public boolean reserveShares(Connection conn, int userId, int stockId, int quantityToRemove)
            throws SQLException {
        String sql = "UPDATE portfolios SET quantity = quantity - ? "
                + "WHERE user_id = ? AND stock_id = ? AND quantity >= ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantityToRemove);
            stmt.setInt(2, userId);
            stmt.setInt(3, stockId);
            stmt.setInt(4, quantityToRemove);
            return stmt.executeUpdate() == 1;
        }
    }
}