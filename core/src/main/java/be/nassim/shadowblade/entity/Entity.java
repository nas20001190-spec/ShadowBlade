package be.nassim.shadowblade.entity;

import be.nassim.shadowblade.pathfinding.Tile;
import com.badlogic.gdx.ai.pfa.GraphPath;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public abstract class Entity {
    protected final Vector2 position = new Vector2();
    protected final Array<Tile> path = new Array<>();
    protected float facing = 0f;

    protected Entity(int tileX, int tileY) {
        position.set(tileX + 0.5f, tileY + 0.5f);
    }

    protected abstract float getSpeed();

    public void followPath(GraphPath<Tile> newPath) {
        path.clear();
        for (int i = 0; i < newPath.getCount(); i++) {
            path.add(newPath.get(i));
        }
    }

    protected void moveAlongPath(float delta) {
        float remaining = getSpeed() * delta;

        while (remaining > 0 && path.size > 0) {
            Tile next = path.first();
            float targetX = next.x + 0.5f;
            float targetY = next.y + 0.5f;
            float dx = targetX - position.x;
            float dy = targetY - position.y;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);

            if (distance > 0.0001f) {
                facing = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
            }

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

    public boolean hasPath() { return path.size > 0; }
    public int getTileX() { return (int) position.x; }
    public int getTileY() { return (int) position.y; }
    public int getNextTileX() { return path.size > 0 ? path.first().x : getTileX(); }
    public int getNextTileY() { return path.size > 0 ? path.first().y : getTileY(); }
    public Vector2 getPosition() { return position; }
    public float getFacing() { return facing; }
    public Array<Tile> getPath() { return path; }
}
