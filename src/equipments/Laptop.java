package equipments;

public class Laptop extends Equipment {
    public enum OperatingSystem { WINDOWS, LINUX, MACOS }

    private OperatingSystem operatingSystem;

    public Laptop() {}

    public Laptop(String id, String name, int availableCount, int totalCount, String brand,
                  Status status, Condition condition, OperatingSystem operatingSystem) {
        super(id, name, availableCount, totalCount, brand, status, condition, 2);
        this.operatingSystem = operatingSystem;
    }

    public OperatingSystem getOperatingSystem() { return operatingSystem; }
}
