package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import exception.StockNotFoundException;
import model.Stock;

public class StockDAO {
    public ArrayList<Stock> findAll() {
        String sql = "SELECT * FROM stocks ORDER BY stock_id";
        ArrayList<Stock> stocks = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                stocks.add(mapStock(rs));
            }
        } catch (SQLException e) {
            System.err.println("[StockDAO] Query error: " + e.getMessage());
        }

        return stocks;
    }

    public Stock findBySymbol(String symbol) throws StockNotFoundException {
        String sql = "SELECT * FROM stocks WHERE symbol = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, symbol.trim().toUpperCase());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapStock(rs);
                }
            }
        } catch (SQLException e) {
            throw new StockNotFoundException("Stock query error: " + e.getMessage());
        }

        throw new StockNotFoundException("Stock with symbol '" + symbol + "' not found.");
    }

    public Stock findById(int stockId) throws StockNotFoundException {
        String sql = "SELECT * FROM stocks WHERE stock_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, stockId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapStock(rs);
                }
            }
        } catch (SQLException e) {
            throw new StockNotFoundException("Stock query error: " + e.getMessage());
        }

        throw new StockNotFoundException("Stock ID #" + stockId + " not found.");
    }

    public void updatePrice(Connection conn, int stockId, double newPrice) throws SQLException {
        String sql = "UPDATE stocks SET current_price = ? WHERE stock_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, newPrice);
            stmt.setInt(2, stockId);
            stmt.executeUpdate();
        }
    }

    public void adjustPrice(int stockId, double factor) {
        String sql = "UPDATE stocks SET current_price = ROUND(GREATEST(1.0, current_price * ?), 2) "
                + "WHERE stock_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, factor);
            stmt.setInt(2, stockId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[StockDAO] Update price error: " + e.getMessage());
        }
    }

    private Stock mapStock(ResultSet rs) throws SQLException {
        return new Stock(
                rs.getInt("stock_id"),
                rs.getString("symbol"),
                rs.getString("company_name"),
                rs.getDouble("current_price"),
                rs.getDouble("previous_close"),
                rs.getLong("total_shares"),
                rs.getString("sector"),
                rs.getString("created_at"));
    }
}
