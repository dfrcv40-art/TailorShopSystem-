public class Suit extends Garment {
    private final boolean includesVest;
    private final int fittingsRequired;

    public Suit(String fabricType, double metres, double pricePerMetre,
                boolean includesVest, int fittingsRequired) {
        super(fabricType, metres, pricePerMetre);
        if (fittingsRequired < 2) {
            throw new IllegalArgumentException("Suit requires at least 2 fittings");
        }
        this.includesVest = includesVest;
        this.fittingsRequired = fittingsRequired;
    }

    public boolean isIncludesVest() {
        return includesVest;
    }

    public int getFittingsRequired() {
        return fittingsRequired;
    }

    @Override
    public double workCost() {
        double baseWork = 45000.0;
        double vestFee = includesVest ? 15000.0 : 0.0;
        double extraFittingFee = Math.max(0, fittingsRequired - 2) * 5000.0;
        return baseWork + vestFee + extraFittingFee;
    }

    @Override
    public int workDays() {
        return 7 + (includesVest ? 2 : 0) + Math.max(0, fittingsRequired - 2);
    }

    @Override
    public String garmentType() {
        return "Suit";
    }

    @Override
    public String toString() {
        return super.toString() + " [vest=" + includesVest
                + ", fittings=" + fittingsRequired
                + ", workDays=" + workDays() + "]";
    }
}
