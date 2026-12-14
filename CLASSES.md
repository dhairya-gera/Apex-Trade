# ApexTrade: Class Architecture

This document describes ApexTrade’s package structure, key class relationships, and the main Java concepts used in the project.

## 1. Architecture overview

ApexTrade organizes its code into packages by responsibility:

| Package | Responsibility |
|---|---|
| `app` | Creates application components and starts the application |
| `menu` | Displays console menus and handles user input |
| `service` | Applies business rules and coordinates operations |
| `database` | Reads and writes application data through JDBC |
| `model` | Represents users, stocks, orders, portfolios, and trades |
| `thread` | Matches orders and schedules periodic price changes |
| `util` | Provides validation, formatting, constants, and order sorting |
| `exception` | Defines application-specific exceptions |

```mermaid
graph TD
    App[app.ApexTrade] --> Menus[menu]
    App --> Services[service]
    App --> Database[database]
    App --> Threads[thread]

    Menus --> Services
    Services --> Database
    Services --> Models[model]
    Services --> Engine[thread.MatchingEngine]
    Engine --> Queue[thread.OrderQueue]
    Engine --> Book[model.OrderBook]
    Engine --> TradeService[service.TradeService]
    TradeService --> Database
    Threads --> Database
```

The menu layer collects user input and calls the service layer. Services apply business rules and use the database layer to persist information. The matching engine processes each submitted order before control returns to the menu.

## 2. Important class relationships

### Console menus

`AbstractMenu` contains the shared menu display and input logic. The concrete menus extend it and implement `handleChoice()`:

```text
AbstractMenu
├── MainMenu
├── UserMenu
├── StockMenu
├── OrderMenu
└── PortfolioMenu
```

### Displayable models

The following model classes implement `Displayable`, allowing `TableFormatter` to print them through a common interface:

- `User`
- `Stock`
- `Order`
- `Portfolio`
- `Trade`

### Order processing

`OrderService` validates and saves buy and sell orders. `MatchingEngine` takes each pending order from `OrderQueue` and adds it to the stock's `OrderBook`. Each book keeps two sorted lists, one for buys and one for sells. The first order on each list has the highest priority. If their prices cross, the engine calls `TradeService` to settle the trade.

### Price simulation

- `PriceFluctuationThread` is the task that updates stock prices every five seconds.
- `ThreadManager` runs matching for restored orders, starts the price timer, and cancels it on exit.

## 3. Java interfaces and classes

| Java feature | Classes using it | Purpose |
|---|---|---|
| `Displayable` | `User`, `Stock`, `Order`, `Portfolio`, `Trade` | Provides a common format for displaying model data |
| `Serializable` | `Trade` | Supports the existing serialized trade file |
| `TimerTask` | `PriceFluctuationThread` | Runs one scheduled price update |

`BuyOrderComparator` puts higher prices first, and `SellOrderComparator` puts lower prices first. At the same price, the earlier order gets priority. Order IDs break ties when timestamps are the same or unavailable.

## 4. Database access

Classes in `database` provide methods for reading and writing users, stocks, orders, portfolios, and trades. These classes are called Data Access Objects (DAOs).

The DAOs use JDBC and `PreparedStatement` to run parameterized SQL queries. Order placement and trade settlement use a database transaction so related changes succeed or roll back together.

## 5. Main Java concepts used

- **Encapsulation:** Model classes keep their fields private and provide methods to read or update them.
- **Inheritance:** Concrete menus share common behavior through `AbstractMenu`.
- **Interfaces:** `Displayable` lets several models use the same table formatter.
- **Lists and loops:** `OrderBook` inserts orders in priority order, and `MatchingEngine` checks the best buy and sell.
- **Exception handling:** Custom exceptions represent errors such as missing users, duplicate usernames, insufficient funds, and insufficient shares.
