package Clases;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Bala {
    private int x, y;
    private final int ancho = 10, alto = 5;
    private int velocidad;
    private boolean visible = true;

    // Constructor con dirección
    public Bala(int x, int y, boolean derecha) {
        this.x = x;
        this.y = y;
        this.velocidad = derecha ? 10 : -10; // dispara a la derecha o izquierda
    }

    public void actualizar() {
        x += velocidad;
    }

    public void dibujar(Graphics g, int scrollX) {
        g.setColor(Color.YELLOW);
        g.fillRect(x - scrollX, y, ancho, alto);
    }

    public boolean colisiona(Enemigo e) {
        Rectangle rectBala = new Rectangle(x, y, ancho, alto);
        return rectBala.intersects(e.getBounds());
    }

   
    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public int getX() {
        return x;
    }

    public int getAncho() {
        return ancho;
    }
}
