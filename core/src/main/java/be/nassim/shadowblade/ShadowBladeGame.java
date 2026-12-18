package be.nassim.shadowblade;

import be.nassim.shadowblade.screen.GameScreen;
import be.nassim.shadowblade.screen.MessageScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import be.nassim.shadowblade.screen.LevelSelectScreen;
import be.nassim.shadowblade.world.Level;

public class ShadowBladeGame extends Game {

    @Override
    public void create() {
        showMenu();
    }

    public void showMenu() {
        changeScreen(new MessageScreen("SHADOW BLADE", "Click to start", Color.WHITE, this::startGame));
    }

    public void startGame() {
        changeScreen(new LevelSelectScreen(this));
    }

    public void startLevel(Level level) {
        changeScreen(new GameScreen(this, level));
    }

    public void showGameOver(int score) {
        changeScreen(new MessageScreen("GAME OVER", "Score " + score + "  -  Click to try again",
            Color.RED, this::startGame));
    }

    public void showVictory(int score) {
        changeScreen(new MessageScreen("VICTORY", "Score " + score + "  -  Click to play again",
            Color.GOLD, this::startGame));
    }

    private void changeScreen(Screen next) {
        Screen old = getScreen();
        setScreen(next);
        if (old != null) old.dispose();
    }

    @Override
    public void dispose() {
        if (getScreen() != null) getScreen().dispose();
        super.dispose();
    }
}
