package be.nassim.shadowblade.entity;

import be.nassim.shadowblade.ai.GuardState;
import be.nassim.shadowblade.ai.VisionSystem;
import be.nassim.shadowblade.pathfinding.PathService;
import be.nassim.shadowblade.pathfinding.Tile;
import be.nassim.shadowblade.world.LootType;
import com.badlogic.gdx.ai.fsm.DefaultStateMachine;
import com.badlogic.gdx.ai.fsm.StateMachine;
import com.badlogic.gdx.ai.pfa.GraphPath;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import java.util.ArrayList;
import java.util.List;

public class Guard extends Entity {
    private static final float PATROL_SPEED = 2.5f;
    private static final float INVESTIGATE_SPEED = 3.5f;
    private static final float WAIT_TIME = 1.5f;
    private static final float TURN_SPEED = 150f;
    private static final float LOOK_AROUND_TIME = 2.5f;
    private static final float LOOK_AROUND_SPEED = 70f;

    private static final float SHOOT_REACTION_TIME = 0.5f;
    private static final float FIRE_INTERVAL = 1.0f;
    private static final float SHOT_FLASH_TIME = 0.1f;

    private static final float NORMAL_VIEW_ANGLE = 70f;
    private static final float NORMAL_VIEW_DISTANCE = 6f;
    private static final float SUSPICIOUS_VIEW_ANGLE = 110f;
    private static final float SUSPICIOUS_VIEW_DISTANCE = 8f;

    private static final int SEARCH_DISTANCE = 8;
    private static final float GUESS_RIGHT_CHANCE = 0.7f;

    private final PathService paths;
    private final Array<GridPoint2> waypoints;
    private final StateMachine<Guard, GuardState> stateMachine;
    private final List<LootType> carried = new ArrayList<>();

    private int currentWaypoint = 0;
    private float waitTimer = 0f;
    private float delta = 0f;

    private boolean alive = true;
    private boolean suspicious = false;
    private boolean seesPlayer = false;
    private final GridPoint2 interestPoint = new GridPoint2();
    private boolean noticed = false;
    private boolean bodyNoticed = false;
    private boolean alarm = false;
    private boolean bodyFound = false;
    private int lastBloodIndex = -1;
    private float lastSeenDirection = 0f;

    private Guard buddy = null;
    private int checkpointIndex = -1;
    private boolean buddyMissing = false;
    private boolean buddyReported = false;
    private boolean searchPending = false;
    private boolean searching = false;

    private final GridPoint2 investigateTarget = new GridPoint2();
    private boolean turning = false;
    private float lookTimer = 0f;
    private boolean searchAfter = false;
    private boolean searchRandom = false;
    private boolean searchStarted = false;

    private float shootTimer = SHOOT_REACTION_TIME;
    private float shotFlash = 0f;

    public Guard(PathService paths, GridPoint2... waypoints) {
        super(waypoints[0].x, waypoints[0].y);
        this.paths = paths;
        this.waypoints = new Array<>(waypoints);
        this.stateMachine = new DefaultStateMachine<>(this, GuardState.PATROL);
    }

    public void watch(Guard buddy, int checkpointIndex) {
        this.buddy = buddy;
        this.checkpointIndex = checkpointIndex;
    }

    public void carry(LootType type) {
        carried.add(type);
    }

    public void update(float delta) {
        if (!alive) return;
        this.delta = delta;
        stateMachine.update();
    }

    public void updatePerception(boolean sees, int playerTileX, int playerTileY, float playerFacing) {
        seesPlayer = sees;
        if (sees) {
            interestPoint.set(playerTileX, playerTileY);
            lastSeenDirection = playerFacing;
        }
    }

    public void notice(int x, int y) {
        if (!alive) return;
        interestPoint.set(x, y);
        noticed = true;
    }

    public void noticeBody(int x, int y) {
        notice(x, y);
        bodyNoticed = true;
    }

    public void raiseAlarm() {
        if (alive) alarm = true;
    }

    public boolean consumeAlarm() {
        boolean raised = alarm;
        alarm = false;
        return raised;
    }

    public void patrol() {
        if (hasPath()) {
            moveAlongPath(delta);
            if (!hasPath()) {
                waitTimer = WAIT_TIME;
                checkBuddy();
            }
            return;
        }

        if (waitTimer > 0) {
            waitTimer -= delta;
            return;
        }

        goToNextWaypoint();
    }

    private void checkBuddy() {
        if (searching || buddyReported) return;
        if (currentWaypoint == checkpointIndex && buddy != null && !buddy.isAlive()) {
            buddyMissing = true;
            buddyReported = true;
            searchPending = true;
        }
    }

    public boolean consumeBuddyMissing() {
        boolean missing = buddyMissing;
        buddyMissing = false;
        return missing;
    }

    private void goToNextWaypoint() {
        if (searching && currentWaypoint == route().size - 1) {
            searching = false;
            currentWaypoint = -1;
        } else if (!searching && searchPending && currentWaypoint == waypoints.size - 1) {
            searching = true;
            searchPending = false;
            currentWaypoint = -1;
        }

        currentWaypoint = (currentWaypoint + 1) % route().size;
        GridPoint2 target = route().get(currentWaypoint);
        moveTo(target.x, target.y);
    }

    private Array<GridPoint2> route() {
        return searching ? buddy.waypoints : waypoints;
    }

    private void moveTo(int x, int y) {
        GraphPath<Tile> newPath = paths.findPath(getNextTileX(), getNextTileY(), x, y);
        if (newPath != null) {
            followPath(newPath);
        }
    }

    public void beginInvestigation(boolean withReaction) {
        investigateTarget.set(interestPoint);
        noticed = false;
        lookTimer = 0f;
        searchStarted = false;
        searchAfter = !withReaction || bodyNoticed;
        searchRandom = bodyNoticed;
        bodyNoticed = false;

        if (withReaction) {
            path.clear();
            turning = true;
        } else {
            turning = false;
            moveTo(investigateTarget.x, investigateTarget.y);
            if (!hasPath()) lookTimer = LOOK_AROUND_TIME;
        }
    }

    public void updateInvestigationTarget() {
        noticed = false;
        if (bodyNoticed) {
            searchAfter = true;
            searchRandom = true;
            searchStarted = false;
            bodyNoticed = false;
        }
        if (investigateTarget.equals(interestPoint)) return;
        investigateTarget.set(interestPoint);
        lookTimer = 0f;
        if (!turning) {
            moveTo(investigateTarget.x, investigateTarget.y);
        }
    }

    public boolean investigate() {
        if (turning) {
            boolean done = turnTowards(investigateTarget.x + 0.5f, investigateTarget.y + 0.5f);
            if (done) {
                turning = false;
                moveTo(investigateTarget.x, investigateTarget.y);
                if (!hasPath()) lookTimer = LOOK_AROUND_TIME;
            }
            return false;
        }

        if (hasPath()) {
            moveAlongPath(delta);
            if (!hasPath()) lookTimer = LOOK_AROUND_TIME;
            return false;
        }

        if (lookTimer > 0) {
            lookTimer -= delta;
            facing += LOOK_AROUND_SPEED * delta;
            return false;
        }

        if (searchAfter && !searchStarted) {
            searchStarted = true;
            if (planSearch()) return false;
        }

        return true;
    }

    private boolean planSearch() {
        float direction;
        if (searchRandom) {
            direction = MathUtils.random(0, 3) * 90f;
        } else if (MathUtils.random() < GUESS_RIGHT_CHANCE) {
            direction = lastSeenDirection;
        } else {
            direction = lastSeenDirection + MathUtils.random(1, 3) * 90f;
        }

        float dirX = MathUtils.cosDeg(direction);
        float dirY = MathUtils.sinDeg(direction);
        float startX = investigateTarget.x + 0.5f;
        float startY = investigateTarget.y + 0.5f;
        int bestX = -1;
        int bestY = -1;

        for (int d = 1; d <= SEARCH_DISTANCE; d++) {
            int x = (int) Math.floor(startX + dirX * d);
            int y = (int) Math.floor(startY + dirY * d);
            if (!paths.isWalkable(x, y)) break;
            bestX = x;
            bestY = y;
        }

        if (bestX < 0) return false;
        investigateTarget.set(bestX, bestY);
        moveTo(bestX, bestY);
        return hasPath();
    }

    private boolean turnTowards(float x, float y) {
        float targetAngle = MathUtils.atan2(y - position.y, x - position.x) * MathUtils.radiansToDegrees;
        float diff = VisionSystem.angleDifference(facing, targetAngle);
        float maxStep = TURN_SPEED * delta;

        if (Math.abs(diff) <= maxStep) {
            facing = targetAngle;
            return true;
        }
        facing += Math.signum(diff) * maxStep;
        return false;
    }

    public void stopMoving() {
        path.clear();
    }

    public void becomeSuspicious() {
        suspicious = true;
    }

    public boolean updateWeapon(float delta) {
        if (shotFlash > 0) shotFlash -= delta;

        if (!seesPlayer) {
            shootTimer = SHOOT_REACTION_TIME;
            return false;
        }

        shootTimer -= delta;
        if (shootTimer <= 0) {
            shootTimer = FIRE_INTERVAL;
            shotFlash = SHOT_FLASH_TIME;
            return true;
        }
        return false;
    }

    public void faceTowards(Vector2 target) {
        faceTowards(target.x, target.y);
    }

    public void faceTowards(float x, float y) {
        facing = MathUtils.atan2(y - position.y, x - position.x) * MathUtils.radiansToDegrees;
    }

    public void kill() {
        alive = false;
        seesPlayer = false;
        path.clear();
    }

    public void markBodyFound() { bodyFound = true; }
    public void setLastBloodIndex(int index) { lastBloodIndex = index; }

    @Override
    protected float getSpeed() {
        return stateMachine.isInState(GuardState.INVESTIGATE) ? INVESTIGATE_SPEED : PATROL_SPEED;
    }

    public float getViewAngle() { return suspicious ? SUSPICIOUS_VIEW_ANGLE : NORMAL_VIEW_ANGLE; }
    public float getViewDistance() { return suspicious ? SUSPICIOUS_VIEW_DISTANCE : NORMAL_VIEW_DISTANCE; }

    public StateMachine<Guard, GuardState> getStateMachine() { return stateMachine; }
    public GuardState getState() { return stateMachine.getCurrentState(); }
    public List<LootType> getCarried() { return carried; }
    public int getLastBloodIndex() { return lastBloodIndex; }
    public boolean hasNoticed() { return noticed; }
    public boolean isBodyFound() { return bodyFound; }
    public boolean isSuspicious() { return suspicious; }
    public boolean isShotVisible() { return shotFlash > 0; }
    public boolean seesPlayer() { return seesPlayer; }
    public boolean isAlive() { return alive; }
}
