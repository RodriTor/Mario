package Clases;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;

public class Enemigo {
    private int x, y, ancho, alto;
    private int velocidadX = 2;
    private Animacion animacion;
    private int offsetY = 0;
    private boolean mirandoDerecha = true;
    private int direccion = 1;

    // Vida y daño
    private int vida = 1;
    private int dano = 1;

    // Animación de ataque
    private Animacion animAtaque;
    private boolean atacando = false;
    private int frameDanio = 0;

    // Hitbox personalizada
    private Rectangle hitbox;

    // CONSTRUCTORES
    public Enemigo(int x, int y, Animacion animacion) {
        this(x, y, animacion, 0, 1, 1);
    }

    public Enemigo(int x, int y, Animacion animacion, int offsetY) {
        this(x, y, animacion, offsetY, 1, 1);
    }

    public Enemigo(int x, int y, Animacion animacion, int offsetY, int vida, int dano) {
        this.x = x;
        this.y = y;
        this.animacion = animacion;
        this.offsetY = offsetY;
        this.vida = vida;
        this.dano = dano;
        this.ancho = animacion.getAncho();
        this.alto = animacion.getAlto();

        // Inicializar la hitbox del enemigo (ajustado para ser más pequeño)
        int hitboxAncho = (int) (this.ancho * 0.4); // 40% del ancho del sprite
        int hitboxAlto = (int) (this.alto * 0.8);  // 80% del alto del sprite
        int hitboxX = this.x + (this.ancho - hitboxAncho) / 2;
        int hitboxY = this.y - hitboxAlto + offsetY;
        this.hitbox = new Rectangle(hitboxX, hitboxY, hitboxAncho, hitboxAlto);
    }

    // GETTERS Y SETTERS
    public int getVida() { return vida; }
    public void setVida(int vida) { this.vida = vida; }
    public int getDano() { return dano; }
    public void setDano(int dano) { this.dano = dano; }

    public void recibirDanio(int d) { vida -= d; }

    public void setDireccion(int dir) { if (dir != 0) direccion = dir; }
    public int getDireccion() { return direccion; }

    public void setAnimacionAtaque(Animacion animAtaque, int frameDanio) {
        this.animAtaque = animAtaque;
        this.frameDanio = frameDanio;
    }

    public void atacar() {
        if (!atacando && animAtaque != null) {
            atacando = true;
            animAtaque.reiniciar();
        }
    }

    // ACTUALIZACIÓN NORMAL (sin jugador)
    public void actualizar() {
        if (!atacando) {
            animacion.actualizar();
            x += velocidadX * direccion;
            mirandoDerecha = velocidadX >= 0;
            // ACTUALIZAR LA POSICIÓN DE LA HITBOX
            int hitboxX = x + (ancho - hitbox.width) / 2;
            int hitboxY = y - hitbox.height + offsetY;
            hitbox.setLocation(hitboxX, hitboxY);
        }
    }

    // ACTUALIZACIÓN CON JUGADOR (para ataque)
    public void actualizar(Jugador jugador) {
        if (atacando && animAtaque != null) {
            animAtaque.actualizar();

            // Aplicar daño solo en el frame específico
            if (animAtaque.getFrameActual() == frameDanio) {
                // La colisión se maneja en Tablero.revisarColisiones() ahora para la pérdida de vida del jugador
            }

            // Termina ataque
            if (animAtaque.terminada()) {
                atacando = false;
            }
        } else {
            actualizar(); // actualizar movimiento normal
        }
    }

    // DIBUJO
    public void dibujar(Graphics g, int scrollX) {
        Image frame;
        if (atacando && animAtaque != null) frame = animAtaque.getFrame();
        else frame = animacion.getFrame();

        if (frame == null) return;

        if (direccion < 0) {
            g.drawImage(frame, x - scrollX + ancho, y - alto + offsetY, -ancho, alto, null);
        } else {
            g.drawImage(frame, x - scrollX, y - alto + offsetY, ancho, alto, null);
        }
        
        // Opcional: dibujar la hitbox para depuración
        // g.setColor(Color.BLUE);
        // g.drawRect(hitbox.x - scrollX, hitbox.y, hitbox.width, hitbox.height);
    }

    // BOUNDS
    public Rectangle getBounds() {
        return hitbox;
    }

    // GETTERS Y SETTERS EXISTENTES
    public int getX() { return x; }
    public int getY() { return y; }
    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }
    public void setVelocidadX(int velocidadX) { this.velocidadX = velocidadX; }
    public void setOffsetY(int offsetY) { this.offsetY = offsetY; }
    public int getOffsetY() { return offsetY; }
    public boolean isMirandoDerecha() { return mirandoDerecha; }
}