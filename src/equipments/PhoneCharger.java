package equipments;

public class PhoneCharger extends Equipment {
    public enum PortType { TYPE_C, LIGHTNING, MICRO_USB }

    private PortType portType;

    public PhoneCharger() {}

    public PhoneCharger(String id, String name, int availableCount, int totalCount, String brand,
                        Status status, Condition condition, PortType portType) {
        super(id, name, availableCount, totalCount, brand, status, condition, 3);
        this.portType = portType;
    }

    public PortType getPortType() { return portType; }
}
