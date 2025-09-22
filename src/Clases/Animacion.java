package Clases;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Animacion {
    private BufferedImage spriteSheet;
    private Image[] frames;
    private int frameActual = 0;
    private int contador = 0;
    private int velocidad = 10; 
    private int cantidadFrames;

    private int anchoFrame;
    private int altoFrame;

    private boolean enLoop = true;  // <-- agregado
    private boolean finalizada = false; // <-- agregado

    public Animacion(String ruta, int anchoFrame, int altoFrame, int cantidadFrames) {
        this(ruta, anchoFrame, altoFrame, cantidadFrames, true); // por defecto loop
    }

    public Animacion(String ruta, int anchoFrame, int altoFrame, int cantidadFrames, boolean enLoop) {
        this.anchoFrame = anchoFrame;
        this.altoFrame = altoFrame;
        this.enLoop = enLoop;

        try {
            spriteSheet = ImageIO.read(getClass().getResource(ruta));
            if (spriteSheet == null) throw new IOException("SpriteSheet no encontrado: " + ruta);

            this.cantidadFrames = cantidadFrames;
            frames = new Image[this.cantidadFrames];

            for (int i = 0; i < this.cantidadFrames; i++) {
                int x = i * anchoFrame;
                if (x + anchoFrame > spriteSheet.getWidth() || altoFrame > spriteSheet.getHeight()) {
                    System.out.println("Frame " + i + " fuera de límites, se detiene la carga");
                    break;
                }
                frames[i] = spriteSheet.getSubimage(x, 0, anchoFrame, altoFrame);
            }

            System.out.println("Animación cargada correctamente: " + ruta + " con " + frames.length + " frames");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Error cargando la imagen: " + ruta);
            e.printStackTrace();
        }
    }

    public void actualizar() {
        if (frames == null || frames.length == 0 || finalizada) return;

        contador++;
        if (contador >= velocidad) {
            contador = 0;
            frameActual++;
            if (frameActual >= frames.length) {
                if (enLoop) {
                    frameActual = 0;
                } else {
                    frameActual = frames.length - 1; // se queda en el último frame
                    finalizada = true;
                }
            }
        }
    }

    public Image getFrame() {
        if (frames == null || frames.length == 0) return null;
        return frames[frameActual];
    }

    public void setVelocidad(int velocidad) {
        this.velocidad = Math.max(1, velocidad);
    }

    public void reiniciar() {
        frameActual = 0;
        contador = 0;
        finalizada = false;
    }

    public boolean terminada() {
        return finalizada;
    }

    public void setLoop(boolean enLoop) {
        this.enLoop = enLoop;
    }
    public int getAncho() {
        return anchoFrame;
    }

    public int getAlto() {
        return altoFrame;
    }
    public int getFrameActual() {
        return frameActual;
    }


}
