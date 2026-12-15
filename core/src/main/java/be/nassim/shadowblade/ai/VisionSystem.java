package be.nassim.shadowblade.ai;

import be.nassim.shadowblade.entity.Guard;
import be.nassim.shadowblade.world.Maze;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class VisionSystem {
    public static final float VIEW_DISTANCE = 6f;
    public static final float VIEW_ANGLE = 70f;
    private static final float STEP = 0.05f;

    private final Maze maze;

    public VisionSystem(Maze maze) {
        this.maze = maze;
    }

    public float castRay(float originX, float originY, float angleDeg, float maxDistance) {
        float dirX = MathUtils.cosDeg(angleDeg);
        float dirY = MathUtils.sinDeg(angleDeg);

        for (float d = 0; d < maxDistance; d += STEP) {
            int tileX = (int) Math.floor(originX + dirX * d);
            int tileY = (int) Math.floor(originY + dirY * d);
            if (maze.isWall(tileX, tileY)) {
                return d;
            }
        }
        return maxDistance;
    }

    public boolean canSee(Guard guard, Vector2 target) {
        Vector2 pos = guard.getPosition();
        float dx = target.x - pos.x;
        float dy = target.y - pos.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance > VIEW_DISTANCE) return false;

        float angleToTarget = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
        if (Math.abs(angleDifference(guard.getFacing(), angleToTarget)) > VIEW_ANGLE / 2) return false;

        return castRay(pos.x, pos.y, angleToTarget, distance) >= distance;
    }

    private static float angleDifference(float from, float to) {
        float diff = (to - from) % 360;
        if (diff > 180) diff -= 360;
        if (diff < -180) diff += 360;
        return diff;
    }
}
