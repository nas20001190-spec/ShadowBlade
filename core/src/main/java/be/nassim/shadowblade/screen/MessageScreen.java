package be.nassim.shadowblade.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MessageScreen extends ScreenAdapter {
    private static final float WIDTH = 1600f;
    private static final float HEIGHT = 960f;
    private static final String TITLE_FONT = "fonts/SigmarOne-Regular.ttf";
    private static final String TEXT_FONT = "fonts/BebasNeue-Regular.ttf";

    private final String title;
    private final String subtitle;
    private final Runnable onClick;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(WIDTH, HEIGHT, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont titleFont;
    private final BitmapFont textFont;
    private final GlyphLayout layout = new GlyphLayout();

    public MessageScreen(String title, String subtitle, Color titleColor, Runnable onClick) {
        this.title = title;
        this.subtitle = subtitle;
        this.onClick = onClick;

        titleFont = generateFont(TITLE_FONT, 150, titleColor);
        textFont = generateFont(TEXT_FONT, 64, Color.LIGHT_GRAY);
    }

    private BitmapFont generateFont(String file, int size, Color color) {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(file));
        FreeTypeFontParameter params = new FreeTypeFontParameter();
        params.size = size;
        params.color = color;
        params.minFilter = Texture.TextureFilter.Linear;
        params.magFilter = Texture.TextureFilter.Linear;
        BitmapFont font = generator.generateFont(params);
        generator.dispose();
        return font;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                onClick.run();
                return true;
            }
        });
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.05f, 0.05f, 0.07f, 1f);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        drawCentered(titleFont, title, HEIGHT * 0.65f);
        drawCentered(textFont, subtitle, HEIGHT * 0.38f);
        batch.end();
    }

    private void drawCentered(BitmapFont font, String text, float y) {
        layout.setText(font, text);
        font.draw(batch, text, (WIDTH - layout.width) / 2f, y);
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
        batch.dispose();
        titleFont.dispose();
        textFont.dispose();
    }
}
