package com.pocketpartyclash.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;

public class PlayerCharacter {
    public String name;
    public Color color;
    public int playerIndex;
    public Vector2 position;
    public Vector2 velocity;
    public float radius = 28f;
    public int score = 0;
    public boolean alive = true;
    public float pushCooldown = 0;
    public float invincibleTimer = 0;
    public float stunTimer = 0;

    public static final float SPEED = 280f;
    public static final float PUSH_FORCE = 600f;
    public static final float PUSH_COOLDOWN = 0.4f;
    public static final float FRICTION = 0.92f;

    public PlayerCharacter(String name, Color color, int playerIndex) {
        this.name = name;
        this.color = color;
        this.playerIndex = playerIndex;
        this.position = new Vector2();
        this.velocity = new Vector2();
    }

    public void update(float delta) {
        if (pushCooldown > 0) pushCooldown -= delta;
        if (invincibleTimer > 0) invincibleTimer -= delta;
        if (stunTimer > 0) stunTimer -= delta;

        position.add(velocity.x * delta, velocity.y * delta);
        velocity.scl(FRICTION);

        if (velocity.len() < 1f) velocity.set(0, 0);
    }

    public void respawn(float x, float y) {
        position.set(x, y);
        velocity.set(0, 0);
        alive = true;
        invincibleTimer = 1.5f;
        stunTimer = 0;
    }

    public boolean canPush() {
        return pushCooldown <= 0 && stunTimer <= 0;
    }

    public void push(Vector2 direction) {
        if (!canPush()) return;
        pushCooldown = PUSH_COOLDOWN;
    }
}
