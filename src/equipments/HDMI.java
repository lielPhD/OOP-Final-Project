package equipments;

public class HDMI extends Equipment {
    public enum Version { V2_0, V2_1, V2_2 }

    private Version version;
    private double lengthMeters;

    public HDMI() {}

    public HDMI(String id, String name, int availableCount, int totalCount, String brand,
                Status status, Condition condition, Version version, double lengthMeters) {
        super(id, name, availableCount, totalCount, brand, status, condition, 3);
        this.version = version;
        this.lengthMeters = lengthMeters;
    }

    public Version getVersion() { return version; }
    public double getLengthMeters() { return lengthMeters; }
}
