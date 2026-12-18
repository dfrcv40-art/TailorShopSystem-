public class Dishdasha extends Garment {
    private final String collarStyle;
    private final boolean hasPocketEmbroidery;

    public Dishdasha(String fabricType, double metres, double pricePerMetre,
                     String collarStyle, boolean hasPocketEmbroidery) {
        super(fabricType, metres, pricePerMetre);
        if (collarStyle == null || collarStyle.isBlank()) {
            throw new IllegalArgumentException("Collar style is required");
        }
        this.collarStyle = collarStyle.trim();
        this.hasPocketEmbroidery = hasPocketEmbroidery;
    }

    public String getCollarStyle() {
        return collarStyle;
    }

    public boolean isHasPocketEmbroidery() {
        return hasPocketEmbroidery;
    }

    @Override
    public double workCost() {
        double baseWork = 15000.0;
        return hasPocketEmbroidery ? baseWork + 5000.0 : baseWork;
    }

    @Override
    public int workDays() {
        return hasPocketEmbroidery ? 4 : 3;
    }

    @Override
    public String garmentType() {
        return "Dishdasha";
    }

    @Override
    public String toString() {
        return super.toString() + " [collar=" + collarStyle
                + ", embroidery=" + hasPocketEmbroidery
                + ", workDays=" + workDays() + "]";
    }
}