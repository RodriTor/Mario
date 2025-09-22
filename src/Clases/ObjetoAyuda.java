package Clases;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ObjetoAyuda {
    private int x, y;
    private final int ancho = 20, alto = 20; // tamaño fijo como el óvalo original
    private int valor; // Puntos que da
    private BufferedImage imagen;

    public ObjetoAyuda(int x, int y, int valor, String rutaImagen) {
        this.x = x;
        this.y = y;
        this.valor = valor;

        try {
            imagen = ImageIO.read(getClass().getResource(rutaImagen));
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("No se pudo cargar la imagen: " + rutaImagen);
        }
    }

    public void dibujar(Graphics g, int scrollX) {
        if (imagen != null) {
            // Escalar imagen al tamaño fijo 20x20
            g.drawImage(imagen, x - scrollX, y, ancho, alto, null);
        } else {
            // fallback: dibujar óvalo amarillo si no se carga la imagen
            g.setColor(java.awt.Color.YELLOW);
            g.fillOval(x - scrollX, y, ancho, alto);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }

    public int getValor() {
        return valor;
    }
}
