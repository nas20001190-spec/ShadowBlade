package be.nassim.shadowblade.world;

import be.nassim.shadowblade.ai.GuardState;
import be.nassim.shadowblade.entity.Guard;
import be.nassim.shadowblade.entity.Player;
import box2dLight.ConeLight;
import box2dLight.PointLight;
import box2dLight.RayHandler;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LightingSystem implements Disposable {
    private static final int RAYS = 128;

    private static final float PLAYER_VIEW_ANGLE = 110f;
    private static final float PLAYER_VIEW_DISTANCE = 8f;
    private static final float PLAYER_AURA_RADIUS = 1.5f;

    private static final Color PLAYER_LIGHT      = new Color(1f, 0.95f, 0.85f, 0.9f);
    private static final Color TORCH_NORMAL      = new Color(1f, 0.9f, 0.5f, 0.5f);
    private static final Color TORCH_SUSPICIOUS  = new Color(1f, 0.55f, 0.15f, 0.55f);
    private static final Color TORCH_ALERT       = new Color(1f, 0.2f, 0.2f, 0.6f);

    private final World world;
    private final RayHandler rayHandler;
    private final ConeLight playerVision;
    private final PointLight playerAura;
    private final Map<Guard, ConeLight> torches = new HashMap<>();

    public LightingSystem(Maze maze, Player player, List<Guard> guards) {
        Box2D.init();
        world = new World(new Vector2(0, 0), true);
        createWalls(maze);

        RayHandler.useDiffuseLight(true);
        rayHandler = new RayHandler(world);
        rayHandler.setAmbientLight(0.03f, 0.03f, 0.04f, 1f);
        rayHandler.setBlurNum(1);

        playerVision = new ConeLight(rayHandler, RAYS, PLAYER_LIGHT, PLAYER_VIEW_DISTANCE,
            player.getPosition().x, player.getPosition().y, player.getFacing(), PLAYER_VIEW_ANGLE / 2f);
        playerAura = new PointLight(rayHandler, 64, PLAYER_LIGHT, PLAYER_AURA_RADIUS,
            player.getPosition().x, player.getPosition().y);

        for (Guard guard : guards) {
            ConeLight torch = new ConeLight(rayHandler, RAYS, TORCH_NORMAL, guard.getViewDistance(),
                guard.getPosition().x, guard.getPosition().y, guard.getFacing(), guard.getViewAngle() / 2f);
            torches.put(guard, torch);
        }
    }

    private void createWalls(Maze maze) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        PolygonShape box = new PolygonShape();
        box.setAsBox(0.5f, 0.5f);

        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                if (maze.isWall(x, y)) {
                    bodyDef.position.set(x + 0.5f, y + 0.5f);
                    world.createBody(bodyDef).createFixture(box, 0f);
                }
            }
        }
        box.dispose();
    }

    public void render(Player player, OrthographicCamera camera) {
        boolean playerAlive = !player.isDead();
        playerVision.setPosition(player.getPosition());
        playerVision.setDirection(player.getFacing());
        playerVision.setActive(playerAlive);
        playerAura.setPosition(player.getPosition());

        for (Map.Entry<Guard, ConeLight> entry : torches.entrySet()) {
            Guard guard = entry.getKey();
            ConeLight torch = entry.getValue();

            if (!guard.isAlive()) {
                torch.setActive(false);
                continue;
            }
            torch.setPosition(guard.getPosition());
            torch.setDirection(guard.getFacing());
            torch.setConeDegree(guard.getViewAngle() / 2f);
            torch.setDistance(guard.getViewDistance());
            torch.setColor(torchColor(guard));
        }

        rayHandler.setCombinedMatrix(camera);
        rayHandler.updateAndRender();
    }

    private Color torchColor(Guard guard) {
        if (guard.getState() == GuardState.ALERT) return TORCH_ALERT;
        if (guard.isSuspicious()) return TORCH_SUSPICIOUS;
        return TORCH_NORMAL;
    }

    public void resize(Viewport viewport) {
        rayHandler.useCustomViewport(viewport.getScreenX(), viewport.getScreenY(),
            viewport.getScreenWidth(), viewport.getScreenHeight());
    }

    @Override
    public void dispose() {
        rayHandler.dispose();
        world.dispose();
    }
}
