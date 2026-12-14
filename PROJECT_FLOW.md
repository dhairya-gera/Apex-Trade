# ApexTrade: Project Flow and Runtime

This document explains how ApexTrade starts, how users interact with its menus, and how orders are processed and recorded.

## 1. Application lifecycle

```mermaid
sequenceDiagram
    actor Trader
    participant App as ApexTrade
    participant DB as MySQL
    participant Engine as Matching engine
    participant Prices as Price simulator
    participant Menu as Console menus

    App->>DB: Open database connection
    App->>DB: Load existing open orders
    App->>Engine: Add open orders to order books
    App->>Engine: Match any compatible open orders
    App->>Prices: Schedule updates every five seconds
    App->>Menu: Display main menu

    loop While the application is running
        Trader->>Menu: Select an option
        Menu->>App: Run the requested operation
    end

    Trader->>Menu: Select Exit
    Menu-->>App: Return from main menu
    App->>Prices: Cancel future price updates
```

At startup, ApexTrade checks its MySQL connection, restores open and partially filled orders, and tries to match them. It then starts the price timer and opens the console menu. Database connections close after each query or transaction.

## 2. Order placement and matching

```mermaid
flowchart TD
    A[Trader submits a limit order] --> B{Input is valid?}
    B -- No --> E[Show an error]
    B -- Yes --> C{Buy or sell?}

    C -- Buy --> D{Enough virtual cash?}
    D -- No --> E
    D -- Yes --> F[Reserve cash and save the order]

    C -- Sell --> G{Enough shares?}
    G -- No --> E
    G -- Yes --> H[Reserve shares and save the order]

    F --> J[Add saved order to its stock order book]
    H --> J
    J --> K{Best buy price meets best sell price?}

    K -- No --> L[Keep orders open]
    K -- Yes --> M[Match the available quantities]
    M --> N[Execute at the sell order price]
    N --> O[Save the trade and update balances, holdings, orders, and price together in MySQL]
    O --> P[Write trade to the local files]
    P --> K
```

Buy orders reserve the order's full limit value when submitted. When a trade executes below the buyer's limit price, the difference is refunded. Sell orders reserve shares when submitted. Orders that are not completely filled remain open with a partial status.

## 3. Menu flow

### Main menu

- **Register:** Collects and validates a username, password, and full name, then creates an account with the configured starting balance.
- **Login:** Looks up the account and checks the password. A successful login opens the trader dashboard.
- **Exit:** Leaves the main menu and starts application shutdown.

### Trader dashboard

- **View Account Balance:** Refreshes the account details from the database and displays the current balance.
- **Add Virtual Cash Funds:** Accepts a positive deposit amount and updates the account balance.
- **Explore Stock Market:** Lists stocks, displays stock details and order book depth, or groups stocks by sector.
- **Trade & Order Desk:** Places buy or sell limit orders and displays the user's order history.
- **My Portfolio & Trades:** Displays holdings, portfolio value and profit/loss, or completed trade history.
- **Logout:** Returns to the main menu.

### Stock market menu

Users can browse all listed companies, view one stock's details and current buy and sell orders, or browse stocks grouped by sector.

### Trade and order menu

Users can place buy or sell limit orders, view their order history, or return to the dashboard. The application checks the user's cash balance or share holdings before accepting an order.

### Portfolio and trade menu

Users can review current holdings and unrealized profit or loss, or view completed trades for their account.

## 4. Matching and price simulation

- **Matching engine.** Checks the best buy and sell for the affected stock as part of order submission. It keeps matching until the best prices no longer cross or one side runs out of orders.
- **Price simulator.** A Java timer changes stock prices every five seconds while ApexTrade is open, including when the console is waiting for input.

## 5. Saving orders and trades

Reserving cash or shares and inserting an order happen in the same database transaction. A trade uses its own transaction to update both orders, settle cash and holdings, set the stock price, and save the trade. The order book reflects a fill after settlement succeeds.

## 6. Trade records

When a trade executes, ApexTrade updates the related account balances, portfolio holdings, order statuses, and stock price. It then records the trade in:

- The MySQL database
- `data/trade_log.txt`
- `data/trades.ser`

The data directory is created when the application writes these files.
The text log appends new trades. The serialized file stores trades from the current trading session.
