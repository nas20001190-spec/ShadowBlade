package be.nassim.shadowblade.world;

import be.nassim.shadowblade.ai.VisionSystem;
import be.nassim.shadowblade.entity.Player;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class FogOfWar implements Disposable {
    public static final float VIEW_ANGLE = 110f;
    public static final float VIEW_DISTANCE = 8f;
    public static final float AURA_RADIUS = 1.5f;

    private static final int PIXELS_PER_TILE = 64;
    private static final int CONE_RAYS = 240;
    private static final int AURA_RAYS = 72;
    private static final float WALL_DEPTH = 0.4f;

    private final Maze maze;
    private final VisionSystem vision;
    private final FrameBuffer memory;
    private final TextureRegion memoryRegion;
    private final OrthographicCamera fogCamera = new OrthographicCamera();
    private final ShapeRenderer shapes = new ShapeRenderer();

    private final int[][] roomId;
    private final List<List<GridPoint2>> rooms = new ArrayList<>();
    private final List<List<GridPoint2>> roomAreas = new ArrayList<>();
    private boolean[] roomRevealed;

    public FogOfWar(Maze maze, VisionSystem vision) {
        this.maze = maze;
        this.vision = vision;

        int width = maze.getWidth() * PIXELS_PER_TILE;
        int height = maze.getHeight() * PIXELS_PER_TILE;
        memory = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
        memory.getColorBufferTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        memoryRegion = new TextureRegion(memory.getColorBufferTexture());
        memoryRegion.flip(false, true);

        fogCamera.setToOrtho(false, maze.getWidth(), maze.getHeight());

        memory.begin();
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        memory.end();

        roomId = new int[maze.getWidth()][maze.getHeight()];
        computeRooms();
    }

    private void computeRooms() {
        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                roomId[x][y] = -1;
            }
        }

        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                if (isRoomTile(x, y) && roomId[x][y] == -1) {
                    floodFill(x, y, rooms.size());
                }
            }
        }
        roomRevealed = new boolean[rooms.size()];

        for (List<GridPoint2> room : rooms) {
            boolean[][] taken = new boolean[maze.getWidth()][maze.getHeight()];
            List<GridPoint2> area = new ArrayList<>();
            for (GridPoint2 t : room) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        int x = t.x + dx;
                        int y = t.y + dy;
                        if (x < 0 || y < 0 || x >= maze.getWidth() || y >= maze.getHeight()) continue;
                        if (taken[x][y]) continue;
                        taken[x][y] = true;
                        area.add(new GridPoint2(x, y));
                    }
                }
            }
            roomAreas.add(area);
        }
    }

    private void floodFill(int startX, int startY, int id) {
        List<GridPoint2> tiles = new ArrayList<>();
        ArrayDeque<GridPoint2> queue = new ArrayDeque<>();
        queue.add(new GridPoint2(startX, startY));
        roomId[startX][startY] = id;

        while (!queue.isEmpty()) {
            GridPoint2 t = queue.poll();
            tiles.add(t);
            int[][] neighbours = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] n : neighbours) {
                int nx = t.x + n[0];
                int ny = t.y + n[1];
                if (isRoomTile(nx, ny) && roomId[nx][ny] == -1) {
                    roomId[nx][ny] = id;
                    queue.add(new GridPoint2(nx, ny));
                }
            }
        }
        rooms.add(tiles);
    }

    private boolean isRoomTile(int x, int y) {
        if (x < 0 || y < 0 || x >= maze.getWidth() || y >= maze.getHeight()) return false;
        return !maze.isWall(x, y) && !maze.isDoor(x, y);
    }

    public void update(Player player) {
        if (player.isDead()) return;
        Vector2 p = player.getPosition();

        memory.begin();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(fogCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0f);

        drawFan(p, player.getFacing() - VIEW_ANGLE / 2, VIEW_ANGLE, CONE_RAYS, VIEW_DISTANCE);
        drawFan(p, 0f, 360f, AURA_RAYS, AURA_RADIUS);

        int id = roomId[player.getTileX()][player.getTileY()];
        if (id >= 0 && !roomRevealed[id]) {
            roomRevealed[id] = true;
            for (GridPoint2 t : roomAreas.get(id)) {
                shapes.rect(t.x, t.y, 1, 1);
            }
        }

        shapes.end();
        memory.end();
    }

    private void drawFan(Vector2 origin, float startAngle, float totalAngle, int rays, float maxDistance) {
        float step = totalAngle / rays;
        float prevAngle = startAngle;
        float prevDist = rayLength(origin, prevAngle, maxDistance);

        for (int i = 1; i <= rays; i++) {
            float angle = startAngle + i * step;
            float dist = rayLength(origin, angle, maxDistance);

            shapes.triangle(
                origin.x, origin.y,
                origin.x + MathUtils.cosDeg(prevAngle) * prevDist, origin.y + MathUtils.sinDeg(prevAngle) * prevDist,
                origin.x + MathUtils.cosDeg(angle) * dist, origin.y + MathUtils.sinDeg(angle) * dist
            );

            prevAngle = angle;
            prevDist = dist;
        }
    }

    private float rayLength(Vector2 origin, float angle, float maxDistance) {
        float hit = vision.castRay(origin.x, origin.y, angle, maxDistance);
        return Math.min(hit + WALL_DEPTH, maxDistance);
    }

    public int getRoomId(int x, int y) {
        if (x < 0 || y < 0 || x >= maze.getWidth() || y >= maze.getHeight()) return -1;
        return roomId[x][y];
    }

    public List<GridPoint2> getRoomArea(int id) {
        return roomAreas.get(id);
    }

    public void draw(SpriteBatch batch) {
        batch.draw(memoryRegion, 0, 0, maze.getWidth(), maze.getHeight());
    }

    public boolean playerCanSee(Player player, Vector2 target) {
        if (player.isDead()) return false;
        Vector2 p = player.getPosition();
        float dx = target.x - p.x;
        float dy = target.y - p.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        float angle = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;

        boolean inAura = distance <= AURA_RADIUS;
        boolean inCone = distance <= VIEW_DISTANCE
            && Math.abs(VisionSystem.angleDifference(player.getFacing(), angle)) <= VIEW_ANGLE / 2;
        if (!inAura && !inCone) return false;

        return vision.castRay(p.x, p.y, angle, distance) >= distance;
    }

    public boolean isRoomRevealed(int id) {
        return id >= 0 && id < roomRevealed.length && roomRevealed[id];
    }

    @Override
    public void dispose() {
        memory.dispose();
        shapes.dispose();
    }
}
