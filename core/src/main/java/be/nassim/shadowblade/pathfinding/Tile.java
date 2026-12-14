package be.nassim.shadowblade.pathfinding;

import com.badlogic.gdx.ai.pfa.Connection;
import com.badlogic.gdx.utils.Array;

public class Tile {
    public final int x;
    public final int y;
    public final int index;
    final Array<Connection<Tile>> connections = new Array<>(4);

    public Tile(int x, int y, int index) {
        this.x = x;
        this.y = y;
        this.index = index;
    }
}
