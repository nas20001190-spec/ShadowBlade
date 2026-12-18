package be.nassim.shadowblade.ai;

import be.nassim.shadowblade.entity.Guard;
import java.util.List;

public class NoiseSystem {

    public void emit(List<Guard> guards, float x, float y, float radius, Guard source) {
        float r2 = radius * radius;
        int tileX = (int) x;
        int tileY = (int) y;
        guards.stream()
            .filter(Guard::isAlive)
            .filter(g -> g != source)
            .filter(g -> g.getPosition().dst2(x, y) <= r2)
            .forEach(g -> g.notice(tileX, tileY));
    }
}
