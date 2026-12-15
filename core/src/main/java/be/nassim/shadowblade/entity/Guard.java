package be.nassim.shadowblade.entity;

import be.nassim.shadowblade.pathfinding.PathService;
import be.nassim.shadowblade.pathfinding.Tile;
import com.badlogic.gdx.ai.pfa.GraphPath;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.utils.Array;

public class Guard extends Entity {
    private static final float SPEED = 2.5f;
    private static final float WAIT_TIME = 1.5f;

    private final PathService paths;
    private final Array<GridPoint2> waypoints;
    private int currentWaypoint = 0;
    private float waitTimer = 0f;
    private boolean seesPlayer = false;
    private boolean alive = true;

    public Guard(PathService paths, GridPoint2... waypoints) {
        super(waypoints[0].x, waypoints[0].y);
        this.paths = paths;
        this.waypoints = new Array<>(waypoints);
    }

    @Override
    protected float getSpeed() {
        return SPEED;
    }

    public void update(float delta) {
        if (!alive) return;

        if (hasPath()) {
            moveAlongPath(delta);
            if (!hasPath()) {
                waitTimer = WAIT_TIME;
            }
            return;
        }

        if (waitTimer > 0) {
            waitTimer -= delta;
            return;
        }

        goToNextWaypoint();
    }

    private void goToNextWaypoint() {
        currentWaypoint = (currentWaypoint + 1) % waypoints.size;
        GridPoint2 target = waypoints.get(currentWaypoint);
        GraphPath<Tile> newPath = paths.findPath(getTileX(), getTileY(), target.x, target.y);
        if (newPath != null) {
            followPath(newPath);
        }
    }

    public boolean seesPlayer() { return seesPlayer; }
    public void setSeesPlayer(boolean seesPlayer) { this.seesPlayer = seesPlayer; }

    public boolean isAlive() { return alive; }

    public void kill() {
        alive = false;
        seesPlayer = false;
        path.clear();
    }
}
