package be.nassim.shadowblade.entity;

public class Player extends Entity {
    private static final float BASE_SPEED = 7f;

    private int hits = 0;

    public Player(int tileX, int tileY) {
        super(tileX, tileY);
    }

    @Override
    protected float getSpeed() {
        if (hits >= 4) return BASE_SPEED * 0.35f;
        if (hits >= 1) return BASE_SPEED * 0.7f;
        return BASE_SPEED;
    }

    public void update(float delta) {
        moveAlongPath(delta);
    }

    public int getHits() { return hits; }
}
