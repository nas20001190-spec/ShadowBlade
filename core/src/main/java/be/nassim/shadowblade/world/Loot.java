package be.nassim.shadowblade.world;

public class Loot {
    private final int x;
    private final int y;
    private final LootType type;
    private final boolean required;
    private boolean collected = false;
    private boolean discovered = false;

    public Loot(int x, int y, LootType type, boolean required) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.required = required;
    }

    public void collect() { collected = true; }
    public void discover() { discovered = true; }

    public int getX() { return x; }
    public int getY() { return y; }
    public LootType getType() { return type; }
    public boolean isRequired() { return required; }
    public boolean isCollected() { return collected; }
    public boolean isDiscovered() { return discovered; }
}
