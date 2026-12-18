public class Customer {
    private String id;
    private String name;
    private String phone;
    private Measurements measurements;

    public Customer(String id, String name, String phone) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Customer ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.phone = phone.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public Measurements getMeasurements() {
        return measurements;
    }

    public void setMeasurements(Measurements measurements) {
        this.measurements = measurements;
    }

    public String toCsvLine() {
        String safeId = escapeCsv(id);
        String safeName = escapeCsv(name);
        String safePhone = escapeCsv(phone);

        if (measurements == null) {
            return safeId + "," + safeName + "," + safePhone;
        }

        return safeId + "," + safeName + "," + safePhone + ","
                + measurements.getLength() + ","
                + measurements.getChest() + ","
                + measurements.getWaist() + ","
                + measurements.getShoulder() + ","
                + measurements.getSleeve();
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(",", " ").trim();
    }

    @Override
    public String toString() {
        boolean hasMeasurements = (measurements != null);
        return "Customer{id='" + id + "', name='" + name + "', phone='" + phone
                + "', hasMeasurements=" + hasMeasurements + "}";
    }
}