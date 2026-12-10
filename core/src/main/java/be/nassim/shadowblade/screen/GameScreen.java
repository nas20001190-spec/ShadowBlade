package be.nassim.shadowblade.screen;

import be.nassim.shadowblade.world.Levels;
import be.nassim.shadowblade.world.Maze;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameScreen extends ScreenAdapter {
    private static final Color WALL_COLOR = new Color(0.25f, 0.25f, 0.30f, 1f);
    private static final Color FLOOR_COLOR = new Color(0.12f, 0.12f, 0.14f, 1f);

    private final Maze maze = new Maze(Levels.TEST);
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(maze.getWidth(), maze.getHeight(), camera);
    private final ShapeRenderer shapes = new ShapeRenderer();

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        camera.update();

        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int x = 0; x < maze.getWidth(); x++){
            for (int y = 0; y < maze.getHeight(); y++) {
                shapes.setColor(maze.isWall(x, y) ? WALL_COLOR : FLOOR_COLOR);
                shapes.rect(x, y, 1, 1);
            }
        }
        shapes.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}
