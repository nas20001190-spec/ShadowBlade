package be.nassim.shadowblade;

import be.nassim.shadowblade.screen.GameScreen;
import com.badlogic.gdx.Game;

public class ShadowBladeGame extends Game {
    @Override
    public void create() {
        setScreen(new GameScreen());
    }

    @Override
    public void dispose(){
        if (getScreen() != null) getScreen().dispose();
        super.dispose();
    }
}
