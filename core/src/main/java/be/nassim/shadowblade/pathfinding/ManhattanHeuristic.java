package be.nassim.shadowblade.pathfinding;

import com.badlogic.gdx.ai.pfa.Heuristic;

public class ManhattanHeuristic implements Heuristic<Tile> {
    @Override
    public float estimate(Tile node, Tile endNode) {
        return Math.abs(node.x - endNode.x) + Math.abs(node.y - endNode.y);
    }
}
