package io.github.some_example_name;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

public class LevelManager {

    private Array<Level> levels;
    public int currentLevel = 0;

    public LevelManager() {

        levels = new Array<>();

        // Opret levels
        Level level0 = new Level("Start Area", "map1.txt", 200, 600, new Color(0.24f, 0.47f, 0.24f, 1));
        Level level1 = new Level("Forest", "map2.txt", 150, 550, new Color(0.16f, 0.31f, 0.16f, 1));
        Level level2 = new Level("Boss Room", "bossroom.txt", 250, 500, new Color(0.31f, 0.16f, 0.16f, 1));

        // Tilføj til array
        levels.add(level0);
        levels.add(level1);
        levels.add(level2);

        // Døre
        level0.addDoor(new Door(700, 500, 50, 100, 1, 100, 300));
        level1.addDoor(new Door(-50, 300, 50, 100, 0, 600, 300));
        level1.addDoor(new Door(400, 700, 100, 50, 2, 300, 200));
        level2.addDoor(new Door(300, 0, 100, 50, 1, 300, 500));

        // Platforme
        level0.addPlatform(new Platform(200, 400, 300, 20));

        // Fjender
        level0.addEnemy(new Enemy(300, 300, 200, 500));
        level1.addEnemy(new Enemy(400, 200, 350, 600));
        level2.addEnemy(new Enemy(250, 250, 200, 450));
    }

    public Level getLevel() {
        return levels.get(currentLevel);
    }

    public void switchTo(int index) {
        currentLevel = index;
    }

    public void update(float delta, Player player) {

        Level level = getLevel();

        // Døre
        for (Door d : level.doors) {
            if (player.getBounds().overlaps(d.area)) {
                switchTo(d.targetLevel);
                player.x = d.spawnX;
                player.y = d.spawnY;
                return;
            }
        }

        // Fjender
        for (Enemy e : level.enemies) {
            e.update(delta, player);
        }
    }

    public void draw(SpriteBatch batch) {
        Level level = getLevel();

        // Baggrund
        batch.setColor(level.backgroundColor);
        batch.draw(TextureCache.pixel, 0, 0, level.width, level.height);
        batch.setColor(Color.WHITE);

        // Platforme
        for (Platform p : level.platforms) {
            p.draw(batch);
        }

        // Døre
        for (Door d : level.doors) {
            d.draw(batch);
        }

        // Fjender
        for (Enemy e : level.enemies) {
            e.draw(batch);
        }
    }
}
