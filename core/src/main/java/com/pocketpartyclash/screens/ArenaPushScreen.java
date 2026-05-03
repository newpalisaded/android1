package com.pocketpartyclash.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.pocketpartyclash.PocketPartyClash;
import com.pocketpartyclash.entities.PlayerCharacter;

public class ArenaPushScreen implements Screen {
    private final PocketPartyClash game;
    private final ShapeRenderer shapeRenderer;
    private final PlayerCharacter[] players;
    private float screenWidth, screenHeight;

    private float arenaCenterX, arenaCenterY, arenaRadius;
    private float gameTimer = 60f;
    private boolean gameOver = false;
    private float countdownTimer = 3f;
    private boolean countdownDone = false;

    private float powerUpTimer = 5f;
    private float powerUpX, powerUpY;
    private boolean powerUpActive = false;
    private int powerUpType = 0; // 0=speed, 1=shockwave

    private float shakeTimer = 0;

    // keyboard controls for desktop testing: WASD = P1, Arrows = P2
    private static final int[][] KEY_MAP = {
        {Input.Keys.A, Input.Keys.D, Input.Keys.W, Input.Keys.S, Input.Keys.SPACE},
        {Input.Keys.LEFT, Input.Keys.RIGHT, Input.Keys.UP, Input.Keys.DOWN, Input.Keys.ENTER},
        {Input.Keys.J, Input.Keys.L, Input.Keys.I, Input.Keys.K, Input.Keys.U},
        {Input.Keys.NUMPAD_4, Input.Keys.NUMPAD_6, Input.Keys.NUMPAD_8, Input.Keys.NUMPAD_5, Input.Keys.NUMPAD_0}
    };

    public ArenaPushScreen(PocketPartyClash game, PlayerCharacter[] players) {
        this.game = game;
        this.shapeRenderer = new ShapeRenderer();
        this.players = players;
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        setupArena();
    }

    private void setupArena() {
        arenaCenterX = screenWidth / 2;
        arenaCenterY = screenHeight / 2;
        arenaRadius = Math.min(screenWidth, screenHeight) * 0.38f;
        respawnAll();
    }

    private void respawnAll() {
        for (int i = 0; i < players.length; i++) {
            float angle = (float) (2 * Math.PI * i / players.length) - (float) Math.PI / 2;
            float spawnDist = arenaRadius * 0.5f;
            players[i].respawn(
                arenaCenterX + (float) Math.cos(angle) * spawnDist,
                arenaCenterY + (float) Math.sin(angle) * spawnDist
            );
        }
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 0.05f);

        if (!countdownDone) {
            countdownTimer -= delta;
            if (countdownTimer <= 0) countdownDone = true;
        }

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (shakeTimer > 0) shakeTimer -= delta;
        float shakeX = shakeTimer > 0 ? MathUtils.random(-4, 4) : 0;
        float shakeY = shakeTimer > 0 ? MathUtils.random(-4, 4) : 0;

        if (countdownDone && !gameOver) {
            updateGame(delta);
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // arena platform
        shapeRenderer.setColor(0.15f, 0.15f, 0.25f, 1);
        shapeRenderer.circle(arenaCenterX + shakeX, arenaCenterY + shakeY, arenaRadius + 8);
        shapeRenderer.setColor(0.25f, 0.25f, 0.4f, 1);
        shapeRenderer.circle(arenaCenterX + shakeX, arenaCenterY + shakeY, arenaRadius);

        // arena ring pattern
        shapeRenderer.setColor(0.3f, 0.3f, 0.5f, 1);
        for (int r = 0; r < 3; r++) {
            float ringR = arenaRadius * (0.3f + r * 0.25f);
            for (int a = 0; a < 36; a++) {
                float angle = (float)(a * Math.PI * 2 / 36);
                float rx = arenaCenterX + shakeX + (float) Math.cos(angle) * ringR;
                float ry = arenaCenterY + shakeY + (float) Math.sin(angle) * ringR;
                shapeRenderer.circle(rx, ry, 2);
            }
        }

        // danger zone (edge of arena)
        for (int a = 0; a < 60; a++) {
            float angle = (float)(a * Math.PI * 2 / 60);
            float edgeR = arenaRadius - 15;
            float rx = arenaCenterX + shakeX + (float) Math.cos(angle) * edgeR;
            float ry = arenaCenterY + shakeY + (float) Math.sin(angle) * edgeR;
            float pulse = (float)(0.5f + 0.5f * Math.sin(gameTimer * 3 + a));
            shapeRenderer.setColor(0.8f * pulse, 0.2f, 0.2f * pulse, 1);
            shapeRenderer.circle(rx, ry, 3);
        }

        // power-up
        if (powerUpActive) {
            float pulse = (float)(0.7f + 0.3f * Math.sin(gameTimer * 5));
            if (powerUpType == 0) {
                shapeRenderer.setColor(0.1f, pulse, 0.1f, 1);
            } else {
                shapeRenderer.setColor(pulse, pulse, 0.1f, 1);
            }
            shapeRenderer.circle(powerUpX + shakeX, powerUpY + shakeY, 15);
            shapeRenderer.setColor(Color.WHITE);
            shapeRenderer.circle(powerUpX + shakeX, powerUpY + shakeY, 6);
        }

        // players
        for (PlayerCharacter p : players) {
            if (!p.alive) continue;
            boolean blink = p.invincibleTimer > 0 && ((int)(p.invincibleTimer * 10) % 2 == 0);
            if (blink) continue;

            float px = p.position.x + shakeX;
            float py = p.position.y + shakeY;

            // shadow
            shapeRenderer.setColor(0, 0, 0, 0.3f);
            shapeRenderer.ellipse(px - p.radius, py - p.radius - 5, p.radius * 2, p.radius);

            // body
            Color c = p.color;
            if (p.stunTimer > 0) {
                c = new Color(0.5f, 0.5f, 0.5f, 1);
            }
            shapeRenderer.setColor(c);
            shapeRenderer.circle(px, py + 15, p.radius * 0.8f); // head
            shapeRenderer.rect(px - 10, py - 20, 20, 30); // body

            // eyes
            shapeRenderer.setColor(Color.WHITE);
            shapeRenderer.circle(px - 6, py + 20, 5);
            shapeRenderer.circle(px + 6, py + 20, 5);
            shapeRenderer.setColor(Color.BLACK);
            shapeRenderer.circle(px - 4, py + 21, 2.5f);
            shapeRenderer.circle(px + 8, py + 21, 2.5f);

            // push indicator
            if (p.pushCooldown > 0) {
                shapeRenderer.setColor(1, 1, 1, 0.5f);
                shapeRenderer.circle(px, py, p.radius + 8);
            }
        }

        shapeRenderer.end();

        // HUD
        game.batch.begin();

        if (!countdownDone) {
            game.font.getData().setScale(5f);
            game.font.setColor(Color.YELLOW);
            int cd = (int) Math.ceil(countdownTimer);
            String cdText = cd > 0 ? String.valueOf(cd) : "GO!";
            game.font.draw(game.batch, cdText, screenWidth / 2 - 30, screenHeight / 2 + 30);
        }

        // timer
        game.font.getData().setScale(2.5f);
        game.font.setColor(gameTimer < 10 ? Color.RED : Color.WHITE);
        game.font.draw(game.batch, String.format("%.0f", Math.max(0, gameTimer)), screenWidth / 2 - 20, screenHeight - 15);

        // scores
        game.font.getData().setScale(1.5f);
        for (int i = 0; i < players.length; i++) {
            game.font.setColor(players[i].color);
            String info = "P" + (i + 1) + ": " + players[i].score;
            float sx = 20 + i * (screenWidth / players.length);
            game.font.draw(game.batch, info, sx, 40);
        }

        // controls hint
        if (gameTimer > 55) {
            game.font.getData().setScale(1.1f);
            game.font.setColor(Color.GRAY);
            game.font.draw(game.batch, "P1: WASD+Space | P2: Arrows+Enter", 20, screenHeight - 15);
        }

        if (gameOver) {
            game.font.getData().setScale(3.5f);
            game.font.setColor(Color.YELLOW);
            PlayerCharacter winner = getWinner();
            String winText = winner != null ? "P" + (winner.playerIndex + 1) + " " + winner.name + " WINS!" : "DRAW!";
            game.font.draw(game.batch, winText, screenWidth / 2 - 200, screenHeight / 2 + 40);

            game.font.getData().setScale(1.5f);
            game.font.setColor(Color.WHITE);
            game.font.draw(game.batch, "Tap or press R to return to menu", screenWidth / 2 - 180, screenHeight / 2 - 40);
        }

        game.batch.end();

        if (gameOver) handleGameOverInput();
    }

    private void updateGame(float delta) {
        gameTimer -= delta;
        if (gameTimer <= 0) {
            gameOver = true;
            return;
        }

        handlePlayerInput(delta);

        for (PlayerCharacter p : players) {
            if (!p.alive) continue;
            p.update(delta);

            float dist = Vector2.dst(p.position.x, p.position.y, arenaCenterX, arenaCenterY);
            if (dist > arenaRadius) {
                p.alive = false;
                shakeTimer = 0.3f;
                for (PlayerCharacter other : players) {
                    if (other != p && other.alive) other.score++;
                }
                Gdx.app.postRunnable(() -> {
                    float angle = (float)(2 * Math.PI * p.playerIndex / players.length);
                    float spawnDist = arenaRadius * 0.3f;
                    p.respawn(
                        arenaCenterX + (float) Math.cos(angle) * spawnDist,
                        arenaCenterY + (float) Math.sin(angle) * spawnDist
                    );
                });
            }
        }

        resolveCollisions();
        updatePowerUps(delta);
    }

    private void handlePlayerInput(float delta) {
        for (int i = 0; i < players.length && i < KEY_MAP.length; i++) {
            PlayerCharacter p = players[i];
            if (!p.alive || p.stunTimer > 0) continue;

            int[] keys = KEY_MAP[i];
            float dx = 0, dy = 0;
            if (Gdx.input.isKeyPressed(keys[0])) dx -= 1;
            if (Gdx.input.isKeyPressed(keys[1])) dx += 1;
            if (Gdx.input.isKeyPressed(keys[2])) dy += 1;
            if (Gdx.input.isKeyPressed(keys[3])) dy -= 1;

            if (dx != 0 || dy != 0) {
                float len = (float) Math.sqrt(dx * dx + dy * dy);
                dx /= len;
                dy /= len;
                p.velocity.add(dx * PlayerCharacter.SPEED * delta, dy * PlayerCharacter.SPEED * delta);
            }

            if (Gdx.input.isKeyJustPressed(keys[4]) && p.canPush()) {
                p.pushCooldown = PlayerCharacter.PUSH_COOLDOWN;
                for (PlayerCharacter other : players) {
                    if (other == p || !other.alive) continue;
                    float dist = Vector2.dst(p.position.x, p.position.y, other.position.x, other.position.y);
                    if (dist < p.radius + other.radius + 40) {
                        Vector2 dir = new Vector2(other.position.x - p.position.x, other.position.y - p.position.y).nor();
                        other.velocity.add(dir.x * PlayerCharacter.PUSH_FORCE, dir.y * PlayerCharacter.PUSH_FORCE);
                        other.stunTimer = 0.3f;
                        shakeTimer = 0.1f;
                    }
                }
            }
        }
    }

    private void resolveCollisions() {
        for (int i = 0; i < players.length; i++) {
            for (int j = i + 1; j < players.length; j++) {
                PlayerCharacter a = players[i], b = players[j];
                if (!a.alive || !b.alive) continue;

                float dist = Vector2.dst(a.position.x, a.position.y, b.position.x, b.position.y);
                float minDist = a.radius + b.radius;
                if (dist < minDist && dist > 0) {
                    float overlap = minDist - dist;
                    Vector2 dir = new Vector2(b.position.x - a.position.x, b.position.y - a.position.y).nor();
                    a.position.add(-dir.x * overlap / 2, -dir.y * overlap / 2);
                    b.position.add(dir.x * overlap / 2, dir.y * overlap / 2);

                    float bounce = 80f;
                    a.velocity.add(-dir.x * bounce, -dir.y * bounce);
                    b.velocity.add(dir.x * bounce, dir.y * bounce);
                }
            }
        }
    }

    private void updatePowerUps(float delta) {
        if (!powerUpActive) {
            powerUpTimer -= delta;
            if (powerUpTimer <= 0) {
                spawnPowerUp();
            }
        } else {
            for (PlayerCharacter p : players) {
                if (!p.alive) continue;
                float dist = Vector2.dst(p.position.x, p.position.y, powerUpX, powerUpY);
                if (dist < p.radius + 15) {
                    powerUpActive = false;
                    powerUpTimer = 5f + MathUtils.random(3f);
                    if (powerUpType == 0) {
                        p.velocity.scl(2.5f);
                    } else {
                        for (PlayerCharacter other : players) {
                            if (other == p || !other.alive) continue;
                            Vector2 dir = new Vector2(other.position.x - p.position.x, other.position.y - p.position.y).nor();
                            other.velocity.add(dir.x * 800, dir.y * 800);
                            other.stunTimer = 0.5f;
                        }
                        shakeTimer = 0.4f;
                    }
                    break;
                }
            }
        }
    }

    private void spawnPowerUp() {
        float angle = MathUtils.random(0, (float)(2 * Math.PI));
        float dist = MathUtils.random(0, arenaRadius * 0.6f);
        powerUpX = arenaCenterX + (float) Math.cos(angle) * dist;
        powerUpY = arenaCenterY + (float) Math.sin(angle) * dist;
        powerUpType = MathUtils.random(1);
        powerUpActive = true;
    }

    private PlayerCharacter getWinner() {
        PlayerCharacter best = null;
        for (PlayerCharacter p : players) {
            if (best == null || p.score > best.score) best = p;
        }
        int topScore = best.score;
        int count = 0;
        for (PlayerCharacter p : players) {
            if (p.score == topScore) count++;
        }
        return count == 1 ? best : null;
    }

    private void handleGameOverInput() {
        if (Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            game.setScreen(new MainMenuScreen(game));
        }
    }

    @Override public void show() {}
    @Override public void resize(int w, int h) {
        screenWidth = w;
        screenHeight = h;
        setupArena();
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { shapeRenderer.dispose(); }
}
