package Java;
import java.util.*;

//======= MAIN CLASS =======
public class RestaurantOrderingSystem {
 private static Scanner sc = new Scanner(System.in);
 private static List<Table> tables = new ArrayList<>();
 private static List<MenuItem> menu = new ArrayList<>();
 private static List<Order> orders = new ArrayList<>();

 public static void main(String[] args) {
     seedData();
     int choice;
     do {
         System.out.println("\n===== RESTAURANT ORDERING SYSTEM =====");
         System.out.println("1. Add Table");
         System.out.println("2. Add Menu Item");
         System.out.println("3. Seat Customer");
         System.out.println("4. Create Order");
         System.out.println("5. Generate Bill & Payment");
         System.out.println("6. View Tables");
         System.out.println("7. View Menu");
         System.out.println("8. Exit");
         System.out.print("Enter choice: ");
         choice = readInt();

         switch (choice) {
             case 1 -> addTable();
             case 2 -> addMenuItem();
             case 3 -> seatCustomer();
             case 4 -> createOrder();
             case 5 -> generateBill();
             case 6 -> showTables();
             case 7 -> showMenu();
             case 8 -> System.out.println("Exiting... Thank you!");
             default -> System.out.println("Invalid option!");
         }
     } while (choice != 8);
 }

 // ======= SAMPLE DATA =======
 static void seedData() {
     tables.add(new Table(1, 4));
     tables.add(new Table(2, 2));
     menu.add(new MenuItem("Pizza", 8.5));
     menu.add(new MenuItem("Pasta", 7.2));
     menu.add(new MenuItem("Coke", 1.5));
 }

 // ======= ADD TABLE =======
 static void addTable() {
     System.out.print("Enter Table ID: ");
     int id = readInt();
     System.out.print("Enter Capacity: ");
     int cap = readInt();
     tables.add(new Table(id, cap));
     System.out.println("Table added successfully!");
 }

 // ======= ADD MENU ITEM =======
 static void addMenuItem() {
     System.out.print("Enter Item Name: ");
     String name = sc.nextLine();
     System.out.print("Enter Price: ");
     double price = readDouble();
     menu.add(new MenuItem(name, price));
     System.out.println("Menu item added!");
 }

 // ======= SEAT CUSTOMER =======
 static void seatCustomer() {
     showTables();
     System.out.print("Enter Table ID to seat customer: ");
     int id = readInt();
     Table t = findTable(id);
     if (t == null) {
         System.out.println("Table not found!");
         return;
     }
     if (t.isOccupied()) {
         System.out.println("Table already occupied!");
         return;
     }
     System.out.print("Enter Customer Name: ");
     String name = sc.nextLine();
     t.seatCustomer(name);
     System.out.println(name + " seated at Table " + id);
 }

 // ======= CREATE ORDER =======
 static void createOrder() {
     showTables();
     System.out.print("Enter Table ID: ");
     int id = readInt();
     Table t = findTable(id);
     if (t == null || !t.isOccupied()) {
         System.out.println("Invalid table or not occupied!");
         return;
     }
     Order order = new Order(t);
     showMenu();
     while (true) {
         System.out.print("Enter Menu Item number (0 to finish): ");
         int mid = readInt();
         if (mid == 0) break;
         if (mid < 1 || mid > menu.size()) {
             System.out.println("Invalid item!");
             continue;
         }
         System.out.print("Enter Quantity: ");
         int qty = readInt();
         order.addItem(menu.get(mid - 1), qty);
     }
     orders.add(order);
     System.out.println("Order created for Table " + t.getId());
 }

 // ======= GENERATE BILL =======
 static void generateBill() {
     if (orders.isEmpty()) {
         System.out.println("No orders placed yet!");
         return;
     }
     for (Order o : orders)
         System.out.println("Order " + o.getId() + " - Table " + o.getTable().getId());
     System.out.print("Enter Order ID to generate bill: ");
     int id = readInt();
     Order order = findOrder(id);
     if (order == null) {
         System.out.println("Invalid order!");
         return;
     }
     double subtotal = order.getTotal();
     double tax = subtotal * 0.05;
     double service = subtotal * 0.10;
     double total = subtotal + tax + service;

     System.out.println("\n====== BILL ======");
     for (OrderItem oi : order.getItems())
         System.out.println(oi.getQuantity() + " x " + oi.getItem().getName() + " = " + oi.getLineTotal());
     System.out.printf("Subtotal: %.2f\nTax (5%%): %.2f\nService (10%%): %.2f\nTotal: %.2f\n",
             subtotal, tax, service, total);
     System.out.print("Enter amount paid: ");
     double paid = readDouble();
     double change = paid - total;
     System.out.printf("Change: %.2f\nPayment successful!\n", change);
     order.getTable().freeTable();
 }

 // ======= DISPLAY =======
 static void showTables() {
     System.out.println("\n--- Tables ---");
     for (Table t : tables)
         System.out.println(t);
 }

 static void showMenu() {
     System.out.println("\n--- Menu ---");
     int i = 1;
     for (MenuItem m : menu)
         System.out.println(i++ + ". " + m);
 }

 // ======= FINDERS =======
 static Table findTable(int id) {
     for (Table t : tables)
         if (t.getId() == id) return t;
     return null;
 }

 static Order findOrder(int id) {
     for (Order o : orders)
         if (o.getId() == id) return o;
     return null;
 }

 // ======= SAFE INPUT =======
 static int readInt() {
     while (true) {
         try {
             return Integer.parseInt(sc.nextLine());
         } catch (Exception e) {
             System.out.print("Enter a valid number: ");
         }
     }
 }

 static double readDouble() {
     while (true) {
         try {
             return Double.parseDouble(sc.nextLine());
         } catch (Exception e) {
             System.out.print("Enter a valid amount: ");
         }
     }
 }
}

//======= SIMPLE CLASSES =======

class Table {
 private int id, capacity;
 private boolean occupied;
 private String customerName;

 public Table(int id, int capacity) {
     this.id = id;
     this.capacity = capacity;
     this.occupied = false;
 }

 public int getId() { return id; }
 public boolean isOccupied() { return occupied; }

 public void seatCustomer(String name) {
     occupied = true;
     customerName = name;
 }

 public void freeTable() {
     occupied = false;
     customerName = null;
 }

 public String toString() {
     return "Table " + id + " (Cap: " + capacity + ") - " + (occupied ? "Occupied by " + customerName : "Free");
 }
}

class MenuItem {
 private String name;
 private double price;
 public MenuItem(String name, double price) { this.name = name; this.price = price; }
 public String getName() { return name; }
 public double getPrice() { return price; }
 public String toString() { return name + " - Rs." + price; }
}

class OrderItem {
 private MenuItem item;
 private int quantity;
 public OrderItem(MenuItem item, int qty) { this.item = item; this.quantity = qty; }
 public MenuItem getItem() { return item; }
 public int getQuantity() { return quantity; }
 public double getLineTotal() { return item.getPrice() * quantity; }
}

class Order {
 private static int counter = 1;
 private int id;
 private Table table;
 private List<OrderItem> items = new ArrayList<>();

 public Order(Table table) {
     this.id = counter++;
     this.table = table;
 }

 public void addItem(MenuItem item, int qty) {
     items.add(new OrderItem(item, qty));
 }

 public double getTotal() {
     double sum = 0;
     for (OrderItem oi : items)
         sum += oi.getLineTotal();
     return sum;
 }

 public int getId() { return id; }
 public Table getTable() { return table; }
 public List<OrderItem> getItems() { return items; }
}