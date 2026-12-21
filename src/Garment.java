import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Garment implements Alterable {
    private final String fabricType;
    private final double metres;
    private final double pricePerMetre;
    private final List<String> alterationNotes = new ArrayList<>();
    private final List<Double> alterationCosts = new ArrayList<>();

    protected Garment(String fabricType, double metres, double pricePerMetre) {
        if (fabricType == null || fabricType.isBlank()) {
            throw new IllegalArgumentException("Fabric type is required");
        }
        if (metres <= 0 || pricePerMetre < 0) {
            throw new IllegalArgumentException("Invalid fabric metres or price");
        }
        this.fabricType = fabricType.trim();
        this.metres = metres;
        this.pricePerMetre = pricePerMetre;
    }

    public String getFabricType() {
        return fabricType;
    }

    public double getMetres() {
        return metres;
    }

    public double getPricePerMetre() {
        return pricePerMetre;
    }

    public double fabricCost() {
        return metres * pricePerMetre;
    }

    public abstract double workCost();
    public abstract int workDays();

    public double calculatePrice() {
        return fabricCost() + workCost() + alterationTotal();
    }

    @Override
    public void addAlteration(String note, double cost) {
        if (note == null || note.isBlank() || cost < 0) {
            throw new IllegalArgumentException("Invalid alteration");
        }
        alterationNotes.add(note.trim());
        alterationCosts.add(cost);
    }

    @Override
    public double alterationTotal() {
        double sum = 0;
        for (double c : alterationCosts) {
            sum += c;
        }
        return sum;
    }

    public List<String> getAlterationNotes() {
        return Collections.unmodifiableList(alterationNotes);
    }

    public abstract String garmentType();

    public String toCsvLine(String orderId) {
        return String.join(",",
                orderId,
                garmentType(),
                fabricType,
                String.valueOf(metres),
                String.valueOf(pricePerMetre),
                String.valueOf(alterationTotal())
        );
    }

    @Override
    public String toString() {
        return garmentType() + " (" + fabricType + ", " + metres + "m, total=" + calculatePrice() + ")";
    }
}