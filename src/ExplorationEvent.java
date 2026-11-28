public class ExplorationEvent {
    public enum Type { ENCOUNTER, TREASURE, NOTHING }
    private final Type type;
    private final Enemy enemy;
    private final Item[] items;
    private final String message;

    public ExplorationEvent(Type type, Enemy enemy, Item[] items, String message) {
        this.type = type;
        this.enemy = enemy;
        this.items = items == null ? new Item[0] : items.clone();
        this.message = message;
    }
    public Type getType() { return type; }
    public Enemy getEnemy() { return enemy; }
    public Item[] getItems() { return items.clone(); }
    public String getMessage() { return message; }
}
