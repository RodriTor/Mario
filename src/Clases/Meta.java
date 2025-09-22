package Clases;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Meta {
    private int x, y, ancho = 50, alto = 50;

    public Meta(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void dibujar(Graphics g, int scrollX) { // <--- Método corregido
        g.setColor(Color.MAGENTA);
        g.fillRect(x - scrollX, y, ancho, alto);
    }

    public Rectangle getBounds() { return new Rectangle(x, y, ancho, alto); }

    public int getX() { return x; }
}