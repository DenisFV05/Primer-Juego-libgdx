package com.denis.FirstGame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * NIVELL 2 – Pilota amb gravetat.
 *
 * La velocitat Y decreix contínuament (g = -9.8 m/s²).
 * Rebota al terra però no al sostre.
 * Rebota lateralment a les parets esquerra i dreta.
 *
 * Física bàsica:
 *   vel.y += g * delta        ← acceleració gravitatòria
 *   pos   += vel * delta      ← cinemàtica elemental
 *
 * Per mantenir l'alçada màxima constant cal fer servir
 * getDeltaTime() i NO un increment fix, ja que els FPS
 * poden variar. Amb delta el moviment és físicament correcte.
 */
public class Gravityscreen extends ScreenAdapter {

    // ── Constants ─────────────────────────────────────────────
    private static final float BALL_RADIUS = 0.25f;
    private static final float BALL_SIZE   = BALL_RADIUS * 2f;
    private static final float GRAVITY     = -9.8f;   // m/s²  (negatiu = cap avall)
    private static final float INIT_VEL_X  =  2.5f;  // m/s
    private static final float INIT_VEL_Y  =  6.0f;  // m/s (impulso inicial cap amunt)

    // ── Referència al joc principal ───────────────────────────
    private final Maingame game;

    // ── Gràfics ───────────────────────────────────────────────
    private FitViewport viewport;
    private Texture     ballTexture;
    private BitmapFont  font;

    // ── Física ────────────────────────────────────────────────
    private Vector2 pos;
    private Vector2 vel;

    // ─────────────────────────────────────────────────────────
    public Gravityscreen(Maingame game) {
        this.game = game;
    }

    @Override
    public void show() {
        viewport = new FitViewport(Maingame.SCR_WIDTH, Maingame.SCR_HEIGHT);

        // Pilota taronja
        Pixmap pm = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pm.setColor(Color.ORANGE);
        pm.fillCircle(32, 32, 31);
        ballTexture = new Texture(pm);
        pm.dispose();

        font = new BitmapFont();
        font.setColor(Color.WHITE);

        // Posició inicial: part inferior esquerra
        pos = new Vector2(0.5f, 0.5f);
        vel = new Vector2(INIT_VEL_X, INIT_VEL_Y);

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int x, int y, int ptr, int btn) {
                game.nextScreen();
                return true;
            }
        });
    }

    @Override
    public void render(float delta) {
        // ── 1. CALCULAR ──────────────────────────────────────

        // Apliquem la gravetat: incrementa la velocitat cap avall
        // vel [m/s] += g [m/s²] × delta [s]  →  [m/s] ✓
        vel.y += GRAVITY * delta;

        // Actualitzem posició
        pos.x += vel.x * delta;
        pos.y += vel.y * delta;

        // ── Rebots ───────────────────────────────────────────

        // Terra: la pilota rebota perfectament (sense pèrdua d'energia)
        if (pos.y < 0f) {
            pos.y = 0f;
            vel.y = Math.abs(vel.y);  // invertim sempre cap a dalt
        }
        // Sostre: NO rebota, la pilota el travessa i segueix pujant
        // (no afegim cap condició per al sostre)

        // Parets laterals
        float maxX = Maingame.SCR_WIDTH - BALL_SIZE;
        if (pos.x < 0f) {
            pos.x = 0f;
            vel.x = Math.abs(vel.x);
        } else if (pos.x > maxX) {
            pos.x = maxX;
            vel.x = -Math.abs(vel.x);
        }

        // ── 2. PINTAR ────────────────────────────────────────
        ScreenUtils.clear(0.05f, 0.1f, 0.05f, 1f);

        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);

        game.batch.begin();

        game.batch.draw(ballTexture, pos.x, pos.y, BALL_SIZE, BALL_SIZE);

        font.getData().setScale(0.04f);
        font.draw(game.batch, "NIVELL 2 – Gravetat (rebota a terra, no al sostre)", 0.1f,
                  Maingame.SCR_HEIGHT - 0.1f);
        font.draw(game.batch,
                  String.format("vel.y = %.2f m/s", vel.y),
                  0.1f, 0.55f);
        font.draw(game.batch, "Toca la pantalla per passar al seguent nivell", 0.1f, 0.3f);

        game.batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (ballTexture != null) { ballTexture.dispose(); ballTexture = null; }
        if (font       != null) { font.dispose();        font       = null; }
    }
}
