package io.github.some_example_name;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Array;

public class Level {

    // Map info
    public String name;
    public String mapFile;
    public int width;
    public int height;

    // Player movement limits
    public int topLimit;
    public int bottomLimit;

    // Visuals
    public Color backgroundColor;

    // Objects in this level
    public Array<Door> doors = new Array<>();
    public Array<Platform> platforms = new Array<>();
    public Array<Enemy> enemies = new Array<>();

    public Level(String name, String mapFile, int topLimit, int bottomLimit, Color backgroundColor) {
        this.name = name;
        this.mapFile = mapFile;
        this.topLimit = topLimit;
        this.bottomLimit = bottomLimit;
        this.backgroundColor = backgroundColor;

        // Default size (kan ændres når du loader map)
        this.width = 1000;
        this.height = 1000;
    }

    // Adders
    public void addDoor(Door d) {
        doors.add(d);
    }

    public void addPlatform(Platform p) {
        platforms.add(p);
    }

    public void addEnemy(Enemy e) {
        enemies.add(e);
    }
}
