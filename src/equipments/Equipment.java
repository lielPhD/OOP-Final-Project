package equipments;

public abstract class Equipment {
    public enum Status { AVAILABLE, BORROWED }
    public enum Condition { WORKING, DAMAGED }

    private String id;
    private String name;
    private int availableCount;
    private int totalCount;
    private String brand;
    private Status status;
    private Condition condition;
    private int accessLevel;

    public Equipment() {}

    public Equipment(String id, String name, int availableCount, int totalCount, String brand,
                     Status status, Condition condition, int accessLevel) {
        this.id = id;
        this.name = name;
        this.availableCount = availableCount;
        this.totalCount = totalCount;
        this.brand = brand;
        this.status = status;
        this.condition = condition;
        this.accessLevel = accessLevel;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getAvailableCount() { return availableCount; }
    public int getTotalCount() { return totalCount; }
    public String getBrand() { return brand; }
    public Status getStatus() { return status; }
    public Condition getCondition() { return condition; }
    public int getAccessLevel() { return accessLevel; }

    public void setStatus(Status status) { this.status = status; }
    public void setCondition(Condition condition) { this.condition = condition; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }

    public void decreaseAvailable() { availableCount--; }
    public void increaseAvailable() { availableCount++; }
}
