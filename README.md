# ApexTrade

ApexTrade is a command-line paper trading application built with Java and MySQL. It lets users manage virtual cash, browse stocks, place buy and sell orders, and view portfolios and completed trades. The application checks for a match as soon as an order is saved. A timer updates stock prices every five seconds.

## Features

- User registration and login
- Virtual account balances and deposits
- Stock listings, company details, and sector browsing
- Limit buy and sell orders
- Order matching with partial fills
- Portfolio holdings and profit/loss summaries
- Trade history stored in MySQL, a text log, and a serialized file
- Automatic order matching on submission and a background price simulator
- Input validation and custom exceptions for common errors

## Requirements

- JDK 8 or newer
- MySQL Server running on port `3306` (or update the database URL)
- MySQL Connector/J

The project includes `lib/mysql-connector-j-9.1.0.jar`. If that file is missing, add a MySQL Connector/J JAR to the `lib/` directory.

## Database setup

From the project root, run the schema script:

```bash
mysql -u root -p < sql/schema.sql
```

Alternatively, open MySQL and run:

```sql
SOURCE sql/schema.sql;
```

The script recreates the `apex_trade` database, creates its tables, and inserts sample stocks and users. **Running it again drops and recreates the database, so existing data will be deleted.**

The sample accounts are:

| Username | Password | Starting balance |
|---|---|---:|
| `alice` | `alice123` | ₹500,000 |
| `bob` | `bob123` | ₹500,000 |

Copy `db.properties.example` to `db.properties` in the project root and set `db.url`, `db.user`, and `db.password` to match your MySQL setup. The local `db.properties` file is ignored by Git. Alternatively, set `APEXTRADE_DB_URL`, `APEXTRADE_DB_USER`, and `APEXTRADE_DB_PASSWORD` environment variables. Java system properties (`db.url`, `db.user`, and `db.password`) take precedence over environment variables, which take precedence over `db.properties`; `src/util/Constants.java` values are the fallback.

## Compile and run

Run these commands from the project root in PowerShell:

```powershell
New-Item -ItemType Directory -Force bin
$files = Get-ChildItem src -Recurse -Filter *.java
javac -encoding UTF-8 -cp "lib/*" -d bin $files.FullName
java -cp "bin;lib/*" app.ApexTrade
```

For Command Prompt:

```cmd
mkdir bin
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp "lib/*" -d bin @sources.txt
java -cp "bin;lib/*" app.ApexTrade
del sources.txt
```

## Example: matching two orders

1. Log in as Alice and place a sell order for 50 APEX shares at ₹150.
2. Log out, then log in as Bob and place a buy order for 50 APEX shares at ₹155.
3. Since Bob's limit price meets Alice's ask price, the trade can execute at ₹150 per share.

At execution, Bob's reserved cash is adjusted to the trade price, Alice receives the sale proceeds, and Bob's portfolio receives the shares. Completed trades are recorded in the database and trade log files.

## Input validation examples

The application rejects invalid operations such as:

- Registering a username that already exists
- Selling more shares than the user holds
- Placing a buy order that exceeds the user's cash balance
- Entering an unknown stock symbol
- Entering a non-numeric or non-positive price or quantity

## Project layout

```text
ApexTrade/
├── data/       Trade log and serialized trade history
├── lib/        MySQL Connector/J
├── sql/        Database schema and sample data
└── src/
    ├── app/        Application entry point
    ├── database/   JDBC database access
    ├── exception/  Custom exceptions
    ├── menu/       Command-line menus
    ├── model/      Application data classes
    ├── service/    Business logic
    ├── thread/     Matching engine and market simulation
    └── util/       Shared utilities and constants
```

## Notes

- This is a paper trading application. It does not connect to a real brokerage or execute real financial transactions.
- Open and partially filled orders are restored from MySQL when the application starts.
- The `data/` directory is created when the application writes trade logs or serialized trade history.
