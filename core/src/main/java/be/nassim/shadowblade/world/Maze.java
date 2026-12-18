package be.nassim.shadowblade.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Maze {
    private final int width;
    private final int height;
    private final boolean[][] walls;
    private final boolean[][] doors;
    private final List<Loot> loot = new ArrayList<>();

    public Maze(String[] rows) {
        height = rows.length;
        width = rows[0].length();
        walls = new boolean[width][height];
        doors = new boolean[width][height];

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

                LootType type = LootType.fromSymbol(c);
                if (type != null) {
                    loot.add(new Loot(x, y, type, true));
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

    public boolean isDoor(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return false;
        return doors[x][y];
    }

    public List<Loot> getLoot() {
        return Collections.unmodifiableList(loot);
    }
}
