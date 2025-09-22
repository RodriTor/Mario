package Clases;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.InputStream;
import java.io.IOException;

public class Bloque {
    private int x, y, ancho, alto;
    private BufferedImage textura; // nueva variable

    // Constructor sin textura (opcional)
    public Bloque(int x, int y, int ancho, int alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.textura = null; // default, rectángulo naranja
    }

    // Constructor con textura
    public Bloque(int x, int y, int ancho, int alto, String rutaImagen) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;

        try {
            InputStream is = getClass().getResourceAsStream(rutaImagen);
            if (is != null) {
                this.textura = ImageIO.read(is);
            } else {
                System.err.println("No se encontró la imagen del bloque: " + rutaImagen);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void dibujar(Graphics g, int scrollX) {
        if (textura != null) {
            g.drawImage(textura, x - scrollX, y, ancho, alto, null);
        } else {
            g.setColor(java.awt.Color.ORANGE);
            g.fillRect(x - scrollX, y, ancho, alto);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }
}
