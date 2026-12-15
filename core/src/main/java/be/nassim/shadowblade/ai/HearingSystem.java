package be.nassim.shadowblade.ai;

import be.nassim.shadowblade.entity.Guard;
import be.nassim.shadowblade.entity.Player;

public class HearingSystem {

    public boolean canHear(Guard guard, Player player) {
        if (player.isDead() || !player.hasPath()) return false;

        float radius = guard.getHearingRadius() * player.getNoiseMultiplier();
        return guard.getPosition().dst2(player.getPosition()) <= radius * radius;
    }
}
