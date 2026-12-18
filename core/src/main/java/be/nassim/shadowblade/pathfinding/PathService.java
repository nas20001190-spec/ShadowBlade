package be.nassim.shadowblade.pathfinding;

import be.nassim.shadowblade.world.Maze;
import com.badlogic.gdx.ai.pfa.DefaultGraphPath;
import com.badlogic.gdx.ai.pfa.GraphPath;
import com.badlogic.gdx.ai.pfa.indexed.IndexedAStarPathFinder;

public class PathService {
    private final Maze maze;
    private final ManhattanHeuristic heuristic = new ManhattanHeuristic();
    private GridGraph graph;
    private IndexedAStarPathFinder<Tile> finder;

    public PathService(Maze maze) {
        this.maze = maze;
        rebuild();
    }

    public void rebuild() {
        graph = new GridGraph(maze);
        finder = new IndexedAStarPathFinder<>(graph);
    }

    public boolean isWalkable(int x, int y) {
        return graph.getTile(x, y) != null;
    }

    public GraphPath<Tile> findPath(int startX, int startY, int endX, int endY) {
        Tile start = graph.getTile(startX, startY);
        Tile end = graph.getTile(endX, endY);
        if (start == null || end == null) return null;

        DefaultGraphPath<Tile> result = new DefaultGraphPath<>();
        boolean found = finder.searchNodePath(start, end, heuristic, result);
        return found ? result : null;
    }
}
