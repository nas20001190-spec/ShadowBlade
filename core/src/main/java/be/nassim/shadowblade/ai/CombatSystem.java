package be.nassim.shadowblade.ai;

import be.nassim.shadowblade.entity.Guard;
import be.nassim.shadowblade.entity.Player;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class CombatSystem {
    public static final float KNIFE_RANGE = 0.8f;
    public static final float BACK_ANGLE = 90f;

    public boolean tryKnife(Player player, Guard guard) {
        if (!guard.isAlive() || guard.seesPlayer() || player.isDead()) return false;

        Vector2 guardPos = guard.getPosition();
        Vector2 playerPos = player.getPosition();
        float dx = playerPos.x - guardPos.x;
        float dy = playerPos.y - guardPos.y;

        if (dx * dx + dy * dy > KNIFE_RANGE * KNIFE_RANGE) return false;

        float angleToPlayer = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
        float diff = Math.abs(VisionSystem.angleDifference(guard.getFacing(), angleToPlayer));
        if (diff < BACK_ANGLE) return false;

        guard.kill();
        return true;
    }

    public void updateShooting(Guard guard, Player player, float delta) {
        if (!guard.isAlive() || player.isDead()) return;

        if (guard.seesPlayer()) {
            guard.faceTowards(player.getPosition());
        }

        if (guard.updateWeapon(delta)) {
            player.hit();
        }
    }
}
