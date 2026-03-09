package io.github.some_example_name;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public abstract class Entity {

    public float x, y;
    public float speed;

    public int maxHealth;
    public int health;
    public boolean isDead = false;
    public boolean isHit = false;

    public boolean facingRight = true;

    // Knockback
    public float knockbackX = 0;
    public float knockbackY = 0;
    public float knockbackTimer = 0;

    // Animation
    public float animTime = 0;

    public Animation<TextureRegion> idleAnim;
    public Animation<TextureRegion> runAnim;
    public Animation<TextureRegion> attackAnim;
    public Animation<TextureRegion> hitAnim;
    public Animation<TextureRegion> deathAnim;

    public enum State { IDLE, RUN, ATTACK, HIT, DEAD }
    public State state = State.IDLE;

    public abstract void update(float delta, Player player);

    public abstract void update(float delta);
    public abstract void draw(com.badlogic.gdx.graphics.g2d.SpriteBatch batch);

    public Rectangle getBounds(float width, float height) {
        return new Rectangle(x - width/2, y - height/2, width, height);
    }
}
