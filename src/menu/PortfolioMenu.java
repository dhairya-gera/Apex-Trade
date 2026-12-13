package menu;

import java.util.ArrayList;
import java.util.Scanner;

import model.Displayable;
import model.Portfolio;
import model.Trade;
import model.User;
import service.PortfolioService;
import service.TradeService;
import util.TableFormatter;

public class PortfolioMenu extends AbstractMenu {
    private User currentUser;
    private PortfolioService portfolioService;
    private TradeService tradeService;

    public PortfolioMenu(Scanner scanner, User currentUser,
            PortfolioService portfolioService, TradeService tradeService) {
        super(scanner, "PORTFOLIO & TRADE AUDIT",
                new String[] { "View Stock Holdings & P&L",
                        "View Executed Trade Log", "Back to Dashboard" });

        this.currentUser = currentUser;
        this.portfolioService = portfolioService;
        this.tradeService = tradeService;
    }

    @Override
    protected boolean handleChoice(int choice) {
        switch (choice) {
            case 1:
                viewHoldings();
                return true;
            case 2:
                viewTrades();
                return true;
            case 3:
                return false;
            default:
                System.out.println("  [!] Invalid choice. Enter 1 to 3.");
                return true;
        }
    }

    private void viewHoldings() {
        int userId = currentUser.getUserId();
        ArrayList<Portfolio> holdings = portfolioService.getUserPortfolio(userId);

        System.out.println("\n--- [Active Stock Holdings] ---");
        if (holdings.isEmpty()) {
            System.out.println("  You currently hold zero shares in any company.");
            return;
        }

        TableFormatter.printTable(new ArrayList<Displayable>(holdings));

        double invested = portfolioService.getTotalInvestedValue(userId);
        double currentValue = portfolioService.getTotalPortfolioValue(userId);
        double profitLoss = portfolioService.getTotalProfitLoss(userId);
        double percent = invested > 0 ? profitLoss / invested * 100 : 0;

        System.out.printf("  Total Invested Capital : INR %,15.2f%n", invested);
        System.out.printf("  Current Market Value   : INR %,15.2f%n", currentValue);
        System.out.printf("  Total Net Unrealized   : INR %+,15.2f (%+.2f%%)%n",
                profitLoss, percent);
    }

    private void viewTrades() {
        ArrayList<Trade> trades =
                tradeService.getTradeHistory(currentUser.getUserId());

        System.out.println("\n--- [Executed Trade Settlement History] ---");
        if (trades.isEmpty()) {
            System.out.println("  No matched trades recorded for your account yet.");
            return;
        }

        TableFormatter.printTable(new ArrayList<Displayable>(trades));
        System.out.println("  Total Trades Settled: " + trades.size());
    }
}