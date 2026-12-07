package equipments;

public class LaptopCharger extends Equipment {
    private String model;

    public LaptopCharger() {}

    public LaptopCharger(String id, String name, int availableCount, int totalCount, String brand,
                         Status status, Condition condition, String model) {
        super(id, name, availableCount, totalCount, brand, status, condition, 2);
        this.model = model;
    }

    public String getModel() { return model; }
}
