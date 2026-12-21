import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        TailorShop shop = new TailorShop();
        ShopStorage storage = new ShopStorage("data");

        try {
            storage.load(shop);
        } catch (IOException e) {
            System.out.println("Note: Could not load saved data yet (" + e.getMessage() + ")");
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Choose option: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> addCustomerFlow(shop, scanner);
                    case "2" -> createOrderFlow(shop, scanner);
                    case "3" -> showBreakdownFlow(shop, scanner);
                    case "4" -> showDueThisWeekFlow(shop);
                    case "5" -> recordPaymentFlow(shop, scanner);
                    case "6" -> showUnpaidOrdersFlow(shop);
                    case "7" -> {
                        storage.save(shop);
                        System.out.println("Data saved to data/*.csv. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid option. Please choose 1-7.");
                }
            } catch (InvalidMeasurementException | OrderNotFoundException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Input/System error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Tailor Shop Orders (Project 13) ===");
        System.out.println("1. Add customer & measurements");
        System.out.println("2. Create order with garments");
        System.out.println("3. Show order price breakdown & dates");
        System.out.println("4. List orders due this week");
        System.out.println("5. Record final payment / mark collected");
        System.out.println("6. List unpaid orders");
        System.out.println("7. Save and exit");
    }

    private static void addCustomerFlow(TailorShop shop, Scanner scanner) throws InvalidMeasurementException {
        System.out.print("ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        Customer c = new Customer(id,name,phone);

        double length = readDouble(scanner, "Length: ");
        double chest = readDouble(scanner, "Chest: ");
        double waist = readDouble(scanner, "Waist: ");
        double shoulder = readDouble(scanner, "Shoulder: ");
        double sleeve = readDouble(scanner, "Sleeve: ");

        Measurements m = new Measurements(c, length, chest, waist, shoulder, sleeve);
        c.setMeasurements(m);
        shop.addCustomer(c);
        System.out.println("Saved customer: " + c + " | " + m);
    }

    private static void createOrderFlow(TailorShop shop, Scanner scanner) {
        System.out.print("Customer phone: ");
        String phone = scanner.nextLine().trim();
        Customer c = shop.findCustomer(phone);
        if (c == null) {
            System.out.println("Customer not found. Add customer first.");
            return;
        }

        double deposit = readDouble(scanner, "Deposit paid: ");
        Order order = new Order(shop.nextOrderId(), phone, LocalDate.now(), deposit);

        int count = readInt(scanner, "How many garments? ");
        for (int i = 0; i < count; i++) {
            System.out.println("Garment #" + (i + 1) + " type (1=Dishdasha, 2=Suit, 3=Abaya): ");
            String type = scanner.nextLine().trim();
            System.out.print("Fabric type: ");
            String fabric = scanner.nextLine();
            double metres = readDouble(scanner, "Metres: ");
            double pricePerMetre = readDouble(scanner, "Price per metre: ");

            Garment garment = switch (type) {
                case "1" -> {
                    System.out.print("Collar style: ");
                    String collar = scanner.nextLine();
                    boolean emb = readBoolean(scanner, "Pocket embroidery (true/false): ");
                    yield new Dishdasha(fabric, metres, pricePerMetre, collar, emb);
                }
                case "2" -> {
                    boolean vest = readBoolean(scanner, "Includes vest (true/false)? ");
                    int fittings = readInt(scanner, "Fittings count (>=2): ");
                    yield new Suit(fabric, metres, pricePerMetre, vest, fittings);
                }
                case "3" -> {
                    System.out.print("Embroidery level (NONE/LIGHT/HEAVY): ");
                    String level = scanner.nextLine();
                    yield new Abaya(fabric, metres, pricePerMetre, level);
                }
                default -> throw new IllegalArgumentException("Unknown garment type");
            };

            boolean addAlt = readBoolean(scanner, "Add alteration (true/false)? ");
            if (addAlt) {
                System.out.print("Alteration note: ");
                String note = scanner.nextLine();
                double cost = readDouble(scanner, "Alteration cost: ");
                garment.addAlteration(note, cost);
            }
            order.addGarment(garment);
        }

        shop.addOrder(order);
        System.out.println("Created: " + order);
    }

    private static void showBreakdownFlow(TailorShop shop, Scanner scanner) throws OrderNotFoundException {
        System.out.print("Order ID: ");
        Order o = shop.findOrder(scanner.nextLine().trim());
        System.out.println(o);
        System.out.printf("Fabric: %.2f | Work: %.2f | Extras: %.2f | Total: %.2f%n",
                o.totalFabricCost(), o.totalWorkCost(), o.totalAlterationCost(), o.grandTotal());
        System.out.println("Fitting date: " + o.fittingDate() + " | Pickup date: " + o.pickupDate());
    }

    private static void showDueThisWeekFlow(TailorShop shop) {
        List<Order> list = shop.ordersDueThisWeek(LocalDate.now());
        if (list.isEmpty()) {
            System.out.println("No orders due this week.");
            return;
        }
        for (Order o : list) {
            System.out.println(o);
        }
    }

    private static void recordPaymentFlow(TailorShop shop, Scanner scanner) throws OrderNotFoundException {
        System.out.print("Order ID: ");
        Order o = shop.findOrder(scanner.nextLine().trim());
        double amount = readDouble(scanner, "Payment amount: ");
        o.recordPayment(amount);
        System.out.println("Updated: " + o);
    }

    private static void showUnpaidOrdersFlow(TailorShop shop) {
        List<Order> list = shop.unpaidOrders();
        if (list.isEmpty()) {
            System.out.println("No unpaid orders.");
            return;
        }
        for (Order o : list) {
            System.out.println(o);
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid integer.");
            }
        }
    }

    private static boolean readBoolean(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return Boolean.parseBoolean(scanner.nextLine().trim());
    }
}