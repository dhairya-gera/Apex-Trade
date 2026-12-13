package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import exception.DuplicateUserException;
import exception.UserNotFoundException;
import model.User;

public class UserDAO {

    public void insertUser(User user) throws DuplicateUserException {
        String sql = "INSERT INTO users (username, password, full_name, balance) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getFullName());
            stmt.setDouble(4, user.getBalance());
            stmt.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate")) {
                throw new DuplicateUserException(
                        "Username '" + user.getUsername() + "' is already taken.");
            }
            System.err.println("[UserDAO] Insert error: " + e.getMessage());
        }
    }

    public User findByUsername(String username) throws UserNotFoundException {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            throw new UserNotFoundException("Database lookup failed: " + e.getMessage());
        }

        throw new UserNotFoundException("User '" + username + "' not found.");
    }

    public User findById(int userId) throws UserNotFoundException {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            throw new UserNotFoundException("Database lookup failed: " + e.getMessage());
        }

        throw new UserNotFoundException("User ID #" + userId + " not found.");
    }

    public boolean reserveCash(Connection conn, int userId, double amount) throws SQLException {
        String sql = "UPDATE users SET balance = balance - ? WHERE user_id = ? AND balance >= ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, amount);
            stmt.setInt(2, userId);
            stmt.setDouble(3, amount);
            return stmt.executeUpdate() == 1;
        }
    }

    public void creditCash(Connection conn, int userId, double amount) throws SQLException {
        String sql = "UPDATE users SET balance = balance + ? WHERE user_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, amount);
            stmt.setInt(2, userId);
            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Could not credit user ID #" + userId + ".");
            }
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("full_name"),
                rs.getDouble("balance"),
                rs.getString("created_at"));
    }
}