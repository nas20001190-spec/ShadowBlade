package be.nassim.shadowblade.world;

public class Breakable {
    private final int x;
    private final int y;
    private final BreakableType type;
    private final LootType contents;
    private boolean broken = false;
    private boolean discovered = false;

    public Breakable(int x, int y, BreakableType type, LootType contents) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.contents = contents;
    }

    public void smash() { broken = true; }
    public void discover() { discovered = true; }

    public int getX() { return x; }
    public int getY() { return y; }
    public BreakableType getType() { return type; }
    public LootType getContents() { return contents; }
    public boolean isBroken() { return broken; }
    public boolean isDiscovered() { return discovered; }
}
