package be.nassim.shadowblade.screen;

import be.nassim.shadowblade.ShadowBladeGame;
import be.nassim.shadowblade.ai.CombatSystem;
import be.nassim.shadowblade.ai.GuardState;
import be.nassim.shadowblade.ai.HearingSystem;
import be.nassim.shadowblade.ai.VisionSystem;
import be.nassim.shadowblade.entity.Guard;
import be.nassim.shadowblade.entity.Player;
import be.nassim.shadowblade.pathfinding.PathService;
import be.nassim.shadowblade.pathfinding.Tile;
import be.nassim.shadowblade.world.FogOfWar;
import be.nassim.shadowblade.world.Levels;
import be.nassim.shadowblade.world.LightingSystem;
import be.nassim.shadowblade.world.Loot;
import be.nassim.shadowblade.world.LootType;
import be.nassim.shadowblade.world.Maze;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.ai.pfa.GraphPath;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.util.ArrayList;
import java.util.List;

public class GameScreen extends ScreenAdapter {
    private static final Color WALL_COLOR            = new Color(0.25f, 0.25f, 0.30f, 1f);
    private static final Color FLOOR_COLOR           = new Color(0.12f, 0.12f, 0.14f, 1f);
    private static final Color ROOM_WALL_COLOR       = new Color(0.25f, 0.25f, 0.30f, 0.6f);
    private static final Color ROOM_FLOOR_COLOR      = new Color(0.12f, 0.12f, 0.14f, 0.6f);
    private static final Color PATH_COLOR            = new Color(0.30f, 0.60f, 0.90f, 1f);
    private static final Color PLAYER_COLOR          = new Color(0.90f, 0.20f, 0.20f, 1f);
    private static final Color DEAD_PLAYER_COLOR     = new Color(0.40f, 0.05f, 0.05f, 1f);
    private static final Color GUARD_COLOR           = new Color(0.95f, 0.75f, 0.20f, 1f);
    private static final Color CONE_COLOR            = new Color(1f, 0.9f, 0.4f, 0.25f);
    private static final Color CONE_SUSPICIOUS_COLOR = new Color(1f, 0.55f, 0.1f, 0.30f);
    private static final Color CONE_ALERT_COLOR      = new Color(1f, 0.2f, 0.2f, 0.35f);
    private static final Color GUARD_HEARING_COLOR   = new Color(1f, 1f, 1f, 0.05f);
    private static final Color BODY_COLOR            = new Color(0.35f, 0.35f, 0.35f, 1f);
    private static final Color SHOT_COLOR            = new Color(1f, 1f, 0.6f, 1f);
    private static final Color LOST_LIFE_COLOR       = new Color(0.15f, 0.15f, 0.15f, 1f);
    private static final Color HEARING_RING_COLOR    = new Color(0.5f, 0.7f, 1f, 0.12f);
    private static final Color HEARD_GUARD_COLOR     = new Color(0.5f, 0.8f, 1f, 0.9f);
    private static final Color TARGET_COLOR          = new Color(1f, 0.25f, 0.25f, 0.9f);
    private static final Color ALARM_COLOR           = new Color(1f, 0.1f, 0.1f, 1f);
    private static final Color COIN_COLOR            = new Color(1f, 0.85f, 0.25f, 1f);
    private static final Color GOLD_COLOR            = new Color(1f, 0.65f, 0.1f, 1f);
    private static final Color GOLD_SHINE_COLOR      = new Color(1f, 0.9f, 0.5f, 1f);
    private static final Color DIAMOND_COLOR         = new Color(0.55f, 0.9f, 1f, 1f);
    private static final Color DIAMOND_SHINE_COLOR   = new Color(0.85f, 0.97f, 1f, 1f);

    private static final float REMEMBERED_LOOT_ALPHA = 0.35f;
    private static final float CLICK_RADIUS = 0.6f;
    private static final float REPATH_INTERVAL = 0.25f;
    private static final float ALARM_DURATION = 4f;

    private final ShadowBladeGame game;
    private final Maze maze = new Maze(Levels.TEST);
    private final PathService paths = new PathService(maze);
    private final VisionSystem vision = new VisionSystem(maze);
    private final HearingSystem hearing = new HearingSystem();
    private final CombatSystem combat = new CombatSystem();
    private final FogOfWar fog = new FogOfWar(maze, vision);
    private final Player player = new Player(1, 1);
    private final List<Guard> guards = new ArrayList<>();
    private final List<Loot> loot = new ArrayList<>(maze.getLoot());
    private final LightingSystem lighting;
    private Guard target = null;
    private float repathTimer = 0f;
    private int currentRoom = -1;
    private int score = 0;
    private boolean victory = false;
    private boolean gameOver = false;
    private float endTimer = 0f;
    private float alarmTimer = 0f;
    private float elapsed = 0f;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(maze.getWidth(), maze.getHeight(), camera);
    private final OrthographicCamera hudCamera = new OrthographicCamera();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont hudFont;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector2 clickPos = new Vector2();
    private final Vector2 tmp = new Vector2();

    public GameScreen(ShadowBladeGame game) {
        this.game = game;

        Guard corridor = new Guard(paths, new GridPoint2(2, 9), new GridPoint2(27, 9));
        Guard lab = new Guard(paths, new GridPoint2(10, 16), new GridPoint2(19, 16),
            new GridPoint2(19, 12), new GridPoint2(10, 12));
        Guard garage = new Guard(paths, new GridPoint2(20, 7), new GridPoint2(28, 7),
            new GridPoint2(28, 1), new GridPoint2(20, 1));

        lab.watch(corridor, 3);
        corridor.watch(garage, 1);

        corridor.carry(LootType.GOLD);
        lab.carry(LootType.COIN);
        garage.carry(LootType.DIAMOND);

        guards.add(corridor);
        guards.add(lab);
        guards.add(garage);

        lighting = new LightingSystem(maze, player, guards);

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("fonts/BebasNeue-Regular.ttf"));
        FreeTypeFontParameter params = new FreeTypeFontParameter();
        params.size = 34;
        params.color = Color.WHITE;
        params.minFilter = Texture.TextureFilter.Linear;
        params.magFilter = Texture.TextureFilter.Linear;
        hudFont = generator.generateFont(params);
        generator.dispose();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                viewport.unproject(clickPos.set(screenX, screenY));
                onClick(clickPos.x, clickPos.y);
                return true;
            }
        });
    }

    private void onClick(float worldX, float worldY) {
        if (player.isDead()) return;

        target = findClickedGuard(worldX, worldY);
        if (target != null) {
            repathTimer = 0f;
            return;
        }
        moveTo((int) Math.floor(worldX), (int) Math.floor(worldY));
    }

    private Guard findClickedGuard(float worldX, float worldY) {
        float r2 = CLICK_RADIUS * CLICK_RADIUS;
        return guards.stream()
            .filter(Guard::isAlive)
            .filter(this::isSeenByPlayer)
            .filter(g -> g.getPosition().dst2(worldX, worldY) <= r2)
            .findFirst()
            .orElse(null);
    }

    private void moveTo(int tileX, int tileY) {
        GraphPath<Tile> newPath = paths.findPath(player.getNextTileX(), player.getNextTileY(), tileX, tileY);
        if (newPath != null) {
            player.followPath(newPath);
        }
    }

    private void updateTarget(float delta) {
        if (target == null) return;
        if (!target.isAlive() || player.isDead()) {
            target = null;
            return;
        }
        repathTimer -= delta;
        if (repathTimer <= 0f) {
            repathTimer = REPATH_INTERVAL;
            moveTo(target.getTileX(), target.getTileY());
        }
    }

    @Override
    public void render(float delta) {
        elapsed += delta;
        if (alarmTimer > 0) alarmTimer -= delta;

        updateTarget(delta);
        player.update(delta);
        for (Guard guard : guards) {
            if (!guard.isAlive()) continue;
            guard.update(delta);

            boolean sees = !player.isDead() && vision.canSee(guard, player.getPosition());
            boolean hears = hearing.canHear(guard, player);
            guard.updatePerception(sees, hears, player.getTileX(), player.getTileY());

            if (combat.tryKnife(player, guard)) {
                for (LootType type : guard.getCarried()) {
                    loot.add(new Loot(guard.getTileX(), guard.getTileY(), type, false));
                }
            }
            combat.updateShooting(guard, player, delta);
        }
        checkBodies();
        collectLoot();
        fog.update(player);

        int room = fog.getRoomId(player.getTileX(), player.getTileY());
        if (room >= 0) currentRoom = room;
        discoverLoot();

        boolean allGuardsDead = guards.stream().noneMatch(Guard::isAlive);
        boolean allLootCollected = loot.stream().filter(Loot::isRequired).allMatch(Loot::isCollected);
        if (!victory && !gameOver && (allGuardsDead || allLootCollected)) {
            victory = true;
            Gdx.app.log("ShadowBlade", "Victory! Score: " + score);
        }
        if (!gameOver && !victory && player.isDead()) {
            gameOver = true;
            Gdx.app.log("ShadowBlade", "Game over. Score: " + score);
        }

        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        camera.update();
        shapes.setProjectionMatrix(camera.combined);
        enableBlending();

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                shapes.setColor(maze.isWall(x, y) ? WALL_COLOR : FLOOR_COLOR);
                shapes.rect(x, y, 1, 1);
            }
        }
        shapes.end();

        lighting.render(player, camera);
        enableBlending();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        fog.draw(batch);
        batch.end();
        enableBlending();

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawCurrentRoom();
        drawAlarm();
        drawLoot();
        drawEntities();
        drawHealth();
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        drawHearing();
        drawTargetMarker();
        shapes.end();

        drawHud();

        if (victory || gameOver) {
            endTimer += delta;
            if (endTimer > 1.5f) {
                if (victory) game.showVictory(score);
                else game.showGameOver(score);
            }
        }
    }

    private void enableBlending() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    private void checkBodies() {
        for (Guard body : guards) {
            if (body.isAlive() || body.isBodyFound()) continue;
            for (Guard watcher : guards) {
                if (!watcher.isAlive()) continue;
                if (vision.canSee(watcher, body.getPosition())) {
                    body.markBodyFound();
                    guards.stream().filter(Guard::isAlive).forEach(Guard::raiseAlarm);
                    alarmTimer = ALARM_DURATION;
                    Gdx.app.log("ShadowBlade", "A guard found a body: alarm raised!");
                    break;
                }
            }
        }
    }

    private void discoverLoot() {
        for (Loot item : loot) {
            if (!item.isDiscovered() && isVisibleToPlayer(item.getX() + 0.5f, item.getY() + 0.5f)) {
                item.discover();
            }
        }
    }

    private void collectLoot() {
        if (player.isDead()) return;
        for (Loot item : loot) {
            if (!item.isCollected() && item.getX() == player.getTileX() && item.getY() == player.getTileY()) {
                item.collect();
                item.discover();
                score += item.getType().getValue();
            }
        }
    }

    private boolean isVisibleToPlayer(float x, float y) {
        if (fog.playerCanSee(player, tmp.set(x, y))) return true;
        int itemRoom = fog.getRoomId((int) x, (int) y);
        return currentRoom >= 0 && itemRoom == currentRoom;
    }

    private void drawCurrentRoom() {
        if (currentRoom < 0) return;
        for (GridPoint2 t : fog.getRoomArea(currentRoom)) {
            shapes.setColor(maze.isWall(t.x, t.y) ? ROOM_WALL_COLOR : ROOM_FLOOR_COLOR);
            shapes.rect(t.x, t.y, 1, 1);
        }
    }

    private void drawAlarm() {
        if (alarmTimer <= 0) return;
        float pulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 10f);
        shapes.setColor(ALARM_COLOR.r, ALARM_COLOR.g, ALARM_COLOR.b, 0.08f + 0.17f * pulse);
        shapes.rect(0, 0, maze.getWidth(), maze.getHeight());
    }

    private void drawLoot() {
        for (Loot item : loot) {
            if (item.isCollected() || !item.isDiscovered()) continue;
            float cx = item.getX() + 0.5f;
            float cy = item.getY() + 0.5f;
            float alpha = isVisibleToPlayer(cx, cy) ? 1f : REMEMBERED_LOOT_ALPHA;

            switch (item.getType()) {
                case COIN:
                    setColor(COIN_COLOR, alpha);
                    shapes.circle(cx, cy, 0.17f, 16);
                    break;
                case GOLD:
                    setColor(GOLD_COLOR, alpha);
                    shapes.rect(cx - 0.28f, cy - 0.14f, 0.56f, 0.28f);
                    setColor(GOLD_SHINE_COLOR, alpha);
                    shapes.rect(cx - 0.22f, cy + 0.04f, 0.44f, 0.06f);
                    break;
                case DIAMOND:
                    setColor(DIAMOND_COLOR, alpha);
                    shapes.triangle(cx - 0.24f, cy + 0.05f, cx + 0.24f, cy + 0.05f, cx, cy - 0.28f);
                    setColor(DIAMOND_SHINE_COLOR, alpha);
                    shapes.triangle(cx - 0.24f, cy + 0.05f, cx + 0.24f, cy + 0.05f, cx, cy + 0.25f);
                    break;
            }
        }
    }

    private void setColor(Color color, float alpha) {
        shapes.setColor(color.r, color.g, color.b, color.a * alpha);
    }

    private void drawEntities() {
        for (Guard guard : guards) {
            if (!guard.isAlive() || !isSeenByPlayer(guard)) continue;
            shapes.setColor(GUARD_HEARING_COLOR);
            shapes.circle(guard.getPosition().x, guard.getPosition().y,
                guard.getHearingRadius() * player.getNoiseMultiplier(), 32);
            drawVisionCone(guard);
        }

        shapes.setColor(PATH_COLOR);
        for (Tile t : player.getPath()) {
            shapes.rect(t.x + 0.4f, t.y + 0.4f, 0.2f, 0.2f);
        }

        for (Guard guard : guards) {
            if (!isSeenByPlayer(guard)) continue;
            if (guard.isAlive()) {
                drawCharacter(guard.getPosition(), guard.getFacing(), GUARD_COLOR);
            } else {
                shapes.setColor(BODY_COLOR);
                shapes.circle(guard.getPosition().x, guard.getPosition().y, 0.35f, 20);
            }
        }

        for (Guard guard : guards) {
            if (guard.isAlive() && guard.isShotVisible()) {
                shapes.setColor(SHOT_COLOR);
                shapes.rectLine(guard.getPosition().x, guard.getPosition().y,
                    player.getPosition().x, player.getPosition().y, 0.06f);
            }
        }

        if (player.isDead()) {
            shapes.setColor(DEAD_PLAYER_COLOR);
            shapes.circle(player.getPosition().x, player.getPosition().y, 0.35f, 20);
        } else {
            drawCharacter(player.getPosition(), player.getFacing(), PLAYER_COLOR);
        }
    }

    private boolean isSeenByPlayer(Guard guard) {
        return isVisibleToPlayer(guard.getPosition().x, guard.getPosition().y);
    }

    private void drawTargetMarker() {
        if (target == null || !target.isAlive() || !isSeenByPlayer(target)) return;
        shapes.setColor(TARGET_COLOR);
        shapes.circle(target.getPosition().x, target.getPosition().y, 0.55f, 28);
        shapes.circle(target.getPosition().x, target.getPosition().y, 0.6f, 28);
    }

    private void drawHearing() {
        if (player.isDead()) return;
        Vector2 p = player.getPosition();

        shapes.setColor(HEARING_RING_COLOR);
        shapes.circle(p.x, p.y, Player.HEARING_RADIUS, 48);

        shapes.setColor(HEARD_GUARD_COLOR);
        float r2 = Player.HEARING_RADIUS * Player.HEARING_RADIUS;
        for (Guard guard : guards) {
            if (!guard.isAlive() || !guard.hasPath() || isSeenByPlayer(guard)) continue;
            Vector2 g = guard.getPosition();
            if (g.dst2(p) <= r2) {
                shapes.circle(g.x, g.y, 0.4f, 20);
                shapes.circle(g.x, g.y, 0.65f, 24);
            }
        }
    }

    private void drawHud() {
        long discovered = loot.stream().filter(Loot::isRequired).filter(Loot::isDiscovered).count();
        long collected = loot.stream().filter(Loot::isRequired).filter(Loot::isCollected).count();
        String text = "SCORE " + score + "     LOOT " + collected + "/" + discovered;

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        layout.setText(hudFont, text);
        hudFont.draw(batch, text, hudCamera.viewportWidth - layout.width - 20, hudCamera.viewportHeight - 16);

        if (alarmTimer > 0) {
            String alarm = "ALARM";
            layout.setText(hudFont, alarm);
            hudFont.setColor(Color.RED);
            hudFont.draw(batch, alarm, (hudCamera.viewportWidth - layout.width) / 2f, hudCamera.viewportHeight - 16);
            hudFont.setColor(Color.WHITE);
        }

        batch.end();
        viewport.apply();
    }

    private Color coneColor(Guard guard) {
        if (guard.getState() == GuardState.ALERT) return CONE_ALERT_COLOR;
        if (guard.isSuspicious()) return CONE_SUSPICIOUS_COLOR;
        return CONE_COLOR;
    }

    private void drawCharacter(Vector2 pos, float facing, Color color) {
        shapes.setColor(color);
        shapes.circle(pos.x, pos.y, 0.35f, 20);
        shapes.setColor(Color.WHITE);
        shapes.circle(pos.x + MathUtils.cosDeg(facing) * 0.25f,
            pos.y + MathUtils.sinDeg(facing) * 0.25f, 0.08f, 10);
    }

    private void drawVisionCone(Guard guard) {
        Vector2 pos = guard.getPosition();
        int rays = 24;
        float viewAngle = guard.getViewAngle();
        float viewDistance = guard.getViewDistance();
        float start = guard.getFacing() - viewAngle / 2;
        float step = viewAngle / rays;

        shapes.setColor(coneColor(guard));

        for (int i = 0; i < rays; i++) {
            float a1 = start + i * step;
            float a2 = a1 + step;
            float d1 = vision.castRay(pos.x, pos.y, a1, viewDistance);
            float d2 = vision.castRay(pos.x, pos.y, a2, viewDistance);

            shapes.triangle(
                pos.x, pos.y,
                pos.x + MathUtils.cosDeg(a1) * d1, pos.y + MathUtils.sinDeg(a1) * d1,
                pos.x + MathUtils.cosDeg(a2) * d2, pos.y + MathUtils.sinDeg(a2) * d2
            );
        }
    }

    private void drawHealth() {
        int livesLeft = Player.MAX_HITS - player.getHits();
        float y = maze.getHeight() - 0.5f;
        for (int i = 0; i < Player.MAX_HITS; i++) {
            shapes.setColor(i < livesLeft ? PLAYER_COLOR : LOST_LIFE_COLOR);
            shapes.circle(0.8f + i * 0.6f, y, 0.22f, 16);
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        lighting.resize(viewport);
        hudCamera.setToOrtho(false, width, height);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        shapes.dispose();
        lighting.dispose();
        batch.dispose();
        fog.dispose();
        hudFont.dispose();
    }
}
