package com.pocketpartyclash.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.pocketpartyclash.PocketPartyClash;

public class MainMenuScreen implements Screen {
    private final PocketPartyClash game;
    private final ShapeRenderer shapeRenderer;
    private float titlePulse = 0;
    private final Rectangle quickPlayBtn;
    private final Rectangle tournamentBtn;
    private float screenWidth, screenHeight;

    public MainMenuScreen(PocketPartyClash game) {
        this.game = game;
        this.shapeRenderer = new ShapeRenderer();
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        float btnW = 320, btnH = 70;
        float cx = screenWidth / 2 - btnW / 2;
        quickPlayBtn = new Rectangle(cx, screenHeight / 2 + 10, btnW, btnH);
        tournamentBtn = new Rectangle(cx, screenHeight / 2 - 90, btnW, btnH);
    }

    @Override
    public void render(float delta) {
        titlePulse += delta * 2f;

        Gdx.gl.glClearColor(0.08f, 0.08f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        drawStars();
        drawButton(quickPlayBtn, new Color(0.2f, 0.7f, 0.3f, 1));
        drawButton(tournamentBtn, new Color(0.2f, 0.4f, 0.8f, 1));
        shapeRenderer.end();

        game.batch.begin();
        float scale = 1f + (float) Math.sin(titlePulse) * 0.05f;
        game.font.getData().setScale(3f * scale);
        game.font.setColor(Color.YELLOW);
        String title = "POCKET PARTY CLASH";
        float tw = game.font.getRegion().getRegionWidth();
        game.font.draw(game.batch, title, screenWidth / 2 - 250, screenHeight - 80);

        game.font.getData().setScale(2f);
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "QUICK PLAY", quickPlayBtn.x + 60, quickPlayBtn.y + 48);
        game.font.draw(game.batch, "TOURNAMENT", tournamentBtn.x + 60, tournamentBtn.y + 48);

        game.font.getData().setScale(1.2f);
        game.font.setColor(Color.GRAY);
        game.font.draw(game.batch, "Tap a mode to start!", screenWidth / 2 - 100, 60);
        game.batch.end();

        handleInput();
    }

    private void drawStars() {
        long seed = 42;
        for (int i = 0; i < 60; i++) {
            seed = (seed * 1103515245L + 12345) & 0x7fffffffL;
            float x = (seed % (int) screenWidth);
            seed = (seed * 1103515245L + 12345) & 0x7fffffffL;
            float y = (seed % (int) screenHeight);
            float brightness = 0.3f + (float) Math.sin(titlePulse + i) * 0.3f;
            shapeRenderer.setColor(brightness, brightness, brightness + 0.2f, 1);
            shapeRenderer.circle(x, y, 1.5f);
        }
    }

    private void drawButton(Rectangle btn, Color color) {
        shapeRenderer.setColor(color.r * 0.6f, color.g * 0.6f, color.b * 0.6f, 1);
        shapeRenderer.rect(btn.x + 4, btn.y - 4, btn.width, btn.height);
        shapeRenderer.setColor(color);
        shapeRenderer.rect(btn.x, btn.y, btn.width, btn.height);
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            float x = Gdx.input.getX();
            float y = screenHeight - Gdx.input.getY();
            if (quickPlayBtn.contains(x, y) || tournamentBtn.contains(x, y)) {
                game.setScreen(new PlayerSelectScreen(game));
            }
        }
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) {
        screenWidth = width;
        screenHeight = height;
        float btnW = 320, btnH = 70;
        float cx = screenWidth / 2 - btnW / 2;
        quickPlayBtn.set(cx, screenHeight / 2 + 10, btnW, btnH);
        tournamentBtn.set(cx, screenHeight / 2 - 90, btnW, btnH);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { shapeRenderer.dispose(); }
}
