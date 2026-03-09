package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class Player {

    public float x, y;
    public float speed = 200f;

    public int maxHealth = 100;
    public int health = 100;
    public boolean isDead = false;
    public boolean isHit = false;
    public boolean attacking = false;

    private float knockbackX = 0;
    private float knockbackY = 0;
    private float knockbackTimer = 0;

    private boolean facingRight = true;

    private Animation<TextureRegion> idleAnim;
    private Animation<TextureRegion> runAnim;
    private Animation<TextureRegion> attackAnim;
    private Animation<TextureRegion> hitAnim;
    private Animation<TextureRegion> deathAnim;

    private float animTime = 0;

    private enum State { IDLE, RUN, ATTACK, HIT, DEAD }
    private State state = State.IDLE;

    private float attackTimer = 0;
    private float hitTimer = 0;

    private float drawSize = 250;

    public Player(LevelManager levelManager, Object camera) {
        x = 100;
        y = 300;

        loadAseprite("player/Skull Boy.json");
    }

    // ---------------------------------------------------------
    // ASEPRITE LOADER
    // ---------------------------------------------------------

    private void loadAseprite(String jsonPath) {

        JsonValue root = new JsonReader().parse(Gdx.files.internal(jsonPath));

        // PNG-navn fra JSON
        String imageName = root.get("meta").getString("image");
        Texture sheet = new Texture(Gdx.files.internal("player/" + imageName));

        JsonValue framesObj = root.get("frames");
        TextureRegion[] allFrames = new TextureRegion[framesObj.size];

        int i = 0;
        float duration = 0.1f;

        for (JsonValue f : framesObj) {
            JsonValue frame = f.get("frame");

            int fx = frame.getInt("x");
            int fy = frame.getInt("y");
            int fw = frame.getInt("w");
            int fh = frame.getInt("h");

            allFrames[i] = new TextureRegion(sheet, fx, fy, fw, fh);

            duration = f.get("duration").asFloat() / 1000f;
            i++;
        }

        // FrameTags → animationer
        idleAnim   = extractAnim(root, "idle",   allFrames, duration);
        runAnim    = extractAnim(root, "run",    allFrames, duration);
        attackAnim = extractAnim(root, "attack", allFrames, duration);
        hitAnim    = extractAnim(root, "hit",    allFrames, duration);
        deathAnim  = extractAnim(root, "death",  allFrames, duration);
    }

    private Animation<TextureRegion> extractAnim(JsonValue root, String tagName, TextureRegion[] frames, float duration) {

        for (JsonValue tag : root.get("meta").get("frameTags")) {
            if (tag.getString("name").equalsIgnoreCase(tagName)) {

                int from = tag.getInt("from");
                int to   = tag.getInt("to");

                TextureRegion[] arr = new TextureRegion[to - from + 1];

                for (int i = from; i <= to; i++) {
                    arr[i - from] = frames[i];
                }

                return new Animation<>(duration, arr);
            }
        }

        return null;
    }

    // ---------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------

    public void update(float delta) {

        if (isDead) {
            state = State.DEAD;
            animTime += delta;
            return;
        }

        // Knockback
        if (knockbackTimer > 0) {
            x += knockbackX * delta;
            y += knockbackY * delta;
            knockbackTimer -= delta;
        }

        // Hit
        if (isHit) {
            hitTimer -= delta;
            if (hitTimer <= 0) {
                isHit = false;
            }
        }

        // Attack
        if (attacking) {
            attackTimer -= delta;
            if (attackTimer <= 0) {
                attacking = false;
            } else {
                state = State.ATTACK;
                animTime += delta;
                return;
            }
        }

        // Movement
        boolean moving = false;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) { y += speed * delta; moving = true; }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) { y -= speed * delta; moving = true; }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) { x -= speed * delta; facingRight = false; moving = true; }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) { x += speed * delta; facingRight = true;  moving = true; }

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            attacking = true;
            attackTimer = attackAnim.getAnimationDuration();
            animTime = 0;
            state = State.ATTACK;
            return;
        }

        state = moving ? State.RUN : State.IDLE;

        animTime += delta;
    }

    // ---------------------------------------------------------
    // DRAW
    // ---------------------------------------------------------

    public void draw(SpriteBatch batch) {

        Animation<TextureRegion> anim = switch (state) {
            case DEAD   -> deathAnim;
            case HIT    -> hitAnim;
            case ATTACK -> attackAnim;
            case RUN    -> runAnim;
            default     -> idleAnim;
        };

        TextureRegion frame = anim.getKeyFrame(animTime, state != State.ATTACK && state != State.HIT);

        if (!facingRight && !frame.isFlipX()) frame.flip(true, false);
        if (facingRight && frame.isFlipX()) frame.flip(true, false);

        batch.draw(frame, x - drawSize/2, y - drawSize/2, drawSize, drawSize);
    }

    // ---------------------------------------------------------
    // HITBOXES
    // ---------------------------------------------------------

    public Rectangle getBounds() {
        float size = drawSize * 0.5f;
        return new Rectangle(x - size/2, y - size/2, size, size);
    }

    public Rectangle getAttackBounds() {
        float w = 200;
        float h = 150;

        if (facingRight) {
            return new Rectangle(x, y - h/2, w, h);
        } else {
            return new Rectangle(x - w, y - h/2, w, h);
        }
    }

    public void takeHit(int damage, float enemyX, float enemyY) {
        if (isDead || isHit) return;

        health -= damage;

        float dx = x - enemyX;
        float dy = y - enemyY;
        float len = (float)Math.sqrt(dx*dx + dy*dy);

        knockbackX = (dx / len) * 600;
        knockbackY = (dy / len) * 600;
        knockbackTimer = 0.15f;

        if (health <= 0) {
            isDead = true;
            state = State.DEAD;
            animTime = 0;
        } else {
            isHit = true;
            hitTimer = hitAnim.getAnimationDuration();
            state = State.HIT;
            animTime = 0;
        }
    }
}
