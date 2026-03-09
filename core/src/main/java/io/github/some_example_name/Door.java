package io.github.some_example_name;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Door {

    public Rectangle area;
    public int targetLevel;
    public float spawnX, spawnY;

    public Door(float x, float y, float w, float h, int targetLevel, float spawnX, float spawnY) {
        this.area = new Rectangle(x, y, w, h);
        this.targetLevel = targetLevel;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
    }

    public void draw(SpriteBatch batch) {
        batch.setColor(Color.BLUE);
        batch.draw(TextureCache.pixel, area.x, area.y, area.width, area.height);
        batch.setColor(Color.WHITE);
    }
}
