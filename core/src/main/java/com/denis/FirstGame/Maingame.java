package com.denis.FirstGame;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Classe principal del joc.
 * Gestiona les pantalles (Screens) i comparteix recursos comuns.
 *
 * Per canviar entre pantalles des de qualsevol Screen:
 *   ((MainGame) Gdx.app.getApplicationListener()).nextScreen();
 * o bé passant la referència del joc al constructor de cada Screen.
 */
public class Maingame extends Game {

    // Resolució virtual: 8 x 5 unitats (metres)
    public static final float SCR_WIDTH  = 8f;
    public static final float SCR_HEIGHT = 5f;

    // SpriteBatch compartit entre totes les pantalles
    public SpriteBatch batch;

    // Índex de la pantalla actual (0, 1, 2)
    private int currentScreen = 0;

    @Override
    public void create() {
        batch = new SpriteBatch();
        goToScreen(currentScreen);
    }

    /** Passa a la pantalla indicada per índex. */
    public void goToScreen(int index) {
        currentScreen = index;
        switch (index) {
            case 0: setScreen(new Bouncescreen(this)); break;
            case 1: setScreen(new Gravityscreen(this)); break;
            case 2: setScreen(new Frictionscreen(this)); break;
        }
    }

    /** Passa a la pantalla següent (en bucle). */
    public void nextScreen() {
        goToScreen((currentScreen + 1) % 3);
    }

    @Override
    public void dispose() {
        batch.dispose();
        super.dispose();
    }
}
