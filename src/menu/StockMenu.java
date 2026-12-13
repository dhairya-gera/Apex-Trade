package menu;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.TreeMap;

import exception.StockNotFoundException;
import model.Displayable;
import model.Order;
import model.OrderBook;
import model.Stock;
import service.StockService;
import thread.MatchingEngine;
import util.Constants;
import util.TableFormatter;

public class StockMenu extends AbstractMenu {
    private StockService stockService;
    private MatchingEngine matchingEngine;

    public StockMenu(Scanner scanner, StockService stockService,
            MatchingEngine matchingEngine) {
        super(scanner, "STOCK MARKET EXPLORER",
                new String[] { "List All Listed Companies",
                        "View Stock Details & Order Book",
                        "Browse Stocks by Sector", "Back to Dashboard" });

        this.stockService = stockService;
        this.matchingEngine = matchingEngine;
    }

    @Override
    protected boolean handleChoice(int choice) {
        switch (choice) {
            case 1:
                listAllStocks();
                return true;
            case 2:
                viewStockOrderBook();
                return true;
            case 3:
                viewStocksBySector();
                return true;
            case 4:
                return false;
            default:
                System.out.println("  [!] Invalid choice. Enter 1 to 4.");
                return true;
        }
    }

    private void listAllStocks() {
        ArrayList<Stock> stocks = stockService.getAllStocks();
        System.out.println("\n--- [Active Market Tickers] ---");
        TableFormatter.printTable(new ArrayList<Displayable>(stocks));
    }

    private void viewStockOrderBook() {
        String symbol = readPrompt("Enter Stock Symbol (e.g., APEX, NOVA, ZENT): ");

        try {
            Stock stock = stockService.getStockBySymbol(symbol);

            String[] labels = {
                    "Symbol", "Company", "Current Price (INR)", "Previous Close",
                    "Daily Change", "Sector", "Total Shares"
            };
            String[] values = {
                    stock.getSymbol(),
                    stock.getCompanyName(),
                    String.format("%.2f", stock.getCurrentPrice()),
                    String.format("%.2f", stock.getPreviousClose()),
                    String.format("%+.2f%%", stock.getChangePercent()),
                    stock.getSector(),
                    String.format("%,d", stock.getTotalShares())
            };

            TableFormatter.printDetails("Stock Profile: " + stock.getSymbol(), labels, values);
            renderOrderBook(stock.getStockId(), stock.getSymbol());
        } catch (StockNotFoundException e) {
            System.out.println("  [!] Lookup error: " + e.getMessage());
        }
    }

    private void renderOrderBook(int stockId, String symbol) {
        OrderBook book = matchingEngine.getOrderBook(stockId);

        System.out.println("==================================================");
        System.out.println("  LIVE DEPTH OF MARKET (ORDER BOOK): " + symbol);
        System.out.println("==================================================");

        System.out.println("\n  [BID / BUY QUEUE - Highest Price First]");
        printOrders(book.getTopBuyOrders(Constants.ORDER_BOOK_DISPLAY_COUNT));

        System.out.println("\n  [ASK / SELL QUEUE - Lowest Price First]");
        printOrders(book.getTopSellOrders(Constants.ORDER_BOOK_DISPLAY_COUNT));
    }

    private void printOrders(ArrayList<Order> orders) {
        if (orders.isEmpty()) {
            System.out.println("    (No active orders in queue)");
            return;
        }

        String[] headers = { "Price (INR)", "Total Qty", "Remaining Qty" };
        String[][] rows = new String[orders.size()][3];

        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            rows[i][0] = String.format("%.2f", order.getPrice());
            rows[i][1] = String.valueOf(order.getQuantity());
            rows[i][2] = String.valueOf(order.getRemainingQuantity());
        }

        TableFormatter.printGrid(headers, rows);
    }

    private void viewStocksBySector() {
        TreeMap<String, ArrayList<Stock>> sectors = stockService.getStocksBySector();

        System.out.println("\n--- [Companies Grouped by Sector] ---");
        for (String sector : sectors.keySet()) {
            System.out.println("\n  Sector: [" + sector + "]");

            for (Stock stock : sectors.get(sector)) {
                System.out.printf("    %-6s | %-25s | INR %8.2f (%+.2f%%)%n",
                        stock.getSymbol(),
                        stock.getCompanyName(),
                        stock.getCurrentPrice(),
                        stock.getChangePercent());
            }
        }
    }
}