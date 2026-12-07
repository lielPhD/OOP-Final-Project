package equipments;

public class Keyboard extends Equipment {
    public enum Connection { BLUETOOTH, WIRED }
    public enum Type { MEMBRANE, MECHANICAL }

    private Connection connection;
    private Type type;

    public Keyboard() {}

    public Keyboard(String id, String name, int availableCount, int totalCount, String brand,
                    Status status, Condition condition, Connection connection, Type type) {
        super(id, name, availableCount, totalCount, brand, status, condition, 3);
        this.connection = connection;
        this.type = type;
    }

    public Connection getConnection() { return connection; }
    public Type getType() { return type; }
}
