package equipments;

public class Speaker extends Equipment {
    public enum PowerType { BATTERY, PLUGIN }

    private PowerType powerType;

    public Speaker() {}

    public Speaker(String id, String name, int availableCount, int totalCount, String brand,
                   Status status, Condition condition, PowerType powerType) {
        super(id, name, availableCount, totalCount, brand, status, condition, 3);
        this.powerType = powerType;
    }

    public PowerType getPowerType() { return powerType; }
}
