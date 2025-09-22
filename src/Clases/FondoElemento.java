package Clases;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.io.InputStream;

public class FondoElemento {
    private BufferedImage imagen;
    private double xOffset; 
    private final double velocidad;

    public FondoElemento(String rutaImagen, double velocidad) {
        this.velocidad = velocidad;
        try {
            InputStream is = getClass().getResourceAsStream(rutaImagen);
            if (is != null) {
                this.imagen = ImageIO.read(is);
            } else {
                System.err.println("Error: No se pudo encontrar el recurso: " + rutaImagen + ". Verifique la ruta y la existencia del archivo.");
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error al cargar la imagen de fondo: " + rutaImagen);
            e.printStackTrace();
        }
        this.xOffset = 0;
    }

    public void actualizar(int deltaScrollX) {
        if (imagen != null && imagen.getWidth() > 0) {
            xOffset -= deltaScrollX * velocidad;
            // Asegura que xOffset se mantenga en el rango [0, imagen.getWidth()) para un bucle continuo
            xOffset = xOffset % imagen.getWidth();
            if (xOffset < 0) {
                xOffset += imagen.getWidth();
            }
        }
    }

    public void dibujar(Graphics g, int anchoPanel, int altoPanel) {
        if (imagen != null && imagen.getWidth() > 0 && imagen.getHeight() > 0) {
            int imgAncho = imagen.getWidth();
            int imgAlto = imagen.getHeight();

            // Calcula el punto de inicio para el desplazamiento
            int startX = (int) xOffset;
            
            // Dibuja la imagen(es) para cubrir todo el ancho del panel, repitiéndola si es necesario.
            // Empezar desde una posición que garantice que el panel se cubre desde la izquierda.
            // Dibujamos al menos dos copias para asegurar el bucle.
            for (int x = startX - imgAncho; x < anchoPanel + imgAncho; x += imgAncho) {
                // Escalar al alto del panel (altoPanel) pero mantener el ancho original (imgAncho) para esta copia
                // Esto puede causar estiramiento vertical si imgAlto no es igual a altoPanel.
                g.drawImage(imagen, x, 0, imgAncho, altoPanel, null); 
            }
        }
    }
}
