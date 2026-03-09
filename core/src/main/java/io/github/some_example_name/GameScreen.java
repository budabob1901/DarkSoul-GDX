package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class GameScreen implements Screen {

    private final BroSoulsGame game;

    private SpriteBatch batch;
    private OrthographicCamera camera;

    private LevelManager levelManager;
    private Player player;

    private int tileSize = 16 * 3;
    private int screenWidth = 16 * tileSize;
    private int screenHeight = 12 * tileSize;

    public GameScreen(BroSoulsGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();

        camera = new OrthographicCamera();
        camera.setToOrtho(false, screenWidth, screenHeight);

        levelManager = new LevelManager();
        player = new Player(levelManager, camera);
    }

    @Override
    public void render(float delta) {

        // UPDATE
        player.update(delta);
        levelManager.update(delta, player);

        // Kamera følger player
        camera.position.set(player.x, player.y, 0);
        camera.update();

        // CLEAR SCREEN
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // DRAW
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        levelManager.draw(batch);
        player.draw(batch);

        batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        batch.dispose();
    }
}
