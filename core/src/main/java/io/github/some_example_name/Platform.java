package io.github.some_example_name;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Platform {

    public Rectangle area;

    public Platform(float x, float y, float width, float height) {
        this.area = new Rectangle(x, y, width, height);
    }

    public void draw(SpriteBatch batch) {
        batch.setColor(Color.DARK_GRAY);
        batch.draw(TextureCache.pixel, area.x, area.y, area.width, area.height);
        batch.setColor(Color.WHITE);
    }
}
