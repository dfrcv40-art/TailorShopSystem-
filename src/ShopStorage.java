import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ShopStorage {
    private final Path dataDir;

    public ShopStorage(String folderName) {
        this.dataDir = Paths.get(folderName);
    }

    public void save(TailorShop shop) throws IOException {
        Files.createDirectories(dataDir);

        Path customersFile = dataDir.resolve("customers.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(customersFile, StandardCharsets.UTF_8)) {
            bw.write("name,phone,notes");
            bw.newLine();
            for (Customer c : shop.getAllCustomers()) {
                String line = String.join(",",
                        escape(c.getName()),
                        escape(c.getPhone()),
                        ""
                );
                bw.write(line);
                bw.newLine();
            }
        }

        Path ordersFile = dataDir.resolve("orders.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(ordersFile, StandardCharsets.UTF_8)) {
            bw.write("orderId,phone,orderDate,depositPaid,collected");
            bw.newLine();
            for (Order o : shop.getAllOrders()) {
                bw.write(o.toCsvLine());
                bw.newLine();
            }
        }

        Path garmentsFile = dataDir.resolve("garments.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(garmentsFile, StandardCharsets.UTF_8)) {
            bw.write("orderId,type,fabricType,metres,pricePerMetre,alterationTotal,extra1,extra2");
            bw.newLine();
            for (Order o : shop.getAllOrders()) {
                for (Garment g : o.getGarments()) {
                    String extra1 = "";
                    String extra2 = "";
                    if (g instanceof Dishdasha d) {
                        extra1 = escape(d.getCollarStyle());
                        extra2 = String.valueOf(d.isHasPocketEmbroidery());
                    } else if (g instanceof Suit s) {
                        extra1 = String.valueOf(s.isIncludesVest());
                        extra2 = String.valueOf(s.getFittingsRequired());
                    } else if (g instanceof Abaya a) {
                        extra1 = escape(a.getEmbroideryLevel());
                        extra2 = "NONE";
                    }
                    String line = String.join(",",
                            escape(o.getOrderId()),
                            escape(g.garmentType()),
                            escape(g.getFabricType()),
                            String.valueOf(g.getMetres()),
                            String.valueOf(g.getPricePerMetre()),
                            String.valueOf(g.alterationTotal()),
                            extra1,
                            extra2
                    );
                    bw.write(line);
                    bw.newLine();
                }
            }
        }
    }

    public void load(TailorShop shop) throws IOException {
        Path customersFile = dataDir.resolve("customers.csv");
        if (Files.exists(customersFile)) {
            try (BufferedReader br = Files.newBufferedReader(customersFile, StandardCharsets.UTF_8)) {
                String line;
                boolean first = true;
                while ((line = br.readLine()) != null) {
                    if (line.isBlank()) continue;
                    if (first) {
                        first = false;
                        if (line.startsWith("name,")) continue;
                    }
                    String[] p = line.split(",", -1);
                    if (p.length >= 2) {
                        String notes = (p.length >= 3) ? p[2] : "";
                        Customer c = new Customer(p[0], p[1], notes);
                        if (p.length >= 7) {
                            try {
                                new Measurements(
                                        c,
                                        Double.parseDouble(p[2]),
                                        Double.parseDouble(p[3]),
                                        Double.parseDouble(p[4]),
                                        Double.parseDouble(p[5]),
                                        Double.parseDouble(p[6])
                                );
                            } catch (Exception ignored) {
                            }
                        }
                        shop.addCustomer(c);
                    }
                }
            }
        }

        Map<String, Order> orderMap = new HashMap<>();
        Path ordersFile = dataDir.resolve("orders.csv");
        if (Files.exists(ordersFile)) {
            try (BufferedReader br = Files.newBufferedReader(ordersFile, StandardCharsets.UTF_8)) {
                String line;
                boolean first = true;
                while ((line = br.readLine()) != null) {
                    if (line.isBlank()) continue;
                    if (first) {
                        first = false;
                        if (line.startsWith("orderId,")) continue;
                    }
                    String[] p = line.split(",", -1);
                    if (p.length >= 5) {
                        Order o = new Order(
                                p[0],
                                p[1],
                                LocalDate.parse(p[2]),
                                Double.parseDouble(p[3])
                        );
                        if (Boolean.parseBoolean(p[4])) {
                            o.markCollected();
                        }
                        shop.addOrder(o);
                        orderMap.put(o.getOrderId(), o);
                    }
                }
            }
        }

        Path garmentsFile = dataDir.resolve("garments.csv");
        if (Files.exists(garmentsFile)) {
            try (BufferedReader br = Files.newBufferedReader(garmentsFile, StandardCharsets.UTF_8)) {
                String line;
                boolean first = true;
                while ((line = br.readLine()) != null) {
                    if (line.isBlank()) continue;
                    if (first) {
                        first = false;
                        if (line.startsWith("orderId,")) continue;
                    }
                    String[] p = line.split(",", -1);
                    if (p.length >= 8) {
                        Order o = orderMap.get(p[0]);
                        if (o == null) continue;
                        String type = p[1];
                        String fabric = p[2];
                        double metres = Double.parseDouble(p[3]);
                        double pricePerMetre = Double.parseDouble(p[4]);
                        double altTotal = Double.parseDouble(p[5]);

                        Garment g = switch (type) {
                            case "Dishdasha" -> new Dishdasha(
                                    fabric, metres, pricePerMetre,
                                    p[6].isBlank() ? "Classic" : p[6],
                                    Boolean.parseBoolean(p[7])
                            );
                            case "Suit" -> new Suit(
                                    fabric, metres, pricePerMetre,
                                    Boolean.parseBoolean(p[6]),
                                    Math.max(2, Integer.parseInt(p[7].matches("\\d+") ? p[7] : "2"))
                            );
                            case "Abaya" -> new Abaya(
                                    fabric, metres, pricePerMetre,
                                    p[6].isBlank() ? "NONE" : p[6]
                            );
                            default -> null;
                        };
                        if (g != null) {
                            if (altTotal > 0) {
                                g.addAlteration("Saved alteration", altTotal);
                            }
                            o.addGarment(g);
                        }
                    }
                }
            }
        }
    }

    private String escape(String value) {
        return value == null ? "" : value.replace(",", " ");
    }
}