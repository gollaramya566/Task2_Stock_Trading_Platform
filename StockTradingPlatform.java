import java.io.*;
import java.util.*;

public class StockTradingPlatform {
    static class Stock {
        String symbol;
        String company;
        double price;

        Stock(String symbol, String company, double price) {
            this.symbol = symbol;
            this.company = company;
            this.price = price;
        }
    }

    static class User {
        String name;
        double cash;
        HashMap<String, Integer> portfolio = new HashMap<>();

        User(String name, double cash) {
            this.name = name;
            this.cash = cash;
        }
    }

    static HashMap<String, Stock> market = new LinkedHashMap<>();
    static User user;
    static final String FILE = "portfolio.txt";
    static Scanner sc = new Scanner(System.in);

    static void initializeMarket() {
        market.put("AAPL", new Stock("AAPL", "Apple Inc.", 225.50));
        market.put("MSFT", new Stock("MSFT", "Microsoft Corp.", 510.25));
        market.put("GOOG", new Stock("GOOG", "Alphabet Inc.", 205.75));
        market.put("AMZN", new Stock("AMZN", "Amazon.com Inc.", 231.40));
        market.put("TSLA", new Stock("TSLA", "Tesla Inc.", 340.10));
    }

    static void displayMarket() {
        System.out.println("\n===== MARKET DATA =====");
        System.out.printf("%-8s %-25s %12s%n", "Symbol", "Company", "Price");
        for (Stock s : market.values()) {
            System.out.printf("%-8s %-25s $%10.2f%n",
                    s.symbol, s.company, s.price);
        }
    }

    static void buyStock() {
        System.out.print("Enter stock symbol: ");
        String symbol = sc.nextLine().trim().toUpperCase();
        Stock stock = market.get(symbol);

        if (stock == null) {
            System.out.println("Stock not found.");
            return;
        }

        System.out.print("Enter quantity: ");
        int qty = readPositiveInt();
        double cost = stock.price * qty;

        if (cost > user.cash) {
            System.out.println("Insufficient cash.");
            return;
        }

        user.cash -= cost;
        user.portfolio.merge(symbol, qty, Integer::sum);
        System.out.printf("Bought %d shares of %s for $%.2f%n", qty, symbol, cost);
        savePortfolio();
    }

    static void sellStock() {
        System.out.print("Enter stock symbol: ");
        String symbol = sc.nextLine().trim().toUpperCase();
        Stock stock = market.get(symbol);

        if (stock == null) {
            System.out.println("Stock not found.");
            return;
        }

        int owned = user.portfolio.getOrDefault(symbol, 0);
        if (owned == 0) {
            System.out.println("You do not own this stock.");
            return;
        }

        System.out.print("Enter quantity: ");
        int qty = readPositiveInt();
        if (qty > owned) {
            System.out.println("You cannot sell more shares than you own.");
            return;
        }

        double proceeds = stock.price * qty;
        user.cash += proceeds;
        int remaining = owned - qty;

        if (remaining == 0) user.portfolio.remove(symbol);
        else user.portfolio.put(symbol, remaining);

        System.out.printf("Sold %d shares of %s for $%.2f%n", qty, symbol, proceeds);
        savePortfolio();
    }

    static void displayPortfolio() {
        System.out.println("\n===== PORTFOLIO =====");
        System.out.printf("Cash balance: $%.2f%n", user.cash);
        double totalValue = user.cash;

        if (user.portfolio.isEmpty()) {
            System.out.println("No stocks owned.");
        } else {
            System.out.printf("%-8s %-10s %-12s%n", "Symbol", "Quantity", "Value");
            for (Map.Entry<String, Integer> e : user.portfolio.entrySet()) {
                Stock stock = market.get(e.getKey());
                double value = stock.price * e.getValue();
                totalValue += value;
                System.out.printf("%-8s %-10d $%-11.2f%n",
                        e.getKey(), e.getValue(), value);
            }
        }

        System.out.printf("Total portfolio value: $%.2f%n", totalValue);
    }

    static void savePortfolio() {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE))) {
            out.println(user.name);
            out.println(user.cash);
            for (Map.Entry<String, Integer> e : user.portfolio.entrySet()) {
                out.println(e.getKey() + "," + e.getValue());
            }
        } catch (IOException e) {
            System.out.println("Could not save portfolio: " + e.getMessage());
        }
    }

    static void loadPortfolio() {
        File file = new File(FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String savedName = br.readLine();
            String cashLine = br.readLine();
            if (savedName == null || cashLine == null) return;

            user.name = savedName;
            user.cash = Double.parseDouble(cashLine);

            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    user.portfolio.put(parts[0], Integer.parseInt(parts[1]));
                }
            }
        } catch (Exception e) {
            System.out.println("Saved portfolio could not be loaded.");
        }
    }

    static int readPositiveInt() {
        while (true) {
            try {
                int n = Integer.parseInt(sc.nextLine().trim());
                if (n > 0) return n;
            } catch (Exception ignored) {}
            System.out.print("Enter a positive whole number: ");
        }
    }

    public static void main(String[] args) {
        initializeMarket();

        System.out.print("Enter your name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) name = "Trader";

        user = new User(name, 10000.00);
        loadPortfolio();

        while (true) {
            System.out.println("\n===== STOCK TRADING PLATFORM =====");
            System.out.println("1. View market data");
            System.out.println("2. Buy stock");
            System.out.println("3. Sell stock");
            System.out.println("4. View portfolio");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> displayMarket();
                case "2" -> buyStock();
                case "3" -> sellStock();
                case "4" -> displayPortfolio();
                case "5" -> {
                    savePortfolio();
                    System.out.println("Portfolio saved. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}
