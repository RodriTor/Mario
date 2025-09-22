package Clases;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class Tablero extends JPanel {
    private final int ancho = 800, alto = 600;
    private final Jugador jugador;
    private final Teclado teclado;
    private final ArrayList<Enemigo> enemigos = new ArrayList<>();
    private final ArrayList<Bala> balas = new ArrayList<>();
    private final ArrayList<Bloque> bloques = new ArrayList<>();
    private final ArrayList<ObjetoAyuda> objetosAyuda = new ArrayList<>();
    private Meta meta;
    private int scrollX = 0, puntuacion = 0, vidas = 3, nivelActual = 1;
    private final int NUMERO_DE_NIVELES = 4;
    private Timer timer;
    private final FondoAnimado fondo;
    private final ReproductorMusica reproductorMusica;

    private int balasRestantes = 5;
    private int tiempoDisparo = 0;
    private final int COOLDOWN = 15;

    private boolean mostrandoMensaje = false;
    private String mensajeActual = "";
    private boolean sinBalasMensaje = false;

    private boolean juegoTerminado = false;

    public Tablero() {
        setPreferredSize(new Dimension(ancho, alto));
        setBackground(Color.CYAN);
        setFocusable(true);
        setLayout(new BorderLayout());

        jugador = new Jugador(100, 550, 128, 128, "/Soldier_1/Walk.png", "/Soldier_1/Idle.png");
        teclado = new Teclado(jugador);
        addKeyListener(teclado);

        fondo = new FondoAnimado();
        cargarNivel(nivelActual);

        reproductorMusica = new ReproductorMusica();
        reproductorMusica.reproducir("/musica/Shakira-Hips-Don_t-Lie-_Bardcore-_-Medieval-Style-Cover_-stantough.wav");

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!mostrandoMensaje && !juegoTerminado) {
                    disparar();
                }
            }
        });

        timer = new Timer(30, e -> {
            if (mostrandoMensaje || juegoTerminado) {
                return;
            }

            int posAnterior = jugador.getX();
            jugador.actualizar(teclado, bloques);

            int deltaX = jugador.getX() - posAnterior;
            fondo.actualizar(deltaX);

            int centroPantalla = ancho / 2;
            scrollX = jugador.getX() - centroPantalla;
            if (scrollX < 0) scrollX = 0;

            actualizarBalas();
            actualizarEnemigos();
            revisarColisiones();

            if (tiempoDisparo > 0) tiempoDisparo--;

            repaint();
        });

        timer.start();
    }

    private void disparar() {
        if (tiempoDisparo <= 0 && balasRestantes > 0) {
            balas.add(new Bala(
                    jugador.getX() + jugador.getAncho(),
                    jugador.getY() - jugador.getAlto() / 2,
                    jugador.isMirandoDerecha()
            ));
            jugador.disparar();
            balasRestantes--;
            tiempoDisparo = COOLDOWN;
            System.out.println("Balas restantes: " + balasRestantes);
            if (balasRestantes == 0) {
                sinBalasMensaje = true;
            }
        } else if (balasRestantes == 0) {
            sinBalasMensaje = true;
            System.out.println("¡No quedan balas!");
        }
    }

    private void revisarColisiones() {
        Rectangle jugadorRect = jugador.getBounds();

        for (Enemigo en : enemigos) {
            if (jugadorRect.intersects(en.getBounds())) {
                perderVida();
                return;
            }
        }

        for (int i = 0; i < objetosAyuda.size(); i++) {
            if (jugadorRect.intersects(objetosAyuda.get(i).getBounds())) {
                puntuacion += objetosAyuda.get(i).getValor();
                balasRestantes += 5;
                sinBalasMensaje = false;
                System.out.println("¡Recogiste un objeto de ayuda! Balas restantes: " + balasRestantes);
                objetosAyuda.remove(i--);
                reproducirEfectoSonido("/musica/Efecto-de-sonido-de-puntos-Sound-Effects-_-Music.wav");
            }
        }

        if (meta != null && jugadorRect.intersects(meta.getBounds())) {
            System.out.println("¡Nivel completado!");
            nivelActual++;
            if (nivelActual > NUMERO_DE_NIVELES) {
                juegoTerminado = true;
                mensajeActual = "¡GANASTE!\nPuntos: " + puntuacion;
                timer.stop();
                agregarBotonesFinales();
            } else {
                mostrarMensaje("¡Nivel " + (nivelActual - 1) + " completado! Preparando Nivel " + nivelActual + "...");
                Timer nivelTimer = new Timer(2000, e -> {
                    cargarNivel(nivelActual);
                    mostrandoMensaje = false;
                    ((Timer) e.getSource()).stop();
                });
                nivelTimer.setRepeats(false);
                nivelTimer.start();
            }
            return;
        }

        if (jugador.getY() > 600) {
            perderVida();
        }
    }

    private void perderVida() {
        vidas--;
        jugador.recibirDanio(1);
        reproducirEfectoSonido("/musica/Bass-Impact-Sound-Effect-for-editing-Sound-Library.wav");

        if (vidas > 0) {
            mostrandoMensaje = true;
            mensajeActual = "PERDISTE UNA VIDA.\nVIDAS RESTANTES: " + vidas;
            
            Timer mensajeTimer = new Timer(2000, e -> {
                mostrandoMensaje = false;
                ((Timer) e.getSource()).stop();
                // Reinicia el nivel al ocultar el mensaje
                cargarNivel(nivelActual);
            });
            mensajeTimer.setRepeats(false);
            mensajeTimer.start();
            
        } else {
            juegoTerminado = true;
            mensajeActual = "GAME OVER\nPuntos: " + puntuacion;
            timer.stop();
            agregarBotonesFinales();
        }
    }

    private void mostrarMensaje(String mensaje) {
        mostrandoMensaje = true;
        mensajeActual = mensaje;
    }

    private void reproducirEfectoSonido(String ruta) {
        new Thread(() -> {
            try {
                ReproductorMusica tempReproductor = new ReproductorMusica();
                tempReproductor.reproducir(ruta);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    private void agregarBotonesFinales() {
        setLayout(new GridBagLayout());
        
        JPanel panelFin = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panelFin.setLayout(new GridBagLayout());
        panelFin.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel mensajeFinal = new JLabel("<html><div style='text-align: center;'>" + mensajeActual.replace("\n", "<br>") + "</div></html>", SwingConstants.CENTER);
        mensajeFinal.setFont(new Font("Arial", Font.BOLD, 40));
        mensajeFinal.setForeground(Color.WHITE);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        panelFin.add(mensajeFinal, gbc);

        JButton botonReintentar = new JButton("VOLVER A JUGAR");
        botonReintentar.setFont(new Font("Arial", Font.BOLD, 20));
        botonReintentar.setBackground(new Color(50, 200, 50));
        botonReintentar.setForeground(Color.WHITE);
        botonReintentar.setFocusPainted(false);
        botonReintentar.setBorder(BorderFactory.createRaisedBevelBorder());
        botonReintentar.setPreferredSize(new Dimension(220, 50));
        botonReintentar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                botonReintentar.setBackground(new Color(70, 255, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                botonReintentar.setBackground(new Color(50, 200, 50));
            }
        });
        botonReintentar.addActionListener(e -> {
            Component parent = getParent();
            if (parent instanceof JFrame) {
                ((JFrame) parent).dispose(); // Cierra la ventana actual
            }
            SwingUtilities.invokeLater(() -> new MenuPrincipal()); // Inicia un nuevo juego
        });
        
        gbc.gridy = 1;
        panelFin.add(botonReintentar, gbc);

        JButton botonSalir = new JButton("SALIR");
        botonSalir.setFont(new Font("Arial", Font.BOLD, 20));
        botonSalir.setBackground(new Color(200, 50, 50));
        botonSalir.setForeground(Color.WHITE);
        botonSalir.setFocusPainted(false);
        botonSalir.setBorder(BorderFactory.createRaisedBevelBorder());
        botonSalir.setPreferredSize(new Dimension(220, 50));
        botonSalir.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                botonSalir.setBackground(new Color(255, 70, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                botonSalir.setBackground(new Color(200, 50, 50));
            }
        });
        botonSalir.addActionListener(e -> System.exit(0));
        
        gbc.gridy = 2;
        panelFin.add(botonSalir, gbc);
        
        removeAll();
        add(panelFin);
        revalidate();
        repaint();
    }

    private void cargarNivel(int nivel) {
        jugador.reiniciar();
        scrollX = 0;
        enemigos.clear();
        balas.clear();
        objetosAyuda.clear();
        bloques.clear();

        balasRestantes = 5;
        sinBalasMensaje = false;

        bloques.add(new Bloque(0, 550, 2000, 50, "/fondo/road.png"));

        switch (nivel) {
            case 1:
                fondo.establecerFondo("/fondo/clouds1.png", "/fondo/ground&houses.png", "/fondo/road.png");
                bloques.add(new Bloque(400, 450, 50, 50, "/fondo/plata1.png"));
                agregarZombies(nivel);
                objetosAyuda.add(new ObjetoAyuda(400, 400, 10, "/fondo/ca.png"));
                objetosAyuda.add(new ObjetoAyuda(700, 350, 15, "/fondo/ca.png"));
                objetosAyuda.add(new ObjetoAyuda(1000, 300, 20, "/fondo/ca.png"));
                meta = new Meta(1200, 500);
                break;

            case 2:
                fondo.establecerFondo("/nivel2/postapocalypse2.png", "/nivel2/postapocalypse2.png", "/fondo/road.png");
                bloques.add(new Bloque(500, 450, 50, 50, "/fondo/plata1.png"));
                bloques.add(new Bloque(900, 400, 50, 50, "/fondo/plata1.png"));
                bloques.add(new Bloque(1300, 350, 50, 50, "/fondo/plata1.png"));
                agregarZombies(nivel);
                objetosAyuda.add(new ObjetoAyuda(500, 400, 15, "/fondo/ca.png"));
                objetosAyuda.add(new ObjetoAyuda(900, 350, 20, "/fondo/ca.png"));
                objetosAyuda.add(new ObjetoAyuda(1300, 300, 25, "/fondo/ca.png"));
                meta = new Meta(1500, 500);
                break;

            case 3:
                fondo.establecerFondo(
                        "/nivel3/sky (2).png",
                        "/nivel3/postapocalypse3.png",
                        "/nivel3/sand.png"
                );
                bloques.add(new Bloque(600, 450, 50, 50, "/fondo/plata1.png"));
                bloques.add(new Bloque(1000, 400, 50, 50, "/fondo/plata1.png"));
                bloques.add(new Bloque(1400, 350, 50, 50, "/fondo/plata1.png"));
                agregarZombies(nivel);
                objetosAyuda.add(new ObjetoAyuda(600, 400, 20, "/fondo/ca.png"));
                objetosAyuda.add(new ObjetoAyuda(1000, 350, 25, "/fondo/ca.png"));
                objetosAyuda.add(new ObjetoAyuda(1400, 300, 30, "/fondo/ca.png"));
                meta = new Meta(1600, 500);
                break;

            case 4:
                fondo.establecerFondo(
                        "/nivel4/bg.png",
                        "/nivel4/columns&floor.png",
                        "/nivel4/floor&underfloor.png"
                );
                bloques.add(new Bloque(500, 450, 50, 50, "/fondo/plata1.png"));
                bloques.add(new Bloque(900, 400, 50, 50, "/fondo/plata1.png"));
                bloques.add(new Bloque(1300, 350, 50, 50, "/fondo/plata1.png"));
                agregarZombies(nivel);
                objetosAyuda.add(new ObjetoAyuda(500, 400, 15, "/fondo/ca.png"));
                objetosAyuda.add(new ObjetoAyuda(900, 350, 20, "/fondo/ca.png"));
                objetosAyuda.add(new ObjetoAyuda(1300, 300, 25, "/fondo/ca.png"));
                meta = new Meta(1600, 500);
                break;
        }
    }

    private void agregarZombies(int nivel) {
        enemigos.clear();

        switch (nivel) {
            case 1:
                Animacion animZombie2 = new Animacion("/Zombie_2/Walk.png", 128, 128, 10);
                animZombie2.setVelocidad(10);
                Enemigo z2 = new Enemigo(400, 550, animZombie2, 0);
                Animacion animAtaqueZ2 = new Animacion("/Zombie_2/Attack.png", 128, 128, 4, false);
                z2.setAnimacionAtaque(animAtaqueZ2, 3);
                z2.setVelocidadX(2);
                z2.setDireccion(-1);
                z2.setVida(5);
                z2.setDano(2);
                enemigos.add(z2);
                break;

            case 2:
                Animacion animZombie1 = new Animacion("/Zombie_1/Walk.png", 128, 128, 10);
                animZombie1.setVelocidad(8);
                Enemigo z1 = new Enemigo(200, 550, animZombie1, 0);
                z1.setVelocidadX(2);
                z1.setDireccion(-1);
                z1.setVida(1);
                z1.setDano(1);
                enemigos.add(z1);

                Animacion animZombie3 = new Animacion("/Zombie_3/Walk.png", 128, 128, 10);
                animZombie3.setVelocidad(9);
                Enemigo z3 = new Enemigo(600, 550, animZombie3, 0);
                z3.setVelocidadX(3);
                z3.setDireccion(-1);
                z3.setVida(2);
                z3.setDano(2);
                enemigos.add(z3);
                break;

            case 3:
                Animacion animZ2 = new Animacion("/Zombie_2/Walk.png", 128, 128, 10);
                animZ2.setVelocidad(10);
                Enemigo jefe2 = new Enemigo(400, 550, animZ2, 0);
                Animacion animAtaqueJ2 = new Animacion("/Zombie_2/Attack.png", 128, 128, 4, false);
                jefe2.setAnimacionAtaque(animAtaqueJ2, 3);
                jefe2.setVelocidadX(3);
                jefe2.setDireccion(-1);
                jefe2.setVida(2);
                jefe2.setDano(2);
                enemigos.add(jefe2);

                Animacion animZ3 = new Animacion("/Zombie_3/Walk.png", 128, 128, 10);
                animZ3.setVelocidad(9);
                Enemigo jefe3 = new Enemigo(800, 550, animZ3, 0);
                Animacion animAtaqueJ3 = new Animacion("/Zombie_3/Attack.png", 128, 128, 4, false);
                jefe3.setAnimacionAtaque(animAtaqueJ3, 2);
                jefe3.setVelocidadX(2);
                jefe3.setDireccion(-1);
                jefe3.setVida(2);
                jefe3.setDano(3);
                enemigos.add(jefe3);
                break;
            case 4:
                Animacion animZ4 = new Animacion("/Zombie_2/Walk.png", 128, 128, 10);
                animZ4.setVelocidad(10);
                Enemigo enemigo4 = new Enemigo(600, 550, animZ4, 0);
                enemigo4.setVelocidadX(4);
                enemigo4.setDireccion(-1);
                enemigo4.setVida(3);
                enemigo4.setDano(4);
                enemigos.add(enemigo4);
                break;
        }
    }

    private void actualizarBalas() {
        for (int i = 0; i < balas.size(); i++) {
            Bala b = balas.get(i);
            b.actualizar();
            if (b.getX() - scrollX > ancho || b.getX() - scrollX < -b.getAncho()) {
                balas.remove(i--);
                continue;
            }
            for (int j = 0; j < enemigos.size(); j++) {
                Enemigo en = enemigos.get(j);
                if (b.colisiona(en)) {
                    balas.remove(i--);
                    en.recibirDanio(1);
                    if (en.getVida() <= 0) {
                        enemigos.remove(j);
                        puntuacion += 10;
                        reproducirEfectoSonido("/musica/Efecto-de-sonido-de-puntos-Sound-Effects-_-Music.wav");
                    }
                    break;
                }
            }
        }
    }

    private void actualizarEnemigos() {
        for (Enemigo en : enemigos) {
            en.actualizar(jugador);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Se dibuja el juego de fondo
        fondo.dibujar(g, ancho, alto);
        bloques.forEach(b -> b.dibujar(g, scrollX));
        objetosAyuda.forEach(obj -> obj.dibujar(g, scrollX));
        jugador.dibujar(g, scrollX);
        enemigos.forEach(en -> en.dibujar(g, scrollX));
        balas.forEach(b -> b.dibujar(g, scrollX));
        if (meta != null) meta.dibujar(g, scrollX);

        // Se dibuja el HUD
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Puntos: " + puntuacion, 10, 20);
        g.drawString("Vidas: " + vidas, 10, 40);
        g.drawString("Nivel: " + nivelActual, 10, 60);
        g.drawString("Balas: " + balasRestantes, 10, 80);

        if (sinBalasMensaje) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            String mensaje = "SIN BALAS";
            FontMetrics fm = g.getFontMetrics();
            int xPos = (ancho - fm.stringWidth(mensaje)) / 2;
            int yPos = alto - 30;
            g.drawString(mensaje, xPos, yPos);
        }

        // Dibuja el mensaje temporal (si está activo)
        if (mostrandoMensaje) {
            dibujarMensajeTemporal(g);
        }
    }
    
    // Método para dibujar el mensaje temporal
    private void dibujarMensajeTemporal(Graphics g) {
        // Dibuja el fondo semi-transparente
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());

        // Dibuja el mensaje en el centro
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        FontMetrics fm = g.getFontMetrics();
        String[] lineas = mensajeActual.split("\n");
        int yPos = (getHeight() / 2) - (fm.getHeight() * lineas.length / 2);

        for (String linea : lineas) {
            int xPos = (getWidth() - fm.stringWidth(linea)) / 2;
            g.drawString(linea, xPos, yPos);
            yPos += fm.getHeight();
        }
    }
}