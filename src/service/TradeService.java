package service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;

import database.DatabaseConnection;
import database.OrderDAO;
import database.PortfolioDAO;
import database.StockDAO;
import database.TradeDAO;
import database.UserDAO;
import model.Order;
import model.Trade;
import util.Constants;

public class TradeService {
    private final TradeDAO tradeDAO;
    private final UserDAO userDAO;
    private final PortfolioDAO portfolioDAO;
    private final OrderDAO orderDAO;
    private final StockDAO stockDAO;

    private final ArrayList<Trade> sessionTrades = new ArrayList<>();

    public TradeService(TradeDAO tradeDAO, UserDAO userDAO,
            PortfolioDAO portfolioDAO, OrderDAO orderDAO, StockDAO stockDAO) {
        this.tradeDAO = tradeDAO;
        this.userDAO = userDAO;
        this.portfolioDAO = portfolioDAO;
        this.orderDAO = orderDAO;
        this.stockDAO = stockDAO;
    }

    public boolean executeTrade(Order buyOrder, Order sellOrder, int tradeQty, double tradePrice) {
        Trade trade = new Trade(
                buyOrder.getOrderId(), sellOrder.getOrderId(),
                buyOrder.getStockId(), buyOrder.getUserId(), sellOrder.getUserId(),
                tradePrice, tradeQty);
        trade.setStockSymbol(buyOrder.getStockSymbol());
        trade.setExecutedAt(new Date().toString());

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                orderDAO.recordFill(conn, buyOrder, tradeQty);
                orderDAO.recordFill(conn, sellOrder, tradeQty);
                userDAO.creditCash(conn, sellOrder.getUserId(), trade.getTotalValue());

                double refund = (buyOrder.getPrice() - tradePrice) * tradeQty;
                if (refund > 0) {
                    userDAO.creditCash(conn, buyOrder.getUserId(), refund);
                }

                portfolioDAO.upsertHolding(conn, buyOrder.getUserId(),
                        buyOrder.getStockId(), tradeQty, tradePrice);
                stockDAO.updatePrice(conn, buyOrder.getStockId(), tradePrice);
                trade.setTradeId(tradeDAO.insertTrade(conn, trade));
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("[TradeService] Could not settle trade: " + e.getMessage());
            return false;
        }

        buyOrder.applyFill(tradeQty);
        sellOrder.applyFill(tradeQty);
        sessionTrades.add(trade);
        new File("data").mkdirs();
        logTradeToFile(trade);
        serializeTrades();
        System.out.println("\n[MATCH-ENGINE] Executed: " + trade.toLogString());
        return true;
    }

    private void logTradeToFile(Trade trade) {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(Constants.TRADE_LOG_FILE, true))) {
            writer.write(trade.toLogString());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("[TradeService] File log error: " + e.getMessage());
        }
    }

    private void serializeTrades() {
        try (ObjectOutputStream output =
                     new ObjectOutputStream(new FileOutputStream(Constants.TRADE_SER_FILE))) {
            output.writeObject(sessionTrades);
        } catch (IOException e) {
            System.err.println("[TradeService] Serialization error: " + e.getMessage());
        }
    }

    public ArrayList<Trade> getTradeHistory(int userId) {
        return tradeDAO.findTradesByUser(userId);
    }
}
