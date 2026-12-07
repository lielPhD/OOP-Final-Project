package equipments;

public class Projector extends Equipment {
    public enum Connection { HDMI, VGA, BLUETOOTH }

    private Connection connection;

    public Projector() {}

    public Projector(String id, String name, int availableCount, int totalCount, String brand,
                     Status status, Condition condition, Connection connection) {
        super(id, name, availableCount, totalCount, brand, status, condition, 2);
        this.connection = connection;
    }

    public Connection getConnection() { return connection; }
}
