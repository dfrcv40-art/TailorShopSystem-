public class Abaya extends Garment {
    private final String embroideryLevel; // NONE, LIGHT, HEAVY

    public Abaya(String fabricType, double metres, double pricePerMetre,
                 String embroideryLevel) {
        super(fabricType, metres, pricePerMetre);
        if (embroideryLevel == null || embroideryLevel.isBlank()) {
            throw new IllegalArgumentException("Embroidery level is required");
        }
        String normalized = embroideryLevel.trim().toUpperCase();
        if (!normalized.equals("NONE") && !normalized.equals("LIGHT") && !normalized.equals("HEAVY")) {
            throw new IllegalArgumentException("Embroidery level must be NONE, LIGHT, or HEAVY");
        }
        this.embroideryLevel = normalized;
    }

    public String getEmbroideryLevel() {
        return embroideryLevel;
    }

    @Override
    public double workCost() {
        return switch (embroideryLevel) {
            case "HEAVY" -> 35000.0;
            case "LIGHT" -> 18000.0;
            default -> 12000.0;
        };
    }

    @Override
    public int workDays() {
        return switch (embroideryLevel) {
            case "HEAVY" -> 6;
            case "LIGHT" -> 4;
            default -> 3;
        };
    }

    @Override
    public String garmentType() {
        return "Abaya";
    }

    @Override
    public String toString() {
        return super.toString() + " [embroidery=" + embroideryLevel
                + ", workDays=" + workDays() + "]";
    }
}