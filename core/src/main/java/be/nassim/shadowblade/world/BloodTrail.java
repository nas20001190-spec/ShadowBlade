package be.nassim.shadowblade.world;

import com.badlogic.gdx.math.GridPoint2;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BloodTrail {
    private static final int MAX_DROPS = 300;
    private static final int GAP = 5;

    private final List<GridPoint2> drops = new ArrayList<>();
    private int lastX = -1;
    private int lastY = -1;
    private int stepCount = 0;

    public void step(int tileX, int tileY, int hits) {
        if (hits <= 0) return;
        if (tileX == lastX && tileY == lastY) return;
        lastX = tileX;
        lastY = tileY;

        int cycle = hits + GAP;
        if (stepCount % cycle < hits && drops.size() < MAX_DROPS) {
            drops.add(new GridPoint2(tileX, tileY));
        }
        stepCount++;
    }

    public List<GridPoint2> getDrops() {
        return Collections.unmodifiableList(drops);
    }
}
