package be.nassim.shadowblade.world;

public class Lamp {
    private final int x;
    private final int y;
    private boolean broken = false;
    private boolean discovered = false;

    public Lamp(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void smash() { broken = true; }
    public void discover() { discovered = true; }

    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isBroken() { return broken; }
    public boolean isDiscovered() { return discovered; }
}
