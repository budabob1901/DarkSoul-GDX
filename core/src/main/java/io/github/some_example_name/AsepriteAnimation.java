package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class AsepriteAnimation {

    public Texture sheet;
    public Animation<TextureRegion> animation;

    public AsepriteAnimation(String jsonPath) {

        // Load JSON
        FileHandle file = Gdx.files.internal(jsonPath);
        JsonValue root = new JsonReader().parse(file);

        // Load spritesheet
        String imageName = root.get("meta").getString("image");
        sheet = new Texture(Gdx.files.internal("Enemy/" + imageName));

        // Frames
        JsonValue frames = root.get("frames");

        TextureRegion[] regions = new TextureRegion[frames.size];
        int index = 0;

        for (JsonValue frame : frames) {
            JsonValue f = frame.get("frame");

            int x = f.getInt("x");
            int y = f.getInt("y");
            int w = f.getInt("w");
            int h = f.getInt("h");

            regions[index++] = new TextureRegion(sheet, x, y, w, h);
        }

        // Duration (all frames same)
        float duration = frames.get(0).get("duration").asFloat() / 1000f;

        animation = new Animation<>(duration, regions);
    }
}
