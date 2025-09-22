package Clases;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class ReproductorMusica {

    private Clip clip;

    public void reproducir(String ruta) {
        try {
            InputStream audioSrc = getClass().getResourceAsStream(ruta);
            if (audioSrc == null) {
                System.err.println("No se pudo encontrar el archivo de audio: " + ruta);
                return;
            }
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            clip = AudioSystem.getClip();
            clip.open(audioStream);

            // Inicia el clip y lo configura para que se detenga después de una sola reproducción.
            // La línea clave para evitar el bucle es la siguiente.
            clip.start();
            
            // Espera a que el clip termine de sonar para poder cerrarlo y liberar recursos.
            // Usa un hilo para no bloquear el juego.
            new Thread(() -> {
                while (clip.isRunning()) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                clip.close();
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}