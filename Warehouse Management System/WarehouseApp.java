import java.util.*;

// --- Core User Class ---
abstract class User {
    protected int userId;
    protected String username;
    protected String password;
    protected String name;
    protected String contactInfo;
    protected String role;

    public User(int userId, String username, String password, String name, String contactInfo, String role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.name = name;
        this.contactInfo = contactInfo;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public int getUserId() { return userId; }

    public void login() {
        Logger.log(userId, role + " logged in");
        System.out.println(role + " " + username + " logged in.");
    }

    public void logout() {
        Logger.log(userId, role + " logged out");
        System.out.println(role + " " + username + " logged out.");
    }

    public abstract void showMenu(Scanner scanner, List<Warehouse> warehouses, List<User> users);
}

// --- Admin ---
class Admin extends User {
    public Admin(int id, String username, String password, String name, String contactInfo) {
        super(id, username, password, name, contactInfo, "Admin");
    }

    @Override
    public void showMenu(Scanner scanner, List<Warehouse> warehouses, List<User> users) {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Assign Role");
            System.out.println("2. Delete User");
            System.out.println("3. Delete Warehouse");
            System.out.println("4. Logout");
            System.out.print("Select: ");
            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter user ID to assign role: ");
                    int uid = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("Enter new role (Admin/Manager/Employee): ");
                    String newRole = scanner.nextLine();
                    for (User u : users) {
                        if (u.getUserId() == uid) {
                            assignRole(u, newRole);
                            break;
                        }
                    }
                    break;
                case 2:
                    System.out.print("Enter user ID to delete: ");
                    int delId = scanner.nextInt();
                    users.removeIf(u -> u.getUserId() == delId);
                    Logger.log(userId, "Deleted user with ID: " + delId);
                    break;
                case 3:
                    System.out.print("Enter warehouse ID to delete: ");
                    int wid = scanner.nextInt();
                    warehouses.removeIf(w -> w.getWarehouseId() == wid);
                    Logger.log(userId, "Deleted warehouse with ID: " + wid);
                    break;
                case 4:
                    return;
            }
        }
    }

    public void assignRole(User user, String newRole) {
        user.role = newRole;
        Logger.log(userId, "Assigned role " + newRole + " to " + user.username);
    }
}

// --- Manager ---
class Manager extends User {
    public Manager(int id, String username, String password, String name, String contactInfo) {
        super(id, username, password, name, contactInfo, "Manager");
    }

    @Override
    public void showMenu(Scanner scanner, List<Warehouse> warehouses, List<User> users) {
        while (true) {
            System.out.println("\n--- Manager Menu ---");
            System.out.println("1. Add Product");
            System.out.println("2. Edit Product");
            System.out.println("3. Delete Product");
            System.out.println("4. View Products");
            System.out.println("5. Logout");
            System.out.print("Select: ");
            int choice = scanner.nextInt();

            Warehouse wh = warehouses.get(0);
            switch (choice) {
                case 1:
                    System.out.print("Product Name: "); scanner.nextLine();
                    String name = scanner.nextLine();
                    System.out.print("Category: ");
                    String cat = scanner.nextLine();
                    System.out.print("Quantity: ");
                    int qty = scanner.nextInt();
                    System.out.print("Price: ");
                    double price = scanner.nextDouble();
                    int newId = wh.getProducts().size() + 1;
                    Product newP = new Product(newId, name, cat, qty, price, wh.getWarehouseId());
                    wh.addProduct(newP, userId);
                    break;
                case 2:
                    System.out.print("Enter product ID to edit: ");
                    int pid = scanner.nextInt(); scanner.nextLine();
                    Product p = wh.searchProductById(pid, userId);
                    if (p != null) {
                        System.out.print("New name: ");
                        String n = scanner.nextLine();
                        System.out.print("New price: ");
                        double pr = scanner.nextDouble();
                        p.setName(n); p.setPrice(pr);
                        Logger.log(userId, "Edited product " + pid);
                    }
                    break;
                case 3:
                    System.out.print("Product ID to delete: ");
                    int delId = scanner.nextInt();
                    wh.removeProduct(delId, userId);
                    break;
                case 4:
                    wh.listProducts();
                    break;
                case 5:
                    return;
            }
        }
    }
}

// --- Employee ---
class Employee extends User {
    public Employee(int id, String username, String password, String name, String contactInfo) {
        super(id, username, password, name, contactInfo, "Employee");
    }

    @Override
    public void showMenu(Scanner scanner, List<Warehouse> warehouses, List<User> users) {
        Warehouse wh = warehouses.get(0);
        while (true) {
            System.out.println("\n--- Employee Menu ---");
            System.out.println("1. View Products");
            System.out.println("2. Add Product");
            System.out.println("3. Logout");
            System.out.print("Select: ");
            int ch = scanner.nextInt(); scanner.nextLine();
            switch (ch) {
                case 1:
                    wh.listProducts();
                    break;
                case 2:
                    System.out.print("Product Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Category: ");
                    String category = scanner.nextLine();
                    System.out.print("Quantity: ");
                    int quantity = scanner.nextInt();
                    System.out.print("Price: ");
                    double price = scanner.nextDouble();
                    int newId = wh.getProducts().size() + 1;
                    Product newProduct = new Product(newId, name, category, quantity, price, wh.getWarehouseId());
                    wh.addProduct(newProduct, userId);
                    Logger.log(userId, "Added product: " + name);
                    break;
                case 3:
                    return;
            }
        }
    }
}

// --- Product Class ---
class Product {
    private int productId;
    private String name;
    private String category;
    private int quantity;
    private double price;
    private int warehouseId;

    public Product(int productId, String name, String category, int quantity, double price, int warehouseId) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.warehouseId = warehouseId;
    }

    public int getProductId() { return productId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return productId + ". " + name + " (" + category + ") - Qty: " + quantity + ", Price: $" + price;
    }
}

// --- Warehouse Class ---
class Warehouse {
    private int warehouseId;
    private String name;
    private String location;
    private int capacity;
    private int managerId;
    private List<Product> products;

    public Warehouse(int warehouseId, String name, String location, int capacity, int managerId) {
        this.warehouseId = warehouseId;
        this.name = name;
        this.location = location;
        this.capacity = capacity;
        this.managerId = managerId;
        this.products = new ArrayList<>();
    }

    public void addProduct(Product product, int userId) {
        products.add(product);
        Logger.log(userId, "Added product: " + product.getName());
    }

    public void removeProduct(int productId, int userId) {
        products.removeIf(p -> p.getProductId() == productId);
        Logger.log(userId, "Removed product with ID: " + productId);
    }

    public Product searchProductById(int productId, int userId) {
        for (Product p : products) {
            if (p.getProductId() == productId) {
                Logger.log(userId, "Searched product by ID: " + productId);
                return p;
            }
        }
        return null;
    }

    public void listProducts() {
        System.out.println("--- Product List ---");
        for (Product p : products) {
            System.out.println(p);
        }
    }

    public int getWarehouseId() { return warehouseId; }
    public List<Product> getProducts() { return products; }
}

// --- Log and Logger ---
class Log {
    private int logId;
    private int userId;
    private String action;
    private String timestamp;

    public Log(int logId, int userId, String action, String timestamp) {
        this.logId = logId;
        this.userId = userId;
        this.action = action;
        this.timestamp = timestamp;
    }

    public String toString() {
        return "[" + timestamp + "] User " + userId + ": " + action;
    }
}

class Logger {
    private static int count = 0;
    private static List<Log> logs = new ArrayList<>();

    public static void log(int userId, String action) {
        count++;
        logs.add(new Log(count, userId, action, new Date().toString()));
    }

    public static void showLogs() {
        System.out.println("--- System Logs ---");
        for (Log log : logs) {
            System.out.println(log);
        }
    }
}

// --- MAIN APPLICATION ---
public class WarehouseApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        List<User> users = new ArrayList<>();
        List<Warehouse> warehouses = new ArrayList<>();

        users.add(new Admin(1, "admin", "admin123", "Admin User", "admin@example.com"));
        users.add(new Manager(2, "manager", "mgr123", "Manager Mike", "mgr@example.com"));
        users.add(new Employee(3, "employee", "emp123", "Employee Emma", "emp@example.com"));

        warehouses.add(new Warehouse(1, "Central Warehouse", "Lagos", 5000, 2));

        System.out.println("=== Warehouse Management Login ===");
        System.out.print("Username: ");
        String uname = scanner.nextLine();
        System.out.print("Password: ");
        String pwd = scanner.nextLine();
        
        for (User user : users) {
            if (user.getUsername().equals(uname) && user.getPassword().equals(pwd)) {
                user.login();
                user.showMenu(scanner, warehouses, users);
                user.logout();
                Logger.showLogs();
                return;
            }
        }
        System.out.println("Invalid credentials.");
    }
}    
        