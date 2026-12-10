import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

class Stock {
    String symbol;
    String name;
    double price;

    Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
    }

    void fluctuatePrice() {
        double changePercent = (Math.random() * 10 - 5) / 100.0; // -5% to +5%
        price = Math.max(1.0, price * (1 + changePercent));
    }
}

class Transaction {
    String type;
    String symbol;
    int quantity;
    double price;
    String timestamp;

    Transaction(String type, String symbol, int quantity, double price) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public String toString() {
        return String.format("[%s] %-4s %d x %-5s @ $%.2f", timestamp, type, quantity, symbol, price);
    }
}

class Portfolio {
    double cashBalance;
    Map<String, Integer> holdings = new HashMap<>();
    List<Transaction> history = new ArrayList<>();

    Portfolio(double initialCash) {
        this.cashBalance = initialCash;
    }

    boolean buy(Stock stock, int qty) {
        double cost = stock.price * qty;
        if (qty <= 0 || cost > cashBalance) return false;
        cashBalance -= cost;
        holdings.put(stock.symbol, holdings.getOrDefault(stock.symbol, 0) + qty);
        history.add(new Transaction("BUY", stock.symbol, qty, stock.price));
        return true;
    }

    boolean sell(Stock stock, int qty) {
        int owned = holdings.getOrDefault(stock.symbol, 0);
        if (qty <= 0 || qty > owned) return false;
        cashBalance += stock.price * qty;
        if (owned == qty) holdings.remove(stock.symbol);
        else holdings.put(stock.symbol, owned - qty);
        history.add(new Transaction("SELL", stock.symbol, qty, stock.price));
        return true;
    }

    double getTotalValue(Map<String, Stock> market) {
        double total = cashBalance;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            total += market.get(entry.getKey()).price * entry.getValue();
        }
        return total;
    }

    void saveToFile(String filename, Map<String, Stock> market) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(String.format("Cash Balance: $%.2f%n", cashBalance));
            writer.write("Holdings:\n");
            for (Map.Entry<String, Integer> e : holdings.entrySet()) {
                double val = market.get(e.getKey()).price * e.getValue();
                writer.write(String.format("  %s: %d shares ($%.2f)%n", e.getKey(), e.getValue(), val));
            }
            writer.write(String.format("Total Portfolio Value: $%.2f%n", getTotalValue(market)));
        }
    }
}

public class StockTradingPlatform {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Map<String, Stock> market = new LinkedHashMap<>();
        market.put("AAPL", new Stock("AAPL", "Apple Inc.", 185.50));
        market.put("GOOG", new Stock("GOOG", "Alphabet Inc.", 142.30));
        market.put("TSLA", new Stock("TSLA", "Tesla Inc.", 210.75));
        market.put("MSFT", new Stock("MSFT", "Microsoft Corp.", 410.20));

        Portfolio portfolio = new Portfolio(10000.00);

        while (true) {
            System.out.println("\n=== Stock Trading Platform ===");
            System.out.println("1. View Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio & Performance");
            System.out.println("5. Simulate Next Trading Day");
            System.out.println("6. Save Portfolio to File");
            System.out.println("7. Exit");
            System.out.print("Select option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("\n--- Market Data ---");
                    for (Stock s : market.values()) {
                        System.out.printf("%-5s | %-18s | $%.2f%n", s.symbol, s.name, s.price);
                    }
                    break;
                case 2:
                    System.out.print("Enter stock symbol: ");
                    String buySym = sc.nextLine().toUpperCase();
                    if (!market.containsKey(buySym)) {
                        System.out.println("Stock not found.");
                        break;
                    }
                    System.out.print("Enter quantity: ");
                    int buyQty = sc.nextInt();
                    if (portfolio.buy(market.get(buySym), buyQty)) {
                        System.out.println("Purchase successful.");
                    } else {
                        System.out.println("Insufficient funds or invalid quantity.");
                    }
                    break;
                case 3:
                    System.out.print("Enter stock symbol: ");
                    String sellSym = sc.nextLine().toUpperCase();
                    if (!market.containsKey(sellSym)) {
                        System.out.println("Stock not found.");
                        break;
                    }
                    System.out.print("Enter quantity: ");
                    int sellQty = sc.nextInt();
                    if (portfolio.sell(market.get(sellSym), sellQty)) {
                        System.out.println("Sale successful.");
                    } else {
                        System.out.println("Not enough shares or invalid quantity.");
                    }
                    break;
                case 4:
                    System.out.printf("%nCash Balance: $%.2f%n", portfolio.cashBalance);
                    System.out.println("Holdings:");
                    if (portfolio.holdings.isEmpty()) {
                        System.out.println("  None");
                    } else {
                        for (Map.Entry<String, Integer> e : portfolio.holdings.entrySet()) {
                            double val = market.get(e.getKey()).price * e.getValue();
                            System.out.printf("  %-5s: %d shares ($%.2f)%n", e.getKey(), e.getValue(), val);
                        }
                    }
                    System.out.printf("Total Portfolio Value: $%.2f%n", portfolio.getTotalValue(market));
                    System.out.println("\nRecent Transactions:");
                    for (Transaction t : portfolio.history) System.out.println("  " + t);
                    break;
                case 5:
                    for (Stock s : market.values()) s.fluctuatePrice();
                    System.out.println("Market prices updated for the new day.");
                    break;
                case 6:
                    try {
                        portfolio.saveToFile("portfolio.txt", market);
                        System.out.println("Portfolio saved to portfolio.txt");
                    } catch (IOException e) {
                        System.out.println("Error saving file: " + e.getMessage());
                    }
                    break;
                case 7:
                    System.out.println("Goodbye!");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}