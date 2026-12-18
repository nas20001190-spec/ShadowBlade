package be.nassim.shadowblade.ai;

import be.nassim.shadowblade.entity.Guard;
import be.nassim.shadowblade.entity.Player;

public class CombatSystem {
    public static final float KNIFE_RANGE = 0.8f;

    public boolean tryKnife(Player player, Guard guard) {
        if (!guard.isAlive() || player.isDead()) return false;
        if (guard.getPosition().dst2(player.getPosition()) > KNIFE_RANGE * KNIFE_RANGE) return false;

        guard.kill();
        return true;
    }

    public boolean updateShooting(Guard guard, Player player, float delta) {
        if (!guard.isAlive() || player.isDead()) return false;

        if (guard.seesPlayer()) {
            guard.faceTowards(player.getPosition());
        }

        if (guard.updateWeapon(delta)) {
            player.hit();
            return true;
        }
        return false;
    }
}
