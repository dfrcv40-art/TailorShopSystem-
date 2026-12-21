import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TailorShop {
    private final Map<String, Customer> customersByPhone = new HashMap<>();
    private final List<Order> orders = new ArrayList<>();
    private int orderCounter = 1;

    public void addCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        customersByPhone.put(customer.getPhone().trim(), customer);
    }

    public Customer findCustomer(String phone) {
        return customersByPhone.get(phone.trim());
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customersByPhone.values());
    }

    public String nextOrderId() {
        while (true) {
            String candidate = String.format("ORD%03d", orderCounter++);
            boolean exists = false;
            for (Order o : orders) {
                if (o.getOrderId().equalsIgnoreCase(candidate)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                return candidate;
            }
        }
    }

    public void addOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        orders.add(order);
    }

    public Order findOrder(String orderId) {
        for (Order o : orders) {
            if (o.getOrderId().equalsIgnoreCase(orderId.trim())) {
                return o;
            }
        }
        throw new OrderNotFoundException("Order not found: " + orderId);
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orders);
    }

    public List<Order> ordersDueThisWeek(LocalDate today) {
        LocalDate end = today.plusDays(7);
        List<Order> result = new ArrayList<>();
        for (Order o : orders) {
            LocalDate pickup = o.pickupDate();
            if (!pickup.isBefore(today) && !pickup.isAfter(end)) {
                result.add(o);
            }
        }
        result.sort(Comparator.comparing(Order::pickupDate));
        return result;
    }

    public List<Order> unpaidOrders() {
        List<Order> result = new ArrayList<>();
        for (Order o : orders) {
            if (o.remainingBalance() > 0.0 || !o.isCollected()) {
                result.add(o);
            }
        }
        return result;
    }
}