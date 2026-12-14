package be.nassim.shadowblade.entity;

import be.nassim.shadowblade.pathfinding.Tile;
import com.badlogic.gdx.ai.pfa.GraphPath;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Player {
    private static final float BASE_SPEED = 7f;

    private final Vector2 position = new Vector2();
    private final Array<Tile> path = new Array<>();
    private int hits = 0;

    public Player(int tileX, int tileY) {
        position.set(tileX + 0.5f, tileY + 0.5f);
    }

    public void followPath(GraphPath<Tile> newPath) {
        path.clear();
        for (int i = 0; i < newPath.getCount(); i++) {
            path.add(newPath.get(i));
        }
    }

    public float getSpeed() {
        if (hits >= 4) return BASE_SPEED * 0.35f;
        if (hits >= 1) return BASE_SPEED * 0.7f;
        return BASE_SPEED;
    }

    public void update(float delta) {
        float remaining = getSpeed() * delta;

        while (remaining > 0 && path.size > 0) {
            Tile next = path.first();
            float targetX = next.x + 0.5f;
            float targetY = next.y + 0.5f;
            float dx = targetX - position.x;
            float dy = targetY - position.y;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);

            if (distance <= remaining) {
                position.set(targetX, targetY);
                remaining -= distance;
                path.removeIndex(0);
            } else {
                position.add(dx / distance * remaining, dy / distance * remaining);
                remaining = 0;
            }
        }
    }

    public int getTileX() { return (int) position.x; }
    public int getTileY() { return (int) position.y; }
    public Vector2 getPosition() { return position; }
    public Array<Tile> getPath() { return path; }
}
