public class Measurements {
    private static final double MIN_VALUE = 1.0;
    private static final double MAX_VALUE = 500.0;

    private Customer customer;
    private double length;
    private double chest;
    private double waist;
    private double shoulder;
    private double sleeve;

    public Measurements(Customer customer, double length, double chest,
                        double waist, double shoulder, double sleeve)
            throws InvalidMeasurementException {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }

        validate(length, "الطول");
        validate(chest, "الصدر");
        validate(waist, "الخصر");
        validate(shoulder, "الكتف");
        validate(sleeve, "الكم");

        this.customer = customer;
        this.length = length;
        this.chest = chest;
        this.waist = waist;
        this.shoulder = shoulder;
        this.sleeve = sleeve;
    }

    private void validate(double value, String fieldName)
            throws InvalidMeasurementException {
        if (value <= 0) {
            throw new InvalidMeasurementException(
                    "قياس " + fieldName + " غير صالح: يجب أن يكون أكبر من صفر."
            );
        }
        if (value < MIN_VALUE || value > MAX_VALUE) {
            throw new InvalidMeasurementException(
                    "قياس " + fieldName + " غير منطقي: يجب أن يكون بين " + MIN_VALUE + " و " + MAX_VALUE + "."
            );
        }
    }

    public Customer getCustomer() {
        return customer;
    }

    public double getLength() {
        return length;
    }

    public double getChest() {
        return chest;
    }

    public double getWaist() {
        return waist;
    }

    public double getShoulder() {
        return shoulder;
    }

    public double getSleeve() {
        return sleeve;
    }

    public String toCsvPart() {
        return length + "," + chest + "," + waist + "," + shoulder + "," + sleeve;
    }

    @Override
    public String toString() {
        return "Measurements{length=" + length
                + ", chest=" + chest
                + ", waist=" + waist
                + ", shoulder=" + shoulder
                + ", sleeve=" + sleeve + "}";
    }
}