package be.nassim.shadowblade.screen;

import be.nassim.shadowblade.ShadowBladeGame;
import be.nassim.shadowblade.world.Level;
import be.nassim.shadowblade.world.Levels;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.List;

public class LevelSelectScreen extends ScreenAdapter {
    private static final float WIDTH = 1600f;
    private static final float HEIGHT = 960f;
    private static final float TILE = 13f;
    private static final float GAP = 60f;
    private static final float TOP_ROW_Y = 520f;
    private static final float BOTTOM_ROW_Y = 200f;
    private static final int TOP_ROW_COUNT = 3;

    private static final Color WALL_COLOR   = new Color(0.25f, 0.25f, 0.30f, 1f);
    private static final Color FLOOR_COLOR  = new Color(0.12f, 0.12f, 0.14f, 1f);
    private static final Color DOOR_COLOR   = new Color(0.50f, 0.38f, 0.22f, 1f);
    private static final Color SPAWN_COLOR  = new Color(0.90f, 0.20f, 0.20f, 1f);
    private static final Color EXIT_COLOR   = new Color(0.20f, 0.85f, 0.35f, 1f);
    private static final Color BORDER_COLOR = new Color(0.35f, 0.35f, 0.40f, 1f);
    private static final Color HOVER_COLOR  = new Color(0.90f, 0.20f, 0.20f, 1f);

    private final ShadowBladeGame game;
    private final List<Level> levels = Levels.ALL;
    private final Rectangle[] cards = new Rectangle[levels.size()];
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(WIDTH, HEIGHT, camera);
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector2 mouse = new Vector2();
    private final BitmapFont titleFont;
    private final BitmapFont labelFont;
    private int hovered = -1;

    public LevelSelectScreen(ShadowBladeGame game) {
        this.game = game;
        titleFont = createFont("fonts/SigmarOne-Regular.ttf", 80);
        labelFont = createFont("fonts/BebasNeue-Regular.ttf", 44);
        placeCards();
    }

    private BitmapFont createFont(String path, int size) {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(path));
        FreeTypeFontParameter params = new FreeTypeFontParameter();
        params.size = size;
        params.color = Color.WHITE;
        params.minFilter = Texture.TextureFilter.Linear;
        params.magFilter = Texture.TextureFilter.Linear;
        BitmapFont font = generator.generateFont(params);
        generator.dispose();
        return font;
    }

    private void placeCards() {
        for (int i = 0; i < levels.size(); i++) {
            Level level = levels.get(i);
            float width = level.rows()[0].length() * TILE;
            float height = level.rows().length * TILE;
            boolean topRow = i < TOP_ROW_COUNT;
            int countInRow = topRow ? TOP_ROW_COUNT : levels.size() - TOP_ROW_COUNT;
            int indexInRow = topRow ? i : i - TOP_ROW_COUNT;
            float rowWidth = countInRow * width + (countInRow - 1) * GAP;
            float x = (WIDTH - rowWidth) / 2f + indexInRow * (width + GAP);
            float y = topRow ? TOP_ROW_Y : BOTTOM_ROW_Y;
            cards[i] = new Rectangle(x, y, width, height);
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                int index = findCard(screenX, screenY);
                if (index >= 0) {
                    game.startLevel(levels.get(index));
                }
                return true;
            }
        });
    }

    private int findCard(int screenX, int screenY) {
        viewport.unproject(mouse.set(screenX, screenY));
        for (int i = 0; i < cards.length; i++) {
            if (cards[i].contains(mouse)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void render(float delta) {
        hovered = findCard(Gdx.input.getX(), Gdx.input.getY());

        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        camera.update();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < levels.size(); i++) {
            drawBorder(cards[i], i == hovered);
            drawPreview(levels.get(i), cards[i]);
        }
        shapes.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        drawCentered(titleFont, "CHOOSE YOUR HIDEOUT", WIDTH / 2f, HEIGHT - 50f, Color.WHITE);
        for (int i = 0; i < levels.size(); i++) {
            Rectangle card = cards[i];
            String label = (i + 1) + "  " + levels.get(i).name();
            Color color = i == hovered ? HOVER_COLOR : Color.WHITE;
            drawCentered(labelFont, label, card.x + card.width / 2f, card.y - 14f, color);
        }
        batch.end();
    }

    private void drawBorder(Rectangle card, boolean hover) {
        float thickness = hover ? 8f : 4f;
        shapes.setColor(hover ? HOVER_COLOR : BORDER_COLOR);
        shapes.rect(card.x - thickness, card.y - thickness,
            card.width + 2 * thickness, card.height + 2 * thickness);
    }

    private void drawPreview(Level level, Rectangle card) {
        String[] rows = level.rows();
        for (int row = 0; row < rows.length; row++) {
            int tileY = rows.length - 1 - row;
            for (int x = 0; x < rows[row].length(); x++) {
                char symbol = rows[row].charAt(x);
                if (symbol == '#') {
                    shapes.setColor(WALL_COLOR);
                } else if (symbol == 'D') {
                    shapes.setColor(DOOR_COLOR);
                } else {
                    shapes.setColor(FLOOR_COLOR);
                }
                shapes.rect(card.x + x * TILE, card.y + tileY * TILE, TILE, TILE);
            }
        }
        shapes.setColor(EXIT_COLOR);
        shapes.rect(card.x + level.exitDoor().x * TILE, card.y + level.exitDoor().y * TILE, TILE, TILE);
        shapes.setColor(SPAWN_COLOR);
        shapes.circle(card.x + (level.spawn().x + 0.5f) * TILE,
            card.y + (level.spawn().y + 0.5f) * TILE, TILE * 0.45f, 16);
    }

    private void drawCentered(BitmapFont font, String text, float centerX, float topY, Color color) {
        layout.setText(font, text);
        font.setColor(color);
        font.draw(batch, text, centerX - layout.width / 2f, topY);
        font.setColor(Color.WHITE);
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
        batch.dispose();
        titleFont.dispose();
        labelFont.dispose();
    }
}
