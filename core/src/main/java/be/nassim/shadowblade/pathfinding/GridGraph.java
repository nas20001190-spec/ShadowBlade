package be.nassim.shadowblade.pathfinding;

import be.nassim.shadowblade.world.Maze;
import com.badlogic.gdx.ai.pfa.Connection;
import com.badlogic.gdx.ai.pfa.DefaultConnection;
import com.badlogic.gdx.ai.pfa.indexed.IndexedGraph;
import com.badlogic.gdx.utils.Array;

public class GridGraph implements IndexedGraph<Tile> {
    private final Tile[][] tiles;
    private int nodeCount = 0;

    public GridGraph(Maze maze) {
        int w = maze.getWidth();
        int h = maze.getHeight();
        tiles = new Tile[w][h];

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                if (!maze.isBlocked(x, y)) {
                    tiles[x][y] = new Tile(x, y, nodeCount++);
                }
            }
        }

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                Tile tile = tiles[x][y];
                if (tile == null) continue;
                connect(tile, x + 1, y);
                connect(tile, x - 1, y);
                connect(tile, x, y + 1);
                connect(tile, x, y - 1);
            }
        }
    }

    private void connect(Tile from, int x, int y) {
        Tile to = getTile(x, y);
        if (to != null) {
            from.connections.add(new DefaultConnection<>(from, to));
        }
    }

    public Tile getTile(int x, int y) {
        if (x < 0 || y < 0 || x >= tiles.length || y >= tiles[0].length) return null;
        return tiles[x][y];
    }

    @Override
    public int getIndex(Tile node) {
        return node.index;
    }

    @Override
    public int getNodeCount() {
        return nodeCount;
    }

    @Override
    public Array<Connection<Tile>> getConnections(Tile fromNode) {
        return fromNode.connections;
    }
}
