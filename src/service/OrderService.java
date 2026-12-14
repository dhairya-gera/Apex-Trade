package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

import database.DatabaseConnection;
import database.OrderDAO;
import database.PortfolioDAO;
import database.StockDAO;
import database.UserDAO;
import exception.InsufficientFundsException;
import exception.InsufficientSharesException;
import exception.InvalidOrderException;
import exception.StockNotFoundException;
import exception.UserNotFoundException;
import model.Order;
import model.Stock;
import model.User;
import thread.MatchingEngine;
import util.Constants;

public class OrderService {
    private final OrderDAO orderDAO;
    private final UserDAO userDAO;
    private final PortfolioDAO portfolioDAO;
    private final StockDAO stockDAO;
    private final MatchingEngine matchingEngine;

    public OrderService(OrderDAO orderDAO, UserDAO userDAO, PortfolioDAO portfolioDAO,
            StockDAO stockDAO, MatchingEngine matchingEngine) {
        this.orderDAO = orderDAO;
        this.userDAO = userDAO;
        this.portfolioDAO = portfolioDAO;
        this.stockDAO = stockDAO;
        this.matchingEngine = matchingEngine;
    }

    public Order placeBuyOrder(int userId, String symbol, double price, int quantity)
            throws InvalidOrderException, InsufficientFundsException,
            UserNotFoundException, StockNotFoundException {
        validateOrder(price, quantity);
        Stock stock = stockDAO.findBySymbol(symbol);
        Order order = new Order(userId, stock.getStockId(), Constants.ORDER_TYPE_BUY, price, quantity);
        double cost = price * quantity;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!userDAO.reserveCash(conn, userId, cost)) {
                    conn.rollback();
                    User user = userDAO.findById(userId);
                    throw new InsufficientFundsException(cost, user.getBalance());
                }
                saveOrder(conn, stock, order);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new InvalidOrderException("Could not save BUY order: " + e.getMessage());
        }

        matchingEngine.submitOrder(order);
        return order;
    }

    public Order placeSellOrder(int userId, String symbol, double price, int quantity)
            throws InvalidOrderException, InsufficientSharesException,
            UserNotFoundException, StockNotFoundException {
        validateOrder(price, quantity);
        Stock stock = stockDAO.findBySymbol(symbol);
        userDAO.findById(userId);
        Order order = new Order(userId, stock.getStockId(), Constants.ORDER_TYPE_SELL, price, quantity);

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!portfolioDAO.reserveShares(conn, userId, stock.getStockId(), quantity)) {
                    conn.rollback();
                    int held = portfolioDAO.getHoldingQuantity(userId, stock.getStockId());
                    throw new InsufficientSharesException(quantity, held);
                }
                saveOrder(conn, stock, order);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new InvalidOrderException("Could not save SELL order: " + e.getMessage());
        }

        matchingEngine.submitOrder(order);
        return order;
    }

    public ArrayList<Order> getUserOrders(int userId) {
        return orderDAO.findOrdersByUser(userId);
    }

    private void validateOrder(double price, int quantity) throws InvalidOrderException {
        if (!Double.isFinite(price) || price <= 0) {
            throw new InvalidOrderException("Order price must be a positive finite number.");
        }
        if (quantity <= 0) {
            throw new InvalidOrderException("Quantity must be positive.");
        }
        if (!Double.isFinite(price * quantity)) {
            throw new InvalidOrderException("Total order value is too large.");
        }
    }

    private void saveOrder(Connection conn, Stock stock, Order order) throws SQLException {
        order.setStockSymbol(stock.getSymbol());
        order.setOrderId(orderDAO.insertOrder(conn, order));
    }
}
