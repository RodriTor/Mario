package Clases;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class Teclado extends KeyAdapter {
    private final Jugador jugador;
    private boolean moviendose = false;
    public boolean izquierda = false;
    public boolean derecha = false;
    public boolean correr = false; 

    public Teclado(Jugador jugador) {
        this.jugador = jugador;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int codigo = e.getKeyCode();
        switch (codigo) {
            case KeyEvent.VK_LEFT -> { izquierda = true; moviendose = true; }
            case KeyEvent.VK_RIGHT -> { derecha = true; moviendose = true; }
            case KeyEvent.VK_UP -> jugador.saltar();
            case KeyEvent.VK_Z -> {correr = true; moviendose = true;} 
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int codigo = e.getKeyCode();
        switch (codigo) {
            case KeyEvent.VK_LEFT -> izquierda = false;
            case KeyEvent.VK_RIGHT -> derecha = false;
            case KeyEvent.VK_Z -> correr = false;
            
        }
        moviendose = izquierda || derecha;
    }

    public boolean isMoviendose() { return moviendose; }
}
