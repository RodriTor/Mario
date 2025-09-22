package Clases;

import java.awt.Graphics;
import java.awt.Image;
import java.util.Objects;
import javax.swing.ImageIcon;

public class FondoAnimado {
    private Image fondo1, fondo2, fondo3;
    private double posicionXFondo1 = 0;
    private double posicionXFondo2 = 0;
    private double posicionXFondo3 = 0;

    public FondoAnimado() {
    }

    public void establecerFondo(String rutaFondo1, String rutaFondo2, String rutaFondo3) {
        try {
            this.fondo1 = new ImageIcon(Objects.requireNonNull(getClass().getResource(rutaFondo1))).getImage();
            this.fondo2 = new ImageIcon(Objects.requireNonNull(getClass().getResource(rutaFondo2))).getImage();
            this.fondo3 = new ImageIcon(Objects.requireNonNull(getClass().getResource(rutaFondo3))).getImage();
        } catch (Exception e) {
            System.err.println("Error al cargar una de las imágenes de fondo: " + e.getMessage());
            this.fondo1 = this.fondo2 = this.fondo3 = null;
        }
        posicionXFondo1 = 0;
        posicionXFondo2 = 0;
        posicionXFondo3 = 0;
    }

    public void actualizar(int deltaX) {
        double velocidad1 = 0.1;
        double velocidad2 = 0.3;
        double velocidad3 = 0.5;

        posicionXFondo1 -= deltaX * velocidad1;
        posicionXFondo2 -= deltaX * velocidad2;
        posicionXFondo3 -= deltaX * velocidad3;
    }

    public void dibujar(Graphics g, int anchoPanel, int altoPanel) {
        dibujarCapa(g, fondo1, posicionXFondo1, anchoPanel, altoPanel);
        dibujarCapa(g, fondo2, posicionXFondo2, anchoPanel, altoPanel);
        dibujarCapa(g, fondo3, posicionXFondo3, anchoPanel, altoPanel);
    }

    private void dibujarCapa(Graphics g, Image capa, double posicionX, int anchoPanel, int altoPanel) {
        if (capa == null) return;

        int capaAncho = capa.getWidth(null);
        if (capaAncho <= 0) {
            return; // No dibujar si no se pudo obtener el ancho de la imagen
        }

        int xInicial = (int) (posicionX % capaAncho);
        if (xInicial > 0) {
            xInicial -= capaAncho;
        }

        // Dibujar la capa de fondo y sus copias
        // La altura se mantiene como la original de la imagen
        for (int x = xInicial; x < anchoPanel; x += capaAncho) {
            g.drawImage(capa, x, 0, capaAncho, altoPanel, null);
        }
    }
}