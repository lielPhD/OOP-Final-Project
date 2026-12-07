package equipments;

public class Camera extends Equipment {
    public enum Type { DSLR, WEBCAM, MIRRORLESS }

    private Type type;

    public Camera() {}

    public Camera(String id, String name, int availableCount, int totalCount, String brand,
                  Status status, Condition condition, Type type) {
        super(id, name, availableCount, totalCount, brand, status, condition, 3);
        this.type = type;
    }

    public Type getType() { return type; }
}
