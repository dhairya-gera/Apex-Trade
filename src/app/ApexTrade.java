package app;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.ArrayList;
import database.DatabaseConnection;
import database.UserDAO;
import database.StockDAO;
import database.OrderDAO;
import database.TradeDAO;
import database.PortfolioDAO;
import service.UserService;
import service.StockService;
import service.OrderService;
import service.TradeService;
import service.PortfolioService;
import thread.OrderQueue;
import thread.MatchingEngine;
import thread.PriceFluctuationThread;
import thread.ThreadManager;
import model.Order;
import menu.MainMenu;

public class ApexTrade {

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("             APEX TRADE - PAPER STOCK EXCHANGE                    ");
        System.out.println("          Virtual Automated Electronic Stock Market               ");
        System.out.println("==================================================================");

        try (Connection connection = DatabaseConnection.getConnection()) {
            System.out.println("[DB] Connected to " + connection.getCatalog() + ".");
        } catch (SQLException e) {
            System.err.println("[FATAL] Cannot connect to MySQL: " + e.getMessage());
            System.err.println("[FATAL] Copy db.properties.example to db.properties and set your MySQL credentials.");
            System.err.println("[FATAL] Ensure MySQL is running and sql/schema.sql has been applied.");
            return;
        }

        UserDAO userDAO = new UserDAO();
        StockDAO stockDAO = new StockDAO();
        OrderDAO orderDAO = new OrderDAO();
        TradeDAO tradeDAO = new TradeDAO();
        PortfolioDAO portfolioDAO = new PortfolioDAO();

        UserService userService = new UserService(userDAO);
        StockService stockService = new StockService(stockDAO);
        PortfolioService portfolioService = new PortfolioService(portfolioDAO, stockDAO);
        TradeService tradeService = new TradeService(tradeDAO, userDAO, portfolioDAO, orderDAO, stockDAO);

        OrderQueue orderQueue = new OrderQueue();
        MatchingEngine matchingEngine = new MatchingEngine(orderQueue, tradeService);
        OrderService orderService = new OrderService(orderDAO, userDAO, portfolioDAO, stockDAO, matchingEngine);
        PriceFluctuationThread priceThread = new PriceFluctuationThread(stockDAO);

        ArrayList<Order> openOrders = orderDAO.findAllOpenOrders();
        for (int i = 0; i < openOrders.size(); i++) {
            matchingEngine.addToOrderBook(openOrders.get(i));
        }
        if (!openOrders.isEmpty()) {
            System.out.println("[BOOT] Loaded " + openOrders.size() + " active orders into live order books.");
        }

        ThreadManager threadManager = new ThreadManager(matchingEngine, priceThread);
        Scanner scanner = new Scanner(System.in);
        MainMenu mainMenu = new MainMenu(scanner, userService, stockService,
                orderService, tradeService, portfolioService, matchingEngine);

        try {
            threadManager.startAll();
            mainMenu.run();
        } catch (Exception e) {
            System.err.println("[CRITICAL] Unhandled application error: " + e.getMessage());
            e.printStackTrace();
        } finally {

            threadManager.shutdownAll();
            scanner.close();
            System.out.println("\n[EXIT] System terminated cleanly. Good bye!");
        }
    }
}
