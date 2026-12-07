package equipments;

public class ExtensionCord extends Equipment {
    private int outletCount;
    private int maxWatts;
    private double lengthMeters;

    public ExtensionCord() {}

    public ExtensionCord(String id, String name, int availableCount, int totalCount, String brand,
                         Status status, Condition condition,
                         int outletCount, int maxWatts, double lengthMeters) {
        super(id, name, availableCount, totalCount, brand, status, condition, 3);
        this.outletCount = outletCount;
        this.maxWatts = maxWatts;
        this.lengthMeters = lengthMeters;
    }

    public int getOutletCount() { return outletCount; }
    public int getMaxWatts() { return maxWatts; }
    public double getLengthMeters() { return lengthMeters; }
}
