package com.pocketpartyclash.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.pocketpartyclash.PocketPartyClash;
import com.pocketpartyclash.entities.PlayerCharacter;

public class PlayerSelectScreen implements Screen {
    private final PocketPartyClash game;
    private final ShapeRenderer shapeRenderer;
    private int playerCount = 2;
    private float screenWidth, screenHeight;

    private final Color[] playerColors = {
        new Color(0.9f, 0.2f, 0.2f, 1),
        new Color(0.2f, 0.5f, 0.9f, 1),
        new Color(0.2f, 0.8f, 0.3f, 1),
        new Color(0.9f, 0.8f, 0.1f, 1)
    };

    private final String[] playerNames = {"RED", "BLUE", "GREEN", "GOLD"};

    private Rectangle minusBtn, plusBtn, startBtn, backBtn;

    public PlayerSelectScreen(PocketPartyClash game) {
        this.game = game;
        this.shapeRenderer = new ShapeRenderer();
        updateLayout();
    }

    private void updateLayout() {
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        float cx = screenWidth / 2;
        minusBtn = new Rectangle(cx - 140, screenHeight / 2 + 30, 60, 60);
        plusBtn = new Rectangle(cx + 80, screenHeight / 2 + 30, 60, 60);
        startBtn = new Rectangle(cx - 120, 80, 240, 65);
        backBtn = new Rectangle(20, screenHeight - 70, 120, 50);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.06f, 0.06f, 0.12f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        drawButton(minusBtn, new Color(0.6f, 0.2f, 0.2f, 1));
        drawButton(plusBtn, new Color(0.2f, 0.6f, 0.2f, 1));
        drawButton(startBtn, new Color(0.8f, 0.5f, 0.1f, 1));
        drawButton(backBtn, new Color(0.4f, 0.4f, 0.4f, 1));

        float slotW = 140, slotH = 180;
        float totalW = playerCount * slotW + (playerCount - 1) * 30;
        float startX = screenWidth / 2 - totalW / 2;
        for (int i = 0; i < playerCount; i++) {
            float sx = startX + i * (slotW + 30);
            float sy = screenHeight / 2 - 160;
            shapeRenderer.setColor(playerColors[i].r * 0.3f, playerColors[i].g * 0.3f, playerColors[i].b * 0.3f, 1);
            shapeRenderer.rect(sx, sy, slotW, slotH);
            drawCharacterPreview(sx + slotW / 2, sy + slotH / 2 + 10, playerColors[i]);
        }

        shapeRenderer.end();

        game.batch.begin();
        game.font.getData().setScale(2.5f);
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "SELECT PLAYERS", screenWidth / 2 - 180, screenHeight - 40);

        game.font.getData().setScale(3f);
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, String.valueOf(playerCount), screenWidth / 2 - 10, screenHeight / 2 + 80);

        game.font.getData().setScale(2f);
        game.font.draw(game.batch, "-", minusBtn.x + 20, minusBtn.y + 43);
        game.font.draw(game.batch, "+", plusBtn.x + 17, plusBtn.y + 43);

        game.font.getData().setScale(2f);
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "START!", startBtn.x + 55, startBtn.y + 45);

        game.font.getData().setScale(1.5f);
        game.font.draw(game.batch, "BACK", backBtn.x + 15, backBtn.y + 35);

        float slotW2 = 140;
        float totalW2 = playerCount * slotW2 + (playerCount - 1) * 30;
        float startX2 = screenWidth / 2 - totalW2 / 2;
        game.font.getData().setScale(1.3f);
        for (int i = 0; i < playerCount; i++) {
            float sx = startX2 + i * (slotW2 + 30);
            float sy = screenHeight / 2 - 160;
            game.font.setColor(playerColors[i]);
            game.font.draw(game.batch, "P" + (i + 1) + " " + playerNames[i], sx + 10, sy + slotH + 25);
        }

        game.batch.end();

        handleInput();
    }

    private void drawCharacterPreview(float cx, float cy, Color color) {
        shapeRenderer.setColor(color);
        shapeRenderer.circle(cx, cy + 30, 25);
        shapeRenderer.rect(cx - 12, cy - 30, 24, 50);
        shapeRenderer.rect(cx - 25, cy, 10, 35);
        shapeRenderer.rect(cx + 15, cy, 10, 35);
        shapeRenderer.rect(cx - 18, cy - 55, 12, 30);
        shapeRenderer.rect(cx + 6, cy - 55, 12, 30);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.circle(cx - 8, cy + 35, 5);
        shapeRenderer.circle(cx + 8, cy + 35, 5);
        shapeRenderer.setColor(Color.BLACK);
        shapeRenderer.circle(cx - 6, cy + 36, 2.5f);
        shapeRenderer.circle(cx + 10, cy + 36, 2.5f);
    }

    private void drawButton(Rectangle btn, Color color) {
        shapeRenderer.setColor(color.r * 0.5f, color.g * 0.5f, color.b * 0.5f, 1);
        shapeRenderer.rect(btn.x + 3, btn.y - 3, btn.width, btn.height);
        shapeRenderer.setColor(color);
        shapeRenderer.rect(btn.x, btn.y, btn.width, btn.height);
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            float x = Gdx.input.getX();
            float y = screenHeight - Gdx.input.getY();

            if (minusBtn.contains(x, y) && playerCount > 2) playerCount--;
            if (plusBtn.contains(x, y) && playerCount < 4) playerCount++;
            if (backBtn.contains(x, y)) game.setScreen(new MainMenuScreen(game));
            if (startBtn.contains(x, y)) {
                PlayerCharacter[] players = new PlayerCharacter[playerCount];
                for (int i = 0; i < playerCount; i++) {
                    players[i] = new PlayerCharacter(playerNames[i], playerColors[i], i);
                }
                game.setScreen(new ArenaPushScreen(game, players));
            }
        }
    }

    @Override public void show() {}
    @Override public void resize(int w, int h) { updateLayout(); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { shapeRenderer.dispose(); }
}
