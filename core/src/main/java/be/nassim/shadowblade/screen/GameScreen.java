package be.nassim.shadowblade.screen;

import be.nassim.shadowblade.entity.Player;
import be.nassim.shadowblade.pathfinding.GridGraph;
import be.nassim.shadowblade.pathfinding.ManhattanHeuristic;
import be.nassim.shadowblade.pathfinding.Tile;
import be.nassim.shadowblade.world.Levels;
import be.nassim.shadowblade.world.Maze;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.ai.pfa.DefaultGraphPath;
import com.badlogic.gdx.ai.pfa.indexed.IndexedAStarPathFinder;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameScreen extends ScreenAdapter {
    private static final Color WALL_COLOR   = new Color(0.25f, 0.25f, 0.30f, 1f);
    private static final Color FLOOR_COLOR  = new Color(0.12f, 0.12f, 0.14f, 1f);
    private static final Color PATH_COLOR   = new Color(0.30f, 0.60f, 0.90f, 1f);
    private static final Color PLAYER_COLOR = new Color(0.90f, 0.20f, 0.20f, 1f);

    private final Maze maze = new Maze(Levels.TEST);
    private final Player player = new Player(1, 1);

    private final GridGraph graph = new GridGraph(maze);
    private final IndexedAStarPathFinder<Tile> pathFinder = new IndexedAStarPathFinder<>(graph);
    private final ManhattanHeuristic heuristic = new ManhattanHeuristic();
    private final DefaultGraphPath<Tile> foundPath = new DefaultGraphPath<>();

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(maze.getWidth(), maze.getHeight(), camera);
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final Vector2 clickPos = new Vector2();

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                viewport.unproject(clickPos.set(screenX, screenY));
                onTileClicked((int) Math.floor(clickPos.x), (int) Math.floor(clickPos.y));
                return true;
            }
        });
    }

    private void onTileClicked(int tileX, int tileY) {
        Tile start = graph.getTile(player.getTileX(), player.getTileY());
        Tile end = graph.getTile(tileX, tileY);
        if (start == null || end == null) return;

        foundPath.clear();
        boolean found = pathFinder.searchNodePath(start, end, heuristic, foundPath);
        if (found) {
            player.followPath(foundPath);
        }
    }

    @Override
    public void render(float delta) {
        player.update(delta);

        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        camera.update();
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                shapes.setColor(maze.isWall(x, y) ? WALL_COLOR : FLOOR_COLOR);
                shapes.rect(x, y, 1, 1);
            }
        }

        shapes.setColor(PATH_COLOR);
        for (Tile t : player.getPath()) {
            shapes.rect(t.x + 0.4f, t.y + 0.4f, 0.2f, 0.2f);
        }

        shapes.setColor(PLAYER_COLOR);
        shapes.circle(player.getPosition().x, player.getPosition().y, 0.35f, 20);

        shapes.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}
