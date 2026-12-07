package equipments;

public class VGA extends Equipment {
    private double lengthMeters;

    public VGA() {}

    public VGA(String id, String name, int availableCount, int totalCount, String brand,
               Status status, Condition condition, double lengthMeters) {
        super(id, name, availableCount, totalCount, brand, status, condition, 3);
        this.lengthMeters = lengthMeters;
    }

    public double getLengthMeters() { return lengthMeters; }
}
