package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class TileManager {

    public int[][] mapData;
    private int maxCols;
    private int maxRows;
    private int tileSize;

    private Texture tile1;
    private Texture tile2;

    public TileManager(int maxCols, int maxRows, int tileSize) {
        this.maxCols = maxCols;
        this.maxRows = maxRows;
        this.tileSize = tileSize;

        mapData = new int[maxCols][maxRows];

        // midlertidige textures
        tile1 = new Texture("tiles/tile1.png");
        tile2 = new Texture("tiles/tile2.png");
    }

    public void loadMap(String fileName) {
        try {
            String path = "maps/" + fileName;
            String text = Gdx.files.internal(path).readString();

            String[] lines = text.split("\n");

            for (int row = 0; row < maxRows; row++) {
                String[] numbers = lines[row].trim().split(" ");

                for (int col = 0; col < maxCols; col++) {
                    mapData[col][row] = Integer.parseInt(numbers[col]);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void draw(SpriteBatch batch, int cameraX, int cameraY) {
        for (int row = 0; row < maxRows; row++) {
            for (int col = 0; col < maxCols; col++) {

                int tileNum = mapData[col][row];

                int x = col * tileSize - cameraX;
                int y = row * tileSize - cameraY;

                Texture tex = (tileNum == 1) ? tile1 : tile2;

                batch.draw(tex, x, y, tileSize, tileSize);
            }
        }
    }
}
