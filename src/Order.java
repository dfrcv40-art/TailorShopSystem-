import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    private final String orderId;
    private final String customerPhone;
    private final LocalDate orderDate;
    private final List<Garment> garments = new ArrayList<>();
    private double depositPaid;
    private boolean collected;

    public Order(String orderId, String customerPhone, LocalDate orderDate, double depositPaid) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID is required");
        }
        if (customerPhone == null || customerPhone.isBlank()) {
            throw new IllegalArgumentException("Customer phone is required");
        }
        if (orderDate == null) {
            throw new IllegalArgumentException("Order date is required");
        }
        if (depositPaid < 0) {
            throw new IllegalArgumentException("Deposit cannot be negative");
        }
        this.orderId = orderId.trim();
        this.customerPhone = customerPhone.trim();
        this.orderDate = orderDate;
        this.depositPaid = depositPaid;
        this.collected = false;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public List<Garment> getGarments() {
        return Collections.unmodifiableList(garments);
    }

    public double getDepositPaid() {
        return depositPaid;
    }

    public boolean isCollected() {
        return collected;
    }

    public void addGarment(Garment garment) {
        if (garment == null) {
            throw new IllegalArgumentException("Garment cannot be null");
        }
        garments.add(garment);
    }

    public int maxWorkDays() {
        int max = 1;
        for (Garment g : garments) {
            if (g.workDays() > max) {
                max = g.workDays();
            }
        }
        return max;
    }

    public LocalDate fittingDate() {
        int fittingOffset = Math.max(1, maxWorkDays() / 2);
        return orderDate.plusDays(fittingOffset);
    }

    public LocalDate pickupDate() {
        return orderDate.plusDays(maxWorkDays());
    }

    public double totalFabricCost() {
        double sum = 0;
        for (Garment g : garments) {
            sum += g.fabricCost();
        }
        return sum;
    }

    public double totalWorkCost() {
        double sum = 0;
        for (Garment g : garments) {
            sum += g.workCost();
        }
        return sum;
    }

    public double totalAlterationCost() {
        double sum = 0;
        for (Garment g : garments) {
            sum += g.alterationTotal();
        }
        return sum;
    }

    public double grandTotal() {
        return totalFabricCost() + totalWorkCost() + totalAlterationCost();
    }

    public double remainingBalance() {
        return Math.max(0.0, grandTotal() - depositPaid);
    }

    public void recordPayment(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        depositPaid += amount;
        if (depositPaid >= grandTotal()) {
            collected = true;
        }
    }

    public void markCollected() {
        this.collected = true;
    }

    public String toCsvLine() {
        return String.join(",",
                orderId,
                customerPhone,
                orderDate.toString(),
                String.valueOf(depositPaid),
                String.valueOf(collected)
        );
    }

    @Override
    public String toString() {
        return "Order[" + orderId + ", phone=" + customerPhone
                + ", items=" + garments.size()
                + ", total=" + grandTotal()
                + ", paid=" + depositPaid
                + ", remaining=" + remainingBalance()
                + ", fitting=" + fittingDate()
                + ", pickup=" + pickupDate()
                + ", collected=" + collected + "]";
    }
}
