package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class Enemy extends Entity {

    private float patrolMinX;
    private float patrolMaxX;
    private boolean movingRight = true;

    private float chaseRange = 300f;
    private float attackRange = 60f;
    private float stopDistance = 50f;
    private int damage = 10;

    private float attackCooldown = 0f;
    private float attackDelay = 0.75f;

    private float drawSize = 120f;

    private Player player;

    public Enemy(float x, float y, float patrolMinX, float patrolMaxX) {
        this.x = x;
        this.y = y;

        this.patrolMinX = patrolMinX;
        this.patrolMaxX = patrolMaxX;

        this.speed = 120f;

        loadAnimations();
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    // ---------------------------------------------------------
    // ANIMATION LOADING
    // ---------------------------------------------------------

    private void loadAnimations() {
        idleAnim   = loadAseprite("Enemy/Enemyidle.json");
        runAnim    = loadAseprite("Enemy/EnemyJump.json");
        attackAnim = loadAseprite("Enemy/EnemyAttack.json");

        hitAnim   = idleAnim;
        deathAnim = idleAnim;
    }

    private Animation<TextureRegion> loadAseprite(String jsonPath) {

        JsonValue root = new JsonReader().parse(Gdx.files.internal(jsonPath));

        // PNG-navn kommer fra JSON
        String imageName = root.get("meta").getString("image");
        Texture sheet = new Texture(Gdx.files.internal("Enemy/" + imageName));

        JsonValue framesObj = root.get("frames");
        TextureRegion[] frames = new TextureRegion[framesObj.size];

        int i = 0;
        float duration = 0.1f; // fallback

        for (JsonValue f : framesObj) {
            JsonValue frame = f.get("frame");

            int fx = frame.getInt("x");
            int fy = frame.getInt("y");
            int fw = frame.getInt("w");
            int fh = frame.getInt("h");

            frames[i] = new TextureRegion(sheet, fx, fy, fw, fh);

            // Brug JSON duration
            duration = f.get("duration").asFloat() / 1000f;

            i++;
        }

        return new Animation<>(duration, frames);
    }

    // ---------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------

    @Override
    public void update(float delta, Player player) {

        this.player = player;

        if (isDead) {
            state = State.DEAD;
            animTime += delta;
            return;
        }

        float dx = player.x - x;
        float dy = player.y - y;
        float distance = (float)Math.sqrt(dx*dx + dy*dy);

        // Attack
        if (distance < attackRange) {
            state = State.ATTACK;
            animTime += delta;

            if (attackCooldown <= 0) {
                player.takeHit(damage, x, y);
                attackCooldown = attackDelay;
            }

            return;
        }

        // Chase
        if (distance < chaseRange) {
            state = State.RUN;

            if (distance > stopDistance) {
                x += Math.signum(dx) * speed * delta;
                y += Math.signum(dy) * speed * delta;
            }

            facingRight = dx > 0;
            animTime += delta;

            if (attackCooldown > 0) attackCooldown -= delta;
            return;
        }

        // Patrol
        state = State.IDLE;
        animTime += delta;

        if (movingRight) {
            x += speed * delta;
            facingRight = true;
            if (x > patrolMaxX) movingRight = false;
        } else {
            x -= speed * delta;
            facingRight = false;
            if (x < patrolMinX) movingRight = true;
        }

        if (attackCooldown > 0) attackCooldown -= delta;
    }

    @Override
    public void update(float delta) {
        // Ikke brugt
    }

    // ---------------------------------------------------------
    // DRAW
    // ---------------------------------------------------------

    @Override
    public void draw(SpriteBatch batch) {

        Animation<TextureRegion> anim = switch (state) {
            case ATTACK -> attackAnim;
            case RUN    -> runAnim;
            case HIT    -> hitAnim;
            case DEAD   -> deathAnim;
            default     -> idleAnim;
        };

        TextureRegion frame = anim.getKeyFrame(animTime, state != State.ATTACK);

        // Flip korrekt
        if (!facingRight && !frame.isFlipX()) frame.flip(true, false);
        if (facingRight && frame.isFlipX()) frame.flip(true, false);

        batch.draw(frame, x - drawSize/2, y - drawSize/2, drawSize, drawSize);
    }

    public Rectangle getBounds() {
        return new Rectangle(x - 20, y - 20, 40, 40);
    }
}
