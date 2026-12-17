package be.nassim.shadowblade.entity;

public class Player extends Entity {
    public static final int MAX_HITS = 5;
    public static final float HEARING_RADIUS = 5f;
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
        if (isDead()) return;
        moveAlongPath(delta);
    }

    public void hit() {
        if (hits < MAX_HITS) hits++;
        if (isDead()) path.clear();
    }

    public float getNoiseMultiplier() {
        return hits >= 3 ? 2f : 1f;
    }

    public boolean isDead() { return hits >= MAX_HITS; }
    public int getHits() { return hits; }
}
