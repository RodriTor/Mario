package Clases;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.util.ArrayList;

public class Jugador {
    private int x, y, ancho, alto;
    private int velocidadY = 0;
    private boolean enElAire = false;
    private boolean disparando = false;
    private boolean mirandoDerecha = true;
    private boolean corriendo = false;

    private Animacion animCaminar, animQuieto, animDisparo, animCorriendo, animActual;

    // NUEVO: vida del jugador
    private int vida;
    private final int VIDA_MAX = 3;

    // NUEVO: Hitbox personalizada
    private Rectangle hitbox;

    public Jugador(int x, int y, int ancho, int alto, String rutaCaminar, String rutaQuieto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;

        animCaminar = new Animacion(rutaCaminar, ancho, alto, 6);
        animQuieto = new Animacion(rutaQuieto, ancho, alto, 7);
        animDisparo = new Animacion("/Soldier_1/Shot_2.png", ancho, alto, 4, false); // no loop
        animCorriendo = new Animacion("/Soldier_1/Run.png", ancho, alto, 8);

        animActual = animQuieto;

        vida = VIDA_MAX; // inicializa la vida
        
        // Inicializar la hitbox del jugador (ajustado para ser más pequeño)
        int hitboxAncho = (int) (this.ancho * 0.4); // 40% del ancho del sprite
        int hitboxAlto = (int) (this.alto * 0.8);  // 80% del alto del sprite
        int hitboxX = this.x + (this.ancho - hitboxAncho) / 2;
        int hitboxY = this.y - hitboxAlto;
        this.hitbox = new Rectangle(hitboxX, hitboxY, hitboxAncho, hitboxAlto);
    }

    // ---------------- MÉTODOS DE CONTROL ----------------
    public void mover(int dx) {
        if (dx != 0) setMirandoDerecha(dx > 0);
        x += dx;
    }

    public void disparar() {
        disparando = true;
        animDisparo.reiniciar();
    }

    public void setCorriendo(boolean corriendo) {
        this.corriendo = corriendo;
        if (corriendo) animCorriendo.reiniciar();
    }

    public void saltar() {
        if (!enElAire) {
            velocidadY = -15; // fuerza del salto
            enElAire = true;
        }
    }

    public boolean isMirandoDerecha() {
        return mirandoDerecha;
    }

    public void setMirandoDerecha(boolean mirandoDerecha) {
        this.mirandoDerecha = mirandoDerecha;
    }

    // ---------------- VIDA Y DAÑO ----------------
    public void recibirDanio(int danio) {
        vida -= danio;
        if (vida < 0) vida = 0;
    }

    public int getVida() {
        return vida;
    }

    // ---------------- ACTUALIZACIÓN ----------------
    public void actualizar(Teclado teclado, ArrayList<Bloque> bloques) {
        int dx = (teclado.derecha ? 5 : 0) + (teclado.izquierda ? -5 : 0);

        // Bloquear movimiento horizontal si está disparando
        if (!disparando) {
            mover(dx);
        }

        // Actualiza estado correr
        setCorriendo(teclado.correr);

        // Animaciones
        if (disparando) {
            animActual = animDisparo;
            animActual.actualizar();
            if (animDisparo.terminada()) disparando = false;
        } else if (corriendo && dx != 0) {
            animActual = animCorriendo;
            animActual.actualizar();
        } else {
            animActual = (dx != 0) ? animCaminar : animQuieto;
            animActual.actualizar();
        }

        // Gravedad
        velocidadY += 1;
        y += velocidadY;

        boolean tocandoSuelo = false;
        for (Bloque b : bloques) {
            if (getBounds().intersects(b.getBounds()) && velocidadY >= 0) {
                y = b.getY(); // apoyado en el bloque
                velocidadY = 0;
                tocandoSuelo = true;
                break;
            }
        }
        enElAire = !tocandoSuelo;

        if (y > 550) { // límite inferior
            y = 550;
            velocidadY = 0;
            enElAire = false;
        }
        
        // Actualizar la posición de la hitbox del jugador
        int hitboxAncho = (int) (this.ancho * 0.4);
        int hitboxAlto = (int) (this.alto * 0.8);
        int hitboxX = this.x + (this.ancho - hitboxAncho) / 2;
        int hitboxY = this.y - hitboxAlto;
        this.hitbox.setLocation(hitboxX, hitboxY);
    }

    // ---------------- DIBUJO ----------------
    public void dibujar(Graphics g, int scrollX) {
        Image frame = animActual.getFrame();
        if (!mirandoDerecha) {
            g.drawImage(frame, x - scrollX + ancho, y - alto, -ancho, alto, null);
        } else {
            g.drawImage(frame, x - scrollX, y - alto, ancho, alto, null);
        }
        
        // Opcional: dibujar la hitbox para depuración
        // g.setColor(Color.RED);
        // g.drawRect(hitbox.x - scrollX, hitbox.y, hitbox.width, hitbox.height);
    }

    // ---------------- GETTERS ----------------
    public Rectangle getBounds() {
        return hitbox; // Devolvemos la hitbox personalizada
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }
    public boolean isCorriendo() { return corriendo; }
    public boolean isDisparando() { return disparando; }

    // ---------------- REINICIAR ----------------
    public void reiniciar() {
        x = 100;
        y = 550;
        velocidadY = 0;
        enElAire = false;
        corriendo = false;
        disparando = false;
        animActual = animQuieto;
        vida = VIDA_MAX; // reinicia la vida
    }
}