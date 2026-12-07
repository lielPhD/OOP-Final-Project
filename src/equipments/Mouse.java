package equipments;

public class Mouse extends Equipment {
    public enum Connection { BLUETOOTH, WIRED }
    public enum Type { LASER, OPTICAL }

    private Connection connection;
    private Type type;

    public Mouse() {}

    public Mouse(String id, String name, int availableCount, int totalCount, String brand,
                 Status status, Condition condition, Connection connection, Type type) {
        super(id, name, availableCount, totalCount, brand, status, condition, 3);
        this.connection = connection;
        this.type = type;
    }

    public Connection getConnection() { return connection; }
    public Type getType() { return type; }
}
