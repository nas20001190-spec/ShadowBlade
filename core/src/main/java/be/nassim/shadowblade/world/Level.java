package be.nassim.shadowblade.world;

import com.badlogic.gdx.math.GridPoint2;

import java.util.List;

public record Level(String name, String[] rows, GridPoint2 spawn, List<Level.GuardPlan> guards) {

    public record GuardPlan(List<GridPoint2> route, LootType carry, int buddy, int checkpoint) {

        public boolean hasBuddy() {
            return buddy >= 0;
        }
    }
}
