package com.denis.FirstGame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * NIVELL 1 – Pilota que rebota a tots els límits de la pantalla.
 *
 * Conceptes:
 *  - FitViewport amb coordenades virtuals (metres)
 *  - Vector2 per a posició i velocitat
 *  - getDeltaTime() per a moviment independent del FPS
 *  - Rebots: invertir el signe de la velocitat en arribar als límits
 */
public class Bouncescreen extends ScreenAdapter {

    // ── Constants ─────────────────────────────────────────────
    private static final float BALL_RADIUS = 0.25f;   // metres
    private static final float BALL_SIZE   = BALL_RADIUS * 2f;
    private static final float SPEED       = 3f;       // m/s

    // ── Referència al joc principal ───────────────────────────
    private final Maingame game;

    // ── Gràfics ───────────────────────────────────────────────
    private FitViewport viewport;
    private Texture     ballTexture;
    private BitmapFont  font;

    // ── Física: posició i velocitat (Vector2 = component X i Y) ─
    private Vector2 pos;   // posició del centre de la pilota
    private Vector2 vel;   // velocitat en m/s

    // ─────────────────────────────────────────────────────────
    public Bouncescreen(Maingame game) {
        this.game = game;
    }

    @Override
    public void show() {
        // Viewport FitViewport: manté relació d'aspecte omplint
        // amb franges negres si cal. Coordenades en "metres".
        viewport = new FitViewport(Maingame.SCR_WIDTH, Maingame.SCR_HEIGHT);

        // Creem la textura de la pilota amb Pixmap (cercle blau)
        Pixmap pm = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pm.setColor(Color.CYAN);
        pm.fillCircle(32, 32, 31);
        ballTexture = new Texture(pm);
        pm.dispose();

        font = new BitmapFont();
        font.setColor(Color.WHITE);

        // Posició inicial al centre; velocitat diagonal
        pos = new Vector2(
            Maingame.SCR_WIDTH  / 2f - BALL_RADIUS,
            Maingame.SCR_HEIGHT / 2f - BALL_RADIUS
        );
        vel = new Vector2(SPEED, SPEED);

        // Clic → pantalla següent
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
        // delta = temps transcorregut des del frame anterior [s]
        // Desplaçament = velocitat [m/s] × temps [s] = metres ✓
        pos.x += vel.x * delta;
        pos.y += vel.y * delta;

        // Rebots: quan el CENTRE de la pilota arriba al límit
        // (tenim en compte el radi per a una col·lisió correcta)
        float maxX = Maingame.SCR_WIDTH  - BALL_SIZE;
        float maxY = Maingame.SCR_HEIGHT - BALL_SIZE;

        if (pos.x < 0f) {
            pos.x = 0f;
            vel.x = Math.abs(vel.x);   // invertim: sempre cap a la dreta
        } else if (pos.x > maxX) {
            pos.x = maxX;
            vel.x = -Math.abs(vel.x);  // invertim: sempre cap a l'esquerra
        }

        if (pos.y < 0f) {
            pos.y = 0f;
            vel.y = Math.abs(vel.y);   // invertim: sempre cap a dalt
        } else if (pos.y > maxY) {
            pos.y = maxY;
            vel.y = -Math.abs(vel.y);  // invertim: sempre cap a baix
        }

        // ── 2. PINTAR ────────────────────────────────────────
        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1f);

        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);

        game.batch.begin();

        // Pilota (pos és la cantonada inferior-esquerra de la textura)
        game.batch.draw(ballTexture, pos.x, pos.y, BALL_SIZE, BALL_SIZE);

        // Text indicatiu
        // NOTA: BitmapFont treballa en píxels; convertim a coordenades virtuals
        // escalant amb la font per defecte (14px ≈ 0.35 unitats)
        font.getData().setScale(0.04f);
        font.draw(game.batch, "NIVELL 1 – Rebots simples", 0.1f, Maingame.SCR_HEIGHT - 0.1f);
        font.draw(game.batch, "Toca la pantalla per passar al seguent nivell", 0.1f, 0.3f);

        game.batch.end();
    }

    @Override
    public void resize(int width, int height) {
        // IMPRESCINDIBLE: sense això el Viewport no funciona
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
