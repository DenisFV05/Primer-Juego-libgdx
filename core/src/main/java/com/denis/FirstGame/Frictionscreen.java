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
 * NIVELL 3 – Pilota amb gravetat i fricció.
 *
 * Afegim dos tipus de pèrdua d'energia respecte al nivell 2:
 *
 *  1) Coeficient de restitució (RESTITUTION < 1):
 *     En cada rebot al terra, la velocitat vertical es multiplica
 *     per RESTITUTION, de manera que la pilota salta cada cop
 *     menys alt fins que s'atura.
 *
 *  2) Fricció horitzontal (FRICTION_X):
 *     La component horitzontal de la velocitat es redueix a cada
 *     frame, simulant el fregament de l'aire / terra.
 *
 * Amb RESTITUTION = 0.75 i FRICTION_X = 0.995 la pilota va
 * perdent energia progressivament fins a quedar-se quieta.
 *
 * Toca la pantalla per tornar al Nivell 1.
 */
public class Frictionscreen extends ScreenAdapter {

    // ── Constants ─────────────────────────────────────────────
    private static final float BALL_RADIUS  = 0.25f;
    private static final float BALL_SIZE    = BALL_RADIUS * 2f;
    private static final float GRAVITY      = -9.8f;   // m/s²
    private static final float INIT_VEL_X   =  3.5f;  // m/s
    private static final float INIT_VEL_Y   =  7.0f;  // m/s

    /**
     * Coeficient de restitució: fracció d'energia cinètica
     * conservada en cada rebot vertical.
     *  1.0 = rebot perfecte (sense pèrdua)
     *  0.0 = la pilota no rebota gens
     *  0.75 = perd un 25% de velocitat vertical a cada rebot
     */
    private static final float RESTITUTION  = 0.75f;

    /**
     * Factor de fricció horitzontal aplicat cada frame.
     * Molt proper a 1.0 perquè l'efecte sigui gradual.
     * 0.995 → perd el 0.5% de vel.x per frame ≈ s'atura en ~5 s
     */
    private static final float FRICTION_X   = 0.995f;

    /**
     * Llindar de velocitat per sota del qual considerem que
     * la pilota s'ha aturat i la reiniciem.
     */
    private static final float STOP_THRESHOLD = 0.05f;

    // ── Referència al joc principal ───────────────────────────
    private final Maingame game;

    // ── Gràfics ───────────────────────────────────────────────
    private FitViewport viewport;
    private Texture     ballTexture;
    private BitmapFont  font;

    // ── Física ────────────────────────────────────────────────
    private Vector2 pos;
    private Vector2 vel;
    private boolean stopped = false;

    // ─────────────────────────────────────────────────────────
    public Frictionscreen(Maingame game) {
        this.game = game;
    }

    @Override
    public void show() {
        viewport = new FitViewport(Maingame.SCR_WIDTH, Maingame.SCR_HEIGHT);

        // Pilota vermella
        Pixmap pm = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pm.setColor(Color.RED);
        pm.fillCircle(32, 32, 31);
        ballTexture = new Texture(pm);
        pm.dispose();

        font = new BitmapFont();
        font.setColor(Color.WHITE);

        resetBall();

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int x, int y, int ptr, int btn) {
                // Si la pilota s'ha aturat, la reiniciem en lloc de canviar pantalla
                if (stopped) {
                    resetBall();
                } else {
                    game.nextScreen();  // torna al nivell 1
                }
                return true;
            }
        });
    }

    /** Reinicia la pilota a la posició i velocitat inicials. */
    private void resetBall() {
        pos = new Vector2(0.5f, 0.5f);
        vel = new Vector2(INIT_VEL_X, INIT_VEL_Y);
        stopped = false;
    }

    @Override
    public void render(float delta) {
        // ── 1. CALCULAR ──────────────────────────────────────
        if (!stopped) {
            // Gravetat
            vel.y += GRAVITY * delta;

            // Fricció horitzontal: multipliquem vel.x cada frame
            // (equivalent a una desacceleració proporcional a la velocitat)
            vel.x *= FRICTION_X;

            // Actualitzem posició
            pos.x += vel.x * delta;
            pos.y += vel.y * delta;

            // ── Rebot al terra amb coeficient de restitució ───
            if (pos.y < 0f) {
                pos.y = 0f;
                vel.y = Math.abs(vel.y) * RESTITUTION;  // perd energia!

                // Si la velocitat de rebot és molt petita, aturem
                if (vel.y < STOP_THRESHOLD) {
                    vel.y = 0f;
                }
            }

            // ── Rebots laterals (també amb lleugera pèrdua) ──
            float maxX = Maingame.SCR_WIDTH - BALL_SIZE;
            if (pos.x < 0f) {
                pos.x = 0f;
                vel.x = Math.abs(vel.x) * RESTITUTION;
            } else if (pos.x > maxX) {
                pos.x = maxX;
                vel.x = -Math.abs(vel.x) * RESTITUTION;
            }

            // ── Comprovem si la pilota s'ha aturat ───────────
            if (pos.y <= 0f
                    && Math.abs(vel.y) < STOP_THRESHOLD
                    && Math.abs(vel.x) < STOP_THRESHOLD) {
                pos.y  = 0f;
                vel.x  = 0f;
                vel.y  = 0f;
                stopped = true;
            }
        }

        // ── 2. PINTAR ────────────────────────────────────────
        ScreenUtils.clear(0.1f, 0.05f, 0.05f, 1f);

        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);

        game.batch.begin();

        game.batch.draw(ballTexture, pos.x, pos.y, BALL_SIZE, BALL_SIZE);

        font.getData().setScale(0.04f);
        font.draw(game.batch,
                  "NIVELL 3 – Gravetat + friccio (perd energia)",
                  0.1f, Maingame.SCR_HEIGHT - 0.1f);
        font.draw(game.batch,
                  String.format("vel = (%.2f, %.2f) m/s  |  restitucio=%.2f",
                                vel.x, vel.y, RESTITUTION),
                  0.1f, 0.55f);

        if (stopped) {
            font.draw(game.batch, "Pilota aturada! Toca per reiniciar.", 0.1f, 0.3f);
        } else {
            font.draw(game.batch, "Toca la pantalla per tornar al Nivell 1", 0.1f, 0.3f);
        }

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
