package be.nassim.shadowblade.world;

import com.badlogic.gdx.math.MathUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Maze {
    private final int width;
    private final int height;
    private final boolean[][] walls;
    private final boolean[][] doors;
    private final boolean[][] obstacles;
    private final List<Loot> loot = new ArrayList<>();
    private final List<Breakable> breakables = new ArrayList<>();
    private final List<Lamp> lamps = new ArrayList<>();

    public Maze(String[] rows) {
        height = rows.length;
        width = rows[0].length();
        walls = new boolean[width][height];
        doors = new boolean[width][height];
        obstacles = new boolean[width][height];

        for (int row = 0; row < height; row++) {
            String line = rows[row];
            if (line.length() != width) {
                throw new IllegalArgumentException("Row " + row + " has length "
                    + line.length() + ", expected " + width);
            }
            int y = height - 1 - row;
            for (int x = 0; x < width; x++) {
                char c = line.charAt(x);
                walls[x][y] = c == '#';
                doors[x][y] = c == 'D';

                LootType lootType = LootType.fromSymbol(c);
                if (lootType != null) {
                    loot.add(new Loot(x, y, lootType, true));
                }

                BreakableType breakableType = BreakableType.fromSymbol(c);
                if (breakableType != null) {
                    LootType contents = null;
                    if (breakableType == BreakableType.CRATE) {
                        contents = MathUtils.random() < 0.3f ? LootType.GOLD : LootType.COIN;
                    }
                    breakables.add(new Breakable(x, y, breakableType, contents));
                    obstacles[x][y] = true;
                }

                if (c == 'L') {
                    lamps.add(new Lamp(x, y));
                }
            }
        }
    }

    public int getWidth()  { return width; }
    public int getHeight() { return height; }

    public boolean isWall(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return true;
        return walls[x][y];
    }

    public boolean isBlocked(int x, int y) {
        if (isWall(x, y)) return true;
        return obstacles[x][y];
    }

    public void clearObstacle(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return;
        obstacles[x][y] = false;
    }

    public boolean isDoor(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return false;
        return doors[x][y];
    }

    public List<Loot> getLoot() { return Collections.unmodifiableList(loot); }
    public List<Breakable> getBreakables() { return Collections.unmodifiableList(breakables); }
    public List<Lamp> getLamps() { return Collections.unmodifiableList(lamps); }
}
